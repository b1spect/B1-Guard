package me.b1spect.b1guard.data;

import org.bukkit.entity.Player;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDataManager {

    private final Map<UUID, PlayerData> playerDataMap = new ConcurrentHashMap<>();
    private int totalChecksLoaded = 0;

    public void addPlayer(Player player) {
        PlayerData data = new PlayerData(player);
        playerDataMap.put(player.getUniqueId(), data);
        if (totalChecksLoaded == 0 && data.getChecks() != null) {
            totalChecksLoaded = data.getChecks().size();
        }
    }

    public void removePlayer(Player player) {
        playerDataMap.remove(player.getUniqueId());
    }

    public PlayerData getPlayerData(Player player) {
        return playerDataMap.get(player.getUniqueId());
    }
    
    public int getLoadedChecks() {
        return totalChecksLoaded > 0 ? totalChecksLoaded : 20;
    }
    
    public void clearAll() {
        playerDataMap.clear();
    }
}
