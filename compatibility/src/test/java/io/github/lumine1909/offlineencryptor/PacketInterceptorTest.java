package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class PacketInterceptorTest {
    @Test
    void overlappingConnectionsWithTheSameNameResumeOnlyTheirOwnLoginOnce() {
        NetworkHandler<Object> handler = new NetworkHandler<>() {
            public void inject(Channel channel) {}
            public void uninject(Channel channel) {}
        };
        EmbeddedChannel first = new EmbeddedChannel();
        EmbeddedChannel next = new EmbeddedChannel();
        try {
            var oldLogin = new PacketInterceptor<>(first, handler) {};
            var newLogin = new PacketInterceptor<>(next, handler) {};
            first.pipeline().addLast(oldLogin);
            next.pipeline().addLast(newLogin);
            Object original = new Object();
            Object reconnect = new Object();
            oldLogin.startLogin("Alex", original);
            newLogin.startLogin("Alex", reconnect);

            oldLogin.continueLogin(first.pipeline().context(oldLogin));
            assertSame(original, first.readInbound());
            first.close();

            newLogin.continueLogin(next.pipeline().context(newLogin));
            newLogin.continueLogin(next.pipeline().context(newLogin));
            assertSame(reconnect, next.readInbound());
            assertNull(next.readInbound());
        } finally {
            first.finishAndReleaseAll();
            next.finishAndReleaseAll();
        }
    }
}
