package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SpeedA extends Check {

    public SpeedA(PlayerData playerData) {
        super(playerData, "Speed", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        double deltaX = data.getDeltaX();
        double deltaZ = data.getDeltaZ();
        
        double speed = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        double maxSpeed = 0.35;
        
        if (!data.isOnGround() || !data.isLastOnGround()) {
            maxSpeed = 0.65;
        }

        PotionEffect speedEffect = playerData.getPlayer().getPotionEffect(PotionEffectType.SPEED);
        if (speedEffect != null) {
            maxSpeed += (speedEffect.getAmplifier() + 1) * 0.12;
        }

        org.bukkit.Material below = playerData.getPlayer().getLocation().subtract(0, 0.5, 0).getBlock().getType();
        if (below == org.bukkit.Material.SOUL_SAND || below == org.bukkit.Material.SOUL_SOIL) {
            maxSpeed += 0.15;
        }

        if (below == org.bukkit.Material.ICE || below == org.bukkit.Material.PACKED_ICE
                || below == org.bukkit.Material.BLUE_ICE || below == org.bukkit.Material.FROSTED_ICE) {
            maxSpeed += 0.4;
        }
        
        PotionEffect slowEffect = playerData.getPlayer().getPotionEffect(PotionEffectType.SLOW);
        if (slowEffect != null) {
            maxSpeed -= (slowEffect.getAmplifier() + 1) * 0.07;
        }

        if (playerData.isInLiquid()) return;
        
        if (speed > maxSpeed && data.getTicksInAir() < 10) { 
            flag(String.format("speed=%.3f max=%.2f", speed, maxSpeed), true);
        }
    }
}
