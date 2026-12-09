package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;

import java.util.function.BiFunction;

@SuppressWarnings("unchecked")
public class PacketInterceptorFactory {

    private static BiFunction<Channel, NetworkHandler<?>, ? extends PacketInterceptor<?>> CREATOR;

    public static <C2SHello> void register(BiFunction<Channel, NetworkHandler<C2SHello>, ? extends PacketInterceptor<C2SHello>> creator) {
        CREATOR = (BiFunction<Channel, NetworkHandler<?>, ? extends PacketInterceptor<?>>) (Object) creator;
    }

    public static <C2SHello> PacketInterceptor<C2SHello> create(Channel channel, NetworkHandler<C2SHello> networkHandler) {
        return (PacketInterceptor<C2SHello>) CREATOR.apply(channel, networkHandler);
    }
}
