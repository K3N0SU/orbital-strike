package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Ghast;
import org.bukkit.entity.LargeFireball;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public final class GhastFleetStrike implements Strike {

    @Override
    public String id() {
        return "ghast_fleet";
    }

    @Override
    public String displayName() {
        return "<white><bold>Ghast Fleet";
    }

    @Override
    public String description() {
        return "A ring of ghasts holds station overhead, bombards for ten seconds, then withdraws.";
    }

    @Override
    public Material icon() {
        return Material.GHAST_TEAR;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int ghasts = ctx.getInt("ghasts", 6);
        double radius = ctx.getDouble("radius", 18);
        int height = ctx.getInt("height", 40);
        int volleys = ctx.getInt("volleys", 10);
        int period = Math.max(5, ctx.getInt("ticks-per-volley", 20));
        double scatter = ctx.getDouble("scatter", 5.0);

        List<Ghast> fleet = new ArrayList<>();

        timeline.at(0, () -> {
            ctx.sound(Sound.ENTITY_GHAST_WARN, 4.0f, 0.6f);
            for (int i = 0; i < ghasts; i++) {
                Location station = ctx.ring(radius, i, ghasts).add(0, height, 0);
                Ghast ghast = ctx.spawn(station, Ghast.class, g -> {
                    g.setPersistent(false);
                                                            g.setInvulnerable(true);
                    g.setGravity(false);
                    g.setAware(false);
                });
                if (ghast != null) {
                    fleet.add(ghast);
                    ctx.removeLater(ghast, 20 + volleys * period + 20);
                }
            }
        });

        timeline.repeat(20, volleys, period, volley -> {
            for (Ghast ghast : fleet) {
                if (!ghast.isValid()) {
                    continue;
                }
                Location from = ghast.getLocation();
                Location aim = ctx.target().add(
                        (ctx.rng().nextDouble() - 0.5) * 2 * scatter, 0,
                        (ctx.rng().nextDouble() - 0.5) * 2 * scatter);
                Vector direction = aim.toVector().subtract(from.toVector()).normalize();
                ctx.spawn(from.clone().add(direction.clone().multiply(2)), LargeFireball.class, fb -> {
                    fb.setShooter(ghast);
                    fb.setDirection(direction);
                                        fb.setYield(ctx.breakBlocks() ? 3.0f : 0.0f);
                    fb.setIsIncendiary(ctx.breakBlocks());
                });
                ctx.soundAt(from, Sound.ENTITY_GHAST_SHOOT, 3.0f, 0.8f);
            }
        });

    }
}
