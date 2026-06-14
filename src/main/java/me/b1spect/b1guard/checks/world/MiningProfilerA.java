package me.b1spect.b1guard.checks.world;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.block.BlockBreakEvent;

public class MiningProfilerA extends Check {

    private int diamondsMined = 0;
    private int ancientDebrisMined = 0;
    private long sessionStart = System.currentTimeMillis();

    public MiningProfilerA(PlayerData playerData) {
        super(playerData, "X-Ray Profiler", CheckType.WORLD);
    }

    @Override
    public void handleBlockBreak(BlockBreakEvent event) {
        String type = event.getBlock().getType().name();
        
        if (type.contains("DIAMOND_ORE")) {
            diamondsMined++;
        } else if (type.equals("ANCIENT_DEBRIS")) {
            ancientDebrisMined++;
        }

        long playedMinutes = (System.currentTimeMillis() - sessionStart) / 60000;
        
        if (playedMinutes > 0 && playedMinutes % 15 == 0) {
            if (diamondsMined > 60) {
                flag("Abnormal Mining Rate: " + diamondsMined + " diamonds in " + playedMinutes + " min", false);
                diamondsMined = 0; 
                sessionStart = System.currentTimeMillis();
            }
        }
    }
}
