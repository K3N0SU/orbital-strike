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
import org.bukkit.entity.Husk;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public final class DropPodsStrike implements Strike {

    @Override
    public String id() {
        return "drop_pods";
    }

    @Override
    public String displayName() {
        return "<dark_aqua><bold>Drop Pods";
    }

    @Override
    public String description() {
        return "Orbital pods slam into the ground and disgorge an armoured squad on impact.";
    }

    @Override
    public Material icon() {
        return Material.IRON_CHESTPLATE;
    }

    @Override
    public void build(Timeline timeline, StrikeContext ctx) {
        int pods = ctx.getInt("pods", 4);
        int perPod = ctx.getInt("troops-per-pod", 4);
        double radius = ctx.getDouble("radius", 8);
        int descentTicks = Math.max(1, ctx.getInt("descent-ticks", 12));
        int startHeight = ctx.getInt("start-height", 90);
        double impactPower = ctx.getDouble("impact-power", 3.0);

        double perTick = (double) startHeight / descentTicks;

        for (int pod = 0; pod < pods; pod++) {
            int index = pod;
            int launchTick = pod * 6;
            Location landing = ctx.ring(radius, pod, pods);

            timeline.at(launchTick, () -> ctx.soundAt(landing.clone().add(0, startHeight, 0),
                    Sound.ENTITY_IRON_GOLEM_DAMAGE, 4.0f, 0.6f));

            timeline.repeat(launchTick, descentTicks, 1, step -> {
                Location head = landing.clone().add(0, startHeight - step * perTick, 0);
                ctx.particle(Particle.FLAME, head, 10, 0.5);
                ctx.particle(Particle.LARGE_SMOKE, head, 6, 0.4);
            });

            timeline.at(launchTick + descentTicks, () -> {
                Location impact = ctx.surfaceNear(landing.getX() - ctx.target().getX(),
                        landing.getZ() - ctx.target().getZ());
                ctx.explode(impact, impactPower, false);
                ctx.particle(Particle.EXPLOSION, impact, 6, 1.5);
                ctx.soundAt(impact, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.7f);
                for (int i = 0; i < perPod; i++) {
                    spawnTrooper(ctx, impact.clone().add(
                            (ctx.rng().nextDouble() - 0.5) * 3, 1, (ctx.rng().nextDouble() - 0.5) * 3), index);
                }
            });
        }
    }

    private void spawnTrooper(StrikeContext ctx, Location loc, int podIndex) {
        ctx.spawn(loc, Husk.class, husk -> {
            husk.customName(Component.text("Orbital Trooper " + (podIndex + 1), NamedTextColor.AQUA));
            husk.setCustomNameVisible(false);
            husk.setPersistent(true);
            husk.setShouldBurnInDay(false);
            EntityEquipment gear = husk.getEquipment();
            if (gear == null) {
                return;
            }
            gear.setHelmet(new ItemStack(Material.IRON_HELMET));
            gear.setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
            gear.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
            gear.setHelmetDropChance(0.0f);
            gear.setChestplateDropChance(0.0f);
            gear.setItemInMainHandDropChance(0.0f);
        });
    }
}
