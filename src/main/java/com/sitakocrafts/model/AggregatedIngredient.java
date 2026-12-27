package com.sitakocrafts.model;

import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class AggregatedIngredient {
    private final ItemStack template;
    private int totalAmount;

    public AggregatedIngredient(ItemStack template, int totalAmount) {
        this.template = template.clone();
        this.template.setAmount(1);
        this.totalAmount = totalAmount;
    }

    public ItemStack getTemplate() {
        return this.template;
    }

    public int getTotalAmount() {
        return this.totalAmount;
    }

    public void addAmount(int amount) {
        this.totalAmount += amount;
    }

    public boolean matches(ItemStack candidate) {
        if (candidate == null || candidate.getType() == Material.AIR) {
            return false;
        }
        return this.template.isSimilar(candidate);
    }

    public Component getDisplayName() {
        Component customName;
        ItemMeta meta;
        if (this.template.hasItemMeta() && (meta = this.template.getItemMeta()) != null && meta.hasDisplayName() && (customName = meta.displayName()) != null) {
            return customName;
        }
        String raw = this.template.getType().name().toLowerCase(Locale.ROOT).replace('_', ' ');
        String[] words = raw.split(" ");
        StringBuilder formatted = new StringBuilder();
        for (String w : words) {
            if (w.isEmpty()) continue;
            formatted.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
        }
        return Component.text((String)formatted.toString().trim());
    }

    public String getDisplayNamePlain() {
        return PlainTextComponentSerializer.plainText().serialize(this.getDisplayName());
    }
}

