package dev.k3n0su.customorbital;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class Targeting {

    private Targeting() {
    }

    public static Location resolve(Player player, double range) {
        RayTraceResult hit = player.rayTraceBlocks(range, FluidCollisionMode.NEVER);
        if (hit != null && hit.getHitBlock() != null) {
            return hit.getHitBlock().getLocation().add(0.5, 1.0, 0.5);
        }

        World world = player.getWorld();
        Vector direction = player.getEyeLocation().getDirection();
        Location far = player.getEyeLocation().add(direction.multiply(range));
        int x = far.getBlockX();
        int z = far.getBlockZ();
        if (Math.abs(x) > 29_999_984 || Math.abs(z) > 29_999_984) {
            return null;
        }
        int y = world.getHighestBlockYAt(x, z) + 1;
        if (y <= world.getMinHeight()) {
            return null;
        }
        return new Location(world, x + 0.5, y, z + 0.5);
    }
}
