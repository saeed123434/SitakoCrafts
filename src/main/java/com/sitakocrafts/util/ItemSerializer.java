package com.sitakocrafts.util;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

public final class ItemSerializer {
    private ItemSerializer() {
    }

    public static String toBase64(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return null;
        }
        byte[] bytes = item.serializeAsBytes();
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static ItemStack fromBase64(String base64) {
        if (base64 == null || base64.trim().isEmpty()) {
            return null;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(base64);
            return ItemStack.deserializeBytes(bytes);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static byte[] toBytes(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return new byte[0];
        }
        return item.serializeAsBytes();
    }

    public static ItemStack fromBytes(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return new ItemStack(Material.AIR);
        }
        try {
            return ItemStack.deserializeBytes(bytes);
        }
        catch (Exception e) {
            return new ItemStack(Material.AIR);
        }
    }

    public static List<String> toBase64List(List<ItemStack> items) {
        ArrayList<String> list = new ArrayList<String>();
        if (items == null) {
            return list;
        }
        for (ItemStack item : items) {
            list.add(ItemSerializer.toBase64(item));
        }
        return list;
    }

    public static List<ItemStack> fromBase64List(List<String> base64List) {
        ArrayList<ItemStack> list = new ArrayList<ItemStack>();
        if (base64List == null) {
            return list;
        }
        for (String b64 : base64List) {
            ItemStack item = ItemSerializer.fromBase64(b64);
            list.add(item != null ? item : new ItemStack(Material.AIR));
        }
        return list;
    }
}

