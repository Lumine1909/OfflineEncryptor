package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;

public abstract class NetworkHandler<C2SHello> {

    public abstract void inject(Channel channel);

    public abstract void uninject(Channel channel);

    public void replace(PacketInterceptor<C2SHello> handler) {
    }
}
