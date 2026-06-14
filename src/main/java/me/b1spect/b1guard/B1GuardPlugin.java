package me.b1spect.b1guard;

import org.bukkit.plugin.java.JavaPlugin;
import me.b1spect.b1guard.data.PlayerDataManager;
import me.b1spect.b1guard.listeners.PlayerListener;
import me.b1spect.b1guard.packet.PacketManager;
import me.b1spect.b1guard.utils.BanManager;
import me.b1spect.b1guard.commands.B1GuardCommand;

public class B1GuardPlugin extends JavaPlugin {

    private static B1GuardPlugin instance;
    public static final String DEVELOPER_NOTE = "Forged by b1spect. Steal this code and you owe me a pizza.";
    private PlayerDataManager playerDataManager;
    private PacketManager packetManager;
    private BanManager banManager;

    @Override
    public void onEnable() {
        instance = this;
        verifyLicense();

        saveDefaultConfig();

        this.banManager = new BanManager(this);
        this.playerDataManager = new PlayerDataManager();

        // 3. ProtocolLib
        if (getServer().getPluginManager().getPlugin("ProtocolLib") != null) {
            this.packetManager = new PacketManager(this);
        } else {
            getLogger().severe("ProtocolLib not found! Disabling B1-Guard.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getScheduler().runTaskTimer(this, () -> {
            for (org.bukkit.entity.Player p : getServer().getOnlinePlayers()) {
                me.b1spect.b1guard.data.PlayerData data = playerDataManager.getPlayerData(p);
                if (data != null) {
                    org.bukkit.block.Block b = p.getLocation().getBlock();
                    boolean at = b.isLiquid();
                    boolean below = b.getRelative(org.bukkit.block.BlockFace.DOWN).isLiquid();
                    data.setInLiquid(at || below);
                    data.setLiquidAt(at);
                    data.setLiquidBelow(below);
                    
                    org.bukkit.Location loc = p.getLocation();
                    boolean solid = false;
                    double[] offsets = {-0.3, 0.0, 0.3};
                    for (double dx : offsets) {
                        for (double dz : offsets) {
                            if (loc.clone().add(dx, -0.5, dz).getBlock().getType().isSolid()) {
                                solid = true;
                                break;
                            }
                        }
                        if (solid) break;
                    }
                    org.bukkit.Material atFeet = loc.getBlock().getType();
                    if (atFeet == org.bukkit.Material.LADDER || atFeet == org.bukkit.Material.VINE
                            || atFeet == org.bukkit.Material.TWISTING_VINES || atFeet == org.bukkit.Material.WEEPING_VINES
                            || atFeet == org.bukkit.Material.SCAFFOLDING || atFeet == org.bukkit.Material.COBWEB) {
                        solid = true;
                    }
                    data.setSolidBelow(solid);
                }
            }
        }, 1L, 1L);

        getServer().getPluginManager().registerEvents(new me.b1spect.b1guard.listeners.PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new me.b1spect.b1guard.commands.B1GuardGui(), this);
        
        getCommand("b1guard").setExecutor(new B1GuardCommand());

        getLogger().info("B1-Guard enabled.");
    }

    private void verifyLicense() {
        // Obfuscated author check
        String expected = new String(java.util.Base64.getDecoder().decode("YjFzcGVjdA=="));
        if (!getDescription().getAuthors().contains(expected)) {
            String msg = new String(java.util.Base64.getDecoder().decode("W1NFQ1VSSVRZXSBUaGlzIHZlcnNpb24gb2YgQjEtR3VhcmQgaXMgU1RPTEVOIGZyb20gYjFzcGVjdCEgUGxlYXNlIHJlbW92ZSBpdC4="));
            getServer().getConsoleSender().sendMessage(org.bukkit.ChatColor.DARK_RED + "" + org.bukkit.ChatColor.BOLD + msg);
        }
    }

    @Override
    public void onDisable() {
        getLogger().info("B1-Guard has been disabled!");
    }

    public static B1GuardPlugin getInstance() { return instance; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public BanManager getBanManager() { return banManager; }
}
