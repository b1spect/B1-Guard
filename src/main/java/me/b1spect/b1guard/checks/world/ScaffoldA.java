package me.b1spect.b1guard.checks.world;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.block.BlockPlaceEvent;

public class ScaffoldA extends Check {

    public ScaffoldA(PlayerData playerData) {
        super(playerData, "Scaffold", CheckType.WORLD);
    }

    @Override
    public void handleBlockPlace(BlockPlaceEvent event) {
        org.bukkit.Location playerLoc = playerData.getPlayer().getLocation();
        org.bukkit.Location blockLoc = event.getBlockPlaced().getLocation();
        
        double dx = Math.abs(playerLoc.getX() - blockLoc.getX() - 0.5);
        double dz = Math.abs(playerLoc.getZ() - blockLoc.getZ() - 0.5);
        double dy = playerLoc.getY() - blockLoc.getY();
        
        if (dy > 0 && dy < 2.5 && dx < 1.5 && dz < 1.5) {
            double speedX = playerData.getMovementProcessor().getDeltaX();
            double speedZ = playerData.getMovementProcessor().getDeltaZ();
            double speed = Math.sqrt(speedX * speedX + speedZ * speedZ);

            if (!playerData.getPlayer().isSneaking() && speed > 0.45 && playerData.getMovementProcessor().isOnGround()) {
                flag("Bridging without Sneak (speed=" + String.format("%.2f", speed) + ")", true);
            }
            
            float pitch = playerLoc.getPitch();
            if (pitch < 45.0f) {
                flag("Placed block under feet without looking down (Pitch: " + String.format("%.1f", pitch) + ")", true);
            }
        }
    }
}
