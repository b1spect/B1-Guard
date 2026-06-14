package me.b1spect.b1guard.checks.combat;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class AimbotA extends Check {

    private float lastDeltaYaw = 0;
    private float lastDeltaPitch = 0;
    private int sameYawCount = 0;

    public AimbotA(PlayerData playerData) {
        super(playerData, "Aimbot", CheckType.COMBAT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        float deltaYaw = Math.abs(data.getYaw() - data.getLastYaw());
        float deltaPitch = Math.abs(data.getPitch() - data.getLastPitch());

        if (deltaYaw > 0.0f && deltaYaw == lastDeltaYaw) {
            sameYawCount++;
            if (sameYawCount > 5) {
                flag("Robotic Aim (Heuristics)", false);
                sameYawCount = 0;
            }
        } else {
            sameYawCount = 0;
        }

        if (deltaYaw > 40.0f && deltaPitch > 20.0f) {
            playerData.setLastSnapTime(System.currentTimeMillis());
        }

        lastDeltaYaw = deltaYaw;
        lastDeltaPitch = deltaPitch;
    }

    @Override
    public void handleAttack(org.bukkit.event.entity.EntityDamageByEntityEvent event) {
        if (System.currentTimeMillis() - playerData.getLastSnapTime() < 50) {
            flag("Aimbot Snap (Attack after 40deg snap)", true);
        }
    }
}
