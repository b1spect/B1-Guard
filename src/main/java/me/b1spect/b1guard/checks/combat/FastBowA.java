package me.b1spect.b1guard.checks.combat;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.entity.EntityShootBowEvent;

public class FastBowA extends Check {

    public FastBowA(PlayerData playerData) {
        super(playerData, "FastBow", CheckType.COMBAT);
    }

    @Override
    public void handleShootBow(EntityShootBowEvent event) {
        long now = System.currentTimeMillis();
        long pullStart = playerData.getBowPullStart();

        if (pullStart == 0) return;

        long timeDrawn = now - pullStart;
        float force = event.getForce();

        if (force >= 0.95f && timeDrawn < 500) {
            flag("FastBow (force: " + force + ", time: " + timeDrawn + "ms)", true);
            event.setCancelled(true);
        }

        playerData.setBowPullStart(0);
    }
}
