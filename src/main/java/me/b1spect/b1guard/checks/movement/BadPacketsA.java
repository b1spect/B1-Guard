package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class BadPacketsA extends Check {

    public BadPacketsA(PlayerData playerData) {
        super(playerData, "BadPackets", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        float pitch = playerData.getPlayer().getLocation().getPitch();
        
        if (pitch > 90.1f || pitch < -90.1f) {
            flag("Impossible Pitch (" + pitch + ")", false);
        }

        if (playerData.getPlayer().isDead() && (data.getDeltaX() > 0 || data.getDeltaZ() > 0)) {
            flag("Movement while dead", false);
        }
    }
}
