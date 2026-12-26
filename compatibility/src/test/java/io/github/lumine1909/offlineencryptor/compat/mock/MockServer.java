package io.github.lumine1909.offlineencryptor.compat.mock;

import com.destroystokyo.paper.entity.ai.MobGoals;
import io.github.lumine1909.reflexion.Field;
import io.papermc.paper.ServerBuildInfo;
import io.papermc.paper.ban.BanListType;
import io.papermc.paper.configuration.ServerConfiguration;
import io.papermc.paper.datapack.DatapackManager;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.AsyncScheduler;
import io.papermc.paper.threadedregions.scheduler.GlobalRegionScheduler;
import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.advancement.Advancement;
import org.bukkit.block.data.BlockData;
import org.bukkit.boss.*;
import org.bukkit.command.*;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityFactory;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.help.HelpMap;
import org.bukkit.inventory.*;
import org.bukkit.loot.LootTable;
import org.bukkit.map.MapCursor;
import org.bukkit.map.MapView;
import org.bukkit.packs.ResourcePack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.messaging.Messenger;
import org.bukkit.potion.PotionBrewer;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.ScoreboardManager;
import org.bukkit.structure.StructureManager;
import org.bukkit.util.CachedServerIcon;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;
import org.leavesmc.leaves.entity.photographer.PhotographerManager;

import java.awt.image.BufferedImage;
import java.io.File;
import java.net.InetAddress;
import java.util.*;
import java.util.function.Consumer;
import java.util.logging.Logger;

@SuppressWarnings({"deprecation", "removal"})
public class MockServer implements Server {

    public static final MockServer INSTANCE = new MockServer();

    private MockServer() {
        try {
            ServerBuildInfo.buildInfo();
        } catch (Exception ignored) {
        }
        Field.of("io.papermc.paper.ServerBuildInfo$1Holder", "INSTANCE").set(null, Optional.of(new MockServerBuildInfo()));
        Bukkit.setServer(this);
    }

    @Override
    public @NotNull File getPluginsFolder() {
        return null;
    }

    @Override
    public @NotNull String getName() {
        return "";
    }

    @Override
    public @NotNull String getVersion() {
        return "";
    }

    @Override
    public @NotNull String getBukkitVersion() {
        return "";
    }

    @Override
    public @NotNull String getMinecraftVersion() {
        return "";
    }

    @Override
    public @NotNull Collection<? extends Player> getOnlinePlayers() {
        return List.of();
    }

    @Override
    public int getMaxPlayers() {
        return 0;
    }

    @Override
    public void setMaxPlayers(int maxPlayers) {

    }

    @Override
    public int getPort() {
        return 0;
    }

    @Override
    public int getViewDistance() {
        return 0;
    }

    @Override
    public int getSimulationDistance() {
        return 0;
    }

    @Override
    public @NotNull String getIp() {
        return "";
    }

    @Override
    public @NotNull String getWorldType() {
        return "";
    }

    @Override
    public boolean getGenerateStructures() {
        return false;
    }

    @Override
    public int getMaxWorldSize() {
        return 0;
    }

    @Override
    public boolean getAllowEnd() {
        return false;
    }

    @Override
    public boolean getAllowNether() {
        return false;
    }

    @Override
    public boolean isLoggingIPs() {
        return false;
    }

    @Override
    public @NotNull List<String> getInitialEnabledPacks() {
        return List.of();
    }

    @Override
    public @NotNull List<String> getInitialDisabledPacks() {
        return List.of();
    }

    @Override
    public @NotNull ServerTickManager getServerTickManager() {
        return null;
    }

    @Override
    public @Nullable ResourcePack getServerResourcePack() {
        return null;
    }

    @Override
    public @NotNull String getResourcePack() {
        return "";
    }

    @Override
    public @NotNull String getResourcePackHash() {
        return "";
    }

    @Override
    public @NotNull String getResourcePackPrompt() {
        return "";
    }

    @Override
    public boolean isResourcePackRequired() {
        return false;
    }

    @Override
    public boolean hasWhitelist() {
        return false;
    }

    @Override
    public void setWhitelist(boolean value) {

    }

    @Override
    public boolean isWhitelistEnforced() {
        return false;
    }

    @Override
    public void setWhitelistEnforced(boolean value) {

    }

    @Override
    public @NotNull Set<OfflinePlayer> getWhitelistedPlayers() {
        return Set.of();
    }

    @Override
    public void reloadWhitelist() {

    }

    @Override
    public @NotNull String getUpdateFolder() {
        return "";
    }

