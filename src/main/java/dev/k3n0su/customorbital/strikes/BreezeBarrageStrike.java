package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Breeze;
import org.bukkit.entity.WindCharge;
import org.bukkit.util.Vector;

public final class BreezeBarrageStrike implements Strike {

    @Override
    public String id() {
        return "breeze_barrage";
    }

    @Override
    public String displayName() {
        return "<aqua><bold>Breeze Barrage";
    }

    @Override
    public String description() {
        return "A downpour of wind charges and a breeze escort. Nothing stays on the ground.";
    }

    @Override
    public Material icon() {
        return Material.WIND_CHARGE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int charges = ctx.getInt("wind-charges", 90);
        int breezes = ctx.getInt("breezes", 4);
        double radius = ctx.getDouble("radius", 14);
        int height = ctx.getInt("height", 45);
        int perWave = Math.max(1, ctx.getInt("per-wave", 6));
        int period = Math.max(1, ctx.getInt("ticks-per-wave", 3));
        int breezeLifetime = ctx.getInt("breeze-lifetime-ticks", 300);

        timeline.at(0, () -> {
            ctx.sound(Sound.ENTITY_BREEZE_IDLE_AIR, 4.0f, 0.7f);
            for (int i = 0; i < breezes; i++) {
                Location spawn = ctx.surfaceRing(radius * 0.6, i, breezes);
                Breeze breeze = ctx.spawn(spawn, Breeze.class, b -> b.setPersistent(false));
                ctx.removeLater(breeze, breezeLifetime);
            }
        });

        int waves = Math.max(1, charges / perWave);
        timeline.repeat(0, waves, period, wave -> {
            for (int i = 0; i < perWave; i++) {
                Location spawn = ctx.disk(radius).add(0, height, 0);
                ctx.spawn(spawn, WindCharge.class, charge -> charge.setDirection(new Vector(0, -1, 0)));
                ctx.particle(Particle.GUST, spawn, 1, 0.2);
            }
        });
    }
}
