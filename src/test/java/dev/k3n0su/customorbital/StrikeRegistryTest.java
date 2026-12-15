package dev.k3n0su.customorbital;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StrikeRegistryTest {

    private final StrikeRegistry registry = new StrikeRegistry();

    private static YamlConfiguration bundledConfig() throws Exception {
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(
                StrikeRegistryTest.class.getClassLoader().getResourceAsStream("config.yml")),
                StandardCharsets.UTF_8)) {
            return YamlConfiguration.loadConfiguration(reader);
        }
    }

    @Test
    void thirtyUniqueSnakeCaseIds() {
        assertEquals(30, registry.size());
        Set<String> ids = new HashSet<>(registry.ids());
        assertEquals(30, ids.size());
        for (String id : ids) {
            assertTrue(id.matches("[a-z]+(_[a-z]+)*"), id);
        }
    }

    @Test
    void lookupIsCaseInsensitiveAndNullSafe() {
        assertSame(registry.get("nuke"), registry.get("NuKe"));
        assertNull(registry.get(null));
        assertNull(registry.get("not_a_strike"));
    }

    @Test
    void orderedViewMatchesIds() {
        List<Strike> ordered = registry.ordered();
        for (int i = 0; i < ordered.size(); i++) {
            assertEquals(registry.ids().get(i), ordered.get(i).id());
        }
    }

    @Test
    void everyStrikeHasDisplayTextAndAConfigSection() throws Exception {
        ConfigurationSection strikes = bundledConfig().getConfigurationSection("strikes");
        assertNotNull(strikes);
        for (Strike strike : registry.all()) {
            assertTrue(!strike.displayName().isBlank() && !strike.description().isBlank(), strike.id());
            ConfigurationSection section = strikes.getConfigurationSection(strike.id());
            assertNotNull(section, strike.id());
            assertTrue(section.getBoolean("enabled", false), strike.id());
        }
        assertEquals(registry.size(), strikes.getKeys(false).size());
    }

    @Test
    void bundledConfigHasEveryMessageKey() throws Exception {
        ConfigurationSection messages = bundledConfig().getConfigurationSection("messages");
        assertNotNull(messages);
        assertEquals(Messages.DEFAULTS.keySet(), messages.getKeys(false));
    }
}
