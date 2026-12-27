package com.sitakocrafts.manager;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.model.ActiveCraft;
import com.sitakocrafts.model.CraftRecipe;
import com.sitakocrafts.util.InventoryUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CraftQueueManager {
    private final SitakoCraftsPlugin plugin;
    private final File file;
    private final Map<UUID, List<ActiveCraft>> playerQueues = new ConcurrentHashMap<UUID, List<ActiveCraft>>();

    public CraftQueueManager(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "active_queues.yml");
    }

    public synchronized void loadAll() {
        this.playerQueues.clear();
        if (!this.file.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration((File)this.file);
        ConfigurationSection root = config.getConfigurationSection("queues");
        if (root == null) {
            return;
        }
        int totalLoaded = 0;
        for (String playerKey : root.getKeys(false)) {
            try {
                UUID playerUuid = UUID.fromString(playerKey);
                ConfigurationSection craftSection = root.getConfigurationSection(playerKey);
                if (craftSection == null) continue;
                CopyOnWriteArrayList<ActiveCraft> list = new CopyOnWriteArrayList<ActiveCraft>();
                for (String craftKey : craftSection.getKeys(false)) {
                    try {
                        UUID craftId = UUID.fromString(craftKey);
                        String recipeId = craftSection.getString(craftKey + ".recipe_id");
                        String resultB64 = craftSection.getString(craftKey + ".result_bytes");
                        long startEpoch = craftSection.getLong(craftKey + ".start_time_epoch_ms");
                        long endEpoch = craftSection.getLong(craftKey + ".end_time_epoch_ms");
                        boolean claimed = craftSection.getBoolean(craftKey + ".claimed", false);
                        if (claimed) continue;
                        byte[] resultBytes = resultB64 != null ? Base64.getDecoder().decode(resultB64) : new byte[]{};
                        ActiveCraft craft = new ActiveCraft(craftId, playerUuid, recipeId, resultBytes, startEpoch, endEpoch, false);
                        list.add(craft);
                        ++totalLoaded;
                    }
                    catch (Exception e) {
                        this.plugin.getLogger().warning("Failed to parse craft entry: " + craftKey + " for player " + playerKey);
                    }
                }
                this.playerQueues.put(playerUuid, list);
            }
            catch (IllegalArgumentException e) {
                this.plugin.getLogger().warning("Invalid player UUID in active_queues.yml: " + playerKey);
            }
        }
        this.plugin.getLogger().info("Loaded " + totalLoaded + " active crafts across " + this.playerQueues.size() + " players.");
    }

    public synchronized void saveAll() {
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, List<ActiveCraft>> entry : this.playerQueues.entrySet()) {
            UUID playerUuid = entry.getKey();
            List<ActiveCraft> crafts = entry.getValue();
            for (ActiveCraft craft : crafts) {
                if (craft.isClaimed()) continue;
                String path = "queues." + String.valueOf(playerUuid) + "." + String.valueOf(craft.getCraftId());
                config.set(path + ".recipe_id", (Object)craft.getRecipeId());
                config.set(path + ".result_bytes", (Object)Base64.getEncoder().encodeToString(craft.getResultItemBytes()));
                config.set(path + ".start_time_epoch_ms", (Object)craft.getStartTimeEpochMs());
                config.set(path + ".end_time_epoch_ms", (Object)craft.getEndTimeEpochMs());
                config.set(path + ".claimed", (Object)craft.isClaimed());
            }
        }
        try {
            config.save(this.file);
        }
        catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not save active_queues.yml", e);
        }
    }

    public int getMaxCraftSlots(Player player) {
        if (player == null) {
            return 1;
        }
        if (player.isOp() || player.hasPermission("sitakocrafts.admin") || player.hasPermission("zenithcraft.admin")) {
            return 28;
        }
        for (int s = 28; s >= 1; --s) {
            if (!player.hasPermission("zenithcraft.slots." + s)) continue;
            return s;
        }
        return this.plugin.getConfig().getInt("settings.default-craft-slots", 1);
    }

    public double getCraftTimeReductionPercent(Player player) {
        if (player == null) {
            return 0.0;
        }
        if (player.isOp() || player.hasPermission("sitakocrafts.admin") || player.hasPermission("zenithcraft.admin")) {
            return 50.0;
        }
        for (int r = 90; r >= 1; --r) {
            if (!player.hasPermission("zenithcraft.reduction." + r)) continue;
            return r;
        }
        return 0.0;
    }

    public long getEffectiveCraftDuration(Player player, CraftRecipe recipe) {
        if (recipe == null) {
            return 1000L;
        }
        long baseDuration = recipe.getDurationMs();
        double reduction = this.getCraftTimeReductionPercent(player);
        if (reduction <= 0.0) {
            return baseDuration;
        }
        long reduced = (long)((double)baseDuration * (1.0 - reduction / 100.0));
        return Math.max(1000L, reduced);
    }

    public synchronized ActiveCraft startCraft(Player player, CraftRecipe recipe) {
        int maxSlots;
        if (player == null || recipe == null) {
            return null;
        }
        int currentActive = this.getActiveCraftCount(player.getUniqueId());
        if (currentActive >= (maxSlots = this.getMaxCraftSlots(player))) {
            return null;
        }
        boolean deducted = InventoryUtil.deductRequirements(player, recipe.getAggregatedIngredients());
        if (!deducted) {
            return null;
        }
        byte[] snapshotBytes = recipe.getResultItem().serializeAsBytes();
        long now = System.currentTimeMillis();
        long effectiveDuration = this.getEffectiveCraftDuration(player, recipe);
        long end = now + effectiveDuration;
        ActiveCraft activeCraft = new ActiveCraft(UUID.randomUUID(), player.getUniqueId(), recipe.getId(), snapshotBytes, now, end, false);
        this.playerQueues.computeIfAbsent(player.getUniqueId(), k -> new CopyOnWriteArrayList()).add(activeCraft);
        this.saveAll();
        return activeCraft;
    }

    public synchronized List<ActiveCraft> startMultipleCrafts(Player player, CraftRecipe recipe, int requestedAmount) {
        boolean deducted;
        if (player == null || recipe == null || requestedAmount <= 0) {
            return Collections.emptyList();
        }
        int currentActive = this.getActiveCraftCount(player.getUniqueId());
        int maxSlots = this.getMaxCraftSlots(player);
        int availableSlots = Math.max(0, maxSlots - currentActive);
        if (availableSlots <= 0) {
            return Collections.emptyList();
        }
        int maxPossibleByMaterials = InventoryUtil.calculateMaxCrafts(player, recipe.getAggregatedIngredients());
        int countToCraft = Math.min(requestedAmount, Math.min(availableSlots, maxPossibleByMaterials));
        if (countToCraft <= 0) {
            return Collections.emptyList();
        }
        ArrayList<ActiveCraft> created = new ArrayList<ActiveCraft>();
        byte[] snapshotBytes = recipe.getResultItem().serializeAsBytes();
        long effectiveDuration = this.getEffectiveCraftDuration(player, recipe);
        for (int i = 0; i < countToCraft && (deducted = InventoryUtil.deductRequirements(player, recipe.getAggregatedIngredients())); ++i) {
            long now = System.currentTimeMillis();
            long end = now + effectiveDuration;
            ActiveCraft activeCraft = new ActiveCraft(UUID.randomUUID(), player.getUniqueId(), recipe.getId(), snapshotBytes, now, end, false);
            this.playerQueues.computeIfAbsent(player.getUniqueId(), k -> new CopyOnWriteArrayList()).add(activeCraft);
            created.add(activeCraft);
        }
        if (!created.isEmpty()) {
            this.saveAll();
        }
        return created;
    }

    public synchronized int claimCraft(Player player, UUID craftId) {
        if (player == null || craftId == null) {
            return -2;
        }
        List<ActiveCraft> crafts = this.playerQueues.get(player.getUniqueId());
        if (crafts == null || crafts.isEmpty()) {
            return -2;
        }
        ActiveCraft target = null;
        for (ActiveCraft craft : crafts) {
            if (!craft.getCraftId().equals(craftId)) continue;
            target = craft;
            break;
        }
        if (target == null) {
            return -2;
        }
        if (!target.isReady()) {
            return 0;
        }
        ItemStack result = target.getResultItem();
        if (!InventoryUtil.hasInventorySpace(player, result)) {
            return -1;
        }
        target.setClaimed(true);
        crafts.remove(target);
        this.saveAll();
        HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack[]{result});
        if (!overflow.isEmpty()) {
            for (ItemStack leftover : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), leftover);
            }
        }
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        return 1;
    }

    public List<ActiveCraft> getPlayerCrafts(UUID playerUuid) {
        List<ActiveCraft> list = this.playerQueues.get(playerUuid);
        return list != null ? list : Collections.emptyList();
    }

    public int getActiveCraftCount(UUID playerUuid) {
        List<ActiveCraft> list = this.playerQueues.get(playerUuid);
        return list != null ? list.size() : 0;
    }

    public int getReadyCraftCount(UUID playerUuid) {
        List<ActiveCraft> list = this.playerQueues.get(playerUuid);
        if (list == null) {
            return 0;
        }
        int ready = 0;
        for (ActiveCraft craft : list) {
            if (!craft.isReady()) continue;
            ++ready;
        }
        return ready;
    }
}

