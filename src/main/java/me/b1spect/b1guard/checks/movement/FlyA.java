package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import me.b1spect.b1guard.processors.MovementProcessor;

public class FlyA extends Check {

    public FlyA(PlayerData playerData) {
        super(playerData, "Fly (Type A)", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(MovementProcessor data) {
        if (playerData.getPlayer().getAllowFlight() || playerData.getPlayer().isGliding() 
            || playerData.isInLiquid() || playerData.getPlayer().isInsideVehicle()) {
            return;
        }

        if (playerData.isSolidBelow()) {
            return;
        }

        if (playerData.getVelocityProcessor().getTicksSinceVelocity() < 20) {
            return;
        }

        if (data.getDeltaXZ() > 8.0) {
            return;
        }

        if (!data.isOnGround() && !data.isLastOnGround()) {
            if (Math.abs(data.getDeltaY()) < 0.005 && data.getTicksInAir() > 30) {
                flag("Hover: deltaY=" + String.format("%.5f", data.getDeltaY()) + " ticksAir=" + data.getTicksInAir(), true);
            }
            else if (data.getDeltaY() > 0.005 && data.getTicksInAir() > 30) {
                flag("Ascend: deltaY=" + String.format("%.5f", data.getDeltaY()) + " ticksAir=" + data.getTicksInAir(), true);
            }
        }
    }
}
