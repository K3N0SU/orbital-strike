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
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public final class TsunamiStrike implements Strike {

    @Override
    public String id() {
        return "tsunami";
    }

    @Override
    public String displayName() {
        return "<blue><bold>Tsunami";
    }

    @Override
    public String description() {
        return "A wall of water rolls outwards from the impact, shoving everything along with it.";
    }

    @Override
    public Material icon() {
        return Material.WATER_BUCKET;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 22);
        double step = Math.max(1.0, ctx.getDouble("ring-step", 2.0));
        int period = Math.max(1, ctx.getInt("ticks-per-ring", 3));
        int wallHeight = ctx.getInt("wall-height", 4);
        double push = ctx.getDouble("push", 1.1);
        int drainAfterSeconds = ctx.getInt("drain-after-seconds", 12);
        boolean drain = ctx.getBool("drain", true);

                        List<Block> flooded = new ArrayList<>();

        int rings = Patterns.ringCount(radius, step);
        timeline.at(0, () -> ctx.sound(Sound.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 5.0f, 0.5f));

        timeline.repeat(0, rings, period, ring -> {
            double r = (ring + 1) * step;
            int count = Patterns.pointsOnRing(r, 3, 8);
            for (int i = 0; i < count; i++) {
                Location spot = ctx.surfaceRing(r, i, count);
                for (int y = 0; y < wallHeight; y++) {
                    Block block = spot.clone().add(0, y, 0).getBlock();
                    if (!block.getType().isAir()) {
                        continue;
                    }
                    ctx.setBlock(block, Material.WATER);
                    flooded.add(block);
                }
                ctx.particle(Particle.SPLASH, spot.clone().add(0, 1, 0), 8, 0.6);
            }
            ctx.soundAt(ctx.target(), Sound.AMBIENT_UNDERWATER_EXIT, 4.0f, 0.8f);

                        for (LivingEntity living : ctx.livingIn(r + 1.5)) {
                Vector out = living.getLocation().toVector().subtract(ctx.target().toVector()).setY(0);
                if (out.lengthSquared() < 1.0e-4) {
                    out = new Vector(1, 0, 0);
                }
                living.setVelocity(out.normalize().multiply(push).setY(0.45));
            }
        });

        if (drain) {
            ctx.onCancel(() -> drain(flooded));
            timeline.at(rings * period + drainAfterSeconds * 20, () -> {
                drain(flooded);
                ctx.soundAt(ctx.target(), Sound.ITEM_BUCKET_FILL, 4.0f, 0.6f);
            });
        }
    }

    private static void drain(List<Block> flooded) {
        for (Block block : flooded) {
            if (block.getType() == Material.WATER) {
                block.setType(Material.AIR, false);
            }
        }
        flooded.clear();
    }
}
