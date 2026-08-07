package me.b1spect.b1guard.checks;

import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.ChatColor;
import java.text.SimpleDateFormat;
import java.util.Date;

public abstract class Check {

    protected final PlayerData playerData;
    private final String name;
    private final CheckType type;
    private double violations = 0;
    private long lastFlagTime = 0;
    private int consecutiveFlags = 0;
    private long lastDecayTime = System.currentTimeMillis();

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

    protected void flag(String info, boolean setback) {
        if (shouldBypass()) return;

        B1GuardPlugin plugin = B1GuardPlugin.getInstance();
        long now = System.currentTimeMillis();

        applyVlDecay(now);
        
        double vlIncrease = calculateVlIncrease(info);
        this.violations += vlIncrease;
        this.consecutiveFlags++;
        this.lastFlagTime = now;

        handleViolation(plugin, info, setback);
    }

    private boolean shouldBypass() {
        if (playerData.getPlayer().hasPermission("b1guard.bypass")) return true;
        if (B1GuardPlugin.getInstance().getConfig().getBoolean("general.ops-bypass", false) 
            && playerData.getPlayer().isOp()) return true;
        
        int graceTicks = B1GuardPlugin.getInstance().getConfig().getInt("general.join-grace-ticks", 60);
        if (playerData.getTicksSinceJoin() < graceTicks) return true;
        
        return false;
    }

    private void applyVlDecay(long now) {
        long decaySeconds = B1GuardPlugin.getInstance().getConfig().getLong("general.vl-decay-seconds", 45);
        double decayRate = B1GuardPlugin.getInstance().getConfig().getDouble("general.vl-decay-rate", 0.8);
        
        long timeSinceDecay = now - lastDecayTime;
        if (timeSinceDecay >= 1000) {
            double secondsPassed = timeSinceDecay / 1000.0;
            double decayAmount = secondsPassed * decayRate;
            this.violations = Math.max(0, this.violations - decayAmount);
            lastDecayTime = now;
        }
    }

    private double calculateVlIncrease(String info) {
        double baseIncrease = 1.0;
        if (info != null && info.toLowerCase().contains("severe")) {
            baseIncrease = 2.0;
        }
        return baseIncrease * getSensitivity();
    }

    private double getSensitivity() {
        String checkKey = name.toLowerCase().replace(" ", "").replace("(typea)", "").replace("typea", "");
        if (checkKey.contains("(")) checkKey = checkKey.substring(0, checkKey.indexOf("("));
        return B1GuardPlugin.getInstance().getConfig().getDouble("checks." + checkKey + ".sensitivity", 0.85);
    }

    private void handleViolation(B1GuardPlugin plugin, String info, boolean setback) {
        int banThreshold = plugin.getConfig().getInt("ban.threshold", 0);
        if (banThreshold > 0 && (int)violations >= banThreshold) {
            executeBan(info);
            return;
        }

        int kickThreshold = plugin.getConfig().getInt("general.kick-threshold", 25);
        if (kickThreshold > 0 && (int)violations >= kickThreshold) {
            executeKick(info);
            return;
        }

        int alertInterval = plugin.getConfig().getInt("general.alert-interval-vl", 5);
        if ((int)violations % alertInterval == 0 || consecutiveFlags >= 3) {
            sendAlert(info);
            consecutiveFlags = 0;
        }

        if (setback && shouldSetback()) {
            performSetback();
        }
    }

    private boolean shouldSetback() {
        String checkKey = name.toLowerCase().replace(" ", "").replace("(typea)", "").replace("typea", "");
        if (checkKey.contains("(")) checkKey = checkKey.substring(0, checkKey.indexOf("("));
        int setbackVl = B1GuardPlugin.getInstance().getConfig().getInt("checks." + checkKey + ".setback-violations", 3);
        return (int)violations >= setbackVl;
    }

