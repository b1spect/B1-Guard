package me.b1spect.b1guard.processors;

import me.b1spect.b1guard.data.PlayerData;

public class VelocityProcessor {

    private final PlayerData data;
    
    private double velocityX, velocityY, velocityZ;
    private int ticksSinceVelocity = 1000;

    public VelocityProcessor(PlayerData data) {
        this.data = data;
    }

    /**
     * Р вЂ™РЎвЂ№Р В·РЎвЂ№Р Р†Р В°Р ВµРЎвЂљРЎРѓРЎРЏ Р С”Р С•Р С–Р Т‘Р В° РЎРѓР ВµРЎР‚Р Р†Р ВµРЎР‚ Р С•РЎвЂљР С—РЎР‚Р В°Р Р†Р В»РЎРЏР ВµРЎвЂљ velocity (knockback) Р С‘Р С–РЎР‚Р С•Р С”РЎС“.
     * Р Р€Р С—РЎР‚Р С•РЎвЂ°РЎвЂР Р…Р Р…Р В°РЎРЏ Р Р†Р ВµРЎР‚РЎРѓР С‘РЎРЏ Р В±Р ВµР В· Ping/Pong РІР‚вЂќ Р С—РЎР‚Р С•РЎРѓРЎвЂљР С• Р В·Р В°Р С—Р С•Р СР С‘Р Р…Р В°Р ВµР С РЎвЂћР В°Р С”РЎвЂљ Р С•РЎвЂљР В±РЎР‚Р В°РЎРѓРЎвЂ№Р Р†Р В°Р Р…Р С‘РЎРЏ.
     */
    public void handleServerVelocity(double x, double y, double z) {
        this.velocityX = x;
        this.velocityY = y;
        this.velocityZ = z;
        this.ticksSinceVelocity = 0;
    }

    public void onTick() {
        this.ticksSinceVelocity++;
    }

    public double getVelocityX() { return velocityX; }
    public double getVelocityY() { return velocityY; }
    public double getVelocityZ() { return velocityZ; }
    public int getTicksSinceVelocity() { return ticksSinceVelocity; }
}
