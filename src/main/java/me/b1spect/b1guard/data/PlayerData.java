package me.b1spect.b1guard.data;

import org.bukkit.entity.Player;
import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.checks.movement.FlyA;
import me.b1spect.b1guard.checks.movement.SpeedA;
import me.b1spect.b1guard.checks.movement.TimerA;
import me.b1spect.b1guard.processors.MovementProcessor;

import java.util.ArrayList;
import java.util.List;

public class PlayerData {

    private final Player player;
    private final List<Check> checks = new ArrayList<>();
    
    private final MovementProcessor movementProcessor;
    private final me.b1spect.b1guard.processors.VelocityProcessor velocityProcessor;
    
    private boolean cancelMovement = false;
    private boolean inLiquid = false;
    private boolean liquidAt = false;
    private boolean liquidBelow = false;
    
    private int clicks = 0;
    private long lastClickCheck = 0;
    private long lastSnapTime = 0;
    private boolean solidBelow = true;
    
    // Время присоединения игрока для grace period
    private final long joinTime = System.currentTimeMillis();
    private int ticksSinceJoin = 0;

    public PlayerData(Player player) {
        this.player = player;
        this.movementProcessor = new MovementProcessor(this);
        this.velocityProcessor = new me.b1spect.b1guard.processors.VelocityProcessor(this);
        registerChecks();
    }

    private void registerChecks() {
        checks.add(new FlyA(this));
        checks.add(new SpeedA(this));
        checks.add(new TimerA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.NoFallA(this));
        checks.add(new me.b1spect.b1guard.checks.combat.KillAuraA(this));
        checks.add(new me.b1spect.b1guard.checks.world.ScaffoldA(this));
        checks.add(new me.b1spect.b1guard.checks.combat.AutoClickerA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.JesusA(this));
        checks.add(new me.b1spect.b1guard.checks.player.InventoryA(this));
        checks.add(new me.b1spect.b1guard.checks.world.NukerA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.NoSlowA(this));
        checks.add(new me.b1spect.b1guard.checks.combat.AimbotA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.VelocityA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.BadPacketsA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.StepA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.InventoryMoveA(this));
        checks.add(new me.b1spect.b1guard.checks.combat.FastBowA(this));
        checks.add(new me.b1spect.b1guard.checks.movement.ElytraFlyA(this));
        checks.add(new me.b1spect.b1guard.checks.world.FastPlaceA(this));
        checks.add(new me.b1spect.b1guard.checks.world.MiningProfilerA(this));
    }

    public Player getPlayer() {
        return player;
    }

    public List<Check> getChecks() {
        return checks;
    }

    public MovementProcessor getMovementProcessor() {
        return movementProcessor;
    }

    public me.b1spect.b1guard.processors.VelocityProcessor getVelocityProcessor() {
        return velocityProcessor;
    }

    public boolean isCancelMovement() {
        return cancelMovement;
    }

    public void setCancelMovement(boolean cancelMovement) {
        this.cancelMovement = cancelMovement;
    }

    public boolean isInLiquid() { return inLiquid; }
    public void setInLiquid(boolean inLiquid) { this.inLiquid = inLiquid; }
    
    public boolean isLiquidAt() { return liquidAt; }
    public void setLiquidAt(boolean liquidAt) { this.liquidAt = liquidAt; }
    
    public boolean isLiquidBelow() { return liquidBelow; }
    public void setLiquidBelow(boolean liquidBelow) { this.liquidBelow = liquidBelow; }

    public boolean isSolidBelow() { return solidBelow; }
    public void setSolidBelow(boolean solidBelow) { this.solidBelow = solidBelow; }

    public void addClick() {
        clicks++;
        long now = System.currentTimeMillis();
        if (lastClickCheck == 0) lastClickCheck = now;
        
        if (now - lastClickCheck >= 1000) {
            if (clicks > 0) {
                for (Check check : checks) {
                    if (check.getName().equals("AutoClicker")) {
                        ((me.b1spect.b1guard.checks.combat.AutoClickerA) check).flagCPS(clicks);
                    }
                }
            }
            clicks = 0;
            lastClickCheck = now;
        }
    }

    public long getLastSnapTime() { return lastSnapTime; }
    public void setLastSnapTime(long lastSnapTime) { this.lastSnapTime = lastSnapTime; }

    // Методы для grace period
    public long getJoinTime() { return joinTime; }
    public int getTicksSinceJoin() { return ticksSinceJoin; }
    public void incrementTicksSinceJoin() { this.ticksSinceJoin++; }

    // Inventory & Bow
    private boolean inventoryOpen = false;
    private long bowPullStart = 0;

    public boolean isInventoryOpen() { return inventoryOpen; }
    public void setInventoryOpen(boolean inventoryOpen) { 
        this.inventoryOpen = inventoryOpen; 
        for (Check check : checks) check.handleInventoryToggle(inventoryOpen);
    }

    public long getBowPullStart() { return bowPullStart; }
    public void setBowPullStart(long bowPullStart) { this.bowPullStart = bowPullStart; }
}
