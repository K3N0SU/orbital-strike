package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;

public final class NukeStrike implements Strike {

    @Override
    public String id() {
        return "nuke";
    }

    @Override
    public String displayName() {
        return "<red><bold>Nuke Shot";
    }

    @Override
    public String description() {
        return "Layered carpet bombardment in concentric rings, capped by an expanding shockwave.";
    }

    @Override
    public Material icon() {
        return Material.TNT;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int rings = ctx.getInt("rings", 8);
        int perRing = ctx.getInt("tnt-per-ring", 3);
        double spacing = ctx.getDouble("ring-spacing", 4.0);
        int jitter = Math.max(1, ctx.getInt("fuse-jitter", 20));
        double dropSpeed = ctx.getDouble("drop-speed", 1.0);
        int shockwaveRings = ctx.getInt("shockwave-rings", 6);
        int height = ctx.spawnHeight();

        timeline.at(0, () -> {
            ctx.soundAt(ctx.target(), Sound.ENTITY_WITHER_SPAWN, 4.0f, 0.5f);
            ctx.particle(Particle.EXPLOSION_EMITTER, ctx.target().add(0, height, 0), 4, 6);
        });

        for (int ring = 0; ring < rings; ring++) {
            int index = ring;
                                    int count = Patterns.nukeShellsInRing(perRing, index);
            timeline.at(index * Patterns.NUKE_TICKS_PER_RING, () -> {
                double radius = (index + 1) * spacing;
                for (int i = 0; i < count; i++) {
                    Location loc = ctx.ring(radius, i, count).add(0, height, 0);
                                        ctx.dropTnt(loc, height, 4.0, dropSpeed, ctx.rng().nextInt(jitter));
                }
            });
        }

        int shockStart = Patterns.nukeShockwaveStart(rings, height, dropSpeed, jitter);
        timeline.repeat(shockStart, shockwaveRings, Patterns.NUKE_SHOCKWAVE_PERIOD, i -> {
            double radius = Patterns.nukeShockwaveRadius(rings, spacing, i);
            int count = Patterns.pointsOnRing(radius, 0.7, 10);
            for (int k = 0; k < count; k++) {
                ctx.explode(ctx.surfaceRing(radius, k, count), 4.0, false);
            }
            ctx.soundAt(ctx.target(), Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.4f);
        });
    }
}
