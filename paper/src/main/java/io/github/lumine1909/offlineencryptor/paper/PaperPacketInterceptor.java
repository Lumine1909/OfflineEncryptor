package io.github.lumine1909.offlineencryptor.paper;

import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.PacketInterceptor;
import io.github.lumine1909.offlineencryptor.PacketInterceptorFactory;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats;
import io.github.lumine1909.offlineencryptor.compat.ViaVersionCompat;
import io.github.lumine1909.reflexion.Field;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.handshake.ClientIntentionPacket;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

import javax.crypto.SecretKey;
import java.security.PrivateKey;
import java.util.concurrent.TimeUnit;

public class PaperPacketInterceptor extends PacketInterceptor<ServerboundHelloPacket> {

    private static final Field<byte[]> field$challenge = Field.of(ServerLoginPacketListenerImpl.class, "challenge");
    private static final Field<Boolean> field$onlineMode = Field.of(ClientboundLoginPacket.class, "onlineMode", 1);
    private static final MinecraftServer server = MinecraftServer.getServer();

    private final ViaVersionCompat viaCompat = OfflineEncryptor.plugin.getViaVersionCompat();
    private final EncryptionCompats encryptionCompats = OfflineEncryptor.plugin.getEncryptionCompats();

    private final Connection connection;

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
        ServerLoginPacketListenerImpl login = (ServerLoginPacketListenerImpl) connection.getPacketListener();
        handler.getCache().put(username, packet);
        connection.send(new ClientboundHelloPacket("server", MinecraftServer.getServer().getKeyPair().getPublic().getEncoded(), field$challenge.get(login), false));
    }

    private void handleC2SResponse(ChannelHandlerContext ctx, ServerboundKeyPacket packet) {
        ServerLoginPacketListenerImpl login = (ServerLoginPacketListenerImpl) connection.getPacketListener();
        try {
            PrivateKey privateKey = server.getKeyPair().getPrivate();
            if (!packet.isChallengeValid(field$challenge.get(login), privateKey)) {
                throw new IllegalStateException("Protocol error");
            }
            SecretKey secretKey = packet.getSecretKey(privateKey);
            connection.setEncryptionKey(secretKey);
            channel.eventLoop().schedule(() -> continueLogin(ctx), 500, TimeUnit.MILLISECONDS); // Let you know you are using encryption :)
        } catch (Exception e) {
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