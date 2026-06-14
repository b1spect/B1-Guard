package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class StepA extends Check {

    public StepA(PlayerData playerData) {
        super(playerData, "Step", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (playerData.getPlayer().getAllowFlight() || playerData.getPlayer().isGliding() || playerData.isInLiquid()) {
            return;
        }

        if (playerData.getVelocityProcessor().getTicksSinceVelocity() < 20) {
        }

        if (data.getDeltaY() > 0.6 && data.isOnGround() && data.isLastOnGround()) {
            flag("Instant step up (deltaY=" + String.format("%.2f", data.getDeltaY()) + ")", true);
        }
        
        if (!data.isOnGround() && data.getDeltaY() > 0.005 && data.getDeltaY() < 0.3) {
            if (data.getTicksInAir() > 15 && playerData.isSolidBelow() == false) {
                org.bukkit.Material atFeet = playerData.getPlayer().getLocation().getBlock().getType();
                if (atFeet != org.bukkit.Material.LADDER && atFeet != org.bukkit.Material.VINE 
                    && atFeet != org.bukkit.Material.SCAFFOLDING && atFeet != org.bukkit.Material.WATER
                    && atFeet != org.bukkit.Material.LAVA) {
                    flag("Spider climbing (deltaY=" + String.format("%.2f", data.getDeltaY()) + ")", true);
                }
            }
        }
    }
}
