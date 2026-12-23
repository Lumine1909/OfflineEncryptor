package io.github.lumine1909.offlineencryptor.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.proxy.VelocityServer;
import com.velocitypowered.proxy.protocol.packet.ServerLoginPacket;
import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats;
import io.github.lumine1909.offlineencryptor.compat.ViaVersionCompat;
import io.github.lumine1909.offlineencryptor.velocity.metrics.Metrics;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class OfflineEncryptor {

    public static OfflineEncryptor plugin;

    private final VelocityServer server;
    private final Metrics.Factory metricsFactory;
    private final EncryptionCompats encryptionCompats;
    private final ViaVersionCompat viaVersionCompat;
    private final NetworkHandler<ServerLoginPacket> handler = new VelocityNetworkHandler();
    private final Executor executor = Executors.newVirtualThreadPerTaskExecutor();

    @Inject
    public OfflineEncryptor(ProxyServer server, Metrics.Factory metricsFactory) {
        plugin = this;
        this.server = (VelocityServer) server;
        this.metricsFactory = metricsFactory;
        this.encryptionCompats = EncryptionCompats.create(server.getConfiguration()::isOnlineMode, server);
        this.viaVersionCompat = ViaVersionCompat.create(true, server.getPluginManager().getPlugin("viaversion").isPresent());
        registerInterceptorFactory();
    }

    private void registerInterceptorFactory() {
        String className = VelocityPacketInterceptor.class.getName();
        try {
            Class.forName(className).getDeclaredMethod("registerInterceptorFactory").invoke(null);
            Class.forName(className.replace("velocity", "velocity_4")).getDeclaredMethod("registerInterceptorFactory").invoke(null);
        } catch (Exception e) {
            e.printStackTrace();
            // This may happen on older version
        }
    }

    public VelocityServer getServer() {
        return server;
    }

    public NetworkHandler<ServerLoginPacket> getNetworkProcessor() {
        return handler;
    }

    @Subscribe
    public void onProxyInitialization(ProxyInitializeEvent event) {
        metricsFactory.make(this, 27988);
        ServerChannelInitializerInjector.injectToServer(this.server);
    }

    @Subscribe
    public void onPlayerDisconnect(DisconnectEvent event) {
        handler.getCache().remove(event.getPlayer().getUsername());
    }

    public EncryptionCompats getEncryptionCompats() {
        return encryptionCompats;
    }

    public Executor getExecutor() {
        return executor;
    }

    public ViaVersionCompat getViaVersionCompat() {
        return viaVersionCompat;
    }
}