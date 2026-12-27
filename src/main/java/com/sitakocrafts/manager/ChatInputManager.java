package com.sitakocrafts.manager;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.util.TextUtil;
import com.sitakocrafts.util.TimeUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class ChatInputManager {
    private final SitakoCraftsPlugin plugin;
    private final Map<UUID, PendingSession> pendingSessions = new ConcurrentHashMap<UUID, PendingSession>();

    public ChatInputManager(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean hasPendingSession(UUID playerUuid) {
        return this.pendingSessions.containsKey(playerUuid);
    }

    public void startCategoryCreation(Player player, ItemStack heldItem) {
        this.cancelExisting(player.getUniqueId());
        ItemStack icon = heldItem != null && heldItem.getType() != Material.AIR ? heldItem.clone() : new ItemStack(Material.CHEST);
        BukkitTask timeout = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            PendingSession session = this.pendingSessions.remove(player.getUniqueId());
            if (session != null && player.isOnline()) {
                player.sendMessage(TextUtil.parse("<red>Category creation timed out.</red>"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }, 1200L);
        this.pendingSessions.put(player.getUniqueId(), new PendingSession(SessionType.CREATE_CATEGORY, null, null, false, icon, null, null, 0L, timeout));
        player.closeInventory();
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
        player.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>SitakoCrafts Admin</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Create Category</yellow>"));
        player.sendMessage(TextUtil.parse("<white>Please type the new Category ID / Name in chat.</white>"));
        player.sendMessage(TextUtil.parse("<gray>Display Icon: <gold>" + icon.getType().name() + "</gold></gray>"));
        player.sendMessage(TextUtil.parse("<gray>Type <red>cancel</red> to abort.</gray>"));
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
    }

    public void startCategoryRename(Player player, String categoryId) {
        this.cancelExisting(player.getUniqueId());
        BukkitTask timeout = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            PendingSession session = this.pendingSessions.remove(player.getUniqueId());
            if (session != null && player.isOnline()) {
                player.sendMessage(TextUtil.parse("<red>Category rename timed out.</red>"));
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            }
        }, 1200L);
        this.pendingSessions.put(player.getUniqueId(), new PendingSession(SessionType.RENAME_CATEGORY, categoryId, null, false, null, null, null, 0L, timeout));
        player.closeInventory();
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
        player.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>SitakoCrafts Admin</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Rename Category</yellow>"));
        player.sendMessage(TextUtil.parse("<white>Please type the new display name in chat (supports MiniMessage &amp; colors).</white>"));
        player.sendMessage(TextUtil.parse("<gray>Type <red>cancel</red> to abort.</gray>"));
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
    }

    public void startRecipeDurationInput(Player player, String categoryId, String recipeId, boolean isNewRecipe, List<ItemStack> preservedIngredients, ItemStack preservedResult, long currentDurationMs) {
        this.cancelExisting(player.getUniqueId());
        BukkitTask timeout = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            PendingSession session = this.pendingSessions.remove(player.getUniqueId());
            if (session != null && player.isOnline()) {
                player.sendMessage(TextUtil.parse("<red>Duration input timed out. Returning placed items.</red>"));
                this.returnPreservedItems(player, session.getPreservedIngredients(), session.getPreservedResult(), session.isNewRecipe());
            }
        }, 1200L);
        this.pendingSessions.put(player.getUniqueId(), new PendingSession(SessionType.SET_RECIPE_DURATION, categoryId, recipeId, isNewRecipe, null, preservedIngredients, preservedResult, currentDurationMs, timeout));
        player.closeInventory();
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
        player.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>SitakoCrafts Admin</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Set Crafting Duration</yellow>"));
        player.sendMessage(TextUtil.parse("<white>Please type the crafting duration in chat.</white>"));
        player.sendMessage(TextUtil.parse("<gray>Examples: <white>1h 30m</white>, <white>45m</white>, <white>30s</white>, or seconds like <white>3600</white>.</gray>"));
        player.sendMessage(TextUtil.parse("<gray>Current Duration: <gold>" + TimeUtil.formatShort(currentDurationMs) + "</gold></gray>"));
        player.sendMessage(TextUtil.parse("<gray>Type <red>cancel</red> to keep the current duration.</gray>"));
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
    }

    public void startRecipeIdInput(Player player, String categoryId, String currentRecipeId, boolean isNewRecipe, List<ItemStack> preservedIngredients, ItemStack preservedResult, long currentDurationMs) {
        this.cancelExisting(player.getUniqueId());
        BukkitTask timeout = Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            PendingSession session = this.pendingSessions.remove(player.getUniqueId());
            if (session != null && player.isOnline()) {
                player.sendMessage(TextUtil.parse("<red>Recipe ID input timed out. Returning placed items.</red>"));
                this.returnPreservedItems(player, session.getPreservedIngredients(), session.getPreservedResult(), session.isNewRecipe());
            }
        }, 1200L);
        this.pendingSessions.put(player.getUniqueId(), new PendingSession(SessionType.SET_RECIPE_ID, categoryId, currentRecipeId, isNewRecipe, null, preservedIngredients, preservedResult, currentDurationMs, timeout));
        player.closeInventory();
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
        player.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>SitakoCrafts Admin</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Set Recipe ID</yellow>"));
        player.sendMessage(TextUtil.parse("<white>Please type the unique Recipe ID in chat (e.g. <gold>master_sword</gold>).</white>"));
        player.sendMessage(TextUtil.parse("<gray>Current ID: <white>" + currentRecipeId + "</white></gray>"));
        player.sendMessage(TextUtil.parse("<gray>Type <red>cancel</red> to keep the current ID.</gray>"));
        player.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
    }

    public PendingSession consumeSession(UUID playerUuid) {
        PendingSession session = this.pendingSessions.remove(playerUuid);
        if (session != null) {
            session.cancelTimeout();
        }
        return session;
    }

    public void cancelExisting(UUID playerUuid) {
        PendingSession session = this.pendingSessions.remove(playerUuid);
        if (session != null) {
            session.cancelTimeout();
            Player player = Bukkit.getPlayer((UUID)playerUuid);
            if (player != null && player.isOnline()) {
                this.returnPreservedItems(player, session.getPreservedIngredients(), session.getPreservedResult(), session.isNewRecipe());
            }
        }
    }

    public void returnPreservedItems(Player player, List<ItemStack> ingredients, ItemStack result, boolean isNewRecipe) {
        if (!isNewRecipe) {
            return;
        }
        if (ingredients != null) {
            for (ItemStack item : ingredients) {
                if (item == null || item.getType() == Material.AIR) continue;
                HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack[]{item});
                overflow.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
            }
        }
        if (result != null && result.getType() != Material.AIR) {
            HashMap<Integer, ItemStack> overflow = player.getInventory().addItem(new ItemStack[]{result});
            overflow.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
        }
    }

    public static class PendingSession {
        private final SessionType type;
        private final String categoryId;
        private final String recipeId;
        private final boolean isNewRecipe;
        private final ItemStack iconOrHeld;
        private final List<ItemStack> preservedIngredients;
        private final ItemStack preservedResult;
        private final long previousDurationMs;
        private final BukkitTask timeoutTask;

        public PendingSession(SessionType type, String categoryId, String recipeId, boolean isNewRecipe, ItemStack iconOrHeld, List<ItemStack> preservedIngredients, ItemStack preservedResult, long previousDurationMs, BukkitTask timeoutTask) {
            this.type = type;
            this.categoryId = categoryId;
            this.recipeId = recipeId;
            this.isNewRecipe = isNewRecipe;
            this.iconOrHeld = iconOrHeld;
            this.preservedIngredients = preservedIngredients;
            this.preservedResult = preservedResult;
            this.previousDurationMs = previousDurationMs;
            this.timeoutTask = timeoutTask;
        }

        public SessionType getType() {
            return this.type;
        }

        public String getCategoryId() {
            return this.categoryId;
        }

        public String getRecipeId() {
            return this.recipeId;
        }

        public boolean isNewRecipe() {
            return this.isNewRecipe;
        }

        public ItemStack getIconOrHeld() {
            return this.iconOrHeld;
        }

        public List<ItemStack> getPreservedIngredients() {
            return this.preservedIngredients;
        }

        public ItemStack getPreservedResult() {
            return this.preservedResult;
        }

        public long getPreviousDurationMs() {
            return this.previousDurationMs;
        }

        public void cancelTimeout() {
            if (this.timeoutTask != null) {
                this.timeoutTask.cancel();
            }
        }
    }

    public static enum SessionType {
        CREATE_CATEGORY,
        RENAME_CATEGORY,
        SET_RECIPE_DURATION,
        SET_RECIPE_ID;

    }
}

