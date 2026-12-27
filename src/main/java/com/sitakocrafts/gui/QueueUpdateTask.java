package com.sitakocrafts.gui;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.gui.holder.QueueMenuHolder;
import com.sitakocrafts.util.TextUtil;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class QueueUpdateTask
extends BukkitRunnable {
    private final SitakoCraftsPlugin plugin;

    public QueueUpdateTask(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            InventoryView view = player.getOpenInventory();
            Inventory top = view.getTopInventory();
            InventoryHolder inventoryHolder = top.getHolder();
            if (!(inventoryHolder instanceof QueueMenuHolder)) continue;
            QueueMenuHolder queueHolder = (QueueMenuHolder)inventoryHolder;
            this.plugin.getGuiManager().renderQueueItems(player, top, queueHolder.getPage());
            int activeCount = this.plugin.getCraftQueueManager().getActiveCraftCount(player.getUniqueId());
            int readyCount = this.plugin.getCraftQueueManager().getReadyCraftCount(player.getUniqueId());
            ItemStack compass = new ItemStack(Material.COMPASS);
            compass.editMeta(meta -> {
                meta.displayName(TextUtil.parse("<gradient:#FFD700:#FFAA00><bold>Queue Overview</bold></gradient>"));
                meta.lore(List.of(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"), TextUtil.parse("<gray>Active Crafts: <yellow>" + activeCount + "</yellow></gray>"), TextUtil.parse("<gray>Ready to Claim: <green>" + readyCount + "</green></gray>"), TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"), TextUtil.parse("<dark_gray>\u2022 Live countdown refreshes automatically</dark_gray>")));
            });
            top.setItem(49, compass);
        }
    }
}

