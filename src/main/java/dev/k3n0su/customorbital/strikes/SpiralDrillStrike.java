package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import dev.k3n0su.customorbital.pattern.Offset;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;

public final class SpiralDrillStrike implements Strike {

    @Override
    public String id() {
        return "spiral_drill";
    }

    @Override
    public String displayName() {
        return "<gold><bold>Spiral Drill";
    }

    @Override
    public String description() {
        return "A descending helix of charges that augers out a wide shaft over ten seconds.";
    }

    @Override
    public Material icon() {
        return Material.PISTON;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 3.5);
        double degreesPerStep = ctx.getDouble("degrees-per-step", 25);
        double drop = ctx.getDouble("drop-per-step", 2.0);
        int steps = ctx.getInt("steps", 100);
        int armsPerStep = ctx.getInt("arms", 2);
        int period = Math.max(1, ctx.getInt("ticks-per-step", 2));
        int minY = ctx.world().getMinHeight() + 1;

        timeline.at(0, () -> ctx.sound(Sound.BLOCK_BEACON_ACTIVATE, 4.0f, 0.4f));
        timeline.repeat(0, steps, period, step -> {
            double y = ctx.target().getY() - step * drop;
            if (y < minY) {
                return;
            }
            for (int arm = 0; arm < armsPerStep; arm++) {
                Offset offset = Patterns.helix(step, arm, armsPerStep, degreesPerStep, radius);
                Location loc = ctx.target();
                loc.setY(y);
                loc.add(offset.x(), 0, offset.z());
                ctx.tnt(loc, 8, 4.0);
                ctx.particle(Particle.LARGE_SMOKE, loc, 3, 0.4);
            }
        });
    }
}
