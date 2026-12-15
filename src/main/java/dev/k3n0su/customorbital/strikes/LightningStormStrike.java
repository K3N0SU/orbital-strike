package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;

public final class LightningStormStrike implements Strike {

    @Override
    public String id() {
        return "lightning_storm";
    }

    @Override
    public String displayName() {
        return "<yellow><bold>Lightning Storm";
    }

    @Override
    public String description() {
        return "A tightening spiral of bolts: slow at the rim, frantic by the time it reaches you.";
    }

    @Override
    public Material icon() {
        return Material.LIGHTNING_ROD;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int bolts = ctx.getInt("bolts", 70);
        double radius = ctx.getDouble("radius", 20);
        double degreesPerBolt = ctx.getDouble("degrees-per-bolt", 47);
        int startPeriod = Math.max(1, ctx.getInt("start-period", 8));
        int endPeriod = Math.max(1, ctx.getInt("end-period", 1));

        timeline.at(0, () -> ctx.sound(Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 6.0f, 0.6f));

                        int capped = Math.min(bolts, Timeline.MAX_ACTIONS);
        for (Patterns.Bolt bolt : Patterns.lightningSpiral(capped, radius, degreesPerBolt, startPeriod, endPeriod)) {
            timeline.at(bolt.tick(), () -> {
                Location spot = ctx.surfaceNear(bolt.x(), bolt.z());
                if (ctx.breakBlocks()) {
                    ctx.world().strikeLightning(spot);
                } else {
                    ctx.world().strikeLightningEffect(spot);
                }
            });
        }
    }
}
