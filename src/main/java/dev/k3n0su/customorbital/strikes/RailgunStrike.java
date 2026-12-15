package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public final class RailgunStrike implements Strike {

    @Override
    public String id() {
        return "railgun";
    }

    @Override
    public String displayName() {
        return "<yellow><bold>Railgun";
    }

    @Override
    public String description() {
        return "An instant piercing beam. A clean square shaft from sky to bedrock, no explosion.";
    }

    @Override
    public Material icon() {
        return Material.LIGHTNING_ROD;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int width = Math.max(1, ctx.getInt("width", 3));
        double damage = ctx.getDouble("damage", 200);
        int beamTop = ctx.getInt("beam-top", 200);
        int minY = ctx.world().getMinHeight() + 1;

        int half = width / 2;

        timeline.at(0, () -> {
            Location target = ctx.target();
            ctx.soundAt(target, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 8.0f, 1.4f);
            ctx.soundAt(target, Sound.BLOCK_BEACON_DEACTIVATE, 6.0f, 0.5f);

            int topY = Math.min(ctx.world().getMaxHeight() - 1, target.getBlockY() + beamTop);

            for (int dx = -half; dx <= half; dx++) {
                for (int dz = -half; dz <= half; dz++) {
                    for (int y = topY; y >= minY; y--) {
                        Location loc = new Location(ctx.world(),
                                target.getBlockX() + dx, y, target.getBlockZ() + dz);
                        if (!loc.getBlock().getType().isAir()) {
                            ctx.clearBlock(loc);
                        }
                    }
                }
            }

            for (int y = minY; y <= topY; y += 2) {
                Location trace = target.clone();
                trace.setY(y);
                ctx.particle(Particle.END_ROD, trace, 3, 0.2);
                if (y % 8 == 0) {
                    ctx.particle(Particle.ELECTRIC_SPARK, trace, 6, 0.6);
                }
            }

            for (LivingEntity living : ctx.livingIn(width + 1.5)) {
                double dx = Math.abs(living.getLocation().getX() - target.getX());
                double dz = Math.abs(living.getLocation().getZ() - target.getZ());
                if (dx <= half + 1 && dz <= half + 1) {
                    living.damage(damage, ctx.caster());
                    living.setVelocity(new Vector(0, -1.5, 0));
                }
            }
        });
    }
}
