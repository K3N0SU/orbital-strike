package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Ballistics;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Chicken;
import org.bukkit.entity.TNTPrimed;

public final class ChickenBombStrike implements Strike {

    @Override
    public String id() {
        return "chicken_bomb";
    }

    @Override
    public String displayName() {
        return "<light_purple><bold>Chicken Bomb";
    }

    @Override
    public String description() {
        return "Chickens carrying live charges. They flutter, they drift, they detonate.";
    }

    @Override
    public Material icon() {
        return Material.EGG;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 40);
        double radius = ctx.getDouble("radius", 12);
        int perWave = Math.max(1, ctx.getInt("per-wave", 4));
        int period = Math.max(1, ctx.getInt("ticks-per-wave", 4));
        int jitter = Math.max(1, ctx.getInt("fuse-jitter", 12));
        double dropSpeed = ctx.getDouble("drop-speed", 0.8);
        int height = ctx.getInt("height", 60);

        int waves = Math.max(1, count / perWave);
        int longestFuse = Ballistics.fallTicks(height, dropSpeed) + jitter;

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_CHICKEN_HURT, 4.0f, 1.8f));

        timeline.repeat(0, waves, period, wave -> {
            for (int i = 0; i < perWave; i++) {
                Location spawn = ctx.disk(radius).add(0, height, 0);
                                                                TNTPrimed charge = ctx.dropTnt(spawn, height, 4.0, dropSpeed, ctx.rng().nextInt(jitter));
                Chicken chicken = ctx.spawn(spawn.clone(), Chicken.class, c -> {
                    c.setPersistent(false);
                    c.setInvulnerable(true);
                    c.setSilent(false);
                });
                if (chicken == null) {
                    continue;
                }
                if (charge != null) {
                    charge.addPassenger(chicken);
                }
                                                ctx.removeLater(chicken, longestFuse + 5);
            }
        });
    }
}
