package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class NetworkHandler<C2SHello> {

    // Shared by every connection, so it is accessed from several event loop threads at once.
    protected final Map<String, C2SHello> C2S_HELLO_CACHE = new ConcurrentHashMap<>();

    public abstract void inject(Channel channel);

    public abstract void uninject(Channel channel);

    public void replace(PacketInterceptor<C2SHello> handler) {
    }

    public Map<String, C2SHello> getCache() {
        return C2S_HELLO_CACHE;
    }
}
