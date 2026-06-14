package me.b1spect.b1guard.checks;

import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.ChatColor;

public abstract class Check {

    protected final PlayerData playerData;
    private final String name;
    private final CheckType type;
    private int violations = 0;

    public Check(PlayerData playerData, String name, CheckType type) {
        this.playerData = playerData;
        this.name = name;
        this.type = type;
    }

    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor processor) {}
    public void handleAttack(org.bukkit.event.entity.EntityDamageByEntityEvent event) {}
    public void handleBlockPlace(org.bukkit.event.block.BlockPlaceEvent event) {}
    public void handleBlockBreak(org.bukkit.event.block.BlockBreakEvent event) {}
    public void handleBlockDamage(org.bukkit.event.block.BlockDamageEvent event) {}
    public void handleInventoryClick(org.bukkit.event.inventory.InventoryClickEvent event) {}
    public void handleShootBow(org.bukkit.event.entity.EntityShootBowEvent event) {}
    public void handleInventoryToggle(boolean open) {}

    private long lastFlagTime = 0;

    protected void flag(String info, boolean setback) {
        // 1. Bypass
        if (playerData.getPlayer().hasPermission("b1guard.bypass")) return;

        B1GuardPlugin plugin = B1GuardPlugin.getInstance();
        long now = System.currentTimeMillis();

        // 2. VL Decay
        int decaySeconds = plugin.getConfig().getInt("general.vl-decay-seconds", 30);
        if (lastFlagTime != 0 && now - lastFlagTime > decaySeconds * 1000L) {
            int decay = (int) ((now - lastFlagTime) / (decaySeconds * 1000L));
            this.violations = Math.max(0, this.violations - decay);
        }
        this.lastFlagTime = now;

        this.violations++;

        int banThreshold = plugin.getConfig().getInt("ban.threshold", 40);
        if (banThreshold > 0 && this.violations >= banThreshold) {
            int duration = plugin.getConfig().getInt("ban.duration_minutes", 60);
            plugin.getBanManager().ban(
                    playerData.getPlayer().getName(),
                    playerData.getPlayer().getUniqueId().toString(),
                    name, duration
            );
            return;
        }

        int kickThreshold = plugin.getConfig().getInt("general.kick-threshold", 20);
        if (this.violations >= kickThreshold) {
            String kickMsg = plugin.getConfig().getString("messages.kick-message",
                    "&cB1-Guard Р’В» Р вЂ™РЎвЂ№ Р В±РЎвЂ№Р В»Р С‘ Р С•РЎвЂљР С”Р В»РЎР‹РЎвЂЎР ВµР Р…РЎвЂ№.\n\n&fР СџРЎР‚Р С‘РЎвЂЎР С‘Р Р…Р В°: &7%check%");
            kickMsg = kickMsg.replace("%check%", name);
            kickMsg = ChatColor.translateAlternateColorCodes('&', kickMsg);
            final String finalMsg = kickMsg;
            org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> playerData.getPlayer().kickPlayer(finalMsg));
            return;
        }

        if (this.violations == 1 || this.violations % 5 == 0) {
            String alertFormat = plugin.getConfig().getString("messages.alert-format",
                    "&8[&cB1Guard&8] &f%player% &7Р С—РЎР‚Р С•Р Р†Р В°Р В»Р С‘Р В» &c%check% &8[vl:%vl%] &7(%info%)");
            String message = alertFormat
                    .replace("%player%", playerData.getPlayer().getName())
                    .replace("%check%", name)
                    .replace("%vl%", String.valueOf(violations))
                    .replace("%info%", info != null ? info : "");
            message = ChatColor.translateAlternateColorCodes('&', message);

            playerData.getPlayer().getServer().getConsoleSender().sendMessage(message);

            for (org.bukkit.entity.Player p : playerData.getPlayer().getServer().getOnlinePlayers()) {
                if ((p.hasPermission("b1guard.alerts") || p.isOp()) && !p.hasMetadata("B1Guard_alerts_off")) {
                    p.sendMessage(message);
                }
            }
        }

        if (setback) {
            playerData.setCancelMovement(true);
        }
    }

    public String getName() { return name; }
    public CheckType getType() { return type; }
    public int getViolations() { return violations; }
    public void resetViolations() { this.violations = 0; }
}
