package io.github.lumine1909.offlineencryptor.velocity;

import com.velocitypowered.proxy.network.Connections;
import com.velocitypowered.proxy.protocol.packet.ServerLoginPacket;
import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.PacketInterceptor;
import io.github.lumine1909.offlineencryptor.PacketInterceptorFactory;
import io.netty.channel.Channel;

import static io.github.lumine1909.offlineencryptor.Constants.OE_HANDLER;

public class VelocityNetworkHandler extends NetworkHandler<ServerLoginPacket> {

    @Override
    public void inject(Channel channel) {
        channel.pipeline().addBefore(Connections.HANDLER, OE_HANDLER, PacketInterceptorFactory.create(channel, this));
    }

    @Override
    public void uninject(Channel channel) {
        if (channel.pipeline().get(OE_HANDLER) != null) {
            channel.pipeline().remove(OE_HANDLER);
        }
    }

    @Override
    public void replace(PacketInterceptor<ServerLoginPacket> handler) {
        handler.getChannel().pipeline().replace(OE_HANDLER, OE_HANDLER, handler);
    }
}
