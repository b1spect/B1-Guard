package me.b1spect.b1guard.commands;

import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class B1GuardCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("b1guard.admin") && !sender.isOp()) {
            sender.sendMessage(ChatColor.RED + "Р Р€ Р Р†Р В°РЎРѓ Р Р…Р ВµРЎвЂљ Р С—РЎР‚Р В°Р Р†!");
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
            case "author":
            case "b1spect":
                sender.sendMessage(ChatColor.DARK_RED + "" + ChatColor.BOLD + "B1-Guard");
                sender.sendMessage(ChatColor.GRAY + "Created by " + ChatColor.RED + "b1spect" + ChatColor.GRAY + ".");
                sender.sendMessage(ChatColor.GRAY + "The ultimate private anti-cheat engine.");
                break;
            default:
                sendHelp(sender);
                break;
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
        sender.sendMessage(ChatColor.RED + " B1-Guard " + ChatColor.GRAY + "v2.0 " + ChatColor.DARK_GRAY + "- " + ChatColor.WHITE + "Р С™Р С•Р СР В°Р Р…Р Т‘РЎвЂ№");
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
        sender.sendMessage(ChatColor.RED + " /b1guard info <player>" + ChatColor.GRAY + " - Р ВР Р…РЎвЂћР С•РЎР‚Р СР В°РЎвЂ Р С‘РЎРЏ Р С•Р В± Р С‘Р С–РЎР‚Р С•Р С”Р Вµ");
        sender.sendMessage(ChatColor.RED + " /b1guard alerts" + ChatColor.GRAY + " - Р СџР ВµРЎР‚Р ВµР С”Р В»РЎР‹РЎвЂЎР С‘РЎвЂљРЎРЉ Р В°Р В»Р ВµРЎР‚РЎвЂљРЎвЂ№");
        sender.sendMessage(ChatColor.RED + " /b1guard reload" + ChatColor.GRAY + " - Р СџР ВµРЎР‚Р ВµР В·Р В°Р С–РЎР‚РЎС“Р В·Р С‘РЎвЂљРЎРЉ Р С”Р С•Р Р…РЎвЂћР С‘Р С–");
        sender.sendMessage(ChatColor.RED + " /b1guard ban <player>" + ChatColor.GRAY + " - Р вЂ”Р В°Р В±Р В°Р Р…Р С‘РЎвЂљРЎРЉ Р С‘Р С–РЎР‚Р С•Р С”Р В°");
        sender.sendMessage(ChatColor.RED + " /b1guard unban <player>" + ChatColor.GRAY + " - Р В Р В°Р В·Р В±Р В°Р Р…Р С‘РЎвЂљРЎРЉ Р С‘Р С–РЎР‚Р С•Р С”Р В°");
        sender.sendMessage(ChatColor.RED + " /b1guard gui" + ChatColor.GRAY + " - Р С›РЎвЂљР С”РЎР‚РЎвЂ№РЎвЂљРЎРЉ Р СР ВµР Р…РЎР‹ РЎС“Р С—РЎР‚Р В°Р Р†Р В»Р ВµР Р…Р С‘РЎРЏ");
        sender.sendMessage(ChatColor.RED + " /b1guard stats" + ChatColor.GRAY + " - Р РЋРЎвЂљР В°РЎвЂљР С‘РЎРѓРЎвЂљР С‘Р С”Р В° Р В°Р Р…РЎвЂљР С‘РЎвЂЎР С‘РЎвЂљР В°");
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
    }

    private void handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Р ВРЎРѓР С—Р С•Р В»РЎРЉР В·РЎС“Р в„–РЎвЂљР Вµ: /b1guard info <player>");
            return;
        }

        Player target = org.bukkit.Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Р ВР С–РЎР‚Р С•Р С” Р Р…Р Вµ Р Р…Р В°Р в„–Р Т‘Р ВµР Р…!");
            return;
        }

        PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(target);
        if (data == null) {
            sender.sendMessage(ChatColor.RED + "Р вЂќР В°Р Р…Р Р…РЎвЂ№Р Вµ Р С‘Р С–РЎР‚Р С•Р С”Р В° Р Р…Р Вµ Р Р…Р В°Р в„–Р Т‘Р ВµР Р…РЎвЂ№!");
            return;
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
        sender.sendMessage(ChatColor.RED + " B1-Guard " + ChatColor.DARK_GRAY + "- " + ChatColor.WHITE + "Р ВР С–РЎР‚Р С•Р С”: " + ChatColor.GREEN + target.getName());
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");

        for (Check check : data.getChecks()) {
            ChatColor vlColor = check.getViolations() == 0 ? ChatColor.GREEN :
                    check.getViolations() < 10 ? ChatColor.YELLOW : ChatColor.RED;
            sender.sendMessage(ChatColor.GRAY + " " + check.getName() + ": " + vlColor + check.getViolations() + " VL");
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
    }

    private void handleAlerts(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Р СћР С•Р В»РЎРЉР С”Р С• Р Т‘Р В»РЎРЏ Р С‘Р С–РЎР‚Р С•Р С”Р С•Р Р†!");
            return;
        }
        Player p = (Player) sender;
        if (p.hasMetadata("B1Guard_alerts_off")) {
            p.removeMetadata("B1Guard_alerts_off", B1GuardPlugin.getInstance());
            sender.sendMessage(ChatColor.GREEN + "Р С’Р В»Р ВµРЎР‚РЎвЂљРЎвЂ№ Р Р†Р С”Р В»РЎР‹РЎвЂЎР ВµР Р…РЎвЂ№!");
        } else {
            p.setMetadata("B1Guard_alerts_off", new org.bukkit.metadata.FixedMetadataValue(B1GuardPlugin.getInstance(), true));
            sender.sendMessage(ChatColor.RED + "Р С’Р В»Р ВµРЎР‚РЎвЂљРЎвЂ№ Р С•РЎвЂљР С”Р В»РЎР‹РЎвЂЎР ВµР Р…РЎвЂ№!");
        }
    }

    private void handleReload(CommandSender sender) {
        B1GuardPlugin.getInstance().reloadConfig();
        sender.sendMessage(ChatColor.GREEN + "Р С™Р С•Р Р…РЎвЂћР С‘Р С–РЎС“РЎР‚Р В°РЎвЂ Р С‘РЎРЏ Р С—Р ВµРЎР‚Р ВµР В·Р В°Р С–РЎР‚РЎС“Р В¶Р ВµР Р…Р В°!");
    }

    private void handleBan(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Р ВРЎРѓР С—Р С•Р В»РЎРЉР В·РЎС“Р в„–РЎвЂљР Вµ: /b1guard ban <player>");
            return;
        }

        Player target = org.bukkit.Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Р ВР С–РЎР‚Р С•Р С” Р Р…Р Вµ Р Р…Р В°Р в„–Р Т‘Р ВµР Р…!");
            return;
        }

        int duration = B1GuardPlugin.getInstance().getConfig().getInt("general.ban-duration", 60);
        B1GuardPlugin.getInstance().getBanManager().ban(target.getName(), target.getUniqueId().toString(), "Manual Ban", duration);
        sender.sendMessage(ChatColor.GREEN + "Р ВР С–РЎР‚Р С•Р С” " + target.getName() + " Р В·Р В°Р В±Р В°Р Р…Р ВµР Р… Р Р…Р В° " + duration + " Р СР С‘Р Р…!");
    }

    private void handleUnban(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Р ВРЎРѓР С—Р С•Р В»РЎРЉР В·РЎС“Р в„–РЎвЂљР Вµ: /b1guard unban <player>");
            return;
        }

        for (me.b1spect.b1guard.utils.BanManager.BanEntry entry : B1GuardPlugin.getInstance().getBanManager().getAllBans()) {
            if (entry.playerName.equalsIgnoreCase(args[1])) {
                B1GuardPlugin.getInstance().getBanManager().unban(entry.uuid);
                sender.sendMessage(ChatColor.GREEN + "Р ВР С–РЎР‚Р С•Р С” " + args[1] + " РЎР‚Р В°Р В·Р В±Р В°Р Р…Р ВµР Р…!");
                return;
            }
        }
        sender.sendMessage(ChatColor.RED + "Р ВР С–РЎР‚Р С•Р С” Р Р…Р Вµ Р Р…Р В°Р в„–Р Т‘Р ВµР Р… Р Р† Р В±Р В°Р Р…Р В»Р С‘РЎРѓРЎвЂљР Вµ!");
    }

    private void handleStats(CommandSender sender) {
        int online = org.bukkit.Bukkit.getOnlinePlayers().size();
        int totalVL = 0;
        int flagged = 0;

        for (org.bukkit.entity.Player p : org.bukkit.Bukkit.getOnlinePlayers()) {
            PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
            if (data != null) {
                for (Check check : data.getChecks()) {
                    totalVL += check.getViolations();
                    if (check.getViolations() > 0) flagged++;
                }
            }
        }

        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
        sender.sendMessage(ChatColor.RED + " B1-Guard Stats");
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
        sender.sendMessage(ChatColor.GRAY + " Р С›Р Р…Р В»Р В°Р в„–Р Р…: " + ChatColor.WHITE + online);
        sender.sendMessage(ChatColor.GRAY + " Р С’Р С”РЎвЂљР С‘Р Р†Р Р…РЎвЂ№РЎвЂ¦ VL: " + ChatColor.WHITE + totalVL);
        sender.sendMessage(ChatColor.GRAY + " Р СџР С•Р Т‘Р С•Р В·РЎР‚Р ВµР Р†Р В°Р ВµР СРЎвЂ№РЎвЂ¦ РЎвЂЎР ВµР С”Р С•Р Р†: " + ChatColor.WHITE + flagged);
        sender.sendMessage(ChatColor.GRAY + " Р вЂ”Р В°Р В±Р В°Р Р…Р ВµР Р…Р С•: " + ChatColor.WHITE + B1GuardPlugin.getInstance().getBanManager().getAllBans().size());
        sender.sendMessage(ChatColor.DARK_GRAY + "РІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓРІвЂќРѓ");
    }

    private void handleGui(CommandSender sender) {
        if (sender instanceof Player) {
            B1GuardGui.openGui((Player) sender);
        } else {
            sender.sendMessage(ChatColor.RED + "Р СћР С•Р В»РЎРЉР С”Р С• Р Т‘Р В»РЎРЏ Р С‘Р С–РЎР‚Р С•Р С”Р С•Р Р†!");
        }
    }
}
