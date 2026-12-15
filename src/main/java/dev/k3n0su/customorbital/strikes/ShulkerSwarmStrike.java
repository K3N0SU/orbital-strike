package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.ShulkerBullet;
import org.bukkit.util.Vector;

public final class ShulkerSwarmStrike implements Strike {

    @Override
    public String id() {
        return "shulker_swarm";
    }

    @Override
    public String displayName() {
        return "<light_purple><bold>Shulker Swarm";
    }

    @Override
    public String description() {
        return "Homing bullets lift everything in the zone, then cut the levitation out from under it.";
    }

    @Override
    public Material icon() {
        return Material.SHULKER_SHELL;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int waves = ctx.getInt("waves", 8);
        int period = Math.max(1, ctx.getInt("ticks-per-wave", 10));
        int bulletsPerTarget = ctx.getInt("bullets-per-target", 2);
        double radius = ctx.getDouble("radius", 16);
        int height = ctx.getInt("height", 30);
        double slamSpeed = ctx.getDouble("slam-speed", 3.0);

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_SHULKER_SHOOT, 4.0f, 0.6f));

        timeline.repeat(0, waves, period, wave -> {
            for (LivingEntity victim : ctx.livingIn(radius)) {
                for (int i = 0; i < bulletsPerTarget; i++) {
                    Location launch = ctx.disk(radius * 0.5).add(0, height, 0);
                    ctx.spawn(launch, ShulkerBullet.class, bullet -> {
                        bullet.setShooter(ctx.caster());
                        bullet.setTarget(victim);
                    });
                }
            }
            ctx.particle(Particle.PORTAL, ctx.target().add(0, 2, 0), 40, radius / 2);
        });

        timeline.at(waves * period + 60, () -> {
            ctx.sound(Sound.ENTITY_SHULKER_CLOSE, 4.0f, 0.4f);
            for (LivingEntity victim : ctx.livingIn(radius * 1.5)) {
                victim.removePotionEffect(org.bukkit.potion.PotionEffectType.LEVITATION);
                victim.setVelocity(new Vector(0, -slamSpeed, 0));
            }
        });
    }
}
