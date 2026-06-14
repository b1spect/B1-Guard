package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class JesusA extends Check {

    public JesusA(PlayerData playerData) {
        super(playerData, "Jesus", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (!playerData.isLiquidAt() && playerData.isLiquidBelow()) {
            
            if (data.getDeltaY() == 0.0 && !data.isOnGround()) {
                flag("Walking on water (deltaY=0.0)", true);
            }
            
            if (data.getDeltaY() > 0.0 && !data.isOnGround() && data.getTicksInAir() < 2) {
            }
        }
    }
}
