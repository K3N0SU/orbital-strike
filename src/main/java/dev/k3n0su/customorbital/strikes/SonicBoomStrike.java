package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class SonicBoomStrike implements Strike {

    @Override
    public String id() {
        return "sonic_boom";
    }

    @Override
    public String displayName() {
        return "<dark_aqua><bold>Sonic Boom";
    }

    @Override
    public String description() {
        return "Expanding shockwave rings: enormous knockback and real damage, but the terrain holds.";
    }

    @Override
    public Material icon() {
        return Material.SCULK_SHRIEKER;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int waves = ctx.getInt("waves", 3);
        int wavePeriod = Math.max(4, ctx.getInt("ticks-between-waves", 30));
        double radius = ctx.getDouble("radius", 26);
        double step = Math.max(1.0, ctx.getDouble("ring-step", 2.5));
        int ringPeriod = Math.max(1, ctx.getInt("ticks-per-ring", 1));
        double damage = ctx.getDouble("damage", 14);
        double knockback = ctx.getDouble("knockback", 2.2);

        int ringsPerWave = Patterns.ringCount(radius, step);

        for (int wave = 0; wave < waves; wave++) {
            int waveStart = wave * wavePeriod;
                        Set<UUID> struck = new HashSet<>();

            timeline.at(waveStart, () -> {
                ctx.sound(Sound.ENTITY_WARDEN_SONIC_BOOM, 8.0f, 0.6f);
                ctx.particle(Particle.SONIC_BOOM, ctx.target().add(0, 1.5, 0), 1, 0);
            });

            timeline.repeat(waveStart, ringsPerWave, ringPeriod, ring -> {
                double r = (ring + 1) * step;
                int count = Patterns.pointsOnRing(r, 3, 12);
                for (int i = 0; i < count; i++) {
                    Location spot = ctx.surfaceRing(r, i, count);
                    ctx.particle(Particle.SONIC_BOOM, spot.clone().add(0, 1, 0), 1, 0);
                    ctx.particle(Particle.CLOUD, spot, 3, 0.3);
                }

                for (LivingEntity living : ctx.livingIn(r + 1.5)) {
                    double distance = living.getLocation().distance(ctx.target());
                                        if (distance < r - step || distance > r + step) {
                        continue;
                    }
                    if (!struck.add(living.getUniqueId())) {
                        continue;
                    }
                    living.damage(damage, ctx.caster());
                    Vector out = living.getLocation().toVector().subtract(ctx.target().toVector()).setY(0);
                    if (out.lengthSquared() < 1.0e-4) {
                        out = new Vector(1, 0, 0);
                    }
                    living.setVelocity(out.normalize().multiply(knockback).setY(0.9));
                }
            });
        }
    }
}
