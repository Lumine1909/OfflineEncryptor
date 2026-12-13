package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

@SuppressWarnings("unchecked")
public class PacketInterceptorFactory {

    private static Map<Version, BiFunction<Channel, NetworkHandler<?>, ? extends PacketInterceptor<?>>> CREATORS = new HashMap<>();

    public static <C2SHello> void register(BiFunction<Channel, NetworkHandler<C2SHello>, ? extends PacketInterceptor<C2SHello>> creator) {
        registerWith(Version.DEFAULT, creator);
    }

    public static <C2SHello> void registerWith(Version version, BiFunction<Channel, NetworkHandler<C2SHello>, ? extends PacketInterceptor<C2SHello>> creator) {
        CREATORS.put(version, (BiFunction<Channel, NetworkHandler<?>, ? extends PacketInterceptor<?>>) (Object) creator);
    }

    public static <C2SHello> PacketInterceptor<C2SHello> create(Channel channel, NetworkHandler<C2SHello> networkHandler) {
        return createWith(Version.DEFAULT, channel, networkHandler);
    }

    public static <C2SHello> PacketInterceptor<C2SHello> createWith(Version version, Channel channel, NetworkHandler<C2SHello> networkHandler) {
        return (PacketInterceptor<C2SHello>) CREATORS.get(version).apply(channel, networkHandler);
    }

    public enum Version {
        DEFAULT, NEW_VERSION
    }
}