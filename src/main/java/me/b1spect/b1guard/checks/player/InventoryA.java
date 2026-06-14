package me.b1spect.b1guard.checks.player;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;
import org.bukkit.event.inventory.InventoryClickEvent;

public class InventoryA extends Check {

    private long lastClickTime = 0;
    private int fastClicks = 0;

    public InventoryA(PlayerData playerData) {
        super(playerData, "Inventory", CheckType.PLAYER);
    }

    @Override
    public void handleInventoryClick(InventoryClickEvent event) {
        long now = System.currentTimeMillis();
        long diff = now - lastClickTime;

        if (diff < 40) {
            fastClicks++;
            if (fastClicks > 3) {
                flag("AutoArmor / ChestStealer (diff=" + diff + "ms)", true);
                fastClicks = 0;
            }
        } else {
            if (diff > 200) {
                fastClicks = Math.max(0, fastClicks - 1);
            }
        }
        
        lastClickTime = now;
    }
}