    private void executeBan(String info) {
        int duration = B1GuardPlugin.getInstance().getConfig().getInt("ban.duration_minutes", 1440);
        B1GuardPlugin.getInstance().getBanManager().ban(
                playerData.getPlayer().getName(),
                playerData.getPlayer().getUniqueId().toString(),
                name + " (" + info + ")", duration);
        logAction("BAN", info);
    }

    private void executeKick(String info) {
        String kickMsg = B1GuardPlugin.getInstance().getConfig().getString("messages.kick-message",
                "&c&lB1-Guard\n&7You have been kicked for cheating.\n\n&eReason: &7%check%\n&fVL: &7%vl%");
        kickMsg = kickMsg.replace("%check%", name).replace("%vl%", String.valueOf((int)violations));
        kickMsg = ChatColor.translateAlternateColorCodes('&', kickMsg);
        final String finalMsg = kickMsg;
        org.bukkit.Bukkit.getScheduler().runTask(B1GuardPlugin.getInstance(), 
            () -> playerData.getPlayer().kickPlayer(finalMsg));
        logAction("KICK", info);
    }

    private void sendAlert(String info) {
        String alertFormat = B1GuardPlugin.getInstance().getConfig().getString("messages.alert-format",
                "&8[&4&lB1Guard&8] &f%player% &7flagged &c%check% &8[&eVL:%vl%&8] &7(%info%)");
        String message = alertFormat
                .replace("%player%", playerData.getPlayer().getName())
                .replace("%check%", name)
                .replace("%vl%", String.valueOf((int)violations))
                .replace("%info%", info != null ? info : "N/A");
        message = ChatColor.translateAlternateColorCodes('&', message);

        B1GuardPlugin.getInstance().getServer().getConsoleSender().sendMessage(message);
        for (org.bukkit.entity.Player p : B1GuardPlugin.getInstance().getServer().getOnlinePlayers()) {
            if ((p.hasPermission("b1guard.alerts") || p.isOp()) && !p.hasMetadata("B1Guard_alerts_off")) {
                p.sendMessage(message);
            }
        }
        
        if (B1GuardPlugin.getInstance().isDebugMode()) {
            playerData.getPlayer().sendMessage(ChatColor.GRAY + "[DEBUG] " + name + ": " + info);
        }
    }

    private void performSetback() {
        playerData.setCancelMovement(true);
        org.bukkit.Bukkit.getScheduler().runTask(B1GuardPlugin.getInstance(), () -> {
            org.bukkit.Location loc = playerData.getPlayer().getLocation();
            org.bukkit.World world = loc.getWorld();
            if (world == null) return;
            
            double x = playerData.getMovementProcessor().getLastX();
            double y = playerData.getMovementProcessor().getLastY();
            double z = playerData.getMovementProcessor().getLastZ();
            
            org.bukkit.Location setbackLoc = new org.bukkit.Location(world, x, y, z);
            playerData.getPlayer().teleport(setbackLoc);
        });
    }

    private void logAction(String action, String info) {
        if (!B1GuardPlugin.getInstance().getConfig().getBoolean("logging.enabled", true)) return;
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String timestamp = sdf.format(new Date());
        String format = B1GuardPlugin.getInstance().getConfig().getString("logging.action-format",
                "[%timestamp%] ACTION: %action% on %player% | Reason: %reason%");
        
        String logMsg = format.replace("%timestamp%", timestamp)
                             .replace("%action%", action)
                             .replace("%player%", playerData.getPlayer().getName())
                             .replace("%reason%", name + " - " + info);
        
        B1GuardPlugin.getInstance().getLogger().info(logMsg);
    }

    public String getName() { return name; }
    public CheckType getType() { return type; }
    public double getViolations() { return violations; }
    public int getIntViolations() { return (int)violations; }
    public void resetViolations() { this.violations = 0; this.consecutiveFlags = 0; }
    public void setViolations(double violations) { this.violations = violations; }
}
