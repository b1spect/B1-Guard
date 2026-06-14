package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class NoSlowA extends Check {

    private int buffer = 0;

    public NoSlowA(PlayerData playerData) {
        super(playerData, "NoSlow", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (playerData.getPlayer().isHandRaised()) {
            
            double speedX = data.getDeltaX();
            double speedZ = data.getDeltaZ();
            double speed = Math.sqrt(speedX * speedX + speedZ * speedZ);

            if (speed > 0.16 && data.isOnGround()) {
                buffer++;
                if (buffer > 3) {
                    flag("Using item while running (speed=" + String.format("%.2f", speed) + ")", true);
                }
            } else {
                buffer = Math.max(0, buffer - 1);
            }
        } else {
            buffer = 0;
        }
    }
}
