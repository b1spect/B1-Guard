package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.B1GuardPlugin;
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

        // Компенсация пинга для больших перемещений
        double maxDeltaXZ = 8.0;
        long ping = playerData.getPlayer().getPing();
        if (ping > 200) {
            maxDeltaXZ = maxDeltaXZ * (1.0 + (ping - 200) / 1000.0);
        }
        if (data.getDeltaXZ() > maxDeltaXZ) {
            return;
        }

        if (!data.isOnGround() && !data.isLastOnGround()) {
            int maxTicksHover = B1GuardPlugin.getInstance().getConfig().getInt("checks.fly.max-ticks-hover", 6);
            int maxTicksAscend = B1GuardPlugin.getInstance().getConfig().getInt("checks.fly.max-ticks-ascend", 10);
            
            // Проверка на ховеринг (зависание в воздухе)
            if (Math.abs(data.getDeltaY()) < 0.005 && data.getTicksInAir() > maxTicksHover) {
                flag("Hover: deltaY=" + String.format("%.5f", data.getDeltaY()) + " ticksAir=" + data.getTicksInAir(), true);
            }
            // Проверка на подъем в воздухе
            else if (data.getDeltaY() > 0.005 && data.getTicksInAir() > maxTicksAscend) {
                flag("Ascend: deltaY=" + String.format("%.5f", data.getDeltaY()) + " ticksAir=" + data.getTicksInAir(), true);
            }
        }
    }
}
