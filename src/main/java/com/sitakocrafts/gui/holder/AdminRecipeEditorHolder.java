package com.sitakocrafts.gui.holder;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class AdminRecipeEditorHolder
implements InventoryHolder {
    public static final Set<Integer> INGREDIENT_SLOTS = Set.of(10, 11, 12, 13, 14, 19, 20, 21, 22, 23, 28, 29, 30, 31, 32, 37, 38, 39, 40, 41);
    public static final int RESULT_SLOT = 25;
    public static final int DURATION_SLOT = 16;
    public static final int CANCEL_SLOT = 48;
    public static final int SAVE_SLOT = 50;
    public static final int DELETE_SLOT = 45;
    public static final int INFO_SLOT = 49;
    public static final int RESULT_INDICATOR_SLOT = 34;
    private final Player player;
    private final String categoryId;
    private final String recipeId;
    private final boolean isNewRecipe;
    private long durationMs;
    private Inventory inventory;
    private final Map<Integer, ItemStack> templateItems = new HashMap<Integer, ItemStack>();

    public AdminRecipeEditorHolder(Player player, String categoryId, String recipeId, boolean isNewRecipe, long durationMs) {
        this.player = player;
        this.categoryId = categoryId;
        this.recipeId = recipeId;
        this.isNewRecipe = isNewRecipe;
        this.durationMs = durationMs;
    }

    public Player getPlayer() {
        return this.player;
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

    public long getDurationMs() {
        return this.durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = durationMs;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public boolean isIngredientSlot(int slot) {
        return INGREDIENT_SLOTS.contains(slot);
    }

    public boolean isResultSlot(int slot) {
        return slot == 25;
    }

    public boolean isAllowedItemSlot(int slot) {
        return this.isIngredientSlot(slot) || this.isResultSlot(slot);
    }

    public void recordTemplateItem(int slot, ItemStack item) {
        if (item != null) {
            this.templateItems.put(slot, item.clone());
        }
    }

    public Map<Integer, ItemStack> getTemplateItems() {
        return this.templateItems;
    }
}

