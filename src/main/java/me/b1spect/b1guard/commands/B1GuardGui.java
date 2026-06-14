package me.b1spect.b1guard.commands;

import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class B1GuardGui implements Listener {

    public static void openGui(Player admin) {
        Inventory inv = Bukkit.createInventory(null, 54, ChatColor.DARK_RED + "B1-Guard | Р ВР С–РЎР‚Р С•Р С”Р С‘");
        
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
            if (data == null) continue;

            ItemStack head = new ItemStack(Material.PLAYER_HEAD);
            SkullMeta meta = (SkullMeta) head.getItemMeta();
            meta.setOwningPlayer(p);
            
            int totalVl = 0;
            for (me.b1spect.b1guard.checks.Check check : data.getChecks()) {
                totalVl += check.getViolations();
            }

            meta.setDisplayName(ChatColor.RED + p.getName());
            List<String> lore = new ArrayList<>();
            lore.add(ChatColor.GRAY + "Total Violations: " + ChatColor.RED + totalVl);
            lore.add("");
            lore.add(ChatColor.YELLOW + "Р С™Р В»Р С‘Р С” Р В»Р ВµР Р†Р С•Р в„–: " + ChatColor.WHITE + "Р СћР ВµР В»Р ВµР С—Р С•РЎР‚РЎвЂљ");
            lore.add(ChatColor.YELLOW + "Р С™Р В»Р С‘Р С” Р С—РЎР‚Р В°Р Р†Р С•Р в„–: " + ChatColor.WHITE + "Р вЂ”Р В°Р В±Р В°Р Р…Р С‘РЎвЂљРЎРЉ (60 Р СР С‘Р Р…)");
            lore.add(ChatColor.YELLOW + "Р С™Р С•Р В»Р ВµРЎРѓР С‘Р С”Р С•: " + ChatColor.WHITE + "Р РЋР В±РЎР‚Р С•РЎРѓР С‘РЎвЂљРЎРЉ VL");
            meta.setLore(lore);
            head.setItemMeta(meta);

            inv.addItem(head);
        }
        
        admin.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTitle().equals(ChatColor.DARK_RED + "B1-Guard | Р ВР С–РЎР‚Р С•Р С”Р С‘")) {
            event.setCancelled(true);
            if (event.getCurrentItem() == null || event.getCurrentItem().getType() != Material.PLAYER_HEAD) return;
            
            Player admin = (Player) event.getWhoClicked();
            String targetName = ChatColor.stripColor(event.getCurrentItem().getItemMeta().getDisplayName());
            Player target = Bukkit.getPlayerExact(targetName);
            
            if (target == null) {
                admin.sendMessage(ChatColor.RED + "Р ВР С–РЎР‚Р С•Р С” Р С•РЎвЂћРЎвЂћР В»Р В°Р в„–Р Р….");
                return;
            }

            if (event.isLeftClick()) {
                admin.teleport(target);
                admin.sendMessage(ChatColor.GREEN + "Р вЂ™РЎвЂ№ РЎвЂљР ВµР В»Р ВµР С—Р С•РЎР‚РЎвЂљР С‘РЎР‚Р С•Р Р†Р В°Р В»Р С‘РЎРѓРЎРЉ Р С” " + targetName);
            } else if (event.isRightClick()) {
                B1GuardPlugin.getInstance().getBanManager().ban(targetName, target.getUniqueId().toString(), "Admin Ban (GUI)", 60);
                admin.sendMessage(ChatColor.GREEN + targetName + " Р В·Р В°Р В±Р В°Р Р…Р ВµР Р… Р Р…Р В° 60 Р СР С‘Р Р…РЎС“РЎвЂљ.");
                openGui(admin); // Refresh
            } else {
                PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(target);
                if (data != null) {
                    for (me.b1spect.b1guard.checks.Check check : data.getChecks()) {
                        check.resetViolations();
                    }
                    admin.sendMessage(ChatColor.GREEN + "VL Р С‘Р С–РЎР‚Р С•Р С”Р В° " + targetName + " РЎРѓР В±РЎР‚Р С•РЎв‚¬Р ВµР Р…РЎвЂ№.");
                    admin.closeInventory();
                }
            }
        }
    }
}
