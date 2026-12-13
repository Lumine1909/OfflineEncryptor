package io.github.lumine1909.offlineencryptor.paper;

import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.PacketInterceptorFactory;
import io.netty.channel.Channel;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;

import static io.github.lumine1909.offlineencryptor.Constants.MC_HANDLER;
import static io.github.lumine1909.offlineencryptor.Constants.OE_HANDLER;

public class PaperNetworkHandler extends NetworkHandler<ServerboundHelloPacket> {

    public void inject(Channel channel) {
        // Thank you LimitedOfflineMode
        if (channel.pipeline().get("lom_login_interceptor") != null) {
            channel.pipeline().addBefore("lom_login_interceptor", OE_HANDLER, PacketInterceptorFactory.create(channel, this));
        } else {
            channel.pipeline().addBefore(MC_HANDLER, OE_HANDLER, PacketInterceptorFactory.create(channel, this));
        }
    }

    public void uninject(Channel channel) {
        if (channel.pipeline().get(OE_HANDLER) != null) {
            channel.pipeline().remove(OE_HANDLER);
        }
    }
}
