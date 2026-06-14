package me.b1spect.b1guard.checks.world;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.GameMode;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.potion.PotionEffectType;

public class NukerA extends Check {

    private long lastDamageTime = 0;

    public NukerA(PlayerData playerData) {
        super(playerData, "Nuker", CheckType.WORLD);
    }

    @Override
    public void handleBlockDamage(BlockDamageEvent event) {
        lastDamageTime = System.currentTimeMillis();
    }

    @Override
    public void handleBlockBreak(BlockBreakEvent event) {
        if (playerData.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        if (event.getBlock().getType().getHardness() == 0.0f) return;

        long now = System.currentTimeMillis();
        long diff = now - lastDamageTime;

        boolean hasHaste = playerData.getPlayer().hasPotionEffect(PotionEffectType.FAST_DIGGING);
        
        if (diff < 30 && !hasHaste) {
            flag("FastBreak/Nuker (time=" + diff + "ms)", true);
        }
    }
}
