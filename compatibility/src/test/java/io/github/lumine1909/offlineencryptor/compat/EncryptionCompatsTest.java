//package io.github.lumine1909.offlineencryptor.compat;
//
//import com.velocitypowered.api.event.connection.PreLoginEvent.PreLoginComponentResult;
//import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats.EncryptionCompat;
//import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats.Result;
//import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats.VelocityEvent;
//import io.netty.channel.ChannelOutboundHandlerAdapter;
//import io.netty.channel.embedded.EmbeddedChannel;
//import net.kyori.adventure.text.Component;
//import org.junit.jupiter.api.Test;
//
//import java.util.Arrays;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//class EncryptionCompatsTest {
//
//    @Test
//    void explicitDecisionOverridesServerDefaultAfterUnmatchedChecks() {
//        assertFalse(check(true, Result.positive(false), Result.decisive(false)));
//        assertTrue(check(false, Result.positive(false), Result.decisive(true)));
//    }
//
//    @Test
//    void absentIntegrationsPreserveBothDefaults() {
//        var channel = new EmbeddedChannel();
//        try {
//            assertFalse(EncryptionCompats.create(() -> false).hasEncryption("player", null, null, channel));
//            assertTrue(EncryptionCompats.create(() -> true).hasEncryption("player", null, null, channel));
//        } finally {
//            channel.finishAndReleaseAll();
//        }
//    }
//
//    private static boolean check(boolean onlineMode, Result... results) {
//        var checks = Arrays.stream(results).map(EncryptionCompatsTest::returning).toList();
//        return new EncryptionCompats(() -> onlineMode, checks).hasEncryption("player", null, null, null);
//    }
//
//    private static EncryptionCompat returning(Result result) {
//        return (username, uuid, address, channel, params) -> result;
//    }
//}
