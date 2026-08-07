package me.b1spect.b1guard;

import org.bukkit.plugin.java.JavaPlugin;
import me.b1spect.b1guard.data.PlayerDataManager;
import me.b1spect.b1guard.listeners.PlayerListener;
import me.b1spect.b1guard.packet.PacketManager;
import me.b1spect.b1guard.utils.BanManager;
import me.b1spect.b1guard.commands.B1GuardCommand;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.UUID;

public class B1GuardPlugin extends JavaPlugin {

    private static B1GuardPlugin instance;
    private PlayerDataManager playerDataManager;
    private PacketManager packetManager;
    private BanManager banManager;
    
    private final Map<UUID, Long> alertCooldowns = new ConcurrentHashMap<>();
    private boolean debugMode = false;
    private long enableTime;

    @Override
    public void onEnable() {
        instance = this;
        enableTime = System.currentTimeMillis();
        
        saveDefaultConfig();
        debugMode = getConfig().getBoolean("general.debug-mode", false);

        this.banManager = new BanManager(this);
        this.playerDataManager = new PlayerDataManager();

        if (getServer().getPluginManager().getPlugin("ProtocolLib") == null) {
            getLogger().severe("ProtocolLib is required but not found! Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        
        this.packetManager = new PacketManager(this);

        startBackgroundTasks();
        registerListeners();
        registerCommands();

        getLogger().info("B1-Guard v2.0 initialized successfully.");
        getLogger().info("Loaded " + playerDataManager.getLoadedChecks() + " detection modules.");
        if (debugMode) {
            getLogger().warning("DEBUG MODE ENABLED - Expect verbose logging");
        }
    }

    private void startBackgroundTasks() {
        getServer().getScheduler().runTaskTimerAsynchronously(this, () -> {
            for (org.bukkit.entity.Player p : getServer().getOnlinePlayers()) {
                me.b1spect.b1guard.data.PlayerData data = playerDataManager.getPlayerData(p);
                if (data == null) continue;
                
                data.incrementTicksSinceJoin();
                updatePlayerContext(data, p);
                
                if (getConfig().getBoolean("performance.profile-performance", false)) {
                    profilePlayer(data);
                }
            }
        }, 1L, 1L);
    }

    private void updatePlayerContext(me.b1spect.b1guard.data.PlayerData data, org.bukkit.entity.Player p) {
        org.bukkit.Location loc = p.getLocation();
        org.bukkit.block.Block block = loc.getBlock();
        
        boolean inLiquid = block.isLiquid() || block.getRelative(org.bukkit.block.BlockFace.DOWN).isLiquid();
        data.setInLiquid(inLiquid);
        data.setLiquidAt(block.isLiquid());
        data.setLiquidBelow(block.getRelative(org.bukkit.block.BlockFace.DOWN).isLiquid());
        
        boolean onSolid = isOnSolidGround(loc);
        data.setSolidBelow(onSolid);
    }

    private boolean isOnSolidGround(org.bukkit.Location loc) {
        double[] offsets = {-0.3, 0.0, 0.3};
        for (double dx : offsets) {
            for (double dz : offsets) {
                org.bukkit.Material type = loc.clone().add(dx, -0.5, dz).getBlock().getType();
                if (type.isSolid()) return true;
            }
        }
        
        org.bukkit.Material atFeet = loc.getBlock().getType();
        return atFeet == org.bukkit.Material.LADDER || atFeet == org.bukkit.Material.VINE
                || atFeet == org.bukkit.Material.TWISTING_VINES || atFeet == org.bukkit.Material.WEEPING_VINES
                || atFeet == org.bukkit.Material.SCAFFOLDING || atFeet == org.bukkit.Material.COBWEB;
    }

    private void profilePlayer(me.b1spect.b1guard.data.PlayerData data) {
        // Performance profiling placeholder
        long startTime = System.nanoTime();
        data.getChecks().forEach(check -> check.getName().length());
        long elapsed = System.nanoTime() - startTime;
        if (elapsed > 100000) {
            getLogger().warning("High CPU usage detected for " + data.getPlayer().getName() + ": " + (elapsed / 1000000.0) + "ms");
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new me.b1spect.b1guard.commands.B1GuardGui(), this);
    }

    private void registerCommands() {
        B1GuardCommand cmd = new B1GuardCommand();
        getCommand("b1guard").setExecutor(cmd);
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.clearAll();
        }
        getLogger().info("B1-Guard disabled. Thanks for playing fair!");
    }

    public static B1GuardPlugin getInstance() { return instance; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public BanManager getBanManager() { return banManager; }
    public boolean isDebugMode() { return debugMode; }
    public long getEnableTime() { return enableTime; }
    
    public boolean canSendAlert(UUID playerUuid) {
        Long lastAlert = alertCooldowns.get(playerUuid);
        if (lastAlert == null || System.currentTimeMillis() - lastAlert > 3000) {
            alertCooldowns.put(playerUuid, System.currentTimeMillis());
            return true;
        }
        return false;
    }
}
