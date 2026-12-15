package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LargeFireball;
import org.bukkit.util.Vector;

public final class FireballBarrageStrike implements Strike {

    @Override
    public String id() {
        return "fireball_barrage";
    }

    @Override
    public String displayName() {
        return "<gold><bold>Fireball Barrage";
    }

    @Override
    public String description() {
        return "A strafing run of fireballs sweeping in low from one side of the target.";
    }

    @Override
    public Material icon() {
        return Material.FIRE_CHARGE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 30);
        int period = Math.max(1, ctx.getInt("ticks-between", 4));
        double standoff = ctx.getDouble("standoff", 70);
        int height = ctx.getInt("height", 45);
        double scatter = ctx.getDouble("scatter", 7.0);
        double yieldPower = ctx.getDouble("yield", 3.0);

        double bearing = ctx.rng().nextDouble() * 2 * Math.PI;
        Vector approach = new Vector(Math.cos(bearing), 0, Math.sin(bearing));

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_GHAST_SHOOT, 4.0f, 0.5f));

        timeline.repeat(0, count, period, i -> {
            double along = (i - count / 2.0) * 2.0;
            Location launch = ctx.target()
                    .add(approach.clone().multiply(-standoff))
                    .add(new Vector(-approach.getZ(), 0, approach.getX()).multiply(along))
                    .add(0, height, 0);
            Location aim = ctx.target().add(
                    (ctx.rng().nextDouble() - 0.5) * 2 * scatter, 0,
                    (ctx.rng().nextDouble() - 0.5) * 2 * scatter);
            Vector direction = aim.toVector().subtract(launch.toVector()).normalize();
            ctx.spawn(launch, LargeFireball.class, fb -> {
                fb.setShooter(ctx.caster());
                fb.setDirection(direction);
                fb.setYield(ctx.breakBlocks() ? (float) yieldPower : 0.0f);
                fb.setIsIncendiary(ctx.breakBlocks());
            });
            ctx.particle(Particle.FLAME, launch, 10, 0.5);
            ctx.soundAt(launch, Sound.ENTITY_GHAST_SHOOT, 3.0f, 1.0f);
        });
    }
}
