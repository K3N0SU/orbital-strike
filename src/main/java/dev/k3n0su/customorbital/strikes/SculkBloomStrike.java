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
import org.bukkit.entity.Warden;

public final class SculkBloomStrike implements Strike {

    @Override
    public String id() {
        return "sculk_bloom";
    }

    @Override
    public String displayName() {
        return "<dark_aqua><bold>Sculk Bloom";
    }

    @Override
    public String description() {
        return "Sculk creeps outward over the terrain, with shriekers and sensors seeded through it.";
    }

    @Override
    public Material icon() {
        return Material.SCULK_CATALYST;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 18);
        double step = Math.max(1.0, ctx.getDouble("ring-step", 1.5));
        int period = Math.max(1, ctx.getInt("ticks-per-ring", 3));
        double sensorChance = ctx.getDouble("sensor-chance", 0.05);
        double shriekerChance = ctx.getDouble("shrieker-chance", 0.03);
        double veinChance = ctx.getDouble("vein-chance", 0.25);
        boolean spawnWarden = ctx.getBool("spawn-warden", false);
        boolean catalyst = ctx.getBool("catalyst", true);

        int rings = Patterns.ringCount(radius, step);

        timeline.at(0, () -> {
            ctx.sound(Sound.BLOCK_SCULK_CATALYST_BLOOM, 6.0f, 0.5f);
            if (catalyst) {
                                                ctx.setBlock(ctx.surfaceNear(0, 0).add(0, -1, 0), Material.SCULK_CATALYST);
            }
        });

        timeline.repeat(0, rings, period, ring -> {
            double r = (ring + 1) * step;
            int count = Patterns.pointsOnRing(r, 4, 10);
            for (int i = 0; i < count; i++) {
                Location spot = ctx.surfaceRing(r, i, count);
                Block surface = spot.getBlock();
                Block below = surface.getRelative(0, -1, 0);
                if (!below.getType().isSolid() || below.getType() == Material.BEDROCK) {
                    continue;
                }
                ctx.setBlock(below, Material.SCULK);
                if (!surface.getType().isAir()) {
                    continue;
                }
                double roll = ctx.rng().nextDouble();
                                if (roll < shriekerChance) {
                    ctx.setBlock(surface, Material.SCULK_SHRIEKER);
                } else if (roll < shriekerChance + sensorChance) {
                    ctx.setBlock(surface, Material.SCULK_SENSOR);
                } else if (roll < shriekerChance + sensorChance + veinChance) {
                    ctx.setBlock(surface, Material.SCULK_VEIN);
                }
                ctx.particle(Particle.SCULK_SOUL, spot, 2, 0.3);
            }
            if (ring % 4 == 0) {
                ctx.soundAt(ctx.target(), Sound.BLOCK_SCULK_SPREAD, 4.0f, 0.5f);
            }
        });

        if (spawnWarden) {
            timeline.at(rings * period + 20, () -> {
                ctx.sound(Sound.ENTITY_WARDEN_EMERGE, 8.0f, 1.0f);
                ctx.spawn(ctx.target(), Warden.class, warden -> warden.setPersistent(true));
            });
        }
    }
}
