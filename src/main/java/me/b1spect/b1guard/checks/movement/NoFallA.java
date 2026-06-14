package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class NoFallA extends Check {

    public NoFallA(PlayerData playerData) {
        super(playerData, "NoFall", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (data.isOnGround() && data.getDeltaY() < -1.5) {
            flag("Spoofed Ground (deltaY=" + String.format("%.2f", data.getDeltaY()) + ")", true);
        }
    }
}