    @Override
    public @NotNull File getUpdateFolderFile() {
        return null;
    }

    @Override
    public long getConnectionThrottle() {
        return 0;
    }

    @Override
    public int getTicksPerSpawns(@NotNull SpawnCategory spawnCategory) {
        return 0;
    }

    @Override
    public @Nullable Player getPlayer(@NotNull String name) {
        return null;
    }

    @Override
    public @Nullable Player getPlayerExact(@NotNull String name) {
        return null;
    }

    @Override
    public @NotNull List<Player> matchPlayer(@NotNull String name) {
        return List.of();
    }

    @Override
    public @Nullable Player getPlayer(@NotNull UUID id) {
        return null;
    }

    @Override
    public @Nullable UUID getPlayerUniqueId(@NotNull String playerName) {
        return null;
    }

    @Override
    public @NotNull PluginManager getPluginManager() {
        return null;
    }

    @Override
    public @NotNull BukkitScheduler getScheduler() {
        return null;
    }

    @Override
    public @NotNull ServicesManager getServicesManager() {
        return null;
    }

    @Override
    public @NotNull List<World> getWorlds() {
        return List.of();
    }

    @Override
    public boolean isTickingWorlds() {
        return false;
    }

    @Override
    public @Nullable World createWorld(@NotNull WorldCreator creator) {
        return null;
    }

    @Override
    public boolean unloadWorld(@NotNull String name, boolean save) {
        return false;
    }

    @Override
    public boolean unloadWorld(@NotNull World world, boolean save) {
        return false;
    }

    @Override
    public @NotNull World getRespawnWorld() {
        return null;
    }

    @Override
    public void setRespawnWorld(@NotNull World world) {

    }

    @Override
    public @Nullable World getWorld(@NotNull String name) {
        return null;
    }

    @Override
    public @Nullable World getWorld(@NotNull UUID uid) {
        return null;
    }

    @Override
    public @Nullable World getWorld(@NotNull Key worldKey) {
        return null;
    }

    @Override
    public @NotNull WorldBorder createWorldBorder() {
        return null;
    }

    @Override
    public @Nullable MapView getMap(int id) {
        return null;
    }

    @Override
    public @NotNull MapView createMap(@NotNull World world) {
        return null;
    }

    @Override
    public @NotNull ItemStack createExplorerMap(@NotNull World world, @NotNull Location location, @NotNull StructureType structureType, int radius, boolean findUnexplored) {
        return null;
    }

    @Override
    public @Nullable ItemStack createExplorerMap(@NotNull World world, @NotNull Location location, org.bukkit.generator.structure.@NotNull StructureType structureType, MapCursor.@NotNull Type mapIcon, int radius, boolean findUnexplored) {
        return null;
    }

    @Override
    public void reload() {

    }

    @Override
    public void reloadData() {

    }

    @Override
    public void updateResources() {

    }

    @Override
    public void updateRecipes() {

    }

    @Override
    public @NotNull Logger getLogger() {
        return Logger.getLogger("");
    }

    @Override
    public @Nullable PluginCommand getPluginCommand(@NotNull String name) {
        return null;
    }

    @Override
    public void savePlayers() {

    }

    @Override
    public boolean dispatchCommand(@NotNull CommandSender sender, @NotNull String commandLine) throws CommandException {
        return false;
    }

    @Override
    public boolean addRecipe(@Nullable Recipe recipe, boolean resendRecipes) {
        return false;
    }

    @Override
    public @NotNull List<Recipe> getRecipesFor(@NotNull ItemStack result) {
        return List.of();
    }

    @Override
    public @Nullable Recipe getRecipe(@NotNull NamespacedKey recipeKey) {
        return null;
    }

    @Override
    public @Nullable Recipe getCraftingRecipe(@NotNull ItemStack @NotNull [] craftingMatrix, @NotNull World world) {
        return null;
    }

    @Override
    public @NotNull ItemCraftResult craftItemResult(@NotNull ItemStack @NotNull [] craftingMatrix, @NotNull World world, @NotNull Player player) {
        return null;
    }

    @Override
    public @NotNull ItemCraftResult craftItemResult(@NotNull ItemStack @NotNull [] craftingMatrix, @NotNull World world) {
        return null;
    }

    @Override
    public @NotNull Iterator<Recipe> recipeIterator() {
        return null;
    }

    @Override
    public void clearRecipes() {

    }

    @Override
    public void resetRecipes() {

    }

