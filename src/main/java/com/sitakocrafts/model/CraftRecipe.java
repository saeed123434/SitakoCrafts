package com.sitakocrafts.model;

import com.sitakocrafts.model.AggregatedIngredient;
import com.sitakocrafts.util.InventoryUtil;
import com.sitakocrafts.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class CraftRecipe {
    private final String id;
    private String categoryId;
    private String displayNameRaw;
    private long durationMs;
    private ItemStack resultItem;
    private final List<ItemStack> ingredients;

    public CraftRecipe(String id, String categoryId, String displayNameRaw, long durationMs, ItemStack resultItem, List<ItemStack> ingredients) {
        this.id = id.toLowerCase();
        this.categoryId = categoryId != null ? categoryId.toLowerCase() : "default";
        this.displayNameRaw = displayNameRaw;
        this.durationMs = Math.max(0L, durationMs);
        this.resultItem = resultItem != null && resultItem.getType() != Material.AIR ? resultItem.clone() : new ItemStack(Material.STONE);
        this.ingredients = new ArrayList<ItemStack>();
        if (ingredients != null) {
            for (ItemStack item : ingredients) {
                this.ingredients.add(item != null ? item.clone() : new ItemStack(Material.AIR));
            }
        }
    }

    public String getId() {
        return this.id;
    }

    public String getCategoryId() {
        return this.categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId != null ? categoryId.toLowerCase() : "default";
    }

    public String getDisplayNameRaw() {
        return this.displayNameRaw;
    }

    public void setDisplayNameRaw(String displayNameRaw) {
        this.displayNameRaw = displayNameRaw;
    }

    public Component getDisplayName() {
        ItemMeta meta;
        if (this.displayNameRaw != null && !this.displayNameRaw.isEmpty()) {
            return TextUtil.parse(this.displayNameRaw);
        }
        if (this.resultItem != null && this.resultItem.hasItemMeta() && (meta = this.resultItem.getItemMeta()) != null && meta.hasDisplayName()) {
            return meta.displayName();
        }
        return TextUtil.parse("<yellow>" + this.resultItem.getType().name().replace('_', ' ') + "</yellow>");
    }

    public long getDurationMs() {
        return this.durationMs;
    }

    public void setDurationMs(long durationMs) {
        this.durationMs = Math.max(0L, durationMs);
    }

    public ItemStack getResultItem() {
        return this.resultItem != null ? this.resultItem.clone() : new ItemStack(Material.AIR);
    }

    public void setResultItem(ItemStack resultItem) {
        this.resultItem = resultItem != null && resultItem.getType() != Material.AIR ? resultItem.clone() : new ItemStack(Material.STONE);
    }

    public List<ItemStack> getIngredients() {
        ArrayList<ItemStack> clones = new ArrayList<ItemStack>();
        for (ItemStack item : this.ingredients) {
            clones.add(item != null ? item.clone() : new ItemStack(Material.AIR));
        }
        return Collections.unmodifiableList(clones);
    }

    public void setIngredients(List<ItemStack> newIngredients) {
        this.ingredients.clear();
        if (newIngredients != null) {
            for (ItemStack item : newIngredients) {
                this.ingredients.add(item != null ? item.clone() : new ItemStack(Material.AIR));
            }
        }
    }

    public List<AggregatedIngredient> getAggregatedIngredients() {
        return InventoryUtil.aggregateIngredients(this.ingredients);
    }
}

