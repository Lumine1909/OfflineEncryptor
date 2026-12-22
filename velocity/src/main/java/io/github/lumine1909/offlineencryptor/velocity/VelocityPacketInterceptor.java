package io.github.lumine1909.offlineencryptor.velocity;

import com.velocitypowered.proxy.connection.MinecraftConnection;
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
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static com.velocitypowered.proxy.crypto.EncryptionUtils.decryptRsa;
import static io.github.lumine1909.offlineencryptor.Constants.PROTOCOL_26_4;
import static io.github.lumine1909.offlineencryptor.velocity.OfflineEncryptor.plugin;

public class VelocityPacketInterceptor extends PacketInterceptor<ServerLoginPacket> {

    private static final Field<Boolean> field$authenticate = Field.of(EncryptionRequestPacket.class, "shouldAuthenticate");
    private static final Field<Boolean> field$onlineMode = Field.of(JoinGamePacket.class, "onlineMode", 1);

    private final EncryptionCompats encryptionCompats = plugin.getEncryptionCompats();
    private final ViaVersionCompat viaCompat = plugin.getViaVersionCompat();

    private final MinecraftConnection connection;
    private byte[] verify;

    private VelocityPacketInterceptor(Channel channel, NetworkHandler<ServerLoginPacket> handler) {
        super(channel, handler);
        connection = (MinecraftConnection) channel.pipeline().get(Connections.HANDLER);
    }

    public static void registerInterceptorFactory() {
        PacketInterceptorFactory.register(VelocityPacketInterceptor::new);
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
        int protocolVersion = packet.getProtocolVersion().getProtocol();
        if (enabled && protocolVersion >= PROTOCOL_26_4) {
            PacketInterceptor<ServerLoginPacket> newHandler = PacketInterceptorFactory.createWith(PacketInterceptorFactory.Version.NEW_VERSION, channel, handler);
            newHandler.setProtocolVersion(protocolVersion);
            handler.replace(newHandler);
        }
    }

    private void handleC2SHello(ServerLoginPacket packet) {
        username = packet.getUsername();
        handler.getCache().put(username, packet);
        EncryptionRequestPacket request = generateEncryptionRequest();
        verify = Arrays.copyOf(request.getVerifyToken(), 4);
        connection.write(request);
    }

    private EncryptionRequestPacket generateEncryptionRequest() {
        byte[] verify = new byte[4];
        ThreadLocalRandom.current().nextBytes(verify);

        EncryptionRequestPacket request = new EncryptionRequestPacket();
        request.setPublicKey(plugin.getServer().getServerKeyPair().getPublic().getEncoded());
        request.setVerifyToken(verify);
        field$authenticate.set(request, false);
        return request;
    }

    private void handleC2SResponse(ChannelHandlerContext ctx, EncryptionResponsePacket packet) {
        try {
            KeyPair serverKeyPair = plugin.getServer().getServerKeyPair();
            byte[] decryptedVerifyToken = decryptRsa(serverKeyPair, packet.getVerifyToken());
            if (!MessageDigest.isEqual(verify, decryptedVerifyToken)) {
                throw new IllegalStateException("Unable to successfully decrypt the verification token.");
            }
            byte[] decryptedSharedSecret = decryptRsa(serverKeyPair, packet.getSharedSecret());
            connection.enableEncryption(decryptedSharedSecret);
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
