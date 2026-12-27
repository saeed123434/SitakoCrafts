package com.sitakocrafts.util;

import com.sitakocrafts.model.AggregatedIngredient;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class InventoryUtil {
    private InventoryUtil() {
    }

    public static List<AggregatedIngredient> aggregateIngredients(List<ItemStack> rawIngredients) {
        ArrayList<AggregatedIngredient> aggregated = new ArrayList<AggregatedIngredient>();
        if (rawIngredients == null || rawIngredients.isEmpty()) {
            return aggregated;
        }
        for (ItemStack item : rawIngredients) {
            if (item == null || item.getType() == Material.AIR || item.getAmount() <= 0) continue;
            boolean matched = false;
            for (AggregatedIngredient agg : aggregated) {
                if (!agg.matches(item)) continue;
                agg.addAmount(item.getAmount());
                matched = true;
                break;
            }
            if (matched) continue;
            aggregated.add(new AggregatedIngredient(item, item.getAmount()));
        }
        return aggregated;
    }

    public static int countMatching(Player player, AggregatedIngredient requirement) {
        ItemStack[] storage;
        if (player == null || requirement == null) {
            return 0;
        }
        int count = 0;
        for (ItemStack stack : storage = player.getInventory().getStorageContents()) {
            if (stack == null || stack.getType() == Material.AIR || !requirement.matches(stack)) continue;
            count += stack.getAmount();
        }
        return count;
    }

    public static boolean hasAllRequirements(Player player, List<AggregatedIngredient> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            return true;
        }
        for (AggregatedIngredient req : requirements) {
            if (InventoryUtil.countMatching(player, req) >= req.getTotalAmount()) continue;
            return false;
        }
        return true;
    }

    public static int calculateMaxCrafts(Player player, List<AggregatedIngredient> requirements) {
        if (player == null || requirements == null || requirements.isEmpty()) {
            return 0;
        }
        int max = Integer.MAX_VALUE;
        for (AggregatedIngredient req : requirements) {
            int has;
            int possible;
            int needed = req.getTotalAmount();
            if (needed <= 0 || (possible = (has = InventoryUtil.countMatching(player, req)) / needed) >= max) continue;
            max = possible;
        }
        return max == Integer.MAX_VALUE ? 0 : max;
    }

    public static synchronized boolean deductRequirements(Player player, List<AggregatedIngredient> requirements) {
        if (requirements == null || requirements.isEmpty()) {
            return true;
        }
        if (!InventoryUtil.hasAllRequirements(player, requirements)) {
            return false;
        }
        HashMap<AggregatedIngredient, Integer> remainingToDeduct = new HashMap<AggregatedIngredient, Integer>();
        for (AggregatedIngredient req : requirements) {
            remainingToDeduct.put(req, req.getTotalAmount());
        }
        ItemStack[] storage = player.getInventory().getStorageContents();
        block1: for (int i = 0; i < storage.length; ++i) {
            ItemStack stack = storage[i];
            if (stack == null || stack.getType() == Material.AIR) continue;
            for (Map.Entry entry : remainingToDeduct.entrySet()) {
                AggregatedIngredient req = (AggregatedIngredient)entry.getKey();
                int needed = (Integer)entry.getValue();
                if (needed <= 0 || !req.matches(stack)) continue;
                int available = stack.getAmount();
                if (available <= needed) {
                    storage[i] = null;
                    entry.setValue(needed - available);
                    continue block1;
                }
                stack.setAmount(available - needed);
                entry.setValue(0);
                continue block1;
            }
        }
        player.getInventory().setStorageContents(storage);
        player.updateInventory();
        return true;
    }

    public static boolean hasInventorySpace(Player player, ItemStack itemToAdd) {
        ItemStack[] storage;
        if (itemToAdd == null || itemToAdd.getType() == Material.AIR) {
            return true;
        }
        int amountNeeded = itemToAdd.getAmount();
        int maxStack = itemToAdd.getMaxStackSize();
        for (ItemStack stack : storage = player.getInventory().getStorageContents()) {
            int room;
            if (stack == null || stack.getType() == Material.AIR) {
                amountNeeded -= maxStack;
            } else if (stack.isSimilar(itemToAdd) && (room = maxStack - stack.getAmount()) > 0) {
                amountNeeded -= room;
            }
            if (amountNeeded > 0) continue;
            return true;
        }
        return false;
    }
}

