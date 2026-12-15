package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class ArrowRainStrike implements Strike {

    @Override
    public String id() {
        return "arrow_rain";
    }

    @Override
    public String displayName() {
        return "<dark_green><bold>Arrow Rain";
    }

    @Override
    public String description() {
        return "A dense downpour of poisoned arrows. The terrain survives; nothing under it does.";
    }

    @Override
    public Material icon() {
        return Material.TIPPED_ARROW;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 600);
        double radius = ctx.getDouble("radius", 12);
        int height = ctx.getInt("height", 60);
        int perWave = Math.max(1, ctx.getInt("per-wave", 25));
        int period = Math.max(1, ctx.getInt("ticks-per-wave", 2));
        double speed = ctx.getDouble("speed", 2.5);
        double damage = ctx.getDouble("damage", 6.0);
        int poisonSeconds = ctx.getInt("poison-seconds", 6);

        int waves = Math.max(1, count / perWave);
        timeline.at(0, () -> ctx.sound(Sound.ENTITY_ARROW_SHOOT, 4.0f, 0.6f));

        timeline.repeat(0, waves, period, wave -> {
            if (wave % 5 == 0) {
                ctx.sound(Sound.ENTITY_ARROW_SHOOT, 3.0f, 1.2f);
            }
            for (int i = 0; i < perWave; i++) {
                Location spawn = ctx.disk(radius).add(0, height, 0);
                ctx.spawn(spawn, Arrow.class, arrow -> {
                    arrow.setShooter(ctx.caster());
                    arrow.setDamage(damage);
                    arrow.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
                    arrow.setPersistent(false);
                    arrow.addCustomEffect(
                            new PotionEffect(PotionEffectType.POISON, poisonSeconds * 20, 1), true);
                    arrow.setVelocity(new Vector(
                            (ctx.rng().nextDouble() - 0.5) * 0.2, -speed, (ctx.rng().nextDouble() - 0.5) * 0.2));
                });
            }
        });
    }
}
