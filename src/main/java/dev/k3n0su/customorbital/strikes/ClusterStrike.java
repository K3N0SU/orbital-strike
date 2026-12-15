package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Ballistics;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.util.Vector;

public final class ClusterStrike implements Strike {

    @Override
    public String id() {
        return "cluster";
    }

    @Override
    public String displayName() {
        return "<gold><bold>Cluster Munition";
    }

    @Override
    public String description() {
        return "A single shell splits twice on the way down into a widening cone of bomblets.";
    }

    @Override
    public Material icon() {
        return Material.FIREWORK_STAR;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int firstSplit = ctx.getInt("first-split", 8);
        int secondSplit = ctx.getInt("second-split", 6);
        double spread = ctx.getDouble("spread", 0.55);
        int height = ctx.spawnHeight();

        Location apex = ctx.target().add(0, height, 0);
        timeline.at(0, () -> {
            ctx.soundAt(apex, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 4.0f, 0.5f);
            ctx.particle(Particle.EXPLOSION_EMITTER, apex, 1, 0);
        });

                        double firstLeg = height / 3.0;
        double secondLeg = height - firstLeg;
        int firstLegTicks = Ballistics.fallTicks(firstLeg, 0.4);

        timeline.at(10, () -> {
            ctx.particle(Particle.EXPLOSION, apex, 8, 1.0);
            ctx.soundAt(apex, Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 1.6f);
            for (int i = 0; i < firstSplit; i++) {
                Location seed = ctx.ringAt(apex, 1.0, i, firstSplit);
                Vector push = seed.toVector().subtract(apex.toVector()).normalize().multiply(spread);
                                                Location breakUp = seed.clone()
                        .add(push.clone().multiply(firstLegTicks * 0.6))
                        .subtract(0, firstLeg, 0);
                for (int t = 2; t < firstLegTicks; t += 3) {
                    double progress = (double) t / firstLegTicks;
                    Location trail = seed.clone()
                            .add(push.clone().multiply(firstLegTicks * 0.6 * progress))
                            .subtract(0, firstLeg * progress, 0);
                    ctx.later(t, () -> ctx.particle(Particle.FLAME, trail, 3, 0.2));
                }
                ctx.later(firstLegTicks, () -> {
                    ctx.particle(Particle.EXPLOSION, breakUp, 4, 0.5);
                    ctx.soundAt(breakUp, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 2.0f, 1.4f);
                    for (int k = 0; k < secondSplit; k++) {
                        Location child = ctx.ringAt(breakUp, 1.2, k, secondSplit);
                        Vector childPush = child.toVector().subtract(breakUp.toVector())
                                .normalize().multiply(spread * 0.8);
                        var bomblet = ctx.dropTnt(child, secondLeg, 3.0, 0.6, ctx.rng().nextInt(8));
                        if (bomblet != null) {
                            bomblet.setVelocity(childPush.setY(-0.6));
                        }
                    }
                });
            }
        });
    }
}
