package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class CarpetRunStrike implements Strike {

    @Override
    public String id() {
        return "carpet_run";
    }

    @Override
    public String displayName() {
        return "<yellow><bold>Carpet Run";
    }

    @Override
    public String description() {
        return "A bombing run that walks a line of blasts across the ground away from you.";
    }

    @Override
    public Material icon() {
        return Material.GRAY_CARPET;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double length = ctx.getDouble("length", 120);
        double step = Math.max(1.0, ctx.getDouble("step", 4.0));
        double width = ctx.getDouble("width", 4.0);
        int perStep = ctx.getInt("tnt-per-step", 2);
        int period = Math.max(1, ctx.getInt("ticks-per-step", 2));
        double dropSpeed = ctx.getDouble("drop-speed", 1.0);
        int height = ctx.spawnHeight();

        Player caster = ctx.caster();
        Vector heading = caster != null
                ? caster.getLocation().getDirection().setY(0)
                : new Vector(1, 0, 0);
        if (heading.lengthSquared() < 1.0e-4) {
            heading = new Vector(1, 0, 0);
        }
        Vector forward = heading.normalize();
        Vector side = new Vector(-forward.getZ(), 0, forward.getX());

        int steps = (int) (length / step);
        Location start = ctx.target().subtract(forward.clone().multiply(length / 2.0));

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.6f));
        timeline.repeat(0, steps, period, i -> {
            Location along = start.clone().add(forward.clone().multiply(i * step)).add(0, height, 0);
            for (int k = 0; k < perStep; k++) {
                double offset = (ctx.rng().nextDouble() - 0.5) * 2 * width;
                ctx.dropTnt(along.clone().add(side.clone().multiply(offset)), height, 4.0, dropSpeed, 0);
            }
        });
    }
}
