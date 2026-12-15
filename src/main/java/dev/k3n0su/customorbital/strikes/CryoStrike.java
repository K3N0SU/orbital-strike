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
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class CryoStrike implements Strike {

    @Override
    public String id() {
        return "cryo_strike";
    }

    @Override
    public String displayName() {
        return "<aqua><bold>Cryo Strike";
    }

    @Override
    public String description() {
        return "Flash-freezes the area. Water turns to ice, ground to blue ice, everything slows.";
    }

    @Override
    public Material icon() {
        return Material.BLUE_ICE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 16);
        double step = Math.max(1.0, ctx.getDouble("ring-step", 1.5));
        int period = Math.max(1, ctx.getInt("ticks-per-ring", 2));
        int freezeSeconds = ctx.getInt("freeze-seconds", 10);
        int slownessAmplifier = ctx.getInt("slowness-amplifier", 3);
        double coreChance = ctx.getDouble("blue-ice-chance", 0.35);

        int rings = Patterns.ringCount(radius, step);
        timeline.at(0, () -> ctx.sound(Sound.BLOCK_GLASS_BREAK, 5.0f, 0.4f));

        timeline.repeat(0, rings, period, ring -> {
            double r = (ring + 1) * step;
            int count = Patterns.pointsOnRing(r, 4, 10);
            for (int i = 0; i < count; i++) {
                Location spot = ctx.surfaceRing(r, i, count);
                Block surface = spot.getBlock();
                Block below = surface.getRelative(0, -1, 0);

                if (surface.getType() == Material.WATER) {
                    ctx.setBlock(surface, Material.ICE);
                } else if (below.getType() == Material.WATER) {
                    ctx.setBlock(below, Material.ICE);
                } else if (below.getType().isSolid()) {
                                                            ctx.setBlock(below, ctx.rng().nextDouble() < coreChance
                            ? Material.BLUE_ICE : Material.PACKED_ICE);
                    if (surface.getType().isAir()) {
                        ctx.setBlock(surface, Material.SNOW);
                    }
                }
                ctx.particle(Particle.SNOWFLAKE, spot, 6, 0.4);
            }
            ctx.soundAt(ctx.target(), Sound.BLOCK_POWDER_SNOW_STEP, 4.0f, 0.5f);

            for (LivingEntity living : ctx.livingIn(r + 1)) {
                                living.setFreezeTicks(Math.max(living.getFreezeTicks(), freezeSeconds * 20));
                living.addPotionEffect(new PotionEffect(
                        PotionEffectType.SLOWNESS, freezeSeconds * 20, slownessAmplifier, false, true));
                living.addPotionEffect(new PotionEffect(
                        PotionEffectType.MINING_FATIGUE, freezeSeconds * 20, 2, false, true));
            }
        });
    }
}
