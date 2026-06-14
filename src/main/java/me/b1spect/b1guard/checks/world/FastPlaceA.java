package me.b1spect.b1guard.checks.world;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.block.BlockPlaceEvent;

public class FastPlaceA extends Check {

    private long lastTime = 0;
    private int blockCount = 0;

    public FastPlaceA(PlayerData playerData) {
        super(playerData, "FastPlace", CheckType.WORLD);
    }

    @Override
    public void handleBlockPlace(BlockPlaceEvent event) {
        long now = System.currentTimeMillis();
        
        if (lastTime == 0) {
            lastTime = now;
            return;
        }

        blockCount++;

        if (now - lastTime >= 1000) {
            if (blockCount > 12) {
                flag("Placed " + blockCount + " blocks/sec", true);
            }
            blockCount = 0;
            lastTime = now;
        }
    }
}
