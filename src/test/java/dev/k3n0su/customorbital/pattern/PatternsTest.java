package dev.k3n0su.customorbital.pattern;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PatternsTest {

    private static final double EPS = 1.0e-9;

    private static double length(Offset o) {
        return Math.hypot(o.x(), o.z());
    }

    @Test
    void ringPointsSitOnTheRadiusAndAreEvenlySpaced() {
        int count = 12;
        double radius = 8;
        double expectedChord = 2 * radius * Math.sin(Math.PI / count);
        for (int i = 0; i < count; i++) {
            Offset a = Patterns.ring(radius, i, count);
            Offset b = Patterns.ring(radius, (i + 1) % count, count);
            assertEquals(radius, length(a), EPS);
            assertEquals(expectedChord, Math.hypot(a.x() - b.x(), a.z() - b.z()), EPS);
        }
    }

    @Test
    void ringStartsOnPositiveXAndToleratesZeroCount() {
        Offset first = Patterns.ring(5, 0, 7);
        assertEquals(5, first.x(), EPS);
        assertEquals(0, first.z(), EPS);
        assertEquals(5, length(Patterns.ring(5, 0, 0)), EPS);
    }

    @Test
    void diskStaysInsideTheRadius() {
        assertEquals(0, length(Patterns.disk(10, 0, 0.3)), EPS);
        assertEquals(10, length(Patterns.disk(10, 1, 0.3)), EPS);
        for (int i = 0; i <= 20; i++) {
            for (int j = 0; j <= 20; j++) {
                assertTrue(length(Patterns.disk(10, i / 20.0, j / 20.0)) <= 10 + EPS);
            }
        }
    }

    @Test
    void diskIsAreaUniformNotRadiusUniform() {
        assertEquals(5, length(Patterns.disk(10, 0.25, 0)), EPS);
    }

    @Test
    void pointsOnRingScaleWithRadiusAboveTheFloor() {
        assertEquals(8, Patterns.pointsOnRing(1, 3, 8));
        assertEquals(60, Patterns.pointsOnRing(20, 3, 8));
        assertEquals(10, Patterns.pointsOnRing(4, 0.7, 10));
        assertEquals(21, Patterns.pointsOnRing(30.5, 0.7, 10));
    }

    @Test
    void ringCountTruncates() {
        assertEquals(10, Patterns.ringCount(20, 2.0));
        assertEquals(10, Patterns.ringCount(16, 1.5));
        assertEquals(0, Patterns.ringCount(1, 2.0));
    }

    @Test
    void helixArmsAreOppositeAndAdvanceByTheStepAngle() {
        Offset a = Patterns.helix(0, 0, 2, 25, 3.5);
        Offset b = Patterns.helix(0, 1, 2, 25, 3.5);
        assertEquals(-a.x(), b.x(), EPS);
        assertEquals(-a.z(), b.z(), EPS);
        Offset next = Patterns.helix(1, 0, 2, 25, 3.5);
        double turned = Math.atan2(next.z(), next.x()) - Math.atan2(a.z(), a.x());
        assertEquals(Math.toRadians(25), turned, EPS);
        assertEquals(3.5, length(next), EPS);
    }

    @Test
    void nukeOuterRingsGetMoreShells() {
        assertEquals(3, Patterns.nukeShellsInRing(3, 0));
        assertEquals(3, Patterns.nukeShellsInRing(3, 1));
        assertEquals(21, Patterns.nukeShellsInRing(3, 7));
    }

    @Test
    void nukeShockwaveStartsAfterTheLastShellCanLand() {
        int start = Patterns.nukeShockwaveStart(8, 50, 1.0, 20);
        int lastShellLanding = 7 * Patterns.NUKE_TICKS_PER_RING + Ballistics.fallTicks(50, 1.0) + 19;
        assertTrue(start > lastShellLanding);
        assertEquals(32.0, Patterns.nukeShockwaveRadius(8, 4.0, 0), EPS);
        assertEquals(52.0, Patterns.nukeShockwaveRadius(8, 4.0, 5), EPS);
    }

    @Test
    void lightningSpiralClosesInAndAccelerates() {
        List<Patterns.Bolt> bolts = Patterns.lightningSpiral(70, 20, 47, 8, 1);
        assertEquals(70, bolts.size());
        assertEquals(0, bolts.getFirst().tick());
        assertEquals(20, Math.hypot(bolts.getFirst().x(), bolts.getFirst().z()), EPS);
        assertEquals(0, Math.hypot(bolts.getLast().x(), bolts.getLast().z()), EPS);
        int firstGap = bolts.get(1).tick() - bolts.get(0).tick();
        int lastGap = bolts.get(69).tick() - bolts.get(68).tick();
        assertEquals(8, firstGap);
        assertEquals(1, lastGap);
        for (int i = 1; i < bolts.size(); i++) {
            assertTrue(bolts.get(i).tick() > bolts.get(i - 1).tick());
            double r0 = Math.hypot(bolts.get(i - 1).x(), bolts.get(i - 1).z());
            double r1 = Math.hypot(bolts.get(i).x(), bolts.get(i).z());
            assertTrue(r1 < r0);
        }
    }

    @Test
    void lightningSpiralHandlesSingleAndZeroBolts() {
        assertEquals(0, Patterns.lightningSpiral(0, 20, 47, 8, 1).size());
        List<Patterns.Bolt> one = Patterns.lightningSpiral(1, 20, 47, 8, 1);
        assertEquals(1, one.size());
        assertEquals(20, Math.hypot(one.getFirst().x(), one.getFirst().z()), EPS);
    }

    @Test
    void batchesCoverEveryIndexOnceOutsideIn() {
        int size = 1003;
        int batches = 10;
        boolean[] seen = new boolean[size];
        int previousFrom = size;
        for (int batch = 0; batch < batches; batch++) {
            int[] range = Patterns.batchRange(size, batches, batch);
            assertEquals(previousFrom, range[1]);
            previousFrom = range[0];
            for (int i = range[0]; i < range[1]; i++) {
                assertTrue(!seen[i]);
                seen[i] = true;
            }
        }
        assertEquals(0, previousFrom);
        for (boolean b : seen) {
            assertTrue(b);
        }
        assertArrayEquals(new int[]{0, 0}, Patterns.batchRange(0, 4, 2));
    }
}
