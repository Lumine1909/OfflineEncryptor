package io.github.lumine1909.offlineencryptor.paper;

import io.github.lumine1909.offlineencryptor.NetworkHandler;
import io.github.lumine1909.offlineencryptor.compat.EncryptionCompats;
import io.github.lumine1909.offlineencryptor.compat.ViaVersionCompat;
import io.github.lumine1909.offlineencryptor.paper.metrics.Metrics;
import io.papermc.paper.network.ChannelInitializeListenerHolder;
import net.kyori.adventure.key.Key;
import net.minecraft.SharedConstants;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import static io.github.lumine1909.offlineencryptor.Constants.PROTOCOL_26_4;

public class OfflineEncryptor extends JavaPlugin {

    private static final Key KEY = Key.key("oe:handler");

    public static OfflineEncryptor plugin;
    private final EncryptionCompats encryptionCompats = EncryptionCompats.create(Bukkit::getOnlineMode);
    private final ViaVersionCompat viaVersionCompat = ViaVersionCompat.create(false, Bukkit.getPluginManager().getPlugin("ViaVersion") != null);
    private final NetworkHandler<ServerboundHelloPacket> networkHandler = new PaperNetworkHandler();

    private Metrics metrics;

    @Override
    public void onEnable() {
        plugin = this;
        metrics = new Metrics(this, 27945);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(), this);
        ChannelInitializeListenerHolder.addListener(KEY, networkHandler::inject);
        registerInterceptorFactory();
    }

    private void registerInterceptorFactory() {
        String className = PaperPacketInterceptor.class.getName();
        if (SharedConstants.getProtocolVersion() >= PROTOCOL_26_4) {
            className = className.replace("paper", "paper_26_4");
        }
        try {
            Class.forName(className).getDeclaredMethod("registerInterceptorFactory").invoke(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            metrics.shutdown();
        }
        ChannelInitializeListenerHolder.removeListener(KEY);
    }

    public NetworkHandler<ServerboundHelloPacket> getPacketProcessor() {
        return networkHandler;
    }

    public EncryptionCompats getEncryptionCompats() {
        return encryptionCompats;
    }

    public ViaVersionCompat getViaVersionCompat() {
        return viaVersionCompat;
    }
}