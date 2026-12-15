package dev.k3n0su.customorbital;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.function.IntConsumer;

public final class Timeline {

    public static final int MAX_ACTIONS = 20_000;

    private final TreeMap<Integer, List<Runnable>> actions = new TreeMap<>();
    private int scheduled;

    public void at(int tick, Runnable action) {
        if (scheduled >= MAX_ACTIONS) {
            return;
        }
        scheduled++;
        actions.computeIfAbsent(Math.max(0, tick), t -> new ArrayList<>(1)).add(action);
    }

    public void every(int from, int to, int period, IntConsumer action) {
        int step = Math.max(1, period);
        int i = 0;
        for (long tick = from; tick <= to && !isFull(); tick += step) {
            int index = i++;
            at((int) tick, () -> action.accept(index));
        }
    }

    public void repeat(int from, int count, int period, IntConsumer action) {
        int step = Math.max(1, period);
        for (int i = 0; i < count && !isFull(); i++) {
            int index = i;
            long tick = (long) from + (long) i * step;
            if (tick > Integer.MAX_VALUE) {
                return;
            }
            at((int) tick, () -> action.accept(index));
        }
    }

    public int lastTick() {
        return actions.isEmpty() ? -1 : actions.lastKey();
    }

    List<Runnable> drain(int tick) {
        return actions.remove(tick);
    }

    boolean isEmpty() {
        return actions.isEmpty();
    }

    public boolean isFull() {
        return scheduled >= MAX_ACTIONS;
    }

    void clear() {
        actions.clear();
    }
}
