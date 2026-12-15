package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;

import java.util.ArrayList;
import java.util.List;

public final class GlassCannonStrike implements Strike {

    @Override
    public String id() {
        return "glass_cannon";
    }

    @Override
    public String displayName() {
        return "<aqua><bold>Glass Cannon";
    }

    @Override
    public String description() {
        return "Vitrifies a perfect sphere, holds it a moment, then shatters it into nothing.";
    }

    @Override
    public Material icon() {
        return Material.GLASS;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 12);
        int holdTicks = ctx.getInt("hold-ticks", 30);
        int shatterBatches = Math.max(1, ctx.getInt("shatter-batches", 10));
        boolean tinted = ctx.getBool("tinted", false);

        Material glass = tinted ? Material.TINTED_GLASS : Material.GLASS;
        List<Block> vitrified = new ArrayList<>();

        timeline.at(0, () -> {
            ctx.sound(Sound.BLOCK_AMETHYST_BLOCK_CHIME, 6.0f, 0.4f);
            ctx.forEachInSphere(radius, block -> {
                if (block.getType().isAir() || block.getType() == Material.BEDROCK) {
                    return;
                }
                ctx.setBlock(block, glass);
                vitrified.add(block);
            });
            ctx.particle(Particle.END_ROD, ctx.target(), 120, radius / 2);
        });

                timeline.repeat(holdTicks, shatterBatches, 2, batch -> {
            int[] range = Patterns.batchRange(vitrified.size(), shatterBatches, batch);
            for (int i = range[0]; i < range[1]; i++) {
                Block block = vitrified.get(i);
                if (block.getType() == glass) {
                                        ctx.setBlock(block, Material.AIR);
                }
            }
            ctx.soundAt(ctx.target(), Sound.BLOCK_GLASS_BREAK, 5.0f, 0.6f + batch * 0.05f);
            ctx.particle(Particle.WHITE_ASH, ctx.target(), 60, radius / 2);
        });
    }
}
