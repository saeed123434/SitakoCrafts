package com.sitakocrafts.model;

import com.sitakocrafts.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public class CraftCategory {
    private final String id;
    private String displayNameRaw;
    private ItemStack icon;
    private int order;

    public CraftCategory(String id, String displayNameRaw, ItemStack icon, int order) {
        this.id = id.toLowerCase();
        this.displayNameRaw = displayNameRaw != null ? displayNameRaw : id;
        this.icon = icon != null && icon.getType() != Material.AIR ? icon.clone() : new ItemStack(Material.CHEST);
        this.order = order;
    }

    public String getId() {
        return this.id;
    }

    public String getDisplayNameRaw() {
        return this.displayNameRaw;
    }

    public void setDisplayNameRaw(String displayNameRaw) {
        this.displayNameRaw = displayNameRaw;
    }

    public Component getDisplayName() {
        return TextUtil.parse(this.displayNameRaw);
    }

    public ItemStack getIcon() {
        return this.icon != null ? this.icon.clone() : new ItemStack(Material.CHEST);
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon != null && icon.getType() != Material.AIR ? icon.clone() : new ItemStack(Material.CHEST);
    }

    public int getOrder() {
        return this.order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    public ItemStack buildDisplayIcon() {
        ItemStack item = this.getIcon();
        item.editMeta(meta -> meta.displayName(this.getDisplayName()));
        return item;
    }
}

