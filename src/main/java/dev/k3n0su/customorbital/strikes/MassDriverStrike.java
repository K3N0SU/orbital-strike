package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

public final class MassDriverStrike implements Strike {

    @Override
    public String id() {
        return "mass_driver";
    }

    @Override
    public String displayName() {
        return "<gray><bold>Mass Driver";
    }

    @Override
    public String description() {
        return "A single hypersonic slug: one enormous crater and a lip of thrown debris.";
    }

    @Override
    public Material icon() {
        return Material.NETHERITE_INGOT;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double power = ctx.getDouble("power", 25);
        int descentTicks = Math.max(1, ctx.getInt("descent-ticks", 10));
        int startHeight = ctx.getInt("start-height", 140);
        double debrisRadius = ctx.getDouble("debris-radius", 9);
        int debrisCount = ctx.getInt("debris-count", 60);

        double perTick = (double) startHeight / descentTicks;
        timeline.at(0, () -> ctx.soundAt(ctx.target().add(0, startHeight, 0),
                Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 6.0f, 2.0f));
        timeline.repeat(0, descentTicks, 1, i -> {
            Location head = ctx.target().add(0, startHeight - i * perTick, 0);
            for (double t = 0; t < perTick; t += 1.5) {
                ctx.particle(Particle.END_ROD, head.clone().add(0, t, 0), 2, 0.1);
            }
            ctx.particle(Particle.FLAME, head, 12, 0.4);
        });

        timeline.at(descentTicks, () -> {
            Location impact = ctx.target();
            ctx.explode(impact, power, false);
            ctx.particle(Particle.EXPLOSION_EMITTER, impact, 8, 4);
            ctx.soundAt(impact, Sound.ENTITY_GENERIC_EXPLODE, 8.0f, 0.3f);

            for (int i = 0; i < debrisCount; i++) {
                Location spot = ctx.surfaceRing(debrisRadius, i, debrisCount).add(0, -1, 0);
                Block block = spot.getBlock();
                if (block.getType().isAir() || !block.getType().isSolid()) {
                    continue;
                }
                Material material = block.getType();
                ctx.setBlock(block, Material.AIR);
                Vector out = spot.toVector().subtract(impact.toVector()).setY(0);
                if (out.lengthSquared() < 1.0e-4) {
                    out = new Vector(1, 0, 0);
                }
                ctx.falling(spot.clone().add(0, 1, 0), material,
                        out.normalize().multiply(0.6).setY(0.9));
            }
        });
    }
}
