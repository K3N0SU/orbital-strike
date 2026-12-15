package dev.k3n0su.customorbital;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsTest {

    private static Settings load(String yaml) throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(yaml);
        return Settings.load(config);
    }

    @Test
    void emptyConfigFallsBackToDefaults() throws Exception {
        Settings settings = load("");
        assertTrue(settings.breakBlocks());
        assertEquals(1.0, settings.powerScale());
        assertEquals(200.0, settings.maxTargetRange());
        assertEquals(60, settings.impactDelayTicks());
        assertEquals(50, settings.spawnHeight());
        assertEquals(40, settings.entitiesPerTick());
        assertEquals(600, settings.maxEntitiesPerStrike());
        assertEquals(0, settings.maxConcurrentStrikes());
        assertTrue(settings.disabledWorlds().isEmpty());
        assertTrue(settings.consumeRod());
    }

    @Test
    void outOfRangeValuesAreClamped() throws Exception {
        Settings settings = load("""
                global:
                  power-scale: 50
                  max-target-range: 0
                  impact-delay-ticks: -5
                  spawn-height: 9999
                  entities-per-tick: 0
                  max-entities-per-strike: 1000000
                  max-concurrent-strikes: -3
                """);
        assertEquals(10.0, settings.powerScale());
        assertEquals(1.0, settings.maxTargetRange());
        assertEquals(0, settings.impactDelayTicks());
        assertEquals(320, settings.spawnHeight());
        assertEquals(1, settings.entitiesPerTick());
        assertEquals(20000, settings.maxEntitiesPerStrike());
        assertEquals(0, settings.maxConcurrentStrikes());
    }

    @Test
    void disabledWorldsAreCaseInsensitive() throws Exception {
        Settings settings = load("""
                global:
                  disabled-worlds: [World_Nether, spawn]
                """);
        assertFalse(settings.worldAllowed("world_nether"));
        assertFalse(settings.worldAllowed("SPAWN"));
        assertTrue(settings.worldAllowed("world"));
    }

    @Test
    void powerScaleMultipliesAndClampsExplosionPower() throws Exception {
        assertEquals(2.0f, load("global:\n  power-scale: 0.5\n").scale(4.0));
        assertEquals(0.0f, load("global:\n  power-scale: 0\n").scale(25));
        assertEquals(200.0f, load("global:\n  power-scale: 10\n").scale(25));
        assertEquals(0.0f, load("").scale(-4));
    }

    @Test
    void bundledConfigMatchesCodeDefaults() throws Exception {
        try (var in = SettingsTest.class.getClassLoader().getResourceAsStream("config.yml");
             var reader = new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
            Settings bundled = Settings.load(YamlConfiguration.loadConfiguration(reader));
            assertEquals(load(""), bundled);
            assertEquals(List.of(), List.copyOf(bundled.disabledWorlds()));
        }
    }
}
