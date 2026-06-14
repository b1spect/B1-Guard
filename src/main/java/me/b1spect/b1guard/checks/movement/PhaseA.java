package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;

public class PhaseA extends Check {

    public PhaseA(PlayerData playerData) {
        super(playerData, "Phase", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        if (playerData.getPlayer().getGameMode() == org.bukkit.GameMode.CREATIVE 
            || playerData.getPlayer().getGameMode() == org.bukkit.GameMode.SPECTATOR) {
            return;
        }

        Location loc = playerData.getPlayer().getLocation();
        
        Block feet = loc.getBlock();
        Block head = loc.clone().add(0, 1.5, 0).getBlock();

        if (isFullSolid(feet.getType()) && isFullSolid(head.getType())) {
            flag("Inside block: " + feet.getType().name(), true);
        }
    }

    private boolean isFullSolid(Material mat) {
        return mat.isSolid() && mat.isOccluding();
    }
}
