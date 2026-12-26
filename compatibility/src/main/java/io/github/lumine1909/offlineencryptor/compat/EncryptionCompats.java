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
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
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
        // Check for existing encryption before asking the platform to decide for this connection.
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
                if (result != Result.UNDECIDED) {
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
        YES, NO, UNDECIDED;

        static Result positive(boolean present) {
            return present ? YES : UNDECIDED;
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

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (!enabled) {
                return Result.UNDECIDED;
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
                return Result.UNDECIDED;
            }
            Plugin plugin = Bukkit.getPluginManager().getPlugin("LimitedOfflineMode");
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
            return Result.UNDECIDED;
        }
    }

    static class AuthMePremium implements EncryptionCompat {

        private static final Field<?> field$injector = Field.of("fr.xephi.authme.AuthMe", "injector", NULLABLE);
        private static final Method<?> method$getSingleton = Method.of("ch.jalu.injector.Injector", "getSingleton", NULLABLE, Object.class, Class.class);

        private final Field<ConcurrentHashMap<String, ?>> field$verified = Field.of("fr.xephi.authme.service.PremiumLoginVerifier", "verified", NULLABLE);

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (field$verified == null || field$injector == null || method$getSingleton == null) {
                return Result.UNDECIDED;
            }
            if (Bukkit.getPluginManager().getPlugin("AuthMe") instanceof AuthMe plugin && plugin.isEnabled()) {
                Object verifier = method$getSingleton.invoke(field$injector.get(plugin), PremiumLoginVerifier.class);
                return Result.positive(field$verified.get(verifier).containsKey(username.toLowerCase(Locale.ROOT)));
            }
            return Result.UNDECIDED;
        }
    }

    static class VelocityEvent implements EncryptionCompat {

        private final Object proxyServer;
        private final Field<?> field$inbound = Field.of("com.velocitypowered.proxy.connection.client.InitialLoginSessionHandler", "inbound", NULLABLE);

        VelocityEvent(Object proxyServer) {
            this.proxyServer = proxyServer;
        }

        @Override
        public Result hasEncryption(String username, UUID uuid, SocketAddress socketAddress, Channel channel, Object... otherParams) {
            if (proxyServer == null || field$inbound == null) {
                return Result.UNDECIDED;
            }
            VelocityServer server = (VelocityServer) proxyServer;
            MinecraftConnection mcConnection = (MinecraftConnection) otherParams[0];
            Object inbound = field$inbound.get(otherParams[1]);

            final PreLoginEvent event = new PreLoginEvent((InboundConnection) inbound, username, uuid);
            server.getEventManager().fire(event).join();
            return mcConnection.isClosed() ? Result.YES : decision(event.getResult());
        }

        static Result decision(PreLoginEvent.PreLoginComponentResult result) {
            if (result.isForceOfflineMode()) {
                return Result.NO;
            }
            // A plain allow leaves the decision to the proxy's online-mode setting.
            return Result.positive(!result.isAllowed() || result.isOnlineModeAllowed());
        }
    }
}
