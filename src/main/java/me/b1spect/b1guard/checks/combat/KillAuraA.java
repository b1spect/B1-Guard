package me.b1spect.b1guard.checks.combat;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.util.Vector;

public class KillAuraA extends Check {

    public KillAuraA(PlayerData playerData) {
        super(playerData, "KillAura", CheckType.COMBAT);
    }

    @Override
    public void handleAttack(EntityDamageByEntityEvent event) {
        if (playerData.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE) return;

        org.bukkit.Location playerLoc = playerData.getPlayer().getEyeLocation();
        org.bukkit.Location targetLoc = event.getEntity().getLocation().add(0, event.getEntity().getHeight() / 2, 0);
        
        double distance = playerLoc.distance(targetLoc);
        if (distance > 5.5) {
            flag(String.format("Reach: %.2f", distance), true);
        }

        Vector playerDirection = playerLoc.getDirection().normalize();
        Vector directionToTarget = targetLoc.toVector().subtract(playerLoc.toVector()).normalize();
        
        double dot = playerDirection.dot(directionToTarget);
        
        if (dot < 0.1) {
            flag(String.format("FOV dot: %.2f", dot), true);
        }
    }
}
