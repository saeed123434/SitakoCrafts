package com.sitakocrafts.gui;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.gui.holder.AdminCategoryManagerHolder;
import com.sitakocrafts.gui.holder.AdminMainMenuHolder;
import com.sitakocrafts.gui.holder.AdminRecipeEditorHolder;
import com.sitakocrafts.gui.holder.CategoryMenuHolder;
import com.sitakocrafts.gui.holder.QueueMenuHolder;
import com.sitakocrafts.gui.holder.RecipeViewHolder;
import com.sitakocrafts.model.ActiveCraft;
import com.sitakocrafts.model.AggregatedIngredient;
import com.sitakocrafts.model.CraftCategory;
import com.sitakocrafts.model.CraftRecipe;
import com.sitakocrafts.util.InventoryUtil;
import com.sitakocrafts.util.TextUtil;
import com.sitakocrafts.util.TimeUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class GuiManager {
    private final SitakoCraftsPlugin plugin;
    private static final int[] CONTENT_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

    public GuiManager(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public void openCategoryMenu(Player player, int page) {
        CategoryMenuHolder holder = new CategoryMenuHolder(player, page);
        Component title = TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>Crafting</bold></gradient> <dark_gray>\u00bb</dark_gray> <gray>Categories</gray>");
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillModernBorders(inv);
        List<CraftCategory> categories = this.plugin.getCategoryManager().getAllCategories();
        int pageSize = CONTENT_SLOTS.length;
        int totalPages = Math.max(1, (int)Math.ceil((double)categories.size() / (double)pageSize));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, categories.size());
        for (int i = startIndex; i < endIndex; ++i) {
            CraftCategory cat = categories.get(i);
            ItemStack icon = cat.getIcon();
            int recipeCount = this.plugin.getRecipeManager().getRecipesByCategory(cat.getId()).size();
            icon.editMeta(meta -> {
                meta.displayName(cat.getDisplayName());
                ArrayList<Component> lore = new ArrayList<Component>();
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<gray>Available Recipes: <yellow>" + recipeCount + "</yellow></gray>"));
                lore.add(TextUtil.parse("<gray>Browse recipes and craft exclusive</gray>"));
                lore.add(TextUtil.parse("<gray>items in this category.</gray>"));
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<yellow>\u25b6 Click to browse recipes</yellow>"));
                meta.lore(lore);
            });
            inv.setItem(CONTENT_SLOTS[i - startIndex], icon);
        }
        if (currentPage > 1) {
            inv.setItem(45, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>\u25c0 Previous Page</bold></gradient>", List.of("<gray>Page " + (currentPage - 1) + " of " + totalPages + "</gray>")));
        }
        if (currentPage < totalPages) {
            inv.setItem(53, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>Next Page \u25b6</bold></gradient>", List.of("<gray>Page " + (currentPage + 1) + " of " + totalPages + "</gray>")));
        }
        inv.setItem(49, this.createQueueButton(player));
        player.openInventory(inv);
    }

    public void openRecipeMenu(Player player, String categoryId, int page) {
        CraftCategory category = this.plugin.getCategoryManager().getCategory(categoryId);
        String catName = category != null ? category.getDisplayNameRaw() : categoryId;
        RecipeViewHolder holder = new RecipeViewHolder(player, categoryId, page);
        Component title = TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>Crafting</bold></gradient> <dark_gray>\u00bb</dark_gray> " + catName);
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillModernBorders(inv);
        List<CraftRecipe> recipes = this.plugin.getRecipeManager().getRecipesByCategory(categoryId);
        int pageSize = CONTENT_SLOTS.length;
        int totalPages = Math.max(1, (int)Math.ceil((double)recipes.size() / (double)pageSize));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, recipes.size());
        for (int i = startIndex; i < endIndex; ++i) {
            CraftRecipe recipe = recipes.get(i);
            ItemStack displayItem = this.buildPlayerRecipeItem(player, recipe);
            inv.setItem(CONTENT_SLOTS[i - startIndex], displayItem);
        }
        inv.setItem(45, this.createButton(Material.BARRIER, "<gradient:#FF5555:#FF0055><bold>\u25c0 Back to Categories</bold></gradient>", List.of("<gray>Return to category list</gray>")));
        inv.setItem(49, this.createQueueButton(player));
        if (currentPage > 1) {
            inv.setItem(48, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>\u25c0 Previous Page</bold></gradient>", List.of("<gray>Page " + (currentPage - 1) + " of " + totalPages + "</gray>")));
        }
        if (currentPage < totalPages) {
            inv.setItem(50, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>Next Page \u25b6</bold></gradient>", List.of("<gray>Page " + (currentPage + 1) + " of " + totalPages + "</gray>")));
        }
        player.openInventory(inv);
    }

    public ItemStack buildPlayerRecipeItem(Player player, CraftRecipe recipe) {
        ItemStack item = recipe.getResultItem().clone();
        List<AggregatedIngredient> aggregated = recipe.getAggregatedIngredients();
        item.editMeta(meta -> {
            int maxSlots;
            ArrayList<Component> lore = new ArrayList<Component>();
            if (meta.hasLore() && meta.lore() != null) {
                lore.addAll(meta.lore());
            }
            boolean hasAll = InventoryUtil.hasAllRequirements(player, aggregated);
            int activeSlots = this.plugin.getCraftQueueManager().getActiveCraftCount(player.getUniqueId());
            boolean queueFull = activeSlots >= (maxSlots = this.plugin.getCraftQueueManager().getMaxCraftSlots(player));
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            if (queueFull) {
                lore.add(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>\u2716 QUEUE FULL (" + activeSlots + "/" + maxSlots + " SLOTS)</bold></gradient>"));
            } else if (hasAll) {
                lore.add(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>\u2714 READY TO CRAFT</bold></gradient>"));
            } else {
                lore.add(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>\u2718 MISSING MATERIALS</bold></gradient>"));
            }
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            lore.add(TextUtil.parse("<gradient:#FFD700:#FFAA00><bold>Required Materials:</bold></gradient>"));
            for (AggregatedIngredient agg : aggregated) {
                int has = InventoryUtil.countMatching(player, agg);
                int needed = agg.getTotalAmount();
                String name = agg.getDisplayNamePlain();
                if (has >= needed) {
                    lore.add(TextUtil.parse("<green>  \u2714 </green><white>" + name + "</white> <dark_gray>\u2022</dark_gray> <green>" + Math.min(has, needed) + "/" + needed + "</green> <gray>(Ready)</gray>"));
                    continue;
                }
                int missing = needed - has;
                lore.add(TextUtil.parse("<red>  \u2718 </red><white>" + name + "</white> <dark_gray>\u2022</dark_gray> <red>" + has + "/" + needed + "</red> <dark_gray>(</dark_gray><red>-" + missing + "</red><dark_gray>)</dark_gray>"));
            }
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            long baseMs = recipe.getDurationMs();
            double reduction = this.plugin.getCraftQueueManager().getCraftTimeReductionPercent(player);
            long effectiveMs = this.plugin.getCraftQueueManager().getEffectiveCraftDuration(player, recipe);
            if (reduction > 0.0) {
                lore.add(TextUtil.parse("<gray>\u23f1 Crafting Duration: </gray><gradient:#FFFF55:#FFAA00>" + TimeUtil.formatShort(effectiveMs) + "</gradient> <green><bold>(-" + (int)reduction + "% Rank Speedup!)</bold></green>"));
                lore.add(TextUtil.parse("<dark_gray>  Base Duration: " + TimeUtil.formatShort(baseMs) + "</dark_gray>"));
            } else {
                lore.add(TextUtil.parse("<gray>\u23f1 Crafting Duration: </gray><gradient:#FFFF55:#FFAA00>" + TimeUtil.formatShort(baseMs) + "</gradient>"));
            }
            lore.add(TextUtil.parse("<gray>\u2699 Crafting Slots: </gray>" + (queueFull ? "<red>" : "<yellow>") + activeSlots + "/" + maxSlots + " in use</yellow>"));
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            if (queueFull) {
                lore.add(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>\u2716 Crafting queue full! (" + activeSlots + "/" + maxSlots + ")</bold></gradient>"));
                lore.add(TextUtil.parse("<gray>Claim finished crafts or upgrade rank at <gold>/store</gold>!</gray>"));
            } else if (hasAll) {
                lore.add(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>\u25b6 Left-Click to start crafting (1x)</bold></gradient>"));
                int maxByMats = InventoryUtil.calculateMaxCrafts(player, aggregated);
                int freeSlots = maxSlots - activeSlots;
                int batchMax = Math.min(maxByMats, freeSlots);
                if (batchMax > 1) {
                    lore.add(TextUtil.parse("<gradient:#FFD700:#FFAA00><bold>\u25b6 Shift-Click to craft max (" + batchMax + "x)</bold></gradient>"));
                }
            } else {
                lore.add(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>\u2716 Insufficient materials to craft!</bold></gradient>"));
            }
            meta.lore(lore);
        });
        return item;
    }

    public void openQueueMenu(Player player, int page) {
        QueueMenuHolder holder = new QueueMenuHolder(player, page);
        Component title = TextUtil.parse("<gradient:#55FFFF:#00AAAA><bold>Crafting Queue</bold></gradient> <dark_gray>\u00bb</dark_gray> <gray>Active &amp; Ready</gray>");
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillModernBorders(inv);
        this.renderQueueItems(player, inv, page);
        inv.setItem(45, this.createButton(Material.ARROW, "<gradient:#FF5555:#FF0055><bold>\u25c0 Return</bold></gradient>", List.of("<gray>Return to previous menu</gray>")));
        int activeCount = this.plugin.getCraftQueueManager().getActiveCraftCount(player.getUniqueId());
        int readyCount = this.plugin.getCraftQueueManager().getReadyCraftCount(player.getUniqueId());
        int maxSlots = this.plugin.getCraftQueueManager().getMaxCraftSlots(player);
        double reduction = this.plugin.getCraftQueueManager().getCraftTimeReductionPercent(player);
        ArrayList<String> overviewLore = new ArrayList<String>();
        overviewLore.add("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>");
        overviewLore.add("<gray>Active Crafts: <yellow>" + activeCount + "</yellow></gray>");
        overviewLore.add("<gray>Ready to Claim: <green>" + readyCount + "</green></gray>");
        overviewLore.add("<gray>Crafting Slots: <aqua>" + activeCount + "/" + maxSlots + "</aqua></gray>");
        if (reduction > 0.0) {
            overviewLore.add("<gray>Rank Speedup: <gold>-" + (int)reduction + "% Craft Time</gold></gray>");
        }
        overviewLore.add("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>");
        overviewLore.add("<dark_gray>\u2022 Live countdown refreshes automatically</dark_gray>");
        inv.setItem(49, this.createButton(Material.COMPASS, "<gradient:#FFD700:#FFAA00><bold>Queue Overview</bold></gradient>", overviewLore));
        player.openInventory(inv);
    }

    public void renderQueueItems(Player player, Inventory inv, int page) {
        List<ActiveCraft> crafts = this.plugin.getCraftQueueManager().getPlayerCrafts(player.getUniqueId());
        int maxSlots = this.plugin.getCraftQueueManager().getMaxCraftSlots(player);
        int pageSize = CONTENT_SLOTS.length;
        int totalSlotsToDisplay = Math.max(maxSlots, crafts.size());
        int totalPages = Math.max(1, (int)Math.ceil((double)totalSlotsToDisplay / (double)pageSize));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIndex = (currentPage - 1) * pageSize;
        for (int i = 0; i < pageSize; ++i) {
            int slot = CONTENT_SLOTS[i];
            int slotIndex = startIndex + i;
            if (slotIndex < crafts.size()) {
                ActiveCraft craft = crafts.get(slotIndex);
                ItemStack item = this.buildQueueDisplayItem(craft);
                inv.setItem(slot, item);
                continue;
            }
            if (slotIndex < maxSlots) {
                inv.setItem(slot, this.createAvailableSlotItem(slotIndex + 1));
                continue;
            }
            if (slotIndex < Math.min(maxSlots + 2, 28) && page == 1) {
                inv.setItem(slot, this.createLockedSlotItem(slotIndex + 1));
                continue;
            }
            inv.setItem(slot, null);
        }
        if (currentPage > 1) {
            inv.setItem(48, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>\u25c0 Previous Page</bold></gradient>", List.of("<gray>Page " + (currentPage - 1) + " of " + totalPages + "</gray>")));
        } else {
            inv.setItem(48, this.createBorderItem(Material.GRAY_STAINED_GLASS_PANE));
        }
        if (currentPage < totalPages) {
            inv.setItem(50, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>Next Page \u25b6</bold></gradient>", List.of("<gray>Page " + (currentPage + 1) + " of " + totalPages + "</gray>")));
        } else {
            inv.setItem(50, this.createBorderItem(Material.GRAY_STAINED_GLASS_PANE));
        }
    }

    public ItemStack buildQueueDisplayItem(ActiveCraft craft) {
        ItemStack item = craft.getResultItem();
        boolean ready = craft.isReady();
        item.editMeta(meta -> {
            ArrayList<Component> lore = new ArrayList<Component>();
            if (meta.hasLore() && meta.lore() != null) {
                lore.addAll(meta.lore());
            }
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            if (ready) {
                lore.add(TextUtil.parse("<gradient:#55FF55:#00FFAA><bold>\u2605 READY TO COLLECT! \u2605</bold></gradient>"));
                lore.add(TextUtil.parse("<gray>Crafting process completed.</gray>"));
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<gradient:#FFFF55:#FFAA00><bold>\u25b6 Click to claim into inventory!</bold></gradient>"));
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            } else {
                long remainingMs = craft.getRemainingTimeMs();
                String countdown = TimeUtil.formatCountdown(remainingMs);
                long totalMs = craft.getEndTimeEpochMs() - craft.getStartTimeEpochMs();
                long elapsedMs = System.currentTimeMillis() - craft.getStartTimeEpochMs();
                String progressBar = TimeUtil.getProgressBar(elapsedMs, totalMs, 10);
                lore.add(TextUtil.parse("<gradient:#55FFFF:#00AAAA><bold>\u23f3 CRAFTING IN PROGRESS</bold></gradient>"));
                lore.add(TextUtil.parse("<gray>Time Remaining: </gray><gradient:#FFFF55:#FFAA00>" + countdown + "</gradient>"));
                lore.add(TextUtil.parse("<gray>Progress: </gray>" + progressBar));
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<dark_gray>\u2022 Calculating real-time offline timer...</dark_gray>"));
            }
            meta.lore(lore);
        });
        return item;
    }

    public void openAdminMainMenu(Player player, int page) {
        AdminMainMenuHolder holder = new AdminMainMenuHolder(player, page);
        Component title = TextUtil.parse("<gradient:#FF5555:#FF0055><bold>SitakoCrafts</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Categories</yellow>");
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillModernBorders(inv);
        inv.setItem(4, this.createButton(Material.EMERALD, "<gradient:#55FF55:#00AA00><bold>+ Create New Category</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Click to create a new crafting category.</gray>", "<yellow>Note: The item currently in your main hand</yellow>", "<yellow>will become the category display icon!</yellow>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>\u25b6 Click to create category</yellow>")));
        List<CraftCategory> categories = this.plugin.getCategoryManager().getAllCategories();
        int pageSize = CONTENT_SLOTS.length;
        int totalPages = Math.max(1, (int)Math.ceil((double)categories.size() / (double)pageSize));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, categories.size());
        for (int i = startIndex; i < endIndex; ++i) {
            CraftCategory cat = categories.get(i);
            ItemStack icon = cat.getIcon();
            int recipeCount = this.plugin.getRecipeManager().getRecipesByCategory(cat.getId()).size();
            icon.editMeta(meta -> {
                meta.displayName(cat.getDisplayName());
                ArrayList<Component> lore = new ArrayList<Component>();
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<gray>ID: <white>" + cat.getId() + "</white></gray>"));
                lore.add(TextUtil.parse("<gray>Registered Recipes: <yellow>" + recipeCount + "</yellow></gray>"));
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<yellow>\u25b6 Left-Click:</yellow> <white>Manage Recipes</white>"));
                lore.add(TextUtil.parse("<aqua>\u25b6 Shift+Left:</aqua> <white>Rename Category</white>"));
                lore.add(TextUtil.parse("<red>\u25b6 Right-Click:</red> <white>Delete Category</white>"));
                meta.lore(lore);
            });
            inv.setItem(CONTENT_SLOTS[i - startIndex], icon);
        }
        if (currentPage > 1) {
            inv.setItem(45, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>\u25c0 Previous Page</bold></gradient>", List.of("<gray>Page " + (currentPage - 1) + " of " + totalPages + "</gray>")));
        }
        if (currentPage < totalPages) {
            inv.setItem(53, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>Next Page \u25b6</bold></gradient>", List.of("<gray>Page " + (currentPage + 1) + " of " + totalPages + "</gray>")));
        }
        player.openInventory(inv);
    }

    public void openAdminCategoryManager(Player player, String categoryId, int page) {
        CraftCategory cat = this.plugin.getCategoryManager().getCategory(categoryId);
        String name = cat != null ? cat.getDisplayNameRaw() : categoryId;
        AdminCategoryManagerHolder holder = new AdminCategoryManagerHolder(player, categoryId, page);
        Component title = TextUtil.parse("<gradient:#FF5555:#FF0055><bold>SitakoCrafts</bold></gradient> <dark_gray>\u00bb</dark_gray> " + name);
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillModernBorders(inv);
        inv.setItem(4, this.createButton(Material.NETHER_STAR, "<gradient:#55FF55:#00AA00><bold>+ Create New Recipe</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Open the 54-slot visual Recipe Editor</gray>", "<gray>to configure ingredients, duration, and output!</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>\u25b6 Click to open recipe editor</yellow>")));
        List<CraftRecipe> recipes = this.plugin.getRecipeManager().getRecipesByCategory(categoryId);
        int pageSize = CONTENT_SLOTS.length;
        int totalPages = Math.max(1, (int)Math.ceil((double)recipes.size() / (double)pageSize));
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = Math.min(startIndex + pageSize, recipes.size());
        for (int i = startIndex; i < endIndex; ++i) {
            CraftRecipe recipe = recipes.get(i);
            ItemStack item = recipe.getResultItem().clone();
            item.editMeta(meta -> {
                ArrayList<Component> lore = new ArrayList<Component>();
                if (meta.hasLore() && meta.lore() != null) {
                    lore.addAll(meta.lore());
                }
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<gray>Recipe ID: <white>" + recipe.getId() + "</white></gray>"));
                lore.add(TextUtil.parse("<gray>Duration: <gradient:#FFFF55:#FFAA00>" + TimeUtil.formatShort(recipe.getDurationMs()) + "</gradient></gray>"));
                lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                lore.add(TextUtil.parse("<yellow>\u25b6 Left-Click:</yellow> <white>Edit in Recipe Editor</white>"));
                lore.add(TextUtil.parse("<red>\u25b6 Right-Click:</red> <white>Delete Recipe Permanently</white>"));
                meta.lore(lore);
            });
            inv.setItem(CONTENT_SLOTS[i - startIndex], item);
        }
        inv.setItem(45, this.createButton(Material.ARROW, "<gradient:#FF5555:#FF0055><bold>\u25c0 Return</bold></gradient>", List.of("<gray>Return to category list</gray>")));
        if (currentPage > 1) {
            inv.setItem(48, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>\u25c0 Previous Page</bold></gradient>", List.of("<gray>Page " + (currentPage - 1) + " of " + totalPages + "</gray>")));
        }
        if (currentPage < totalPages) {
            inv.setItem(50, this.createButton(Material.ARROW, "<gradient:#FFFF55:#FFAA00><bold>Next Page \u25b6</bold></gradient>", List.of("<gray>Page " + (currentPage + 1) + " of " + totalPages + "</gray>")));
        }
        player.openInventory(inv);
    }

    public void openAdminRecipeEditor(Player player, String categoryId, CraftRecipe existingOrNull) {
        boolean isNew = existingOrNull == null;
        String recipeId = isNew ? "recipe_" + UUID.randomUUID().toString().substring(0, 8) : existingOrNull.getId();
        long duration = isNew ? 30000L : existingOrNull.getDurationMs();
        AdminRecipeEditorHolder holder = new AdminRecipeEditorHolder(player, categoryId, recipeId, isNew, duration);
        Component title = TextUtil.parse("<gradient:#FF5555:#FFAA00><bold>Recipe Editor</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>" + recipeId + "</yellow>");
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillEditorAccentedBorders(inv);
        this.updateDurationButton(inv, duration);
        inv.setItem(34, this.createButton(Material.STRUCTURE_VOID, "<gradient:#FFAA00:#FF5555><bold>\u25b2 RESULT OUTPUT SLOT \u25b2</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Place the final crafted output item</gray>", "<gray>into the highlighted slot directly above.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>")));
        inv.setItem(48, this.createButton(Material.RED_CONCRETE, "<gradient:#FF5555:#FF0000><bold>\u2716 Discard &amp; Exit</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Cancel editing and safely</gray>", "<gray>return all placed items.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>\u25b6 Click to cancel</red>")));
        inv.setItem(49, this.createButton(Material.NAME_TAG, "<gradient:#FFAA00:#FF5500><bold>\ud83c\udff7 Recipe ID: </bold></gradient><white>" + recipeId + "</white>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Click to customize the Recipe ID in chat.</gray>", "", "<dark_gray>\u2022</dark_gray> <aqua>Left 20 Slots:</aqua> <gray>Ingredient Grid</gray>", "<dark_gray>\u2022</dark_gray> <gold>Slot 25:</gold> <gray>Output Item</gray>", "<dark_gray>\u2022</dark_gray> <yellow>Clock:</yellow> <gray>Crafting Duration</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>\u25b6 Click to rename ID</yellow>")));
        inv.setItem(50, this.createButton(Material.LIME_CONCRETE, "<gradient:#55FF55:#00AA00><bold>\u2714 Save &amp; Finalize Recipe</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Losslessly serialize all 20 ingredients,</gray>", "<gray>output item, and duration.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<green>\u25b6 Click to save recipe</green>")));
        if (!isNew) {
            inv.setItem(45, this.createButton(Material.LAVA_BUCKET, "<gradient:#FF0055:#880000><bold>\ud83d\uddd1 Delete Recipe</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>Permanently delete this recipe.</red>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>\u25b6 Click to delete</red>")));
        }
        if (!isNew) {
            List<ItemStack> ingredients = existingOrNull.getIngredients();
            ArrayList<Integer> slots = new ArrayList<Integer>(AdminRecipeEditorHolder.INGREDIENT_SLOTS);
            Collections.sort(slots);
            for (int i = 0; i < slots.size() && i < ingredients.size(); ++i) {
                ItemStack item = ingredients.get(i);
                if (item == null || item.getType() == Material.AIR) continue;
                inv.setItem(((Integer)slots.get(i)).intValue(), item.clone());
                holder.recordTemplateItem((Integer)slots.get(i), item);
            }
            ItemStack result = existingOrNull.getResultItem();
            if (result != null && result.getType() != Material.AIR) {
                inv.setItem(25, result.clone());
                holder.recordTemplateItem(25, result);
            }
        }
        player.openInventory(inv);
    }

    public void reopenRecipeEditorWithPreserved(Player player, String categoryId, String recipeId, boolean isNew, long durationMs, List<ItemStack> ingredients, ItemStack result) {
        AdminRecipeEditorHolder holder = new AdminRecipeEditorHolder(player, categoryId, recipeId, isNew, durationMs);
        Component title = TextUtil.parse("<gradient:#FF5555:#FFAA00><bold>Recipe Editor</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>" + recipeId + "</yellow>");
        Inventory inv = Bukkit.createInventory((InventoryHolder)holder, (int)54, (Component)title);
        holder.setInventory(inv);
        this.fillEditorAccentedBorders(inv);
        this.updateDurationButton(inv, durationMs);
        inv.setItem(34, this.createButton(Material.STRUCTURE_VOID, "<gradient:#FFAA00:#FF5555><bold>\u25b2 RESULT OUTPUT SLOT \u25b2</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Place the final crafted output item</gray>", "<gray>into the highlighted slot directly above.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>")));
        inv.setItem(48, this.createButton(Material.RED_CONCRETE, "<gradient:#FF5555:#FF0000><bold>\u2716 Discard &amp; Exit</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Cancel editing and safely</gray>", "<gray>return all placed items.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>\u25b6 Click to cancel</red>")));
        inv.setItem(49, this.createButton(Material.NAME_TAG, "<gradient:#FFAA00:#FF5500><bold>\ud83c\udff7 Recipe ID: </bold></gradient><white>" + recipeId + "</white>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Click to customize the Recipe ID in chat.</gray>", "", "<dark_gray>\u2022</dark_gray> <aqua>Left 20 Slots:</aqua> <gray>Ingredient Grid</gray>", "<dark_gray>\u2022</dark_gray> <gold>Slot 25:</gold> <gray>Output Item</gray>", "<dark_gray>\u2022</dark_gray> <yellow>Clock:</yellow> <gray>Crafting Duration</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>\u25b6 Click to rename ID</yellow>")));
        inv.setItem(50, this.createButton(Material.LIME_CONCRETE, "<gradient:#55FF55:#00AA00><bold>\u2714 Save &amp; Finalize Recipe</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Losslessly serialize all 20 ingredients,</gray>", "<gray>output item, and duration.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<green>\u25b6 Click to save recipe</green>")));
        if (!isNew) {
            inv.setItem(45, this.createButton(Material.LAVA_BUCKET, "<gradient:#FF0055:#880000><bold>\ud83d\uddd1 Delete Recipe</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>Permanently delete this recipe.</red>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<red>\u25b6 Click to delete</red>")));
        }
        ArrayList<Integer> slots = new ArrayList<Integer>(AdminRecipeEditorHolder.INGREDIENT_SLOTS);
        Collections.sort(slots);
        if (ingredients != null) {
            for (int i = 0; i < slots.size() && i < ingredients.size(); ++i) {
                ItemStack item = ingredients.get(i);
                if (item == null || item.getType() == Material.AIR) continue;
                inv.setItem(((Integer)slots.get(i)).intValue(), item);
            }
        }
        if (result != null && result.getType() != Material.AIR) {
            inv.setItem(25, result);
        }
        player.openInventory(inv);
    }

    public void updateDurationButton(Inventory inv, long durationMs) {
        inv.setItem(16, this.createButton(Material.CLOCK, "<gradient:#FFFF55:#FFAA00><bold>\u23f1 Crafting Duration</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Current Duration: <white>" + TimeUtil.formatShort(durationMs) + "</white></gray>", "<gray>Exact Milliseconds: <yellow>" + durationMs + "ms</yellow></gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>\u25b6 Click to set duration in chat</yellow>")));
    }

    private ItemStack createQueueButton(Player player) {
        int activeCount = this.plugin.getCraftQueueManager().getActiveCraftCount(player.getUniqueId());
        int readyCount = this.plugin.getCraftQueueManager().getReadyCraftCount(player.getUniqueId());
        Material icon = readyCount > 0 ? Material.ANVIL : Material.CLOCK;
        ItemStack button = new ItemStack(icon);
        button.editMeta(meta -> {
            meta.displayName(TextUtil.parse("<gradient:#FFD700:#FFAA00><bold>Active Crafting Queue</bold></gradient>"));
            ArrayList<Component> lore = new ArrayList<Component>();
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            lore.add(TextUtil.parse("<gray>View your active crafting progress</gray>"));
            lore.add(TextUtil.parse("<gray>and claim ready items!</gray>"));
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            lore.add(TextUtil.parse("<gray>Active Crafts: <yellow>" + activeCount + "</yellow></gray>"));
            lore.add(TextUtil.parse("<gray>Ready to Claim: <green>" + readyCount + "</green></gray>"));
            lore.add(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
            lore.add(TextUtil.parse("<yellow>\u25b6 Click to open queue</yellow>"));
            if (readyCount > 0) {
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(new ItemFlag[]{ItemFlag.HIDE_ENCHANTS});
            }
            meta.lore(lore);
        });
        return button;
    }

    private void fillModernBorders(Inventory inv) {
        int i;
        ItemStack blackGlass = this.createBorderItem(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack grayGlass = this.createBorderItem(Material.GRAY_STAINED_GLASS_PANE);
        int size = inv.getSize();
        for (i = 0; i < 9; ++i) {
            inv.setItem(i, i == 0 || i == 8 ? grayGlass : blackGlass);
        }
        for (i = size - 9; i < size; ++i) {
            inv.setItem(i, i == size - 9 || i == size - 1 ? grayGlass : blackGlass);
        }
        for (int r = 1; r < size / 9 - 1; ++r) {
            inv.setItem(r * 9, blackGlass);
            inv.setItem(r * 9 + 8, blackGlass);
        }
    }

    private void fillEditorAccentedBorders(Inventory inv) {
        ItemStack darkBorder = this.createBorderItem(Material.BLACK_STAINED_GLASS_PANE);
        ItemStack accentGrid = this.createBorderItem(Material.GRAY_STAINED_GLASS_PANE);
        ItemStack outputAccent = this.createBorderItem(Material.YELLOW_STAINED_GLASS_PANE);
        for (int i = 0; i < 54; ++i) {
            if (AdminRecipeEditorHolder.INGREDIENT_SLOTS.contains(i) || i == 25) continue;
            if (i == 24 || i == 26) {
                inv.setItem(i, outputAccent);
                continue;
            }
            if (i == 9 || i == 15 || i == 18 || i == 27 || i == 33 || i == 36 || i == 42) {
                inv.setItem(i, accentGrid);
                continue;
            }
            inv.setItem(i, darkBorder);
        }
    }

    private ItemStack createBorderItem(Material material) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> meta.displayName((Component)Component.text((String)" ")));
        return item;
    }

    private ItemStack createButton(Material material, String name, List<String> loreStrings) {
        ItemStack item = new ItemStack(material);
        item.editMeta(meta -> {
            meta.displayName(TextUtil.parse(name));
            if (loreStrings != null && !loreStrings.isEmpty()) {
                ArrayList<Component> lore = new ArrayList<Component>();
                for (String line : loreStrings) {
                    lore.add(TextUtil.parse(line));
                }
                meta.lore(lore);
            }
        });
        return item;
    }

    public ItemStack createAvailableSlotItem(int slotNum) {
        return this.createButton(Material.LIME_STAINED_GLASS_PANE, "<gradient:#55FF55:#00AA00><bold>\u2714 Available Crafting Slot #" + slotNum + "</bold></gradient>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Status: <green><bold>Idle & Ready</bold></green></gray>", "<gray>This crafting slot is available to use.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>Browse recipes in <white>/craft</white> to start crafting!</yellow>"));
    }

    public ItemStack createLockedSlotItem(int slotNum) {
        return this.createButton(Material.GRAY_STAINED_GLASS_PANE, "<dark_gray>\ud83d\udd12 <gradient:#888888:#AAAAAA>Locked Crafting Slot #" + slotNum + "</gradient></dark_gray>", List.of("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<gray>Status: <red><bold>Locked</bold></red></gray>", "<gray>This crafting slot requires a higher rank.</gray>", "<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>", "<yellow>Unlock more craft slots at <gold><bold>/store</bold></gold>!</yellow>"));
    }
}

