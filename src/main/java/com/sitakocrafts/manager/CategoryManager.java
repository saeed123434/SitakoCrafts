package com.sitakocrafts.manager;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.model.CraftCategory;
import com.sitakocrafts.util.ItemSerializer;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class CategoryManager {
    private final SitakoCraftsPlugin plugin;
    private final File file;
    private final Map<String, CraftCategory> categories = new ConcurrentHashMap<String, CraftCategory>();

    public CategoryManager(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "categories.yml");
    }

    public synchronized void loadAll() {
        this.categories.clear();
        if (!this.file.exists()) {
            this.plugin.getDataFolder().mkdirs();
            this.createDefaultCategories();
            this.saveAll();
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration((File)this.file);
        ConfigurationSection section = config.getConfigurationSection("categories");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            String id = key.toLowerCase();
            String displayName = section.getString(key + ".display_name", id);
            String iconBase64 = section.getString(key + ".icon_bytes");
            int order = section.getInt(key + ".order", 0);
            ItemStack icon = ItemSerializer.fromBase64(iconBase64);
            if (icon == null || icon.getType() == Material.AIR) {
                icon = new ItemStack(Material.CHEST);
            }
            CraftCategory category = new CraftCategory(id, displayName, icon, order);
            this.categories.put(id, category);
        }
        this.plugin.getLogger().info("Loaded " + this.categories.size() + " crafting categories.");
    }

    public synchronized void saveAll() {
        YamlConfiguration config = new YamlConfiguration();
        for (CraftCategory category : this.categories.values()) {
            String path = "categories." + category.getId();
            config.set(path + ".display_name", (Object)category.getDisplayNameRaw());
            config.set(path + ".icon_bytes", (Object)ItemSerializer.toBase64(category.getIcon()));
            config.set(path + ".order", (Object)category.getOrder());
        }
        try {
            config.save(this.file);
        }
        catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not save categories.yml", e);
        }
    }

    private void createDefaultCategories() {
        CraftCategory weapons = new CraftCategory("weapons", "<gradient:#ff5555:#ffaa00><bold>Weapons &amp; Tools</bold></gradient>", new ItemStack(Material.DIAMOND_SWORD), 1);
        CraftCategory armor = new CraftCategory("armor", "<gradient:#55ffff:#5555ff><bold>Armor &amp; Gear</bold></gradient>", new ItemStack(Material.DIAMOND_CHESTPLATE), 2);
        CraftCategory utility = new CraftCategory("utility", "<gradient:#55ff55:#ffff55><bold>Utility &amp; Consumables</bold></gradient>", new ItemStack(Material.GOLDEN_APPLE), 3);
        this.categories.put(weapons.getId(), weapons);
        this.categories.put(armor.getId(), armor);
        this.categories.put(utility.getId(), utility);
    }

    public CraftCategory getCategory(String id) {
        if (id == null) {
            return null;
        }
        return this.categories.get(id.toLowerCase());
    }

    public List<CraftCategory> getAllCategories() {
        ArrayList<CraftCategory> list = new ArrayList<CraftCategory>(this.categories.values());
        list.sort(Comparator.comparingInt(CraftCategory::getOrder).thenComparing(CraftCategory::getId));
        return list;
    }

    public void addCategory(CraftCategory category) {
        this.categories.put(category.getId(), category);
        this.saveAll();
    }

    public boolean removeCategory(String id) {
        if (id == null) {
            return false;
        }
        CraftCategory removed = this.categories.remove(id.toLowerCase());
        if (removed != null) {
            this.saveAll();
            return true;
        }
        return false;
    }

    public boolean categoryExists(String id) {
        return id != null && this.categories.containsKey(id.toLowerCase());
    }
}

