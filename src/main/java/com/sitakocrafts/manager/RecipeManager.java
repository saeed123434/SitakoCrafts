package com.sitakocrafts.manager;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.model.CraftRecipe;
import com.sitakocrafts.util.ItemSerializer;
import com.sitakocrafts.util.TextUtil;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public class RecipeManager {
    private final SitakoCraftsPlugin plugin;
    private final File file;
    private final Map<String, CraftRecipe> recipes = new ConcurrentHashMap<String, CraftRecipe>();

    public RecipeManager(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "recipes.yml");
    }

    public synchronized void loadAll() {
        this.recipes.clear();
        if (!this.file.exists()) {
            this.plugin.getDataFolder().mkdirs();
            this.createDefaultRecipes();
            this.saveAll();
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration((File)this.file);
        ConfigurationSection section = config.getConfigurationSection("recipes");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            String id = key.toLowerCase();
            String categoryId = section.getString(key + ".category_id", "weapons");
            String displayName = section.getString(key + ".display_name");
            long durationMs = section.getLong(key + ".duration_ms", 30000L);
            String resultB64 = section.getString(key + ".result_bytes");
            List ingredientB64List = section.getStringList(key + ".ingredients");
            ItemStack resultItem = ItemSerializer.fromBase64(resultB64);
            if (resultItem == null || resultItem.getType() == Material.AIR) {
                resultItem = new ItemStack(Material.STONE);
            }
            List<ItemStack> ingredients = ItemSerializer.fromBase64List(ingredientB64List);
            CraftRecipe recipe = new CraftRecipe(id, categoryId, displayName, durationMs, resultItem, ingredients);
            this.recipes.put(id, recipe);
        }
        this.plugin.getLogger().info("Loaded " + this.recipes.size() + " craftable recipes.");
    }

    public synchronized void saveAll() {
        YamlConfiguration config = new YamlConfiguration();
        for (CraftRecipe recipe : this.recipes.values()) {
            String path = "recipes." + recipe.getId();
            config.set(path + ".category_id", (Object)recipe.getCategoryId());
            config.set(path + ".display_name", (Object)recipe.getDisplayNameRaw());
            config.set(path + ".duration_ms", (Object)recipe.getDurationMs());
            config.set(path + ".result_bytes", (Object)ItemSerializer.toBase64(recipe.getResultItem()));
            config.set(path + ".ingredients", ItemSerializer.toBase64List(recipe.getIngredients()));
        }
        try {
            config.save(this.file);
        }
        catch (IOException e) {
            this.plugin.getLogger().log(Level.SEVERE, "Could not save recipes.yml", e);
        }
    }

    private void createDefaultRecipes() {
        ItemStack masterSword = new ItemStack(Material.DIAMOND_SWORD);
        masterSword.editMeta(meta -> meta.displayName(TextUtil.parse("<gradient:#55ffff:#ff5555><bold>Master Diamond Sword</bold></gradient>")));
        ArrayList<ItemStack> swordIngredients = new ArrayList<ItemStack>();
        swordIngredients.add(new ItemStack(Material.DIAMOND, 2));
        swordIngredients.add(new ItemStack(Material.STICK, 1));
        CraftRecipe demoSword = new CraftRecipe("master_diamond_sword", "weapons", "<gradient:#55ffff:#ff5555><bold>Master Diamond Sword</bold></gradient>", 15000L, masterSword, swordIngredients);
        this.recipes.put(demoSword.getId(), demoSword);
        ItemStack chestplate = new ItemStack(Material.DIAMOND_CHESTPLATE);
        chestplate.editMeta(meta -> meta.displayName(TextUtil.parse("<gradient:#00aaaa:#00ffff><bold>Reinforced Chestplate</bold></gradient>")));
        ArrayList<ItemStack> chestIngredients = new ArrayList<ItemStack>();
        chestIngredients.add(new ItemStack(Material.DIAMOND, 8));
        chestIngredients.add(new ItemStack(Material.OBSIDIAN, 4));
        CraftRecipe demoChest = new CraftRecipe("reinforced_chestplate", "armor", "<gradient:#00aaaa:#00ffff><bold>Reinforced Chestplate</bold></gradient>", 30000L, chestplate, chestIngredients);
        this.recipes.put(demoChest.getId(), demoChest);
        ItemStack superApple = new ItemStack(Material.ENCHANTED_GOLDEN_APPLE);
        ArrayList<ItemStack> appleIngredients = new ArrayList<ItemStack>();
        appleIngredients.add(new ItemStack(Material.APPLE, 1));
        appleIngredients.add(new ItemStack(Material.GOLD_BLOCK, 8));
        CraftRecipe demoApple = new CraftRecipe("super_golden_apple", "utility", "<gradient:#ffff55:#ffaa00><bold>Super Golden Apple</bold></gradient>", 10000L, superApple, appleIngredients);
        this.recipes.put(demoApple.getId(), demoApple);
    }

    public CraftRecipe getRecipe(String id) {
        if (id == null) {
            return null;
        }
        return this.recipes.get(id.toLowerCase());
    }

    public List<CraftRecipe> getRecipesByCategory(String categoryId) {
        if (categoryId == null) {
            return Collections.emptyList();
        }
        String catLower = categoryId.toLowerCase();
        ArrayList<CraftRecipe> list = new ArrayList<CraftRecipe>();
        for (CraftRecipe recipe : this.recipes.values()) {
            if (!recipe.getCategoryId().equalsIgnoreCase(catLower)) continue;
            list.add(recipe);
        }
        list.sort(Comparator.comparing(CraftRecipe::getId));
        return list;
    }

    public List<CraftRecipe> getAllRecipes() {
        return new ArrayList<CraftRecipe>(this.recipes.values());
    }

    public void addRecipe(CraftRecipe recipe) {
        this.recipes.put(recipe.getId(), recipe);
        this.saveAll();
    }

    public boolean removeRecipe(String id) {
        if (id == null) {
            return false;
        }
        CraftRecipe removed = this.recipes.remove(id.toLowerCase());
        if (removed != null) {
            this.saveAll();
            return true;
        }
        return false;
    }

    public void removeRecipesByCategory(String categoryId) {
        if (categoryId == null) {
            return;
        }
        String catLower = categoryId.toLowerCase();
        this.recipes.entrySet().removeIf(entry -> ((CraftRecipe)entry.getValue()).getCategoryId().equalsIgnoreCase(catLower));
        this.saveAll();
    }
}

