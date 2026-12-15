package dev.k3n0su.customorbital;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public final class CustomOrbitalPlugin extends JavaPlugin {

    private static final MiniMessage MINI = MiniMessage.miniMessage();


    private final StrikeRegistry strikes = new StrikeRegistry();

    private Settings settings;
    private RodItems rods;
    private StrikeMenu menu;
    private StrikeManager strikeManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();

        rods = new RodItems(this);
        menu = new StrikeMenu(this);
        strikeManager = new StrikeManager(this);

        getServer().getPluginManager().registerEvents(new RodListener(this), this);
        getServer().getPluginManager().registerEvents(menu, this);

        PluginCommand command = getCommand("orbital");
        if (command != null) {
            OrbitalCommand executor = new OrbitalCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        strikeManager.start();
        getLogger().info("Ready with " + strikes.size() + " orbital payloads.");
    }

    @Override
    public void onDisable() {
        if (strikeManager != null) {
            strikeManager.cancelAll();
        }
    }

    public void loadSettings() {
        reloadConfig();
        settings = Settings.load(getConfig());
    }

    public Settings settings() {
        return settings;
    }

    public StrikeRegistry strikes() {
        return strikes;
    }

    public RodItems rods() {
        return rods;
    }

    public StrikeMenu menu() {
        return menu;
    }

    public StrikeManager strikeManager() {
        return strikeManager;
    }

    public void send(CommandSender recipient, String key, TagResolver... resolvers) {
        String raw = getConfig().getString("messages." + key, Messages.DEFAULTS.get(key));
        if (raw == null || raw.isEmpty()) {
            return;
        }
        recipient.sendMessage(MINI.deserialize(raw, resolvers));
    }

    public void announceIncoming(Strike strike, Location target) {
        String raw = getConfig().getString("messages.incoming", Messages.DEFAULTS.get("incoming"));
        if (raw == null || raw.isEmpty()) {
            return;
        }
        Component message = MINI.deserialize(raw,
                Placeholder.parsed("strike", strike.displayName()),
                Placeholder.unparsed("x", String.valueOf(target.getBlockX())),
                Placeholder.unparsed("y", String.valueOf(target.getBlockY())),
                Placeholder.unparsed("z", String.valueOf(target.getBlockZ())));

        double radius = settings.maxTargetRange() * 2;
        List<Player> recipients = new ArrayList<>();
        for (Player player : target.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(target) <= radius * radius) {
                recipients.add(player);
            }
        }
        recipients.forEach(player -> player.sendMessage(message));
    }
}
