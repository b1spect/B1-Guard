package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class VelocityA extends Check {

    private boolean expectingVelocity = false;
    private int ticksSinceExpected = 0;
    private double expectedY = 0;

    public VelocityA(PlayerData playerData) {
        super(playerData, "Velocity", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        me.b1spect.b1guard.processors.VelocityProcessor vp = playerData.getVelocityProcessor();

        if (vp.getTicksSinceVelocity() == 1) {
            expectingVelocity = true;
            ticksSinceExpected = 0;
            expectedY = vp.getVelocityY();
        }

        if (expectingVelocity) {
            ticksSinceExpected++;

            if (ticksSinceExpected <= 20) {
                if (expectedY > 0.35) {
                    if (data.getDeltaY() >= expectedY * 0.15) {
                        expectingVelocity = false;
                    }
                } else {
                }
            } else {
                if (expectedY > 0.35) {
                    org.bukkit.Location loc = playerData.getPlayer().getLocation();
                    org.bukkit.util.Vector dir = loc.getDirection().normalize().multiply(-1);
                    org.bukkit.block.Block behind = loc.clone().add(dir.getX(), 0, dir.getZ()).getBlock();
                    
                    if (!behind.getType().isSolid()) {
                        flag("AntiKB (ignored knockback for 20 ticks)", true);
                    }
                }
                expectingVelocity = false;
            }
        }
    }
}