    @Override
    public boolean removeRecipe(@NotNull NamespacedKey key, boolean resendRecipes) {
        return false;
    }

    @Override
    public @NotNull Map<String, String[]> getCommandAliases() {
        return Map.of();
    }

    @Override
    public int getSpawnRadius() {
        return 0;
    }

    @Override
    public void setSpawnRadius(int value) {

    }

    @Override
    public boolean isEnforcingSecureProfiles() {
        return false;
    }

    @Override
    public boolean isAcceptingTransfers() {
        return false;
    }

    @Override
    public boolean getHideOnlinePlayers() {
        return false;
    }

    @Override
    public boolean getOnlineMode() {
        return false;
    }

    @Override
    public @NotNull ServerConfiguration getServerConfig() {
        return MockServerConfig.INSTANCE;
    }

    @Override
    public boolean getAllowFlight() {
        return false;
    }

    @Override
    public boolean isHardcore() {
        return false;
    }

    @Override
    public void shutdown() {

    }

    @Override
    public int broadcast(@NotNull Component message, @NotNull String permission) {
        return 0;
    }

    @Override
    public @NotNull OfflinePlayer getOfflinePlayer(@NotNull String name) {
        return null;
    }

    @Override
    public @Nullable OfflinePlayer getOfflinePlayerIfCached(@NotNull String name) {
        return null;
    }

    @Override
    public @NotNull OfflinePlayer getOfflinePlayer(@NotNull UUID id) {
        return null;
    }

    @Override
    public @NotNull PlayerProfile createPlayerProfile(@Nullable UUID uniqueId, @Nullable String name) {
        return null;
    }

    @Override
    public @NotNull PlayerProfile createPlayerProfile(@NotNull UUID uniqueId) {
        return null;
    }

    @Override
    public @NotNull PlayerProfile createPlayerProfile(@NotNull String name) {
        return null;
    }

    @Override
    public @NotNull Set<String> getIPBans() {
        return Set.of();
    }

    @Override
    public void banIP(@NotNull String address) {

    }

    @Override
    public void unbanIP(@NotNull String address) {

    }

    @Override
    public void banIP(@NotNull InetAddress address) {

    }

    @Override
    public void unbanIP(@NotNull InetAddress address) {

    }

    @Override
    public @NotNull Set<OfflinePlayer> getBannedPlayers() {
        return Set.of();
    }

    @Override
    public @NonNull <T extends BanList<?>> T getBanList(BanList.@NotNull Type type) {
        return null;
    }

    @Override
    public @NonNull <B extends BanList<E>, E> B getBanList(@NotNull BanListType<B> type) {
        return null;
    }

    @Override
    public @NotNull Set<OfflinePlayer> getOperators() {
        return Set.of();
    }

    @Override
    public @NotNull GameMode getDefaultGameMode() {
        return null;
    }

    @Override
    public void setDefaultGameMode(@NotNull GameMode mode) {

    }

    @Override
    public boolean forcesDefaultGameMode() {
        return false;
    }

    @Override
    public @NotNull ConsoleCommandSender getConsoleSender() {
        return null;
    }

    @Override
    public @NotNull CommandSender createCommandSender(@NotNull Consumer<? super Component> feedback) {
        return null;
    }

    @Override
    public @NotNull File getWorldContainer() {
        return null;
    }

    @Override
    public @NotNull OfflinePlayer @NotNull [] getOfflinePlayers() {
        return new OfflinePlayer[0];
    }

    @Override
    public @NotNull Messenger getMessenger() {
        return null;
    }

    @Override
    public @NotNull HelpMap getHelpMap() {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, @NotNull InventoryType type) {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, @NotNull InventoryType type, @NotNull Component title) {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, @NotNull InventoryType type, @NotNull String title) {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, int size) throws IllegalArgumentException {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, int size, @NotNull Component title) throws IllegalArgumentException {
        return null;
    }

    @Override
    public @NotNull Inventory createInventory(@Nullable InventoryHolder owner, int size, @NotNull String title) throws IllegalArgumentException {
        return null;
    }

    @Override
    public @NotNull Merchant createMerchant(@Nullable Component title) {
        return null;
    }

    @Override
    public @NotNull Merchant createMerchant(@Nullable String title) {
        return null;
    }

    @Override
    public int getMaxChainedNeighborUpdates() {
        return 0;
    }

    @Override
    public @NotNull Merchant createMerchant() {
        return null;
    }

    @Override
    public int getSpawnLimit(@NotNull SpawnCategory spawnCategory) {
        return 0;
    }

