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

import java.util.ArrayList;
import java.util.List;

public final class TerrainFlipStrike implements Strike {

    @Override
    public String id() {
        return "terrain_flip";
    }

    @Override
    public String displayName() {
        return "<dark_green><bold>Terrain Flip";
    }

    @Override
    public String description() {
        return "Throws the ground itself into the air and lets it land wherever it likes.";
    }

    @Override
    public Material icon() {
        return Material.GRASS_BLOCK;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        double radius = ctx.getDouble("radius", 12);
        int depth = ctx.getInt("depth", 4);
        int perTick = ctx.getInt("blocks-per-tick", 30);
        double lift = ctx.getDouble("lift", 1.1);
        double spread = ctx.getDouble("spread", 0.35);

        timeline.at(0, () -> {
            ctx.sound(Sound.ENTITY_GENERIC_EXPLODE, 5.0f, 0.4f);
            ctx.particle(Particle.EXPLOSION_EMITTER, ctx.target(), 4, 3);
            for (LivingEntity living : ctx.livingIn(radius)) {
                living.setVelocity(living.getVelocity().add(new Vector(0, lift, 0)));
            }
        });

        List<Block> slabs = new ArrayList<>();
        timeline.at(0, () -> {
            int r = (int) radius;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz > radius * radius) {
                        continue;
                    }
                    Location surface = ctx.surfaceNear(dx, dz);
                    for (int y = 1; y <= depth; y++) {
                        Block block = surface.clone().add(0, -y, 0).getBlock();
                        if (block.getType().isAir() || block.getType() == Material.BEDROCK) {
                            continue;
                        }
                        slabs.add(block);
                    }
                }
            }
        });

        int batches = 40;
        timeline.repeat(2, batches, 1, batch -> {
            for (int i = 0; i < perTick && !slabs.isEmpty(); i++) {
                Block block = slabs.remove(slabs.size() - 1);
                Material material = block.getType();
                if (material.isAir()) {
                    continue;
                }
                ctx.setBlock(block, Material.AIR);
                ctx.falling(block.getLocation().add(0.5, 0.5, 0.5), material, new Vector(
                        (ctx.rng().nextDouble() - 0.5) * 2 * spread,
                        lift + ctx.rng().nextDouble() * 0.5,
                        (ctx.rng().nextDouble() - 0.5) * 2 * spread));
            }
            if (batch % 8 == 0) {
                ctx.sound(Sound.BLOCK_GRAVEL_BREAK, 4.0f, 0.5f);
            }
        });
    }
}
