package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Creeper;

public final class CreeperRainStrike implements Strike {

    @Override
    public String id() {
        return "creeper_rain";
    }

    @Override
    public String displayName() {
        return "<green><bold>Creeper Rain";
    }

    @Override
    public String description() {
        return "Charged creepers fall from orbit and detonate the instant they touch the ground.";
    }

    @Override
    public Material icon() {
        return Material.CREEPER_HEAD;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 60);
        double radius = ctx.getDouble("radius", 14);
        int perWave = Math.max(1, ctx.getInt("per-wave", 4));
        int period = Math.max(1, ctx.getInt("ticks-per-wave", 3));
        boolean charged = ctx.getBool("charged", true);
        int height = ctx.getInt("height", 60);

        int waves = Math.max(1, count / perWave);
        timeline.at(0, () -> ctx.sound(Sound.ENTITY_CREEPER_PRIMED, 4.0f, 0.5f));

        timeline.repeat(0, waves, period, wave -> {
            for (int i = 0; i < perWave; i++) {
                Location spawn = ctx.disk(radius).add(0, height, 0);
                Creeper creeper = ctx.spawn(spawn, Creeper.class, c -> {
                    c.setPowered(charged);
                    c.setSilent(true);
                    c.setPersistent(false);
                });
                if (creeper == null) {
                    continue;
                }
                ctx.particle(Particle.LARGE_SMOKE, spawn, 4, 0.3);
                ctx.onLand(creeper, where -> {
                    if (ctx.breakBlocks()) {
                        creeper.explode();
                    } else {
                        creeper.remove();
                        ctx.explode(where, charged ? 6.0 : 3.0, false);
                    }
                });
            }
        });
    }
}
