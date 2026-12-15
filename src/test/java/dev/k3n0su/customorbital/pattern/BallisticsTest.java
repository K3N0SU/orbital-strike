package dev.k3n0su.customorbital.pattern;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BallisticsTest {

    private static double distanceAfter(int ticks, double speed) {
        double velocity = speed;
        double fallen = 0;
        for (int i = 0; i < ticks; i++) {
            velocity = (velocity + Ballistics.GRAVITY) * Ballistics.DRAG;
            fallen += velocity;
        }
        return fallen;
    }

    @Test
    void zeroDistanceTakesNoTicks() {
        assertEquals(0, Ballistics.fallTicks(0, 1.0));
    }

    @Test
    void resultIsTheFirstTickThatCoversTheDistance() {
        for (double distance : new double[]{1, 13, 50, 60, 140}) {
            for (double speed : new double[]{0.0, 0.4, 0.8, 1.0, 2.5}) {
                int ticks = Ballistics.fallTicks(distance, speed);
                assertTrue(distanceAfter(ticks, speed) >= distance, distance + "@" + speed);
                assertTrue(distanceAfter(ticks - 1, speed) < distance, distance + "@" + speed);
            }
        }
    }

    @Test
    void flatTwentyTickFuseWouldAirburstFromFiftyBlocks() {
        assertTrue(distanceAfter(20, 0.0) < 15);
        assertTrue(Ballistics.fallTicks(50, 0.0) > 20);
    }

    @Test
    void fasterLaunchNeverTakesLonger() {
        int previous = Integer.MAX_VALUE;
        for (double speed = 0; speed <= 3.0; speed += 0.25) {
            int ticks = Ballistics.fallTicks(60, speed);
            assertTrue(ticks <= previous);
            previous = ticks;
        }
    }

    @Test
    void negativeSpeedIsTreatedAsAStandingDrop() {
        assertEquals(Ballistics.fallTicks(40, 0.0), Ballistics.fallTicks(40, -3.0));
    }

    @Test
    void absurdDistanceIsCapped() {
        assertEquals(Ballistics.MAX_TICKS, Ballistics.fallTicks(1.0e9, 0.0));
    }
}
