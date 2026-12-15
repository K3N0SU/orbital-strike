package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.FallingBlock;
import org.bukkit.util.Vector;

public final class MeteorShowerStrike implements Strike {

    private static final Material[] METEOR_BLOCKS = {
            Material.MAGMA_BLOCK, Material.OBSIDIAN, Material.BLACKSTONE, Material.BASALT
    };

    @Override
    public String id() {
        return "meteor_shower";
    }

    @Override
    public String displayName() {
        return "<dark_red><bold>Meteor Shower";
    }

    @Override
    public String description() {
        return "Angled meteors trailing fire, each one leaving its own crater where it lands.";
    }

    @Override
    public Material icon() {
        return Material.MAGMA_BLOCK;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 35);
        double radius = ctx.getDouble("radius", 18);
        int height = ctx.getInt("height", 70);
        int period = Math.max(1, ctx.getInt("ticks-between", 5));
        double power = ctx.getDouble("power", 4.0);
        double lean = ctx.getDouble("lean", 0.45);
        boolean fire = ctx.getBool("fire", true);

        double bearing = ctx.rng().nextDouble() * 2 * Math.PI;
        Vector drift = new Vector(Math.cos(bearing), 0, Math.sin(bearing)).multiply(lean);

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_GENERIC_EXPLODE, 3.0f, 0.4f));

        timeline.repeat(0, count, period, i -> {
            Location impact = ctx.disk(radius);
            Location spawn = impact.clone().add(0, height, 0).subtract(drift.clone().multiply(height * 0.5));
            Material material = METEOR_BLOCKS[ctx.rng().nextInt(METEOR_BLOCKS.length)];
            FallingBlock meteor = ctx.falling(spawn, material, drift.clone().setY(-0.9));
            if (meteor == null) {
                return;
            }
            ctx.soundAt(spawn, Sound.ENTITY_BLAZE_SHOOT, 3.0f, 0.5f);
            for (int t = 2; t < 60; t += 2) {
                ctx.later(t, () -> {
                    if (meteor.isValid()) {
                        ctx.particle(Particle.FLAME, meteor.getLocation(), 6, 0.3);
                        ctx.particle(Particle.LARGE_SMOKE, meteor.getLocation(), 3, 0.2);
                    }
                });
            }
            ctx.onLand(meteor, where -> {
                meteor.remove();
                ctx.explode(where, power, fire);
                ctx.particle(Particle.EXPLOSION_EMITTER, where, 1, 0);
            });
        });
    }
}
