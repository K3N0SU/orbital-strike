package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.WitherSkull;
import org.bukkit.util.Vector;

public final class SkullHaloStrike implements Strike {

    @Override
    public String id() {
        return "skull_halo";
    }

    @Override
    public String displayName() {
        return "<dark_purple><bold>Skull Halo";
    }

    @Override
    public String description() {
        return "A ring of blue wither skulls forms far overhead, holds, then fires straight down.";
    }

    @Override
    public Material icon() {
        return Material.WITHER_SKELETON_SKULL;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int skulls = ctx.getInt("skulls", 20);
        double radius = ctx.getDouble("radius", 12);
        int height = ctx.getInt("height", 100);
        double speed = ctx.getDouble("speed", 2.0);
        boolean charged = ctx.getBool("charged", true);
        int assemblePeriod = Math.max(1, ctx.getInt("ticks-between-skulls", 2));
        int holdTicks = ctx.getInt("hold-ticks", 20);
        int rings = Math.max(1, ctx.getInt("rings", 1));

        Location centre = ctx.target().add(0, height, 0);

        timeline.at(0, () -> {
            ctx.soundAt(centre, Sound.ENTITY_WITHER_SPAWN, 6.0f, 0.6f);
            ctx.sound(Sound.ENTITY_WITHER_AMBIENT, 4.0f, 0.4f);
        });

        for (int ring = 0; ring < rings; ring++) {
            double ringRadius = radius * (ring + 1);
            int ringSkulls = skulls * (ring + 1);
            int ringOffset = ring * 10;
            for (int i = 0; i < ringSkulls; i++) {
                int index = i;
                int assembleAt = ringOffset + i * assemblePeriod;
                timeline.at(assembleAt, () -> {
                    Location spot = ctx.ringAt(centre, ringRadius, index, ringSkulls);
                    WitherSkull skull = ctx.spawn(spot, WitherSkull.class, s -> {
                        s.setCharged(charged);
                        s.setShooter(ctx.caster());
                                                                                                s.setGravity(false);
                        s.setVelocity(new Vector(0, 0, 0));
                        s.setYield(ctx.breakBlocks() ? 1.0f : 0.0f);
                        s.setIsIncendiary(false);
                    });
                    ctx.particle(Particle.SOUL_FIRE_FLAME, spot, 6, 0.3);
                    ctx.soundAt(spot, Sound.ENTITY_WITHER_SHOOT, 1.5f, 1.6f);
                    if (skull == null) {
                        return;
                    }
                    ctx.holdUntilReleased(skull);
                                        int wait = (ringSkulls - index) * assemblePeriod + holdTicks;
                    ctx.later(wait, () -> {
                        ctx.release(skull);
                        if (!skull.isValid()) {
                            return;
                        }
                        skull.setGravity(false);
                        skull.setDirection(new Vector(0, -1, 0));
                        skull.setVelocity(new Vector(0, -speed, 0));
                    });
                });
            }
        }

        int release = rings * 10 + skulls * assemblePeriod + holdTicks;
        timeline.at(release, () -> ctx.soundAt(centre, Sound.ENTITY_WITHER_SHOOT, 6.0f, 0.5f));
    }
}
