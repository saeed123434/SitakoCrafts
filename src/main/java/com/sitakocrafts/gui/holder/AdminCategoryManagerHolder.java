package com.sitakocrafts.gui.holder;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class AdminCategoryManagerHolder
implements InventoryHolder {
    private final Player player;
    private final String categoryId;
    private final int page;
    private Inventory inventory;

    public AdminCategoryManagerHolder(Player player, String categoryId, int page) {
        this.player = player;
        this.categoryId = categoryId;
        this.page = page;
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getCategoryId() {
        return this.categoryId;
    }

    public int getPage() {
        return this.page;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Inventory getInventory() {
        return this.inventory;
    }
}

