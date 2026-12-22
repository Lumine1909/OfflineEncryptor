package io.github.lumine1909.offlineencryptor.velocity_4;

import com.velocitypowered.proxy.connection.MinecraftConnection;
import com.velocitypowered.proxy.crypto.SessionKeyExchange;
import com.velocitypowered.proxy.network.Connections;
import com.velocitypowered.proxy.protocol.packet.*;
import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.PacketInterceptor;
import io.github.lumine1909.offlineencryptor.PacketInterceptorFactory;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats;
import io.github.lumine1909.offlineencryptor.compat.ViaVersionCompat;
import io.github.lumine1909.reflexion.Field;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static io.github.lumine1909.offlineencryptor.velocity.OfflineEncryptor.plugin;

public class VelocityPacketInterceptor extends PacketInterceptor<ServerLoginPacket> {

    private static final Field<Boolean> field$authenticate = Field.of(EncryptionRequestPacket.class, "shouldAuthenticate");
    private static final Field<Boolean> field$onlineMode = Field.of(JoinGamePacket.class, "onlineMode", 1);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final EncryptionCompats encryptionCompats = plugin.getEncryptionCompats();
    private final ViaVersionCompat viaCompat = plugin.getViaVersionCompat();

    private final MinecraftConnection connection;

    private KeyPair keyExchangePair;
    private long keyExchangeSalt;
    private SessionKeyExchange.SessionKeys pendingSessionKeys;

    private VelocityPacketInterceptor(Channel channel, NetworkHandler<ServerLoginPacket> handler) {
        super(channel, handler);
        connection = (MinecraftConnection) channel.pipeline().get(Connections.HANDLER);
    }

    public static void registerInterceptorFactory() {
        PacketInterceptorFactory.registerWith(PacketInterceptorFactory.Version.NEW_VERSION, VelocityPacketInterceptor::new);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (!enabled) {
            super.channelRead(ctx, msg);
            return;
        }
        switch (msg) {
            case HandshakePacket packet -> {
                handleC2SHandshake(packet);
                super.channelRead(ctx, msg);
            }
            case ServerLoginPacket packet -> {
                // PreLoginEvent handlers may block (e.g. a profile lookup), so wait for them off the event loop,
                // which is shared with other connections, and then continue the login on it.
                Object sessionHandler = connection.getActiveSessionHandler();
                CompletableFuture.supplyAsync(
                    () -> encryptionCompats.hasEncryption(
                        packet.getUsername(), packet.getHolderUuid(), connection.getRemoteAddress(),
                        channel, connection, sessionHandler),
                    task -> Thread.ofVirtual().name("OfflineEncryptor PreLogin").start(task)
                ).thenAcceptAsync(hasEncryption -> {
                    if (!channel.isActive()) {
                        return;
                    }
                    if (!validate(viaCompat.getProtocolVersion(channel), hasEncryption)) {
                        ctx.fireChannelRead(packet);
                        return;
                    }
                    handleC2SHello(packet);
                }, channel.eventLoop());
            }
            case EncryptionResponsePacket packet -> handleC2SResponse(ctx, packet);
            case ServerboundOptionsAppliedPacket _ -> handleC2SOptions(ctx);
            default -> super.channelRead(ctx, msg);
        }
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (enabled && msg instanceof JoinGamePacket packet) {
            handleS2CLogin(packet);
        }
        super.write(ctx, msg, promise);
    }

    private void handleC2SHandshake(HandshakePacket packet) {
        if (!viaCompat.hasVia()) {
            validate(packet.getProtocolVersion().getProtocol());
        }
    }

    private void handleC2SHello(ServerLoginPacket packet) {
        username = packet.getUsername();
        handler.getCache().put(username, packet);
        EncryptionRequestPacket request = generateEncryptionRequest();
        connection.write(request);
    }

    private EncryptionRequestPacket generateEncryptionRequest() {
        keyExchangePair = SessionKeyExchange.generateKeyPair(SECURE_RANDOM);
        ;
        keyExchangeSalt = SECURE_RANDOM.nextLong();
        EncryptionRequestPacket request = new EncryptionRequestPacket();
        request.setServerId("server");
        request.setPublicKey(keyExchangePair.getPublic().getEncoded());
        request.setSalt(keyExchangeSalt);
        field$authenticate.set(request, false);
        return request;
    }

    private void handleC2SResponse(ChannelHandlerContext ctx, EncryptionResponsePacket packet) {
        try {
            KeyPair keyPair = keyExchangePair;
            if (keyPair == null) {
                throw new IllegalStateException("No EncryptionRequest packet sent yet.");
            }
            keyExchangePair = null;
            SessionKeyExchange.SessionKeys keys = SessionKeyExchange.deriveServerSide(keyPair, "server", SessionKeyExchange.parsePublicKey(packet.getPublicKey()), username, protocolVersion, keyExchangeSalt, false);
            if (!MessageDigest.isEqual(keys.integrityDigest(), packet.getSignature())) {
                throw new IllegalStateException("Invalid key exchange signature.");
            }
            pendingSessionKeys = keys;
            connection.write(new ClientboundApplyOptionsPacket((byte) 1));
        } catch (Exception e) {
            e.printStackTrace();
            // Just skip encryption...
            continueLogin(ctx);
        }
    }

    private void handleC2SOptions(ChannelHandlerContext ctx) {
        try {
            SessionKeyExchange.SessionKeys sessionKeys = pendingSessionKeys;
            pendingSessionKeys = null;
            connection.enableEncryption(sessionKeys);
            channel.eventLoop().schedule(() -> continueLogin(ctx), 500, TimeUnit.MILLISECONDS); // Let you know you are using encryption :)
        } catch (Exception e) {
            e.printStackTrace();
            // Just skip encryption...
            continueLogin(ctx);
        }
    }

    private void handleS2CLogin(JoinGamePacket packet) {
        if (field$onlineMode != null) {
            field$onlineMode.set(packet, true);
        }
        // This may happen multiple times due to server switching, do not uninject.
        //handler.uninject(channel);
    }
}