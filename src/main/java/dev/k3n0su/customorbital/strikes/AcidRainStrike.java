package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class AcidRainStrike implements Strike {

    @Override
    public String id() {
        return "acid_rain";
    }

    @Override
    public String displayName() {
        return "<green><bold>Acid Rain";
    }

    @Override
    public String description() {
        return "Corrosive clouds pool on the ground while the terrain itself crumbles stage by stage.";
    }

    @Override
    public Material icon() {
        return Material.SLIME_BALL;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int clouds = ctx.getInt("clouds", 24);
        double radius = ctx.getDouble("radius", 16);
        int period = Math.max(1, ctx.getInt("ticks-between-clouds", 8));
        int cloudSeconds = ctx.getInt("cloud-seconds", 20);
        double cloudRadius = ctx.getDouble("cloud-radius", 3.5);
        int corrosionPasses = ctx.getInt("corrosion-passes", 4);
        int corrosionPeriod = Math.max(1, ctx.getInt("ticks-per-corrosion-pass", 30));
        double corrosionChance = ctx.getDouble("corrosion-chance", 0.5);

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_WITCH_THROW, 5.0f, 0.5f));

        timeline.repeat(0, clouds, period, i -> {
            Location spot = ctx.surfaceDisk(radius);
            ctx.spawn(spot, AreaEffectCloud.class, cloud -> {
                cloud.setSource(ctx.caster());
                cloud.setDuration(cloudSeconds * 20);
                cloud.setRadius((float) cloudRadius);
                cloud.setRadiusPerTick(0.004f);
                cloud.setParticle(Particle.ITEM_SLIME);
                cloud.setColor(Color.LIME);
                cloud.addCustomEffect(new PotionEffect(PotionEffectType.INSTANT_DAMAGE, 1, 0), true);
                cloud.addCustomEffect(new PotionEffect(PotionEffectType.POISON, 100, 1), true);
                cloud.addCustomEffect(new PotionEffect(PotionEffectType.WEAKNESS, 200, 1), true);
            });
            ctx.particle(Particle.ITEM_SLIME, spot.clone().add(0, 1, 0), 20, 1.5);
        });

        timeline.repeat(20, corrosionPasses, corrosionPeriod, pass -> {
            int samples = (int) (radius * radius * 1.2);
            for (int i = 0; i < samples; i++) {
                if (ctx.rng().nextDouble() > corrosionChance) {
                    continue;
                }
                Location spot = ctx.surfaceDisk(radius);
                Block block = spot.getBlock().getRelative(0, -1, 0);
                Material next = corrode(block.getType());
                if (next != null) {
                    ctx.setBlock(block, next);
                }
            }
            ctx.soundAt(ctx.target(), Sound.BLOCK_SLIME_BLOCK_BREAK, 3.0f, 0.6f);
        });
    }

    private Material corrode(Material material) {
        if (material.isAir()) {
            return null;
        }
        return switch (material) {
            case GRAVEL -> Material.SAND;
            case SAND, RED_SAND, SOUL_SAND -> Material.AIR;
            case GRASS_BLOCK, DIRT, PODZOL, MYCELIUM, ROOTED_DIRT -> Material.COARSE_DIRT;
            case COARSE_DIRT -> Material.SAND;
            case OBSIDIAN, CRYING_OBSIDIAN, BEDROCK, ANCIENT_DEBRIS -> null;
            default -> material.isSolid() ? Material.GRAVEL : null;
        };
    }
}
