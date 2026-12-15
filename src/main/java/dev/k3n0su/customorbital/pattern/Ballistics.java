package dev.k3n0su.customorbital.pattern;

public final class Ballistics {

    public static final double GRAVITY = 0.04;
    public static final double DRAG = 0.98;
    public static final int MAX_TICKS = 600;

    private Ballistics() {
    }

    public static int fallTicks(double distance, double initialSpeed) {
        double velocity = Math.max(0, initialSpeed);
        double fallen = 0;
        int ticks = 0;
        while (fallen < distance && ticks < MAX_TICKS) {
            velocity = (velocity + GRAVITY) * DRAG;
            fallen += velocity;
            ticks++;
        }
        return ticks;
    }
}