    @Override
    public boolean isPrimaryThread() {
        return false;
    }

    @Override
    public @NotNull Component motd() {
        return null;
    }

    @Override
    public void motd(@NotNull Component motd) {

    }

    @Override
    public @Nullable Component shutdownMessage() {
        return null;
    }

    @Override
    public @NotNull String getMotd() {
        return "";
    }

    @Override
    public void setMotd(@NotNull String motd) {

    }

    @Override
    public @NotNull ServerLinks getServerLinks() {
        return null;
    }

    @Override
    public @Nullable String getShutdownMessage() {
        return "";
    }

    @Override
    public Warning.@NotNull WarningState getWarningState() {
        return null;
    }

    @Override
    public @NotNull ItemFactory getItemFactory() {
        return null;
    }

    @Override
    public @NotNull EntityFactory getEntityFactory() {
        return null;
    }

    @Override
    public @NotNull ScoreboardManager getScoreboardManager() {
        return null;
    }

    @Override
    public @NotNull Criteria getScoreboardCriteria(@NotNull String name) {
        return null;
    }

    @Override
    public @Nullable CachedServerIcon getServerIcon() {
        return null;
    }

    @Override
    public @NotNull CachedServerIcon loadServerIcon(@NotNull File file) throws Exception {
        return null;
    }

    @Override
    public @NotNull CachedServerIcon loadServerIcon(@NotNull BufferedImage image) throws Exception {
        return null;
    }

    @Override
    public int getIdleTimeout() {
        return 0;
    }

    @Override
    public void setIdleTimeout(int threshold) {

    }

    @Override
    public int getPauseWhenEmptyTime() {
        return 0;
    }

    @Override
    public void setPauseWhenEmptyTime(int seconds) {

    }

    @Override
    public ChunkGenerator.@NotNull ChunkData createChunkData(@NotNull World world) {
        return null;
    }

    @Override
    public @NotNull BossBar createBossBar(@Nullable String title, @NotNull BarColor color, @NotNull BarStyle style, @NotNull BarFlag... flags) {
        return null;
    }

    @Override
    public @NotNull KeyedBossBar createBossBar(@NotNull NamespacedKey key, @Nullable String title, @NotNull BarColor color, @NotNull BarStyle style, @NotNull BarFlag... flags) {
        return null;
    }

    @Override
    public @NotNull Iterator<KeyedBossBar> getBossBars() {
        return null;
    }

    @Override
    public @Nullable KeyedBossBar getBossBar(@NotNull NamespacedKey key) {
        return null;
    }

    @Override
    public boolean removeBossBar(@NotNull NamespacedKey key) {
        return false;
    }

    @Override
    public @Nullable Entity getEntity(@NotNull UUID uuid) {
        return null;
    }

    @Override
    public double @NotNull [] getTPS() {
        return new double[0];
    }

    @Override
    public @NotNull double[] getTPSIncluding5SecondAverage() {
        return new double[0];
    }

    @Override
    public double get5SecondTPSAverage() {
        return 0;
    }

    @Override
    public double get1MinuteTPSAverage() {
        return 0;
    }

    @Override
    public double get5MinuteTPSAverage() {
        return 0;
    }

    @Override
    public double get15MinuteTPSAverage() {
        return 0;
    }

    @Override
    public long @NotNull [] getTickTimes() {
        return new long[0];
    }

    @Override
    public double getAverageTickTime() {
        return 0;
    }

    @Override
    public @NotNull CommandMap getCommandMap() {
        return null;
    }

    @Override
    public @Nullable Advancement getAdvancement(@NotNull NamespacedKey key) {
        return null;
    }

    @Override
    public @NotNull Iterator<Advancement> advancementIterator() {
        return null;
    }

    @Override
    public @NotNull BlockData createBlockData(@NotNull Material material) {
        return null;
    }

    @Override
    public @NotNull BlockData createBlockData(@NotNull Material material, @Nullable Consumer<? super BlockData> consumer) {
        return null;
    }

    @Override
    public @NotNull BlockData createBlockData(@NotNull String data) throws IllegalArgumentException {
        return null;
    }

    @Override
    public @NotNull BlockData createBlockData(@Nullable Material material, @Nullable String data) throws IllegalArgumentException {
        return null;
    }

    @Override
    public @Nullable <T extends Keyed> Tag<T> getTag(@NotNull String registry, @NotNull NamespacedKey tag, @NotNull Class<T> clazz) {
        return null;
    }

    @Override
    public @NotNull <T extends Keyed> Iterable<Tag<T>> getTags(@NotNull String registry, @NotNull Class<T> clazz) {
        return null;
    }

