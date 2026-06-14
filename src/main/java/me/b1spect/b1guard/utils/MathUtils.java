package me.b1spect.b1guard.utils;

import org.bukkit.Location;

public class MathUtils {
    
    public static double getDistance(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        double dz = z1 - z2;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
    
    public static double getDistanceSquared(double x1, double z1, double x2, double z2) {
        double dx = x1 - x2;
        double dz = z1 - z2;
        return dx * dx + dz * dz;
    }

    public static float getAngleDifference(float angle1, float angle2) {
        float difference = Math.abs(angle1 - angle2) % 360.0F;
        if (difference > 180.0F) {
            difference = 360.0F - difference;
        }
        return difference;
    }
}
