package me.b1spect.b1guard.listeners;

import me.b1spect.b1guard.B1GuardPlugin;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;

public class PlayerListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        String uuid = event.getPlayer().getUniqueId().toString();
        if (B1GuardPlugin.getInstance().getBanManager().isBanned(uuid)) {
            me.b1spect.b1guard.utils.BanManager.BanEntry ban = B1GuardPlugin.getInstance().getBanManager().getBan(uuid);
            String msg = org.bukkit.ChatColor.RED + "B1-Guard Р’В» Р вЂ™РЎвЂ№ Р В·Р В°Р В±Р В»Р С•Р С”Р С‘РЎР‚Р С•Р Р†Р В°Р Р…РЎвЂ№.\n\n" +
                    org.bukkit.ChatColor.WHITE + "Р СџРЎР‚Р С‘РЎвЂЎР С‘Р Р…Р В°: " + org.bukkit.ChatColor.GRAY + ban.reason;
            if (ban.expiry != -1) {
                long remaining = (ban.expiry - System.currentTimeMillis()) / 60000;
                msg += "\n" + org.bukkit.ChatColor.WHITE + "Р С›РЎРѓРЎвЂљР В°Р В»Р С•РЎРѓРЎРЉ: " + org.bukkit.ChatColor.GRAY + remaining + " Р СР С‘Р Р….";
            }
            final String finalMsg = msg;
            org.bukkit.Bukkit.getScheduler().runTask(B1GuardPlugin.getInstance(), () -> event.getPlayer().kickPlayer(finalMsg));
            return;
        }
        B1GuardPlugin.getInstance().getPlayerDataManager().addPlayer(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        B1GuardPlugin.getInstance().getPlayerDataManager().removePlayer(event.getPlayer());
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof org.bukkit.entity.Player) {
            org.bukkit.entity.Player p = (org.bukkit.entity.Player) event.getDamager();
            me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
            
            if (data != null) {
                for (Check check : data.getChecks()) {
                    if (check.getType() == CheckType.COMBAT) {
                        check.handleAttack(event);
                    }
                }
                
                if (data.isCancelMovement()) {
                    event.setCancelled(true);
                    data.setCancelMovement(false);
                }
            }
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        org.bukkit.entity.Player p = event.getPlayer();
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
        
        if (data != null) {
            for (Check check : data.getChecks()) {
                if (check.getType() == CheckType.WORLD) {
                    check.handleBlockPlace(event);
                }
            }
            
            if (data.isCancelMovement()) {
                event.setCancelled(true);
                data.setCancelMovement(false);
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        org.bukkit.entity.Player p = event.getPlayer();
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
        if (data != null) {
            for (Check check : data.getChecks()) {
                if (check.getType() == CheckType.WORLD) check.handleBlockBreak(event);
            }
            if (data.isCancelMovement()) {
                event.setCancelled(true);
                data.setCancelMovement(false);
            }
        }
    }

    @EventHandler
    public void onBlockDamage(BlockDamageEvent event) {
        org.bukkit.entity.Player p = event.getPlayer();
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
        if (data != null) {
            for (Check check : data.getChecks()) {
                if (check.getType() == CheckType.WORLD) check.handleBlockDamage(event);
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof org.bukkit.entity.Player) {
            org.bukkit.entity.Player p = (org.bukkit.entity.Player) event.getWhoClicked();
            me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(p);
            if (data != null) {
                for (Check check : data.getChecks()) {
                    if (check.getType() == CheckType.PLAYER) check.handleInventoryClick(event);
                }
                if (data.isCancelMovement()) {
                    event.setCancelled(true);
                    data.setCancelMovement(false);
                }
            }
        }
    }

    @EventHandler
    public void onInventoryOpen(org.bukkit.event.inventory.InventoryOpenEvent event) {
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData((org.bukkit.entity.Player) event.getPlayer());
        if (data != null) data.setInventoryOpen(true);
    }

    @EventHandler
    public void onInventoryClose(org.bukkit.event.inventory.InventoryCloseEvent event) {
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData((org.bukkit.entity.Player) event.getPlayer());
        if (data != null) data.setInventoryOpen(false);
    }

    @EventHandler
    public void onInteract(org.bukkit.event.player.PlayerInteractEvent event) {
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(event.getPlayer());
        if (data != null && event.getItem() != null && event.getItem().getType() == org.bukkit.Material.BOW) {
            if (event.getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_AIR || event.getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK) {
                data.setBowPullStart(System.currentTimeMillis());
            }
        }
    }

    @EventHandler
    public void onShootBow(org.bukkit.event.entity.EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof org.bukkit.entity.Player)) return;
        me.b1spect.b1guard.data.PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData((org.bukkit.entity.Player) event.getEntity());
        if (data != null) {
            for (Check check : data.getChecks()) check.handleShootBow(event);
        }
    }
}
