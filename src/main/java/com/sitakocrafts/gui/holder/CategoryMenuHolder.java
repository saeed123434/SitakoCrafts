package com.sitakocrafts.gui.holder;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class CategoryMenuHolder
implements InventoryHolder {
    private final Player player;
    private final int page;
    private Inventory inventory;

    public CategoryMenuHolder(Player player, int page) {
        this.player = player;
        this.page = page;
    }

    public Player getPlayer() {
        return this.player;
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

