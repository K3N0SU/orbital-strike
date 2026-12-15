package dev.k3n0su.customorbital;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class PluginDescriptorTest {

    private static YamlConfiguration descriptor() throws Exception {
        try (Reader reader = new InputStreamReader(Objects.requireNonNull(
                PluginDescriptorTest.class.getClassLoader().getResourceAsStream("plugin.yml")),
                StandardCharsets.UTF_8)) {
            YamlConfiguration yml = new YamlConfiguration();
            yml.options().pathSeparator('/');
            yml.load(reader);
            return yml;
        }
    }

    @Test
    void mainClassAndVersionAreFilledIn() throws Exception {
        YamlConfiguration yml = descriptor();
        assertEquals(CustomOrbitalPlugin.class.getName(), yml.getString("main"));
        assertEquals("CustomOrbital", yml.getString("name"));
        String version = yml.getString("version");
        assertNotNull(version);
        assertFalse(version.contains("${"), version);
    }

    @Test
    void everyPermissionCheckedInCodeIsDeclared() throws Exception {
        ConfigurationSection permissions = descriptor().getConfigurationSection("permissions");
        assertNotNull(permissions);
        assertEquals(Set.of(RodListener.USE_PERMISSION, StrikeMenu.MENU_PERMISSION, "customorbital.reload"),
                permissions.getKeys(false));
        for (String key : permissions.getKeys(false)) {
            assertEquals("op", permissions.getString(key + "/default"), key);
        }
    }

    @Test
    void orbitalCommandIsDeclared() throws Exception {
        assertNotNull(descriptor().getConfigurationSection("commands/orbital"));
    }
}