    @Override
    public @Nullable LootTable getLootTable(@NotNull NamespacedKey key) {
        return null;
    }

    @Override
    public @NotNull List<Entity> selectEntities(@NotNull CommandSender sender, @NotNull String selector) throws IllegalArgumentException {
        return List.of();
    }

    @Override
    public @NotNull StructureManager getStructureManager() {
        return null;
    }

    @Override
    public @Nullable <T extends Keyed> Registry<T> getRegistry(@NotNull Class<T> tClass) {
        return null;
    }

    @Override
    public @NotNull UnsafeValues getUnsafe() {
        return null;
    }

    @Override
    public @NotNull Spigot spigot() {
        return null;
    }

    @Override
    public void restart() {

    }

    @Override
    public void reloadPermissions() {

    }

    @Override
    public boolean reloadCommandAliases() {
        return false;
    }

    @Override
    public boolean suggestPlayerNamesWhenNullTabCompletions() {
        return false;
    }

    @Override
    public @NotNull String getPermissionMessage() {
        return "";
    }

    @Override
    public @NotNull Component permissionMessage() {
        return null;
    }

    @Override
    public com.destroystokyo.paper.profile.@NotNull PlayerProfile createProfile(@NotNull UUID uuid) {
        return null;
    }

    @Override
    public com.destroystokyo.paper.profile.@NotNull PlayerProfile createProfile(@NotNull String name) {
        return null;
    }

    @Override
    public com.destroystokyo.paper.profile.@NotNull PlayerProfile createProfile(@Nullable UUID uuid, @Nullable String name) {
        return null;
    }

    @Override
    public com.destroystokyo.paper.profile.@NotNull PlayerProfile createProfileExact(@Nullable UUID uuid, @Nullable String name) {
        return null;
    }

    @Override
    public int getCurrentTick() {
        return 0;
    }

    @Override
    public boolean isStopping() {
        return false;
    }

    @Override
    public @NotNull MobGoals getMobGoals() {
        return null;
    }

    @Override
    public @NotNull DatapackManager getDatapackManager() {
        return null;
    }

    @Override
    public @NotNull PotionBrewer getPotionBrewer() {
        return null;
    }

    @Override
    public @NotNull RegionScheduler getRegionScheduler() {
        return null;
    }

    @Override
    public @NotNull AsyncScheduler getAsyncScheduler() {
        return null;
    }

    @Override
    public @NotNull GlobalRegionScheduler getGlobalRegionScheduler() {
        return null;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull World world, @NotNull Position position) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull World world, @NotNull Position position, int squareRadiusChunks) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull Location location) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull Location location, int squareRadiusChunks) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull World world, int chunkX, int chunkZ) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull World world, int chunkX, int chunkZ, int squareRadiusChunks) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull World world, int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ) {
        return false;
    }

    @Override
    public boolean isOwnedByCurrentRegion(@NotNull Entity entity) {
        return false;
    }

    @Override
    public boolean isGlobalTickThread() {
        return false;
    }

    @Override
    public boolean isPaused() {
        return false;
    }

    @Override
    public void allowPausing(@NotNull Plugin plugin, boolean value) {

    }

    @Override
    public @NotNull String getServerName() {
        return "";
    }

    @Override
    public boolean isLagging() {
        return false;
    }

    @Override
    public void addFuel(@NotNull Material material, int burnTime) {

    }

    @Override
    public void removeFuel(@NotNull Material material) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration, int argb) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration, @NotNull String text) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration, @NotNull String text, int argb) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration, @NotNull Color color, int transparency) {

    }

    @Override
    public void sendBlockHighlight(@NotNull Location location, int duration, @NotNull String text, @NotNull Color color, int transparency) {

    }

    @Override
    public void clearBlockHighlights() {

    }

    @Override
    public long getLastTickTotalTime() {
        return 0;
    }

    @Override
    public long getLastTickProperTime() {
        return 0;
    }

    @Override
    public long getLastTickOversleepTime() {
        return 0;
    }

    @Override
    public @NotNull PhotographerManager getPhotographerManager() {
        return null;
    }

    @Override
    public Iterable<? extends Audience> audiences() {
        return null;
    }

    @Override
    public void sendPluginMessage(@NotNull Plugin source, @NotNull String channel, byte @NotNull [] message) {

    }

    @Override
    public @NotNull Set<String> getListeningPluginChannels() {
        return Set.of();
    }
}
