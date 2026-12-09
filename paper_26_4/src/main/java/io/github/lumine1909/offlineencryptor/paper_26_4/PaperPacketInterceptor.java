package io.github.lumine1909.offlineencryptor.paper_26_4;

import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.PacketInterceptor;
import io.github.lumine1909.offlineencryptor.PacketInterceptorFactory;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats;
import io.github.lumine1909.offlineencryptor.compat.ViaVersionCompat;
import io.github.lumine1909.offlineencryptor.paper.OfflineEncryptor;
import io.github.lumine1909.reflexion.Field;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.SharedConstants;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.login.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.crypto.*;

import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class PaperPacketInterceptor extends PacketInterceptor<ServerboundHelloPacket> {

    private static final Field<Boolean> field$onlineMode = Field.of(ClientboundLoginPacket.class, "onlineMode", 1);

    private static final MinecraftServer server = MinecraftServer.getServer();

    private final ViaVersionCompat viaCompat = OfflineEncryptor.plugin.getViaVersionCompat();
    private final EncryptionCompats encryptionCompats = OfflineEncryptor.plugin.getEncryptionCompats();

    private final Connection connection;

    private SessionKeyExchange sessionKeyExchange;
    private SessionKeys pendingSessionKeys;
    private StreamCryptoUtils.IVPair pendingIvSeeds;

    private PaperPacketInterceptor(Channel channel, NetworkHandler<ServerboundHelloPacket> handler) {
        super(channel, handler);
        connection = (Connection) channel.pipeline().get("packet_handler");
    }

    public static void registerInterceptorFactory() {
        PacketInterceptorFactory.register(PaperPacketInterceptor::new);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (!enabled) {
            super.channelRead(ctx, msg);
            return;
        }
        switch (msg) {
            case ClientIntentionPacket packet -> {
                handleC2SHandshake(packet);
                super.channelRead(ctx, msg);
            }
            case ServerboundHelloPacket packet -> {
                if (!validate(viaCompat.getProtocolVersion(channel), encryptionCompats.hasEncryption(packet.name(), packet.profileId(), connection.getRemoteAddress(), channel))) {
                    super.channelRead(ctx, msg);
                    return;
                }
                handleC2SHello(packet);
            }
            case ServerboundOptionsAppliedPacket packet -> handleC2SOptions(ctx, packet);
            case ServerboundKeyPacket packet -> handleC2SResponse(ctx, packet);
            default -> super.channelRead(ctx, msg);
        }
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
        if (msg instanceof ClientboundLoginPacket packet) {
            handleS2CLogin(packet);
        }
        super.write(ctx, msg, promise);
    }

    private void handleC2SHandshake(ClientIntentionPacket packet) {
        if (!viaCompat.hasVia()) {
            validate(packet.protocolVersion());
        }
    }

    private void handleC2SHello(ServerboundHelloPacket packet) {
        username = packet.name();
        handler.getCache().put(username, packet);
        SessionKeyExchange.ServerSideFactory infoFactory = server.connectionPeerFactory();
        sessionKeyExchange = infoFactory.createServerSide(connection.channelId(), "", SharedConstants.getCurrentVersion().protocolVersion(), false);
        SessionCommonInfo commonInfo = sessionKeyExchange.commonInfo();
        connection.send(new ClientboundKeyPacket(commonInfo.salt(), "", sessionKeyExchange.publicKey(), commonInfo.authenticationRequested()));
    }

    private void handleC2SResponse(ChannelHandlerContext ctx, ServerboundKeyPacket packet) {
        final String clientName = Objects.requireNonNull(username, "Player name not initialized");
        try {
            PublicPeerInfo clientInfo = new PublicPeerInfo(packet.clientKey(), clientName);
            pendingSessionKeys = Objects.requireNonNull(sessionKeyExchange, "Not in key negotiation").createSessionKeys(clientInfo);
            byte[] computedSignature = pendingSessionKeys.computeIntegrityDigest();
            if (!MessageDigest.isEqual(computedSignature, packet.signature())) {
                System.out.println(Arrays.toString(computedSignature) + "\n" + Arrays.toString(packet.signature()));
                throw new IllegalStateException("Signature mismatch, potential tampering detected!");
            }
            pendingIvSeeds = (new StreamCryptoUtils.IVGenerator(computedSignature)).generatePair();
            connection.send(new ClientboundApplyOptionsPacket((byte) 1));
        } catch (Exception e) {
            e.printStackTrace();
            // Just skip encryption...
            continueLogin(ctx);
        } finally {
            this.sessionKeyExchange = null;
        }
    }

    private void handleC2SOptions(ChannelHandlerContext ctx, ServerboundOptionsAppliedPacket packet) {
        SessionKeys sessionKeys = Objects.requireNonNull(pendingSessionKeys, "Key not initialized");
        pendingSessionKeys = null;
        SecretKey inboundKey = sessionKeys.inboundStreamKey(SessionKeyExchange.DEFAULT_SERVER_SIDE);
        SecretKey outboundKey = sessionKeys.outboundStreamKey(SessionKeyExchange.DEFAULT_SERVER_SIDE);
        StreamCryptoUtils.IVPair ivs = Objects.requireNonNull(pendingIvSeeds);
        try {
            this.connection.setEncryptionKey(inboundKey, ivs.clientToServer(), outboundKey, ivs.serverToClient());
            channel.eventLoop().schedule(() -> continueLogin(ctx), 500, TimeUnit.MILLISECONDS); // Let you know you are using encryption :)
        } catch (CryptException e) {
            e.printStackTrace();
            // Just skip encryption...
            continueLogin(ctx);
        }
    }

    private void handleS2CLogin(ClientboundLoginPacket packet) {
        if (field$onlineMode != null) {
            field$onlineMode.set(packet, true);
        }
        handler.uninject(channel);
    }
}