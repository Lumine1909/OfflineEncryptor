package io.github.lumine1909.offlineencryptor.compat;

import com.github.games647.fastlogin.bukkit.FastLoginBukkit;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.proxy.InboundConnection;
import com.velocitypowered.proxy.VelocityServer;
import com.velocitypowered.proxy.connection.MinecraftConnection;
import fr.xephi.authme.AuthMe;
import fr.xephi.authme.service.PremiumLoginVerifier;
import io.github.lumine1909.reflexion.Field;
import io.github.lumine1909.reflexion.Method;
import io.netty.channel.Channel;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.dreeam.leaf.event.AsyncPreAuthenticateEvent;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.BooleanSupplier;

import static io.github.lumine1909.reflexion.Class.NULLABLE;

public class EncryptionCompats {

    public final List<EncryptionCompat> encryptionCompats;
    private final BooleanSupplier disableByDefault;
    private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();

    EncryptionCompats(BooleanSupplier disableByDefault, List<EncryptionCompat> encryptionCompats) {
        this.disableByDefault = disableByDefault;
        this.encryptionCompats = List.copyOf(encryptionCompats);
    }

    public static EncryptionCompats create(BooleanSupplier disableByDefault) {
        return create(disableByDefault, null);
    }

    public static EncryptionCompats create(BooleanSupplier disableByDefault, Object serverInstance) {
        return new EncryptionCompats(disableByDefault, List.of(
            new DisableWithProxy(), new ChannelHasEncryptor(), new LOM(), new FastLogin(), new AuthMePremium(),
            new LeafEvent(), new VelocityEvent(serverInstance)
        ));
    }

    public CompletableFuture<Boolean> checkEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
        return CompletableFuture.supplyAsync(() -> hasEncryption(username, uuid, socketAddress, channel, otherParams), executor);
    }

    public boolean hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
        try {
            for (EncryptionCompat compat : encryptionCompats) {
                Result result = compat.hasEncryption(username, uuid, socketAddress, channel, otherParams);
                if (result != Result.UNKNOWN) {
                    return result == Result.YES;
                }
            }
            return disableByDefault.getAsBoolean();
        } catch (Throwable t) {
            t.printStackTrace(); // What's happened?
            return true; // Disable encryption for safety
        }
    }

    public enum Result {
        YES, NO, UNKNOWN;

        static Result positive(boolean present) {
            return present ? YES : UNKNOWN;
        }

        static Result decisive(boolean present) {
            return present ? YES : NO;
        }
    }

    @FunctionalInterface
    public interface EncryptionCompat {
        Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams);
    }

    private static boolean isPresent(String className) {
        try {
            Class.forName(className);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    static class DisableWithProxy implements EncryptionCompat {

        private final boolean enabled = isPresent("org.bukkit.Bukkit");

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            return Result.positive(enabled && Bukkit.getServerConfig().isProxyEnabled());
        }
    }

    static class ChannelHasEncryptor implements EncryptionCompat {

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            return Result.positive(channel.pipeline().get("encrypt") != null || channel.pipeline().get("cipher-encoder") != null);
        }
    }

    static class LeafEvent implements EncryptionCompat {

        private final boolean enabled = isPresent("org.dreeam.leaf.event.AsyncPreAuthenticateEvent");

        // Awful but I have to call the event
        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (!enabled) {
                return Result.UNKNOWN;
            }
            return Result.decisive(new AsyncPreAuthenticateEvent(username, uuid, socketAddress, !Bukkit.getOnlineMode()).callEvent());
        }
    }

    static class LOM implements EncryptionCompat {

        private final Method<Boolean> method$isUserAllowed = Method.of(
            "de.moritxius.limitedofflinemode.LimitedOfflineModePaper", "isUserAllowed", NULLABLE, boolean.class, String.class);

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (method$isUserAllowed == null) {
                return Result.UNKNOWN;
            }
            Plugin plugin = Bukkit.getPluginManager().getPlugin("LimitedOfflineMode");
            // Thank you dynamic unloading
            return Result.positive(plugin != null && plugin.isEnabled() && !method$isUserAllowed.invoke(plugin, username));
        }
    }

    static class FastLogin implements EncryptionCompat {

        private final boolean enabled = isPresent("com.github.games647.fastlogin.bukkit.FastLoginBukkit");

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (enabled && Bukkit.getPluginManager().getPlugin("FastLogin") instanceof FastLoginBukkit plugin && plugin.isEnabled()) {
                var session = plugin.getSession((InetSocketAddress) socketAddress);
                return Result.positive(session != null && session.getVerifyToken().length != 0);
            }
            return Result.UNKNOWN;
        }
    }

    static class AuthMePremium implements EncryptionCompat {

        private static final Field<?> field$injector = Field.of("fr.xephi.authme.AuthMe", "injector", NULLABLE);
        private static final Method<?> method$getSingleton = Method.of("ch.jalu.injector.Injector", "getSingleton", NULLABLE, Object.class, Class.class);
        private static final Field<?> field$verified = Field.of("fr.xephi.authme.service.PremiumLoginVerifier", "verified", NULLABLE);
        private static final Method<UUID> method$get = Method.of("fr.xephi.authme.premium.VerifiedPremiumSessions", "get", NULLABLE, UUID.class, String.class);

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (field$verified == null || field$injector == null || method$getSingleton == null) {
                return Result.UNKNOWN;
            }
            if (Bukkit.getPluginManager().getPlugin("AuthMe") instanceof AuthMe plugin && plugin.isEnabled()) {
                Object storage = field$verified.get(method$getSingleton.invoke(field$injector.get(plugin), PremiumLoginVerifier.class));
                if (storage instanceof Map<?, ?> map) {
                    return Result.positive(map.containsKey(username.toLowerCase(Locale.ROOT)));
                } else if (method$get != null) {
                    return Result.positive(method$get.invoke(storage, username) != null);
                }
            }
            return Result.UNKNOWN;
        }
    }

    static class VelocityEvent implements EncryptionCompat {

        private final Object proxyServer;
        private final Field<?> field$inbound = Field.of("com.velocitypowered.proxy.connection.client.InitialLoginSessionHandler", "inbound", NULLABLE);

        VelocityEvent(Object proxyServer) {
            this.proxyServer = proxyServer;
        }

        // Awful but I have to call the event
        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (proxyServer == null || field$inbound == null) {
                return Result.UNKNOWN;
            }
            VelocityServer server = (VelocityServer) proxyServer;
            MinecraftConnection mcConnection = (MinecraftConnection) otherParams[0];
            Object inbound = field$inbound.get(otherParams[1]);

            final PreLoginEvent event = new PreLoginEvent((InboundConnection) inbound, username, uuid);
            server.getEventManager().fire(event).join();
            PreLoginEvent.PreLoginComponentResult result = event.getResult();
            if (mcConnection.isClosed() || !result.isAllowed()) {
                // Don't encrypt a closed or disallowed player...
                return Result.YES;
            }
            return Result.decisive(!result.isForceOfflineMode() && (server.getConfiguration().isOnlineMode() || result.isOnlineModeAllowed()));
        }
    }
}
