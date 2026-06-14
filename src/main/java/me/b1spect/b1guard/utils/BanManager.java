package me.b1spect.b1guard.utils;

import me.b1spect.b1guard.B1GuardPlugin;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class BanManager {

    private final File banFile;
    private final Map<String, BanEntry> bans = new HashMap<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public BanManager(B1GuardPlugin plugin) {
        this.banFile = new File(plugin.getDataFolder(), "bans.yml");
        loadBans();
    }

    public void ban(String playerName, String uuid, String reason, int durationMinutes) {
        long expiry = durationMinutes <= 0 ? -1 : System.currentTimeMillis() + (durationMinutes * 60000L);
        BanEntry entry = new BanEntry(playerName, uuid, reason, expiry);
        bans.put(uuid, entry);
        saveBans();

        org.bukkit.entity.Player p = org.bukkit.Bukkit.getPlayer(UUID.fromString(uuid));
        if (p != null) {
            String msg = B1GuardPlugin.getInstance().getConfig().getString("messages.ban-message",
                    "&cB1-Guard Р’В» Р вЂ™РЎвЂ№ Р В·Р В°Р В±Р В»Р С•Р С”Р С‘РЎР‚Р С•Р Р†Р В°Р Р…РЎвЂ№.\n\n&fР СџРЎР‚Р С‘РЎвЂЎР С‘Р Р…Р В°: &7%check%\n&fР вЂ™РЎР‚Р ВµР СРЎРЏ: &7%duration%");
            String duration = durationMinutes <= 0 ? "Р СњР В°Р Р†РЎРѓР ВµР С–Р Т‘Р В°" : durationMinutes + " Р СР С‘Р Р….";
            msg = msg.replace("%check%", reason).replace("%duration%", duration);
            msg = org.bukkit.ChatColor.translateAlternateColorCodes('&', msg);
            final String finalMsg = msg;
            org.bukkit.Bukkit.getScheduler().runTask(B1GuardPlugin.getInstance(), () -> p.kickPlayer(finalMsg));
        }
    }

    public boolean isBanned(String uuid) {
        BanEntry entry = bans.get(uuid);
        if (entry == null) return false;

        if (entry.expiry != -1 && System.currentTimeMillis() > entry.expiry) {
            bans.remove(uuid);
            saveBans();
            return false;
        }
        return true;
    }

    public BanEntry getBan(String uuid) {
        return bans.get(uuid);
    }

    public void unban(String uuid) {
        bans.remove(uuid);
        saveBans();
    }

    public Collection<BanEntry> getAllBans() {
        return bans.values();
    }

    private void loadBans() {
        if (!banFile.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(banFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", 4);
                if (parts.length == 4) {
                    String uuid = parts[0];
                    String name = parts[1];
                    long expiry = Long.parseLong(parts[2]);
                    String reason = parts[3];
                    bans.put(uuid, new BanEntry(name, uuid, reason, expiry));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveBans() {
        try {
            banFile.getParentFile().mkdirs();
            try (PrintWriter writer = new PrintWriter(new FileWriter(banFile))) {
                for (BanEntry entry : bans.values()) {
                    writer.println(entry.uuid + "|" + entry.playerName + "|" + entry.expiry + "|" + entry.reason);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static class BanEntry {
        public final String playerName;
        public final String uuid;
        public final String reason;
        public final long expiry;

        public BanEntry(String playerName, String uuid, String reason, long expiry) {
            this.playerName = playerName;
            this.uuid = uuid;
            this.reason = reason;
            this.expiry = expiry;
        }
    }
}
