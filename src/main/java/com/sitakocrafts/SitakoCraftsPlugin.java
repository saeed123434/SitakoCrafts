package com.sitakocrafts;

import com.sitakocrafts.command.AdminCraftCommand;
import com.sitakocrafts.command.CraftCommand;
import com.sitakocrafts.gui.GuiManager;
import com.sitakocrafts.gui.QueueUpdateTask;
import com.sitakocrafts.gui.holder.AdminRecipeEditorHolder;
import com.sitakocrafts.gui.holder.CategoryMenuHolder;
import com.sitakocrafts.gui.holder.QueueMenuHolder;
import com.sitakocrafts.gui.holder.RecipeViewHolder;
import com.sitakocrafts.listener.ChatInputListener;
import com.sitakocrafts.listener.GuiListener;
import com.sitakocrafts.manager.CategoryManager;
import com.sitakocrafts.manager.ChatInputManager;
import com.sitakocrafts.manager.CraftQueueManager;
import com.sitakocrafts.manager.RecipeManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public class SitakoCraftsPlugin
extends JavaPlugin {
    private static SitakoCraftsPlugin instance;
    private CategoryManager categoryManager;
    private RecipeManager recipeManager;
    private CraftQueueManager craftQueueManager;
    private ChatInputManager chatInputManager;
    private GuiManager guiManager;
    private GuiListener guiListener;
    private QueueUpdateTask queueUpdateTask;

    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();
        this.categoryManager = new CategoryManager(this);
        this.recipeManager = new RecipeManager(this);
        this.craftQueueManager = new CraftQueueManager(this);
        this.chatInputManager = new ChatInputManager(this);
        this.guiManager = new GuiManager(this);
        this.categoryManager.loadAll();
        this.recipeManager.loadAll();
        this.craftQueueManager.loadAll();
        this.guiListener = new GuiListener(this);
        this.getServer().getPluginManager().registerEvents((Listener)this.guiListener, (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)new ChatInputListener(this), (Plugin)this);
        CraftCommand craftCommand = new CraftCommand(this);
        if (this.getCommand("crafts") != null) {
            this.getCommand("crafts").setExecutor((CommandExecutor)craftCommand);
            this.getCommand("crafts").setTabCompleter((TabCompleter)craftCommand);
        }
        AdminCraftCommand adminCraftCommand = new AdminCraftCommand(this);
        if (this.getCommand("admincraft") != null) {
            this.getCommand("admincraft").setExecutor((CommandExecutor)adminCraftCommand);
            this.getCommand("admincraft").setTabCompleter((TabCompleter)adminCraftCommand);
        }
        this.queueUpdateTask = new QueueUpdateTask(this);
        this.queueUpdateTask.runTaskTimer((Plugin)this, 20L, 20L);
        this.getLogger().info("SitakoCrafts (Paper 1.20.1) enabled successfully!");
    }

    public void onDisable() {
        if (this.queueUpdateTask != null) {
            this.queueUpdateTask.cancel();
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            Inventory top = player.getOpenInventory().getTopInventory();
            if (!(top.getHolder() instanceof AdminRecipeEditorHolder) && !(top.getHolder() instanceof CategoryMenuHolder) && !(top.getHolder() instanceof RecipeViewHolder) && !(top.getHolder() instanceof QueueMenuHolder)) continue;
            player.closeInventory();
        }
        if (this.categoryManager != null) {
            this.categoryManager.saveAll();
        }
        if (this.recipeManager != null) {
            this.recipeManager.saveAll();
        }
        if (this.craftQueueManager != null) {
            this.craftQueueManager.saveAll();
        }
        this.getLogger().info("SitakoCrafts disabled and all data safely saved.");
    }

    public static SitakoCraftsPlugin getInstance() {
        return instance;
    }

    public CategoryManager getCategoryManager() {
        return this.categoryManager;
    }

    public RecipeManager getRecipeManager() {
        return this.recipeManager;
    }

    public CraftQueueManager getCraftQueueManager() {
        return this.craftQueueManager;
    }

    public ChatInputManager getChatInputManager() {
        return this.chatInputManager;
    }

    public GuiManager getGuiManager() {
        return this.guiManager;
    }

    public GuiListener getGuiListener() {
        return this.guiListener;
    }
}

