package dev.k3n0su.customorbital.pattern;

import java.util.ArrayList;
import java.util.List;

public final class Patterns {

    public static final int NUKE_TICKS_PER_RING = 4;
    public static final int NUKE_SHOCKWAVE_PERIOD = 3;
    public static final double NUKE_SHOCKWAVE_STEP = 4.0;

    private Patterns() {
    }

    public static Offset ring(double radius, int index, int count) {
        double angle = 2 * Math.PI * index / Math.max(1, count);
        return new Offset(Math.cos(angle) * radius, Math.sin(angle) * radius);
    }

    public static Offset disk(double radius, double u, double v) {
        double r = radius * Math.sqrt(u);
        double angle = v * 2 * Math.PI;
        return new Offset(Math.cos(angle) * r, Math.sin(angle) * r);
    }

    public static int pointsOnRing(double radius, double perBlock, int minimum) {
        return Math.max(minimum, (int) (radius * perBlock));
    }

    public static int ringCount(double radius, double step) {
        return (int) (radius / step);
    }

    public static Offset helix(int step, int arm, int arms, double degreesPerStep, double radius) {
        double angle = Math.toRadians(step * degreesPerStep) + 2 * Math.PI * arm / Math.max(1, arms);
        return new Offset(Math.cos(angle) * radius, Math.sin(angle) * radius);
    }

    public static int nukeShellsInRing(int perRing, int ring) {
        return Math.max(perRing, perRing * Math.max(1, ring));
    }

    public static int nukeShockwaveStart(int rings, int height, double dropSpeed, int jitter) {
        return rings * NUKE_TICKS_PER_RING + Ballistics.fallTicks(height, dropSpeed) + jitter + 15;
    }

    public static double nukeShockwaveRadius(int rings, double spacing, int wave) {
        return rings * spacing + wave * NUKE_SHOCKWAVE_STEP;
    }

    public static List<Bolt> lightningSpiral(int bolts, double radius, double degreesPerBolt,
                                             int startPeriod, int endPeriod) {
        List<Bolt> result = new ArrayList<>(Math.max(0, bolts));
        int tick = 0;
        for (int i = 0; i < bolts; i++) {
            double progress = (double) i / Math.max(1, bolts - 1);
            double boltRadius = radius * (1.0 - progress);
            double angle = Math.toRadians(i * degreesPerBolt);
            result.add(new Bolt(tick, Math.cos(angle) * boltRadius, Math.sin(angle) * boltRadius));
            tick += (int) Math.round(startPeriod + (endPeriod - startPeriod) * progress);
        }
        return result;
    }

    public static int[] batchRange(int size, int batches, int batch) {
        int from = (int) ((long) size * (batches - batch - 1) / batches);
        int to = (int) ((long) size * (batches - batch) / batches);
        return new int[]{from, to};
    }

    public record Bolt(int tick, double x, double z) {
    }
}
