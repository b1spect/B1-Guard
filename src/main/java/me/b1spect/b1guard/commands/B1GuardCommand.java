package me.b1spect.b1guard.commands;

import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class B1GuardCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("b1guard.admin") && !sender.isOp()) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                B1GuardPlugin.getInstance().getConfig().getString("messages.no-permission", "&cYou don't have permission to do that.")));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "info":
                handleInfo(sender, args);
                break;
            case "alerts":
                handleAlerts(sender);
                break;
            case "reload":
                handleReload(sender);
                break;
            case "ban":
                handleBan(sender, args);
                break;
            case "unban":
                handleUnban(sender, args);
                break;
            case "stats":
                handleStats(sender);
                break;
            case "gui":
                handleGui(sender);
                break;
            case "debug":
                handleDebug(sender, args);
                break;
            case "version":
            case "v":
                sender.sendMessage(ChatColor.DARK_GRAY + "------ " + ChatColor.RED + "B1-Guard" + ChatColor.DARK_GRAY + " ------");
                sender.sendMessage(ChatColor.GRAY + "Version: " + ChatColor.WHITE + B1GuardPlugin.getInstance().getDescription().getVersion());
                sender.sendMessage(ChatColor.GRAY + "Author: " + ChatColor.WHITE + "b1spect");
                sender.sendMessage(ChatColor.GRAY + "Status: " + ChatColor.GREEN + "Active");
                break;
            default:
                sendHelp(sender);
                break;
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        String usage = B1GuardPlugin.getInstance().getConfig().getString("messages.usage", 
            "&cUsage: /b1guard <info|alerts|reload|ban|unban|stats|debug|profile>");
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', usage));
        
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
        sender.sendMessage(ChatColor.RED + " B1-Guard " + ChatColor.GRAY + "v" + B1GuardPlugin.getInstance().getDescription().getVersion());
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
        sender.sendMessage(ChatColor.RED + " /b1guard info <player>" + ChatColor.GRAY + " - View player detection data");
        sender.sendMessage(ChatColor.RED + " /b1guard alerts" + ChatColor.GRAY + " - Toggle cheat alerts");
        sender.sendMessage(ChatColor.RED + " /b1guard reload" + ChatColor.GRAY + " - Reload configuration");
        sender.sendMessage(ChatColor.RED + " /b1guard ban <player>" + ChatColor.GRAY + " - Manually ban a cheater");
        sender.sendMessage(ChatColor.RED + " /b1guard unban <player>" + ChatColor.GRAY + " - Unban a player");
        sender.sendMessage(ChatColor.RED + " /b1guard gui" + ChatColor.GRAY + " - Open visual dashboard");
        sender.sendMessage(ChatColor.RED + " /b1guard debug <player>" + ChatColor.GRAY + " - Toggle debug mode for player");
        sender.sendMessage(ChatColor.RED + " /b1guard stats" + ChatColor.GRAY + " - View server statistics");
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /b1guard info <player>");
            return;
        }

        Player target = org.bukkit.Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                B1GuardPlugin.getInstance().getConfig().getString("messages.player-not-found", "&cPlayer not found!")));
            return;
        }

        PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(target);
        if (data == null) {
            sender.sendMessage(ChatColor.RED + "No detection data available for this player!");
            return;
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
        sender.sendMessage(ChatColor.RED + " B1-Guard " + ChatColor.DARK_GRAY + "- " + ChatColor.WHITE + "Info: " + ChatColor.GREEN + target.getName());
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");

        for (Check check : data.getChecks()) {
            ChatColor vlColor = check.getIntViolations() == 0 ? ChatColor.GREEN :
                    check.getIntViolations() < 10 ? ChatColor.YELLOW : ChatColor.RED;
            sender.sendMessage(ChatColor.GRAY + " " + check.getName() + ": " + vlColor + check.getIntViolations() + " VL");
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
    }

    private void handleAlerts(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can toggle alerts!");
            return;
        }
        Player p = (Player) sender;
        if (p.hasMetadata("B1Guard_alerts_off")) {
            p.removeMetadata("B1Guard_alerts_off", B1GuardPlugin.getInstance());
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                B1GuardPlugin.getInstance().getConfig().getString("messages.alerts-enabled", "&aAlerts enabled!")));
        } else {
            p.setMetadata("B1Guard_alerts_off", new org.bukkit.metadata.FixedMetadataValue(B1GuardPlugin.getInstance(), true));
            sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
                B1GuardPlugin.getInstance().getConfig().getString("messages.alerts-disabled", "&cAlerts disabled!")));
        }
    }

    private void handleReload(CommandSender sender) {
        B1GuardPlugin.getInstance().reloadConfig();
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', 
            B1GuardPlugin.getInstance().getConfig().getString("messages.reload-success", "&aConfiguration reloaded successfully!")));
    }

    private void handleBan(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /b1guard ban <player>");
            return;
        }

        Player target = org.bukkit.Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return;
        }

        int duration = B1GuardPlugin.getInstance().getConfig().getInt("ban.duration_minutes", 1440);
        B1GuardPlugin.getInstance().getBanManager().ban(target.getName(), target.getUniqueId().toString(), "Manual Ban", duration);
        sender.sendMessage(ChatColor.GREEN + "Player " + target.getName() + " has been banned for " + duration + " minutes!");
    }

    private void handleUnban(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /b1guard unban <player>");
            return;
        }

        for (me.b1spect.b1guard.utils.BanManager.BanEntry entry : B1GuardPlugin.getInstance().getBanManager().getAllBans()) {
            if (entry.playerName.equalsIgnoreCase(args[1])) {
                B1GuardPlugin.getInstance().getBanManager().unban(entry.uuid);
                sender.sendMessage(ChatColor.GREEN + "Player " + args[1] + " has been unbanned!");
                return;
            }
        }
        sender.sendMessage(ChatColor.RED + "Player not found in ban list!");
    }

    private void handleStats(CommandSender sender) {
        int online = org.bukkit.Bukkit.getOnlinePlayers().size();
        int totalVL = 0;
        int flagged = 0;

        for (org.bukkit.entity.Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
            PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
            if (data != null) {
                for (Check check : data.getChecks()) {
                    totalVL += check.getIntViolations();
                    if (check.getIntViolations() > 0) flagged++;
                }
            }
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
        sender.sendMessage(ChatColor.RED + " B1-Guard Statistics");
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
        sender.sendMessage(ChatColor.GRAY + " Online Players: " + ChatColor.WHITE + online);
        sender.sendMessage(ChatColor.GRAY + " Total Violations: " + ChatColor.WHITE + totalVL);
        sender.sendMessage(ChatColor.GRAY + " Flagged Players: " + ChatColor.WHITE + flagged);
        sender.sendMessage(ChatColor.GRAY + " Active Bans: " + ChatColor.WHITE + B1GuardPlugin.getInstance().getBanManager().getAllBans().size());
        sender.sendMessage(ChatColor.GRAY + " Uptime: " + ChatColor.WHITE + getUptime());
        sender.sendMessage(ChatColor.DARK_GRAY + "----------------------------------------");
    }

    private String getUptime() {
        long uptime = System.currentTimeMillis() - B1GuardPlugin.getInstance().getEnableTime();
        long minutes = (uptime / 1000) / 60;
        long hours = minutes / 60;
        minutes %= 60;
        return hours + "h " + minutes + "m";
    }

    private void handleGui(CommandSender sender) {
        if (sender instanceof Player) {
            B1GuardGui.openGui((Player) sender);
        } else {
            sender.sendMessage(ChatColor.RED + "GUI is only available for players!");
        }
    }

    private void handleDebug(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /b1guard debug <player>");
            return;
        }
        
        Player target = org.bukkit.Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return;
        }
        
        boolean currentDebug = B1GuardPlugin.getInstance().isDebugMode();
        String msg = currentDebug ? 
            B1GuardPlugin.getInstance().getConfig().getString("messages.debug-disabled", "&7Debug mode disabled for %player%") :
            B1GuardPlugin.getInstance().getConfig().getString("messages.debug-enabled", "&eDebug mode enabled for %player%");
        
        msg = msg.replace("%player%", target.getName());
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', msg));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> completions = new ArrayList<>();
            List<String> commands = Arrays.asList("info", "alerts", "reload", "ban", "unban", "stats", "gui", "debug", "version");
            for (String cmd : commands) {
                if (cmd.toLowerCase().startsWith(args[0].toLowerCase())) {
                    completions.add(cmd);
                }
            }
            return completions;
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("info") || args[0].equalsIgnoreCase("ban") || 
                                  args[0].equalsIgnoreCase("unban") || args[0].equalsIgnoreCase("debug"))) {
            List<String> playerNames = new ArrayList<>();
            for (Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
                playerNames.add(p.getName());
            }
            return playerNames;
        }
        return new ArrayList<>();
    }
}
