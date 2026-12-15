package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Trident;
import org.bukkit.util.Vector;

public final class TridentStormStrike implements Strike {

    @Override
    public String id() {
        return "trident_storm";
    }

    @Override
    public String displayName() {
        return "<blue><bold>Trident Storm";
    }

    @Override
    public String description() {
        return "Channeling tridents rain down, each calling a lightning bolt where it lands.";
    }

    @Override
    public Material icon() {
        return Material.TRIDENT;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int count = ctx.getInt("count", 40);
        double radius = ctx.getDouble("radius", 12);
        int height = ctx.getInt("height", 55);
        int period = Math.max(1, ctx.getInt("ticks-between", 4));
        double speed = ctx.getDouble("speed", 2.5);
        double damage = ctx.getDouble("damage", 12.0);
        boolean lightning = ctx.getBool("lightning", true);

        timeline.at(0, () -> ctx.sound(Sound.ITEM_TRIDENT_THROW, 4.0f, 0.7f));

        timeline.repeat(0, count, period, i -> {
            Location spawn = ctx.disk(radius).add(0, height, 0);
            Trident trident = ctx.spawn(spawn, Trident.class, t -> {
                t.setShooter(ctx.caster());
                t.setDamage(damage);
                t.setPickupStatus(AbstractArrow.PickupStatus.DISALLOWED);
                t.setPersistent(false);
                t.setVelocity(new Vector(
                        (ctx.rng().nextDouble() - 0.5) * 0.2, -speed, (ctx.rng().nextDouble() - 0.5) * 0.2));
            });
            if (trident == null) {
                return;
            }
            ctx.soundAt(spawn, Sound.ITEM_TRIDENT_THROW, 1.5f, 1.4f);
            if (!lightning) {
                return;
            }
            ctx.onLand(trident, where -> {
                trident.remove();
                if (ctx.breakBlocks()) {
                    ctx.world().strikeLightning(where);
                } else {
                    ctx.world().strikeLightningEffect(where);
                }
            });
        });
    }
}
