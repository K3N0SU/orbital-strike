package dev.k3n0su.customorbital.strikes;

import dev.k3n0su.customorbital.Strike;
import dev.k3n0su.customorbital.StrikeContext;
import dev.k3n0su.customorbital.Timeline;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;

public final class StabStrike implements Strike {

    @Override
    public String id() {
        return "stab";
    }

    @Override
    public String displayName() {
        return "<dark_red><bold>Stab Shot";
    }

    @Override
    public String description() {
        return "A vertical drilling column that bores a shaft straight down to bedrock.";
    }

    @Override
    public Material icon() {
        return Material.NETHERITE_PICKAXE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int depth = ctx.getInt("depth", 320);
        int spacing = Math.max(1, ctx.getInt("spacing", 3));
        int perStep = ctx.getInt("tnt-per-step", 5);
        int fuse = ctx.getInt("fuse-ticks", 10);
        int minY = ctx.world().getMinHeight() + 1;

        int steps = depth / spacing;
        timeline.at(0, () -> ctx.sound(Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.3f));

        timeline.repeat(0, steps, 1, step -> {
            double y = ctx.target().getY() - (double) step * spacing;
            if (y < minY) {
                return;
            }
            for (int i = 0; i < perStep; i++) {
                Location loc = ctx.target();
                loc.setY(y);
                loc.add((ctx.rng().nextDouble() - 0.5) * 2.0, 0, (ctx.rng().nextDouble() - 0.5) * 2.0);
                ctx.tnt(loc, fuse, 4.0);
            }
        });
    }
}
