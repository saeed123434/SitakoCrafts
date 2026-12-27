package com.sitakocrafts.listener;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.gui.holder.AdminCategoryManagerHolder;
import com.sitakocrafts.gui.holder.AdminMainMenuHolder;
import com.sitakocrafts.gui.holder.AdminRecipeEditorHolder;
import com.sitakocrafts.gui.holder.CategoryMenuHolder;
import com.sitakocrafts.gui.holder.QueueMenuHolder;
import com.sitakocrafts.gui.holder.RecipeViewHolder;
import com.sitakocrafts.model.ActiveCraft;
import com.sitakocrafts.model.CraftCategory;
import com.sitakocrafts.model.CraftRecipe;
import com.sitakocrafts.util.InventoryUtil;
import com.sitakocrafts.util.TextUtil;
import com.sitakocrafts.util.TimeUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class GuiListener
implements Listener {
    private final SitakoCraftsPlugin plugin;
    private final Set<UUID> intentionalCloses = Collections.synchronizedSet(new HashSet());
    private static final int[] CONTENT_SLOTS = new int[]{10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};

    public GuiListener(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public void markIntentionalClose(UUID playerUuid) {
        this.intentionalCloses.add(playerUuid);
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onInventoryClick(InventoryClickEvent event) {
        HumanEntity humanEntity = event.getWhoClicked();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        Inventory topInv = event.getView().getTopInventory();
        InventoryHolder holder = topInv.getHolder();
        if (holder instanceof CategoryMenuHolder) {
            CategoryMenuHolder categoryHolder = (CategoryMenuHolder)holder;
            event.setCancelled(true);
            this.handleCategoryMenuClick(player, event, categoryHolder);
            return;
        }
        if (holder instanceof RecipeViewHolder) {
            RecipeViewHolder recipeHolder = (RecipeViewHolder)holder;
            event.setCancelled(true);
            this.handleRecipeMenuClick(player, event, recipeHolder);
            return;
        }
        if (holder instanceof QueueMenuHolder) {
            QueueMenuHolder queueHolder = (QueueMenuHolder)holder;
            event.setCancelled(true);
            this.handleQueueMenuClick(player, event, queueHolder);
            return;
        }
        if (holder instanceof AdminMainMenuHolder) {
            AdminMainMenuHolder adminMainHolder = (AdminMainMenuHolder)holder;
            event.setCancelled(true);
            this.handleAdminMainMenuClick(player, event, adminMainHolder);
            return;
        }
        if (holder instanceof AdminCategoryManagerHolder) {
            AdminCategoryManagerHolder adminCatHolder = (AdminCategoryManagerHolder)holder;
            event.setCancelled(true);
            this.handleAdminCategoryManagerClick(player, event, adminCatHolder);
            return;
        }
        if (holder instanceof AdminRecipeEditorHolder) {
            AdminRecipeEditorHolder editorHolder = (AdminRecipeEditorHolder)holder;
            this.handleRecipeEditorClick(player, event, editorHolder);
        }
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=false)
    public void onInventoryDrag(InventoryDragEvent event) {
        Inventory topInv = event.getView().getTopInventory();
        InventoryHolder holder = topInv.getHolder();
        if (holder instanceof CategoryMenuHolder || holder instanceof RecipeViewHolder || holder instanceof QueueMenuHolder || holder instanceof AdminMainMenuHolder || holder instanceof AdminCategoryManagerHolder) {
            event.setCancelled(true);
            return;
        }
        if (holder instanceof AdminRecipeEditorHolder) {
            AdminRecipeEditorHolder editorHolder = (AdminRecipeEditorHolder)holder;
            Iterator iterator = event.getRawSlots().iterator();
            while (iterator.hasNext()) {
                int rawSlot = (Integer)iterator.next();
                if (rawSlot >= topInv.getSize() || editorHolder.isAllowedItemSlot(rawSlot)) continue;
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        HumanEntity humanEntity = event.getPlayer();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        InventoryHolder inventoryHolder = event.getInventory().getHolder();
        if (inventoryHolder instanceof AdminRecipeEditorHolder) {
            AdminRecipeEditorHolder editorHolder = (AdminRecipeEditorHolder)inventoryHolder;
            if (this.intentionalCloses.remove(player.getUniqueId())) {
                return;
            }
            this.returnEditorItemsToPlayer(player, editorHolder);
            player.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500>[SitakoCrafts]</gradient> <yellow>Recipe editor closed. Any placed items have been returned.</yellow>"));
        }
    }

    private void handleCategoryMenuClick(Player player, InventoryClickEvent event, CategoryMenuHolder holder) {
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 49) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openQueueMenu(player, 1);
            return;
        }
        if (slot == 45 && holder.getPage() > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openCategoryMenu(player, holder.getPage() - 1);
            return;
        }
        if (slot == 53) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openCategoryMenu(player, holder.getPage() + 1);
            return;
        }
        int contentIndex = this.getContentIndex(slot);
        if (contentIndex != -1) {
            List<CraftCategory> categories = this.plugin.getCategoryManager().getAllCategories();
            int index = (holder.getPage() - 1) * CONTENT_SLOTS.length + contentIndex;
            if (index < categories.size()) {
                CraftCategory category = categories.get(index);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
                this.plugin.getGuiManager().openRecipeMenu(player, category.getId(), 1);
            }
        }
    }

    private void handleRecipeMenuClick(Player player, InventoryClickEvent event, RecipeViewHolder holder) {
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openCategoryMenu(player, 1);
            return;
        }
        if (slot == 49) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openQueueMenu(player, 1);
            return;
        }
        if (slot == 48 && holder.getPage() > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openRecipeMenu(player, holder.getCategoryId(), holder.getPage() - 1);
            return;
        }
        if (slot == 50) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openRecipeMenu(player, holder.getCategoryId(), holder.getPage() + 1);
            return;
        }
        int contentIndex = this.getContentIndex(slot);
        if (contentIndex != -1) {
            List<CraftRecipe> recipes = this.plugin.getRecipeManager().getRecipesByCategory(holder.getCategoryId());
            int index = (holder.getPage() - 1) * CONTENT_SLOTS.length + contentIndex;
            if (index < recipes.size()) {
                CraftRecipe recipe = recipes.get(index);
                boolean isBatch = event.isShiftClick();
                this.attemptStartCraft(player, recipe, holder, isBatch);
            }
        }
    }

    private void attemptStartCraft(Player player, CraftRecipe recipe, RecipeViewHolder holder, boolean isBatch) {
        String speedupTag;
        int maxSlots;
        int active = this.plugin.getCraftQueueManager().getActiveCraftCount(player.getUniqueId());
        if (active >= (maxSlots = this.plugin.getCraftQueueManager().getMaxCraftSlots(player))) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendActionBar(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>Crafting queue full!</bold></gradient> <gray>(" + active + "/" + maxSlots + " slots)</gray>"));
            player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <red>You have reached your limit of <yellow>" + maxSlots + "</yellow> concurrent crafts! Claim ready items or upgrade your rank at <gold>/store</gold>.</red>"));
            return;
        }
        if (!InventoryUtil.hasAllRequirements(player, recipe.getAggregatedIngredients())) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendActionBar(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>Missing required materials!</bold></gradient>"));
            return;
        }
        long effectiveDuration = this.plugin.getCraftQueueManager().getEffectiveCraftDuration(player, recipe);
        double reduction = this.plugin.getCraftQueueManager().getCraftTimeReductionPercent(player);
        String durationStr = TimeUtil.formatShort(effectiveDuration);
        String string = speedupTag = reduction > 0.0 ? " <green>(-" + (int)reduction + "% Rank Speedup!)</green>" : "";
        if (isBatch) {
            int freeSlots = maxSlots - active;
            List<ActiveCraft> started = this.plugin.getCraftQueueManager().startMultipleCrafts(player, recipe, freeSlots);
            if (started.isEmpty()) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendActionBar(TextUtil.parse("<gradient:#FF5555:#FF0055>Could not start craft. Missing materials or full queue!</gradient>"));
                return;
            }
            int count = started.size();
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
            player.sendActionBar(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>Batch Crafting started (" + count + "x)!</bold></gradient> <gray>Duration each: </gray><gradient:#FFFF55:#FFAA00>" + durationStr + "</gradient>" + speedupTag));
            player.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00>[SitakoCrafts]</gradient> <green>Started crafting <gold><bold>" + count + "x " + recipe.getId() + "</bold></gold> simultaneously! View progress via <yellow>/crafts queue</yellow>." + speedupTag + "</green>"));
        } else {
            ActiveCraft craft = this.plugin.getCraftQueueManager().startCraft(player, recipe);
            if (craft == null) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendActionBar(TextUtil.parse("<gradient:#FF5555:#FF0055>Could not start craft. Missing materials or full queue!</gradient>"));
                return;
            }
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
            player.sendActionBar(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>Crafting started!</bold></gradient> <gray>Duration: </gray><gradient:#FFFF55:#FFAA00>" + durationStr + "</gradient>" + speedupTag));
            player.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00>[SitakoCrafts]</gradient> <green>Started crafting <gold>" + recipe.getId() + "</gold>! View progress via <yellow>/crafts queue</yellow>." + speedupTag + "</green>"));
        }
        this.plugin.getGuiManager().openRecipeMenu(player, holder.getCategoryId(), holder.getPage());
    }

    private void handleQueueMenuClick(Player player, InventoryClickEvent event, QueueMenuHolder holder) {
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openCategoryMenu(player, 1);
            return;
        }
        if (slot == 48 && holder.getPage() > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openQueueMenu(player, holder.getPage() - 1);
            return;
        }
        if (slot == 50) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openQueueMenu(player, holder.getPage() + 1);
            return;
        }
        int contentIndex = this.getContentIndex(slot);
        if (contentIndex != -1) {
            List<ActiveCraft> crafts = this.plugin.getCraftQueueManager().getPlayerCrafts(player.getUniqueId());
            int index = (holder.getPage() - 1) * CONTENT_SLOTS.length + contentIndex;
            if (index < crafts.size()) {
                ActiveCraft craft = crafts.get(index);
                this.attemptClaimCraft(player, craft, holder);
            } else {
                int maxSlots = this.plugin.getCraftQueueManager().getMaxCraftSlots(player);
                if (index >= maxSlots) {
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.8f);
                    player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <yellow>This crafting slot is locked! Upgrade your rank at <gold>/store</gold> to unlock more slots.</yellow>"));
                } else {
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
                    player.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00>[SitakoCrafts]</gradient> <gray>This slot is available. Use <yellow>/craft</yellow> to start a new craft!</gray>"));
                }
            }
        }
    }

    private void attemptClaimCraft(Player player, ActiveCraft craft, QueueMenuHolder holder) {
        if (!craft.isReady()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            long remaining = craft.getRemainingTimeMs();
            player.sendActionBar(TextUtil.parse("<gradient:#FF5555:#FF0055>Still crafting!</gradient> <yellow>" + TimeUtil.formatCountdown(remaining) + "</yellow> <gray>remaining.</gray>"));
            return;
        }
        int result = this.plugin.getCraftQueueManager().claimCraft(player, craft.getCraftId());
        switch (result) {
            case 1: {
                player.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>[SitakoCrafts]</bold></gradient> <green>Successfully claimed your crafted item!</green>"));
                this.plugin.getGuiManager().renderQueueItems(player, holder.getInventory(), holder.getPage());
                break;
            }
            case -1: {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>[SitakoCrafts]</bold></gradient> <red>Your inventory is full! Please make space to claim.</red>"));
                break;
            }
            default: {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendMessage(TextUtil.parse("<red>Could not claim item.</red>"));
            }
        }
    }

    private void handleAdminMainMenuClick(Player player, InventoryClickEvent event, AdminMainMenuHolder holder) {
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 4) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getChatInputManager().startCategoryCreation(player, player.getInventory().getItemInMainHand());
            return;
        }
        if (slot == 45 && holder.getPage() > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminMainMenu(player, holder.getPage() - 1);
            return;
        }
        if (slot == 53) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminMainMenu(player, holder.getPage() + 1);
            return;
        }
        int contentIndex = this.getContentIndex(slot);
        if (contentIndex != -1) {
            List<CraftCategory> categories = this.plugin.getCategoryManager().getAllCategories();
            int index = (holder.getPage() - 1) * CONTENT_SLOTS.length + contentIndex;
            if (index < categories.size()) {
                CraftCategory cat = categories.get(index);
                if (event.getClick() == ClickType.SHIFT_LEFT) {
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
                    this.plugin.getChatInputManager().startCategoryRename(player, cat.getId());
                } else if (event.isRightClick()) {
                    this.plugin.getCategoryManager().removeCategory(cat.getId());
                    this.plugin.getRecipeManager().removeRecipesByCategory(cat.getId());
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_BREAK, 1.0f, 1.0f);
                    player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <red>Deleted category: <white>" + cat.getId() + "</white></red>"));
                    this.plugin.getGuiManager().openAdminMainMenu(player, holder.getPage());
                } else {
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
                    this.plugin.getGuiManager().openAdminCategoryManager(player, cat.getId(), 1);
                }
            }
        }
    }

    private void handleAdminCategoryManagerClick(Player player, InventoryClickEvent event, AdminCategoryManagerHolder holder) {
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        int slot = event.getSlot();
        if (slot == 45) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminMainMenu(player, 1);
            return;
        }
        if (slot == 4) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminRecipeEditor(player, holder.getCategoryId(), null);
            return;
        }
        if (slot == 48 && holder.getPage() > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), holder.getPage() - 1);
            return;
        }
        if (slot == 50) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), holder.getPage() + 1);
            return;
        }
        int contentIndex = this.getContentIndex(slot);
        if (contentIndex != -1) {
            List<CraftRecipe> recipes = this.plugin.getRecipeManager().getRecipesByCategory(holder.getCategoryId());
            int index = (holder.getPage() - 1) * CONTENT_SLOTS.length + contentIndex;
            if (index < recipes.size()) {
                CraftRecipe recipe = recipes.get(index);
                if (event.isRightClick()) {
                    this.plugin.getRecipeManager().removeRecipe(recipe.getId());
                    player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_BREAK, 1.0f, 1.0f);
                    player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <red>Deleted recipe: <white>" + recipe.getId() + "</white></red>"));
                    this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), holder.getPage());
                } else {
                    player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
                    this.plugin.getGuiManager().openAdminRecipeEditor(player, holder.getCategoryId(), recipe);
                }
            }
        }
    }

    private void handleRecipeEditorClick(Player player, InventoryClickEvent event, AdminRecipeEditorHolder holder) {
        boolean isTop;
        Inventory topInv = event.getView().getTopInventory();
        boolean bl = isTop = event.getClickedInventory() == topInv;
        if (event.isShiftClick() || event.getClick() == ClickType.DOUBLE_CLICK) {
            event.setCancelled(true);
            return;
        }
        if (!isTop) {
            return;
        }
        int slot = event.getSlot();
        if (holder.isAllowedItemSlot(slot)) {
            return;
        }
        event.setCancelled(true);
        if (slot == 16) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.preserveAndStartDurationChat(player, holder, topInv);
            return;
        }
        if (slot == 49) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.preserveAndStartRecipeIdChat(player, holder, topInv);
            return;
        }
        if (slot == 48) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            this.markIntentionalClose(player.getUniqueId());
            this.returnEditorItemsToPlayer(player, holder);
            player.closeInventory();
            player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <red>Recipe editing cancelled. Items returned.</red>"));
            this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), 1);
            return;
        }
        if (slot == 45 && !holder.isNewRecipe()) {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_BREAK, 1.0f, 1.0f);
            this.markIntentionalClose(player.getUniqueId());
            this.returnEditorItemsToPlayer(player, holder);
            this.plugin.getRecipeManager().removeRecipe(holder.getRecipeId());
            player.closeInventory();
            player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055>[SitakoCrafts]</gradient> <red>Recipe deleted: <white>" + holder.getRecipeId() + "</white></red>"));
            this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), 1);
            return;
        }
        if (slot == 50) {
            this.saveRecipeFromEditor(player, holder, topInv);
        }
    }

    private void preserveAndStartDurationChat(Player player, AdminRecipeEditorHolder holder, Inventory inv) {
        this.markIntentionalClose(player.getUniqueId());
        ArrayList<ItemStack> currentIngredients = new ArrayList<ItemStack>();
        ArrayList<Integer> slots = new ArrayList<Integer>(AdminRecipeEditorHolder.INGREDIENT_SLOTS);
        Collections.sort(slots);
        Iterator iterator = slots.iterator();
        while (iterator.hasNext()) {
            int s = (Integer)iterator.next();
            ItemStack item = inv.getItem(s);
            currentIngredients.add(item != null ? item.clone() : new ItemStack(Material.AIR));
        }
        ItemStack currentResult = inv.getItem(25);
        ItemStack resultClone = currentResult != null ? currentResult.clone() : new ItemStack(Material.AIR);
        Iterator iterator2 = slots.iterator();
        while (iterator2.hasNext()) {
            int s = (Integer)iterator2.next();
            inv.setItem(s, null);
        }
        inv.setItem(25, null);
        this.plugin.getChatInputManager().startRecipeDurationInput(player, holder.getCategoryId(), holder.getRecipeId(), holder.isNewRecipe(), currentIngredients, resultClone, holder.getDurationMs());
    }

    private void preserveAndStartRecipeIdChat(Player player, AdminRecipeEditorHolder holder, Inventory inv) {
        this.markIntentionalClose(player.getUniqueId());
        ArrayList<ItemStack> currentIngredients = new ArrayList<ItemStack>();
        ArrayList<Integer> slots = new ArrayList<Integer>(AdminRecipeEditorHolder.INGREDIENT_SLOTS);
        Collections.sort(slots);
        Iterator iterator = slots.iterator();
        while (iterator.hasNext()) {
            int s = (Integer)iterator.next();
            ItemStack item = inv.getItem(s);
            currentIngredients.add(item != null ? item.clone() : new ItemStack(Material.AIR));
        }
        ItemStack currentResult = inv.getItem(25);
        ItemStack resultClone = currentResult != null ? currentResult.clone() : new ItemStack(Material.AIR);
        Iterator iterator2 = slots.iterator();
        while (iterator2.hasNext()) {
            int s = (Integer)iterator2.next();
            inv.setItem(s, null);
        }
        inv.setItem(25, null);
        this.plugin.getChatInputManager().startRecipeIdInput(player, holder.getCategoryId(), holder.getRecipeId(), holder.isNewRecipe(), currentIngredients, resultClone, holder.getDurationMs());
    }

    private void saveRecipeFromEditor(Player player, AdminRecipeEditorHolder holder, Inventory inv) {
        ItemStack resultItem = inv.getItem(25);
        if (resultItem == null || resultItem.getType() == Material.AIR) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>[SitakoCrafts]</bold></gradient> <red>You must place an output item in slot 25!</red>"));
            return;
        }
        ArrayList<ItemStack> ingredients = new ArrayList<ItemStack>();
        ArrayList<Integer> slots = new ArrayList<Integer>(AdminRecipeEditorHolder.INGREDIENT_SLOTS);
        Collections.sort(slots);
        boolean hasAnyIngredient = false;
        Iterator iterator = slots.iterator();
        while (iterator.hasNext()) {
            int s = (Integer)iterator.next();
            ItemStack item = inv.getItem(s);
            if (item != null && item.getType() != Material.AIR) {
                ingredients.add(item.clone());
                hasAnyIngredient = true;
                continue;
            }
            ingredients.add(new ItemStack(Material.AIR));
        }
        if (!hasAnyIngredient) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(TextUtil.parse("<gradient:#FF5555:#FF0055><bold>[SitakoCrafts]</bold></gradient> <red>You must place at least 1 ingredient in the grid!</red>"));
            return;
        }
        CraftRecipe recipe = new CraftRecipe(holder.getRecipeId(), holder.getCategoryId(), null, holder.getDurationMs(), resultItem.clone(), ingredients);
        this.plugin.getRecipeManager().addRecipe(recipe);
        this.markIntentionalClose(player.getUniqueId());
        this.returnEditorItemsToPlayer(player, holder);
        player.closeInventory();
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
        player.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>[SitakoCrafts]</bold></gradient> <green>Recipe saved successfully! Placed items returned.</green>"));
        this.plugin.getGuiManager().openAdminCategoryManager(player, holder.getCategoryId(), 1);
    }

    private void returnEditorItemsToPlayer(Player player, AdminRecipeEditorHolder holder) {
        HashMap<Integer, ItemStack> overflow;
        Inventory inv = holder.getInventory();
        if (inv == null) {
            return;
        }
        Map<Integer, ItemStack> templateItems = holder.getTemplateItems();
        for (int slot : AdminRecipeEditorHolder.INGREDIENT_SLOTS) {
            ItemStack item = inv.getItem(slot);
            if (item == null || item.getType() == Material.AIR) continue;
            if (holder.isNewRecipe()) {
                overflow = player.getInventory().addItem(new ItemStack[]{item});
                overflow.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
            } else {
                ItemStack template = templateItems.get(slot);
                if (template == null || !item.isSimilar(template)) {
                    HashMap<Integer, ItemStack> overflow2 = player.getInventory().addItem(new ItemStack[]{item});
                    overflow2.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
                } else if (item.getAmount() > template.getAmount()) {
                    ItemStack extra = item.clone();
                    extra.setAmount(item.getAmount() - template.getAmount());
                    HashMap<Integer, ItemStack> overflow3 = player.getInventory().addItem(new ItemStack[]{extra});
                    overflow3.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
                }
            }
            inv.setItem(slot, null);
        }
        ItemStack result = inv.getItem(25);
        if (result != null && result.getType() != Material.AIR) {
            if (holder.isNewRecipe()) {
                HashMap<Integer, ItemStack> overflow4 = player.getInventory().addItem(new ItemStack[]{result});
                overflow4.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
            } else {
                ItemStack template = templateItems.get(25);
                if (template == null || !result.isSimilar(template)) {
                    HashMap<Integer, ItemStack> overflow5 = player.getInventory().addItem(new ItemStack[]{result});
                    overflow5.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
                } else if (result.getAmount() > template.getAmount()) {
                    ItemStack extra = result.clone();
                    extra.setAmount(result.getAmount() - template.getAmount());
                    overflow = player.getInventory().addItem(new ItemStack[]{extra});
                    overflow.values().forEach(drop -> player.getWorld().dropItemNaturally(player.getLocation(), drop));
                }
            }
            inv.setItem(25, null);
        }
    }

    private int getContentIndex(int slot) {
        for (int i = 0; i < CONTENT_SLOTS.length; ++i) {
            if (CONTENT_SLOTS[i] != slot) continue;
            return i;
        }
        return -1;
    }
}

