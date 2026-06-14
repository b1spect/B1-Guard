package me.b1spect.b1guard.checks.combat;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class AutoClickerA extends Check {
    public AutoClickerA(PlayerData playerData) {
        super(playerData, "AutoClicker", CheckType.COMBAT);
    }
    
    public void flagCPS(int cps) {
        flag("CPS: " + cps + " (Max: 23)", false); 
    }
}
