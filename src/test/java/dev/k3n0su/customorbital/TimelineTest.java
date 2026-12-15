package dev.k3n0su.customorbital;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimelineTest {

    private static List<Integer> play(Timeline timeline, List<Integer> log) {
        for (int tick = 0; tick <= timeline.lastTick(); tick++) {
            List<Runnable> due = timeline.drain(tick);
            if (due != null) {
                due.forEach(Runnable::run);
            }
        }
        return log;
    }

    @Test
    void emptyTimeline() {
        Timeline timeline = new Timeline();
        assertEquals(-1, timeline.lastTick());
        assertTrue(timeline.isEmpty());
        assertNull(timeline.drain(0));
    }

    @Test
    void actionsRunInTickOrderAndNegativeTicksClampToZero() {
        Timeline timeline = new Timeline();
        List<Integer> log = new ArrayList<>();
        timeline.at(5, () -> log.add(5));
        timeline.at(-3, () -> log.add(0));
        timeline.at(2, () -> log.add(2));
        assertEquals(5, timeline.lastTick());
        assertEquals(List.of(0, 2, 5), play(timeline, log));
        assertTrue(timeline.isEmpty());
    }

    @Test
    void repeatPassesIndicesAtTheRightTicks() {
        Timeline timeline = new Timeline();
        List<Integer> log = new ArrayList<>();
        timeline.repeat(10, 4, 3, i -> log.add(i));
        assertEquals(19, timeline.lastTick());
        assertEquals(List.of(0), timeline.drain(10).stream().map(r -> { r.run(); return log.getLast(); }).toList());
        assertNull(timeline.drain(11));
        assertEquals(1, timeline.drain(13).size());
    }

    @Test
    void everyIsInclusiveAndPeriodIsAtLeastOne() {
        Timeline timeline = new Timeline();
        List<Integer> log = new ArrayList<>();
        timeline.every(0, 6, 2, log::add);
        assertEquals(6, timeline.lastTick());
        assertEquals(List.of(0, 1, 2, 3), play(timeline, log));

        Timeline zeroPeriod = new Timeline();
        List<Integer> log2 = new ArrayList<>();
        zeroPeriod.repeat(0, 3, 0, log2::add);
        assertEquals(2, zeroPeriod.lastTick());
        assertEquals(List.of(0, 1, 2), play(zeroPeriod, log2));
    }

    @Test
    void schedulingStopsAtTheActionCeiling() {
        Timeline timeline = new Timeline();
        int[] ran = {0};
        timeline.repeat(0, Timeline.MAX_ACTIONS + 500, 1, i -> ran[0]++);
        assertEquals(Timeline.MAX_ACTIONS - 1, timeline.lastTick());
        play(timeline, new ArrayList<>());
        assertEquals(Timeline.MAX_ACTIONS, ran[0]);
    }

    @Test
    void hugeCountsStopAtTheCeilingInsteadOfLooping() {
        Timeline repeat = new Timeline();
        repeat.repeat(0, Integer.MAX_VALUE, 1, i -> { });
        assertTrue(repeat.isFull());
        assertEquals(Timeline.MAX_ACTIONS - 1, repeat.lastTick());

        Timeline every = new Timeline();
        every.every(Integer.MAX_VALUE - 10, Integer.MAX_VALUE, 4, i -> { });
        assertEquals(Integer.MAX_VALUE - 2, every.lastTick());

        Timeline farOut = new Timeline();
        farOut.repeat(Integer.MAX_VALUE - 1, 5, 1, i -> { });
        assertEquals(Integer.MAX_VALUE, farOut.lastTick());
    }

    @Test
    void clearDropsEverythingPending() {
        Timeline timeline = new Timeline();
        timeline.repeat(0, 10, 1, i -> { });
        timeline.clear();
        assertTrue(timeline.isEmpty());
        assertEquals(-1, timeline.lastTick());
    }
}
