package io.github.lumine1909.offlineencryptor.compat;

import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats.EncryptionCompat;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats.Result;
import io.github.lumine1909.offlineencryptor.compat.mock.Configuration;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.embedded.EmbeddedChannel;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EncryptionCompatsTest {

    private static boolean check(boolean onlineMode, Result... results) {
        List<EncryptionCompat> checks = Arrays.stream(results).map(EncryptionCompatsTest::returning).toList();
        return new EncryptionCompats(() -> onlineMode, checks).hasEncryption("player", null, null, null);
    }

    private static EncryptionCompat returning(Result result) {
        return (username, uuid, address, channel, params) -> result;
    }

    // Pipeline and utils
    @Test
    void explicitDecisionOverridesServerDefaultAfterUnmatchedChecks() {
        assertFalse(check(true, Result.positive(false), Result.decisive(false)));
        assertTrue(check(false, Result.positive(false), Result.decisive(true)));
    }

    @Test
    void absentIntegrationsPreserveBothDefaults() {
        var channel = new EmbeddedChannel();
        try {
            assertFalse(new EncryptionCompats(() -> false, List.of()).hasEncryption("player", null, null, channel));
            assertTrue(new EncryptionCompats(() -> true, List.of()).hasEncryption("player", null, null, channel));
        } finally {
            channel.finishAndReleaseAll();
        }
    }

    // Each node
    @Test
    void testDisableWithProxy() {
        EncryptionCompats.DisableWithProxy compat = new EncryptionCompats.DisableWithProxy();
        Configuration.isProxyEnabled = false;
        assertEquals(Result.UNKNOWN, compat.hasEncryption(null, null, null, null));
        Configuration.isProxyEnabled = true;
        assertEquals(Result.YES, compat.hasEncryption(null, null, null, null));
    }

    @Test
    void testChannelHasEncryptor() {
        EncryptionCompats.ChannelHasEncryptor compat = new EncryptionCompats.ChannelHasEncryptor();
        EmbeddedChannel channel = new EmbeddedChannel();
        try {
            assertEquals(Result.UNKNOWN, compat.hasEncryption(null, null, null, channel));
            channel.pipeline().addLast("cipher-encoder", new ChannelOutboundHandlerAdapter());
            assertEquals(Result.YES, compat.hasEncryption(null, null, null, channel));
            channel.pipeline().replace("cipher-encoder", "encrypt", new ChannelOutboundHandlerAdapter());
            assertEquals(Result.YES, compat.hasEncryption(null, null, null, channel));
        } finally {
            channel.finishAndReleaseAll();
        }
    }
}
