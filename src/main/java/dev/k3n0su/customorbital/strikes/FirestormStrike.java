package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public final class FirestormStrike implements Strike {

    @Override
    public String id() {
        return "firestorm";
    }

    @Override
    public String displayName() {
        return "<gold><bold>Firestorm";
    }

    @Override
    public String description() {
        return "An expanding wall of fire with pockets of lava. Everything caught alight stays alight.";
    }

    @Override
    public Material icon() {
        return Material.FLINT_AND_STEEL;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 20);
        double step = Math.max(1.0, ctx.getDouble("ring-step", 2.0));
        int period = Math.max(1, ctx.getInt("ticks-per-ring", 4));
        double lavaChance = ctx.getDouble("lava-chance", 0.06);
        int burnSeconds = ctx.getInt("burn-seconds", 10);

        int rings = Patterns.ringCount(radius, step);
        timeline.at(0, () -> ctx.sound(Sound.ITEM_FIRECHARGE_USE, 5.0f, 0.5f));

        timeline.repeat(0, rings, period, ring -> {
            double r = (ring + 1) * step;
            int count = Patterns.pointsOnRing(r, 3, 8);
            for (int i = 0; i < count; i++) {
                Location spot = ctx.surfaceRing(r, i, count);
                Block block = spot.getBlock();
                                if (!block.getType().isAir() || !block.getRelative(0, -1, 0).getType().isSolid()) {
                    continue;
                }
                if (ctx.rng().nextDouble() < lavaChance) {
                    ctx.setBlock(block, Material.LAVA);
                } else {
                    ctx.setBlock(block, Material.FIRE);
                }
                ctx.particle(Particle.FLAME, spot, 4, 0.3);
            }
            ctx.soundAt(ctx.target(), Sound.BLOCK_FIRE_AMBIENT, 4.0f, 0.6f);

            for (LivingEntity living : ctx.livingIn(r + 1)) {
                living.setFireTicks(Math.max(living.getFireTicks(), burnSeconds * 20));
            }
        });
    }
}
