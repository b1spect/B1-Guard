package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class ElytraFlyA extends Check {

    public ElytraFlyA(PlayerData playerData) {
        super(playerData, "ElytraFly", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (!playerData.getPlayer().isGliding()) {
            return;
        }

        double speedXZ = data.getDeltaXZ();
        double speedY = data.getDeltaY();

        if (speedXZ > 5.0) {
            flag("Abnormal Elytra Speed (XZ=" + String.format("%.2f", speedXZ) + ")", true);
        }

        if (speedY > 1.5) {
            flag("Abnormal Elytra Ascend (Y=" + String.format("%.2f", speedY) + ")", true);
        }
    }
}
