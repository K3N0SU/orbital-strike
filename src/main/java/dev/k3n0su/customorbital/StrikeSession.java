package dev.k3n0su.customorbital;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;

import java.util.List;
import java.util.logging.Level;

final class StrikeSession {

    private final CustomOrbitalPlugin plugin;
    private final Timeline timeline;
    private final StrikeContext ctx;
    private final int lastScheduledTick;

    private int warmup;
    private int tick;

    StrikeSession(CustomOrbitalPlugin plugin, Strike strike, StrikeContext ctx, int warmupTicks) {
        this.plugin = plugin;
        this.ctx = ctx;
        this.warmup = Math.max(0, warmupTicks);
        this.timeline = new Timeline();
        ctx.bind(timeline);
        ctx.setCurrentTick(0);
        strike.build(timeline, ctx);
        this.lastScheduledTick = timeline.lastTick();
    }

    boolean tick() {
        if (warmup > 0) {
            warmup--;
            designate();
            return false;
        }

        ctx.setCurrentTick(tick);
        List<Runnable> due = timeline.drain(tick);
        if (due != null) {
            for (Runnable action : due) {
                try {
                    action.run();
                } catch (RuntimeException e) {
                    plugin.getLogger().log(Level.WARNING,
                            "Strike '" + ctx.strike().id() + "' threw at tick " + tick, e);
                }
            }
        }
        boolean landingsPending = ctx.tickLandings();
        tick++;
                return timeline.isEmpty() && !landingsPending && tick > lastScheduledTick;
    }

    private void designate() {
        Location target = ctx.target();
        for (int y = 0; y < 24; y += 2) {
            ctx.particle(Particle.END_ROD, target.clone().add(0, y, 0), 1, 0.05);
        }
        if (warmup % 10 == 0) {
            ctx.soundAt(target, Sound.BLOCK_NOTE_BLOCK_BASEDRUM, 2.0f, 0.5f);
        }
    }

    void cancel() {
        timeline.clear();
        ctx.releaseAll();
    }
}
