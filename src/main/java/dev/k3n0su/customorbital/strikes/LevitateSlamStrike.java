package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class LevitateSlamStrike implements Strike {

    @Override
    public String id() {
        return "levitate_slam";
    }

    @Override
    public String displayName() {
        return "<white><bold>Levitate Slam";
    }

    @Override
    public String description() {
        return "Lifts everything in the zone high into the air, then takes the lift away.";
    }

    @Override
    public Material icon() {
        return Material.SHULKER_BOX;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 18);
        int riseSeconds = ctx.getInt("rise-seconds", 5);
        int amplifier = ctx.getInt("levitation-amplifier", 6);
        double slamSpeed = ctx.getDouble("slam-speed", 3.5);
        int extraDamage = ctx.getInt("slam-damage", 0);

        int riseTicks = riseSeconds * 20;

        timeline.at(0, () -> {
            ctx.sound(Sound.ENTITY_SHULKER_SHOOT, 5.0f, 0.5f);
            ctx.particle(Particle.END_ROD, ctx.target().add(0, 1, 0), 80, radius / 3);
            for (LivingEntity living : ctx.livingIn(radius)) {
                living.addPotionEffect(new PotionEffect(
                        PotionEffectType.LEVITATION, riseTicks, amplifier, false, true));
            }
        });

        timeline.at(riseTicks / 2, () -> {
            for (LivingEntity living : ctx.livingIn(ctx.target().add(0, 20, 0), radius)) {
                if (!living.hasPotionEffect(PotionEffectType.LEVITATION)) {
                    living.addPotionEffect(new PotionEffect(
                            PotionEffectType.LEVITATION, riseTicks / 2, amplifier, false, true));
                }
            }
        });

        timeline.at(riseTicks, () -> {
            ctx.sound(Sound.ENTITY_ELDER_GUARDIAN_CURSE, 5.0f, 0.6f);
            for (LivingEntity living : ctx.livingIn(ctx.target().add(0, 40, 0), Math.max(radius, 60))) {
                if (!living.hasPotionEffect(PotionEffectType.LEVITATION)) {
                    continue;
                }
                living.removePotionEffect(PotionEffectType.LEVITATION);
                living.setVelocity(new Vector(0, -slamSpeed, 0));
                if (extraDamage > 0) {
                    living.damage(extraDamage, ctx.caster());
                }
            }
        });
    }
}
