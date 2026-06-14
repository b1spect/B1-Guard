package me.b1spect.b1guard.checks.movement;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.CheckType;
import me.b1spect.b1guard.data.PlayerData;

public class TimerA extends Check {
    private long lastTime = 0;
    private int packetCount = 0;

    public TimerA(PlayerData playerData) {
        super(playerData, "Timer", CheckType.MOVEMENT);
    }

    @Override
    public void handleMovement(me.b1spect.b1guard.processors.MovementProcessor data) {
        long now = System.currentTimeMillis();
        
        if (lastTime == 0) {
            lastTime = now;
            return;
        }
        
        packetCount++;
        
        if (now - lastTime >= 3000) {
            if (packetCount > 75) {
                flag("Р РЋР В»Р С‘РЎв‚¬Р С”Р С•Р С Р СР Р…Р С•Р С–Р С• Р С—Р В°Р С”Р ВµРЎвЂљР С•Р Р†: " + packetCount + "/3sec", true);
            }
            packetCount = 0;
            lastTime = now;
        }
    }
}
