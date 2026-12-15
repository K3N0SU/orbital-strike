package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Wither;

public final class WitherStormStrike implements Strike {

    @Override
    public String id() {
        return "wither_storm";
    }

    @Override
    public String displayName() {
        return "<black><bold>Wither Storm";
    }

    @Override
    public String description() {
        return "Delivers live withers to the target. They stay after the dust settles.";
    }

    @Override
    public Material icon() {
        return Material.WITHER_SKELETON_SKULL;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = Math.max(1, Math.min(10, ctx.getInt("count", 1)));
        int height = ctx.getInt("height", 12);
        double radius = ctx.getDouble("radius", 6);
        int period = Math.max(1, ctx.getInt("ticks-between", 30));

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_WITHER_SPAWN, 6.0f, 0.7f));

        timeline.repeat(0, count, period, i -> {
            Location spawn = count == 1
                    ? ctx.target().add(0, height, 0)
                    : ctx.ring(radius, i, count).add(0, height, 0);
            ctx.particle(Particle.SOUL_FIRE_FLAME, spawn, 40, 1.5);
            ctx.soundAt(spawn, Sound.ENTITY_WITHER_AMBIENT, 4.0f, 0.5f);
            ctx.spawn(spawn, Wither.class, wither -> {
                wither.customName(Component.text("Orbital Wither", NamedTextColor.DARK_GRAY));
                wither.setCustomNameVisible(true);
                wither.setPersistent(true);
            });
        });
    }
}
