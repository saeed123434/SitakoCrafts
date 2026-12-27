package com.sitakocrafts.command;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.util.TextUtil;
import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CraftCommand
implements CommandExecutor,
TabCompleter {
    private final SitakoCraftsPlugin plugin;

    public CraftCommand(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextUtil.parse("<red>Only players can execute /" + label + ".</red>"));
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("sitakocrafts.use")) {
            player.sendMessage(TextUtil.parse("<red>You do not have permission to use /" + label + ".</red>"));
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase("queue")) {
            this.plugin.getGuiManager().openQueueMenu(player, 1);
            return true;
        }
        this.plugin.getGuiManager().openCategoryMenu(player, 1);
        return true;
    }

    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1 && "queue".startsWith(args[0].toLowerCase(java.util.Locale.ROOT))) {
            return List.of("queue");
        }
        return Collections.emptyList();
    }
}

