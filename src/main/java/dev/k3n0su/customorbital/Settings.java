package dev.k3n0su.customorbital;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public record Settings(
        boolean breakBlocks,
        double powerScale,
        double maxTargetRange,
        int impactDelayTicks,
        int spawnHeight,
        int entitiesPerTick,
        int maxEntitiesPerStrike,
        int maxConcurrentStrikes,
        Set<String> disabledWorlds,
        boolean consumeRod) {

    public static Settings load(FileConfiguration config) {
        List<String> worlds = config.getStringList("global.disabled-worlds");
        return new Settings(
                config.getBoolean("global.break-blocks", true),
                clamp(config.getDouble("global.power-scale", 1.0), 0.0, 10.0),
                clamp(config.getDouble("global.max-target-range", 200.0), 1.0, 512.0),
                (int) clamp(config.getInt("global.impact-delay-ticks", 60), 0, 20 * 60),
                (int) clamp(config.getInt("global.spawn-height", 50), 1, 320),
                (int) clamp(config.getInt("global.entities-per-tick", 40), 1, 2000),
                (int) clamp(config.getInt("global.max-entities-per-strike", 600), 1, 20000),
                Math.max(0, config.getInt("global.max-concurrent-strikes", 0)),
                worlds.stream().map(w -> w.toLowerCase(Locale.ROOT)).collect(Collectors.toUnmodifiableSet()),
                config.getBoolean("global.consume-rod", true));
    }

    public boolean worldAllowed(String worldName) {
        return !disabledWorlds.contains(worldName.toLowerCase(Locale.ROOT));
    }

    public float scale(double power) {
        return (float) clamp(power * powerScale, 0.0, 200.0);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
