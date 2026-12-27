package com.sitakocrafts.command;

import com.sitakocrafts.SitakoCraftsPlugin;
import com.sitakocrafts.util.TextUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class AdminCraftCommand
implements CommandExecutor,
TabCompleter {
    private final SitakoCraftsPlugin plugin;

    public AdminCraftCommand(SitakoCraftsPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("sitakocrafts.admin")) {
            sender.sendMessage(TextUtil.parse("<red>You do not have permission to execute /" + label + ".</red>"));
            return true;
        }
        if (args.length > 0) {
            String sub;
            switch (sub = args[0].toLowerCase()) {
                case "reload": {
                    this.plugin.getCategoryManager().loadAll();
                    this.plugin.getRecipeManager().loadAll();
                    this.plugin.getCraftQueueManager().loadAll();
                    sender.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00><bold>[SitakoCrafts]</bold></gradient> <green>Reloaded all categories, recipes, and queues from disk!</green>"));
                    return true;
                }
                case "help": {
                    sender.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                    sender.sendMessage(TextUtil.parse("<gradient:#FFAA00:#FF5500><bold>SitakoCrafts</bold></gradient> <dark_gray>\u00bb</dark_gray> <yellow>Admin Commands</yellow>"));
                    sender.sendMessage(TextUtil.parse("<yellow>/admincraft</yellow> <gray>- Open the GUI category & recipe manager</gray>"));
                    sender.sendMessage(TextUtil.parse("<yellow>/admincraft reload</yellow> <gray>- Reload configuration and data files</gray>"));
                    sender.sendMessage(TextUtil.parse("<yellow>/admincraft open <player></yellow> <gray>- Open player crafting menu</gray>"));
                    sender.sendMessage(TextUtil.parse("<yellow>/craft</yellow> <gray>- Open player crafting menu</gray>"));
                    sender.sendMessage(TextUtil.parse("<yellow>/crafts queue</yellow> <gray>- View active crafting queue</gray>"));
                    sender.sendMessage(TextUtil.parse("<dark_gray>\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af\u23af</dark_gray>"));
                    return true;
                }
                case "open": {
                    if (args.length <= 1) break;
                    Player target = Bukkit.getPlayer((String)args[1]);
                    if (target == null) {
                        sender.sendMessage(TextUtil.parse("<red>Player not found.</red>"));
                        return true;
                    }
                    this.plugin.getGuiManager().openCategoryMenu(target, 1);
                    sender.sendMessage(TextUtil.parse("<gradient:#55FF55:#00AA00>[SitakoCrafts]</gradient> <green>Opened crafting menu for <white>" + target.getName() + "</white>.</green>"));
                    return true;
                }
            }
        }
        if (!(sender instanceof Player)) {
            sender.sendMessage(TextUtil.parse("<red>Console usage: /admincraft reload | /admincraft open <player></red>"));
            return true;
        }
        Player player = (Player)sender;
        this.plugin.getGuiManager().openAdminMainMenu(player, 1);
        return true;
    }

    @Nullable
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("sitakocrafts.admin")) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> subs = List.of("reload", "help", "open");
            ArrayList<String> completions = new ArrayList<String>();
            for (String s : subs) {
                if (!s.startsWith(args[0].toLowerCase())) continue;
                completions.add(s);
            }
            return completions;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("open")) {
            ArrayList<String> players = new ArrayList<String>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (!p.getName().toLowerCase().startsWith(args[1].toLowerCase())) continue;
                players.add(p.getName());
            }
            return players;
        }
        return Collections.emptyList();
    }
}

