package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public final class BlackHoleStrike implements Strike {

    @Override
    public String id() {
        return "black_hole";
    }

    @Override
    public String displayName() {
        return "<dark_purple><bold>Black Hole";
    }

    @Override
    public String description() {
        return "A singularity drags the landscape and everything on it inwards, then implodes.";
    }

    @Override
    public Material icon() {
        return Material.ENDER_EYE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int durationTicks = ctx.getInt("duration-ticks", 100);
        double radius = ctx.getDouble("radius", 20);
        double pull = ctx.getDouble("pull", 0.9);
        int blocksPerTick = ctx.getInt("blocks-per-tick", 6);
        double implosionPower = ctx.getDouble("implosion-power", 12);

        Location eye = ctx.target().add(0, 3, 0);

        timeline.at(0, () -> ctx.soundAt(eye, Sound.ENTITY_ENDER_DRAGON_GROWL, 6.0f, 0.3f));

        timeline.repeat(0, durationTicks, 1, tick -> {
            for (int i = 0; i < 20; i++) {
                double angle = (tick * 0.35) + 2 * Math.PI * i / 20;
                double r = 3 + (i % 5);
                ctx.particle(Particle.REVERSE_PORTAL,
                        eye.clone().add(Math.cos(angle) * r, Math.sin(angle * 2) * 1.5, Math.sin(angle) * r), 1, 0);
            }
            ctx.particle(Particle.SQUID_INK, eye, 6, 1.2);
            if (tick % 20 == 0) {
                ctx.soundAt(eye, Sound.BLOCK_PORTAL_AMBIENT, 4.0f, 0.4f);
            }

            for (LivingEntity living : ctx.livingIn(eye, radius)) {
                Vector toEye = eye.toVector().subtract(living.getLocation().toVector());
                double distance = toEye.length();
                if (distance < 0.5) {
                    living.damage(4.0, ctx.caster());
                    continue;
                }
                double strength = pull * (1.0 - distance / (radius * 1.5));
                living.setVelocity(living.getVelocity()
                        .add(toEye.normalize().multiply(Math.max(0.05, strength))));
                living.setFallDistance(0.0f);
            }

            for (int i = 0; i < blocksPerTick; i++) {
                Location spot = ctx.surfaceDisk(radius).add(0, -1, 0);
                Block block = spot.getBlock();
                if (block.getType().isAir() || !block.getType().isSolid()
                        || block.getType() == Material.BEDROCK) {
                    continue;
                }
                Material material = block.getType();
                ctx.setBlock(block, Material.AIR);
                Vector toEye = eye.toVector().subtract(spot.toVector());
                ctx.falling(spot.clone().add(0, 1, 0), material,
                        toEye.normalize().multiply(0.8));
            }
        });

        timeline.at(durationTicks + 5, () -> {
            ctx.particle(Particle.EXPLOSION_EMITTER, eye, 12, 3);
            ctx.soundAt(eye, Sound.ENTITY_GENERIC_EXPLODE, 8.0f, 0.3f);
            ctx.explode(eye, implosionPower, false);
            for (LivingEntity living : ctx.livingIn(eye, radius * 0.6)) {
                Vector out = living.getLocation().toVector().subtract(eye.toVector());
                if (out.lengthSquared() < 1.0e-4) {
                    out = new Vector(0, 1, 0);
                }
                living.setVelocity(out.normalize().multiply(2.5).setY(1.6));
            }
        });
    }
}
