package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class InventoryMoveA extends Check {

    public InventoryMoveA(PlayerData playerData) {
        super(playerData, "InventoryMove", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (playerData.isInventoryOpen() && data.isOnGround()) {
            
            double speedX = data.getDeltaX();
            double speedZ = data.getDeltaZ();
            double speed = Math.sqrt(speedX * speedX + speedZ * speedZ);

            if (speed > 0.15) {
                flag("Moving while inventory open (speed=" + String.format("%.2f", speed) + ")", true);
            }
        }
    }
}
