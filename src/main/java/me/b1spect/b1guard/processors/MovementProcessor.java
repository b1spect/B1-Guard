package me.b1spect.b1guard.processors;

import me.b1spect.b1guard.checks.Check;
import me.b1spect.b1guard.data.PlayerData;

public class MovementProcessor {

    private final PlayerData data;

    private double x, y, z;
    private double lastX, lastY, lastZ;
    private double deltaX, deltaY, deltaZ, deltaXZ;
    private float pitch, yaw, lastPitch, lastYaw;
    private boolean onGround, lastOnGround;
    private int ticksInAir, ticksOnGround;
    private int totalTicks = 0;

    public MovementProcessor(PlayerData data) {
        this.data = data;
    }

    public void handle(double x, double y, double z, float yaw, float pitch, boolean onGround, boolean isPos, boolean isLook) {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.lastYaw = this.yaw;
        this.lastPitch = this.pitch;
        this.lastOnGround = this.onGround;

        if (isPos) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
        if (isLook) {
            this.yaw = yaw;
            this.pitch = pitch;
        }
        this.onGround = onGround;

        if (isPos) {
            this.deltaX = this.x - this.lastX;
            this.deltaY = this.y - this.lastY;
            this.deltaZ = this.z - this.lastZ;
            this.deltaXZ = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        } else {
            this.deltaX = 0;
            this.deltaY = 0;
            this.deltaZ = 0;
            this.deltaXZ = 0;
        }

        if (this.onGround) {
            this.ticksOnGround++;
            this.ticksInAir = 0;
        } else {
            this.ticksInAir++;
            this.ticksOnGround = 0;
        }

        this.totalTicks++;

        if (this.deltaXZ > 10.0 || Math.abs(this.deltaY) > 10.0) {
            this.totalTicks = 0;
        }

        if (this.totalTicks < 40) return;

        for (Check check : data.getChecks()) {
            if (check.getType() == me.b1spect.b1guard.checks.CheckType.MOVEMENT
                || check.getType() == me.b1spect.b1guard.checks.CheckType.COMBAT) {
                check.handleMovement(this);
            }
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getZ() { return z; }
    public double getLastX() { return lastX; }
    public double getLastY() { return lastY; }
    public double getLastZ() { return lastZ; }
    public double getDeltaX() { return deltaX; }
    public double getDeltaY() { return deltaY; }
    public double getDeltaZ() { return deltaZ; }
    public double getDeltaXZ() { return deltaXZ; }
    public float getPitch() { return pitch; }
    public float getYaw() { return yaw; }
    public float getLastPitch() { return lastPitch; }
    public float getLastYaw() { return lastYaw; }
    public boolean isOnGround() { return onGround; }
    public boolean isLastOnGround() { return lastOnGround; }
    public int getTicksInAir() { return ticksInAir; }
    public int getTicksOnGround() { return ticksOnGround; }
    public int getTotalTicks() { return totalTicks; }
}
