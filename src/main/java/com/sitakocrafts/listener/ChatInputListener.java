package com.sitakocrafts.listener;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.manager.ChatInputManager;
import com.sitakocrafts.model.CraftCategory;
import com.sitakocrafts.util.TextUtil;
import com.sitakocrafts.util.TimeUtil;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;

public class ChatInputListener
implements Listener {
    private final SitakoCraftsPlugin plugin;

    public ChatInputListener(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!this.plugin.getChatInputManager().hasPendingSession(player.getUniqueId())) {
            return;
        }
        event.setCancelled(true);
        String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        ChatInputManager.PendingSession session = this.plugin.getChatInputManager().consumeSession(player.getUniqueId());
        if (session == null) {
            return;
        }
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
            if (message.equalsIgnoreCase("cancel")) {
                this.handleCancel(player, session);
                return;
            }
            switch (session.getType()) {
                case CREATE_CATEGORY: {
                    this.handleCreateCategory(player, session, message);
                    break;
                }
                case RENAME_CATEGORY: {
                    this.handleRenameCategory(player, session, message);
                    break;
                }
                case SET_RECIPE_DURATION: {
                    this.handleSetDuration(player, session, message);
                    break;
                }
                case SET_RECIPE_ID: {
                    this.handleSetRecipeId(player, session, message);
                }
            }
        });
    }

    private void handleCancel(Player player, ChatInputManager.PendingSession session) {
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
        player.sendMessage(TextUtil.parse("<yellow>Action cancelled.</yellow>"));
        switch (session.getType()) {
            case CREATE_CATEGORY: 
            case RENAME_CATEGORY: {
                this.plugin.getGuiManager().openAdminMainMenu(player, 1);
                break;
            }
            case SET_RECIPE_DURATION: 
            case SET_RECIPE_ID: {
                this.plugin.getGuiManager().reopenRecipeEditorWithPreserved(player, session.getCategoryId(), session.getRecipeId(), session.isNewRecipe(), session.getPreviousDurationMs(), session.getPreservedIngredients(), session.getPreservedResult());
            }
        }
    }

    private void handleCreateCategory(Player player, ChatInputManager.PendingSession session, String rawInput) {
        Object cleanId = rawInput.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        if (((String)cleanId).isEmpty()) {
            cleanId = "cat_" + System.currentTimeMillis();
        }
        if (this.plugin.getCategoryManager().categoryExists((String)cleanId)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(TextUtil.parse("<red>A category with ID <white>" + (String)cleanId + "</white> already exists!</red>"));
            this.plugin.getGuiManager().openAdminMainMenu(player, 1);
            return;
        }
        CraftCategory category = new CraftCategory((String)cleanId, rawInput, session.getIconOrHeld(), 99);
        this.plugin.getCategoryManager().addCategory(category);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
        player.sendMessage(TextUtil.parse("<green>Created category <gold>" + rawInput + "</gold> (ID: " + (String)cleanId + ")!</green>"));
        this.plugin.getGuiManager().openAdminMainMenu(player, 1);
    }

    private void handleRenameCategory(Player player, ChatInputManager.PendingSession session, String rawInput) {
        CraftCategory category = this.plugin.getCategoryManager().getCategory(session.getCategoryId());
        if (category == null) {
            player.sendMessage(TextUtil.parse("<red>Category not found.</red>"));
            this.plugin.getGuiManager().openAdminMainMenu(player, 1);
            return;
        }
        category.setDisplayNameRaw(rawInput);
        this.plugin.getCategoryManager().saveAll();
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
        player.sendMessage(TextUtil.parse("<green>Renamed category to: </green>" + rawInput));
        this.plugin.getGuiManager().openAdminMainMenu(player, 1);
    }

    private void handleSetDuration(Player player, ChatInputManager.PendingSession session, String rawInput) {
        long durationMs = TimeUtil.parseDurationMs(rawInput);
        if (durationMs < 0L) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(TextUtil.parse("<red>Invalid duration format! Example: <white>1h 30m</white> or <white>45s</white>.</red>"));
            durationMs = session.getPreviousDurationMs();
        } else {
            player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
            player.sendMessage(TextUtil.parse("<green>Duration set to: <yellow>" + TimeUtil.formatShort(durationMs) + "</yellow></green>"));
        }
        this.plugin.getGuiManager().reopenRecipeEditorWithPreserved(player, session.getCategoryId(), session.getRecipeId(), session.isNewRecipe(), durationMs, session.getPreservedIngredients(), session.getPreservedResult());
    }

    private void handleSetRecipeId(Player player, ChatInputManager.PendingSession session, String rawInput) {
        Object cleanId = rawInput.toLowerCase().replaceAll("[^a-z0-9_]", "_");
        if (((String)cleanId).isEmpty()) {
            cleanId = "recipe_" + System.currentTimeMillis();
        }
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.0f);
        player.sendMessage(TextUtil.parse("<green>Recipe ID set to: <yellow>" + (String)cleanId + "</yellow></green>"));
        this.plugin.getGuiManager().reopenRecipeEditorWithPreserved(player, session.getCategoryId(), (String)cleanId, session.isNewRecipe(), session.getPreviousDurationMs(), session.getPreservedIngredients(), session.getPreservedResult());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.plugin.getChatInputManager().cancelExisting(event.getPlayer().getUniqueId());
    }
}

