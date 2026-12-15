package dev.k3n0su.customorbital;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class OrbitalCommand implements CommandExecutor, TabCompleter {

    private static final String RELOAD_PERMISSION = "customorbital.reload";
    private static final List<String> SUBCOMMANDS = List.of("menu", "give", "fire", "list", "reload");

    private final CustomOrbitalPlugin plugin;

    public OrbitalCommand(CustomOrbitalPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, String @NotNull [] args) {
        String sub = args.length == 0 ? "menu" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "menu" -> menu(sender);
            case "give" -> give(sender, args);
            case "fire" -> fire(sender, args);
            case "list" -> list(sender);
            case "reload" -> reload(sender);
            default -> plugin.send(sender, "usage", Placeholder.unparsed("label", label));
        }
        return true;
    }

    private void menu(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            plugin.send(sender, "player-only");
            return;
        }
        if (!player.hasPermission(StrikeMenu.MENU_PERMISSION)) {
            plugin.send(sender, "no-permission");
            return;
        }
        plugin.menu().open(player, 0);
    }

    private void give(CommandSender sender, String[] args) {
        if (!sender.hasPermission(StrikeMenu.MENU_PERMISSION)) {
            plugin.send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.send(sender, "usage", Placeholder.unparsed("label", "orbital"));
            return;
        }
        Strike strike = plugin.strikes().get(args[1]);
        if (strike == null) {
            plugin.send(sender, "unknown-strike", Placeholder.unparsed("strike", args[1]));
            return;
        }

        Player recipient;
        if (args.length >= 3) {
            recipient = plugin.getServer().getPlayerExact(args[2]);
            if (recipient == null) {
                plugin.send(sender, "unknown-player", Placeholder.unparsed("player", args[2]));
                return;
            }
        } else if (sender instanceof Player player) {
            recipient = player;
        } else {
            plugin.send(sender, "player-only");
            return;
        }

        ItemStack rod = plugin.rods().build(strike);
        for (ItemStack leftover : recipient.getInventory().addItem(rod).values()) {
            recipient.getWorld().dropItemNaturally(recipient.getLocation(), leftover);
        }
        plugin.send(sender, "rod-given",
                Placeholder.unparsed("amount", "1"),
                Placeholder.parsed("strike", strike.displayName()));
    }

    private void fire(CommandSender sender, String[] args) {
        if (!sender.hasPermission(StrikeMenu.MENU_PERMISSION)) {
            plugin.send(sender, "no-permission");
            return;
        }
        if (args.length < 2) {
            plugin.send(sender, "usage", Placeholder.unparsed("label", "orbital"));
            return;
        }
        Strike strike = plugin.strikes().get(args[1]);
        if (strike == null) {
            plugin.send(sender, "unknown-strike", Placeholder.unparsed("strike", args[1]));
            return;
        }

        Player caster = sender instanceof Player player ? player : null;
        Location target;
        if (args.length >= 5) {
            World world = args.length >= 6 ? plugin.getServer().getWorld(args[5])
                    : caster != null ? caster.getWorld() : null;
            if (world == null) {
                plugin.send(sender, "bad-coords");
                return;
            }
            double[] coords = CommandArgs.parseCoordinates(args[2], args[3], args[4]);
            if (coords == null) {
                plugin.send(sender, "bad-coords");
                return;
            }
            target = new Location(world, coords[0], coords[1], coords[2]);
        } else if (caster != null) {
            target = Targeting.resolve(caster, plugin.settings().maxTargetRange());
            if (target == null) {
                plugin.send(sender, "no-target",
                        Placeholder.unparsed("range", String.valueOf((int) plugin.settings().maxTargetRange())));
                return;
            }
        } else {
            plugin.send(sender, "bad-coords");
            return;
        }

        StrikeManager.Result result = plugin.strikeManager().launch(strike, target, caster);
        if (result != StrikeManager.Result.OK) {
            plugin.send(sender, switch (result) {
                case DISABLED_WORLD -> "disabled-world";
                case DISABLED_STRIKE -> "disabled-strike";
                case TOO_MANY_STRIKES -> "too-many-strikes";
                default -> "no-target";
            }, Placeholder.unparsed("strike", strike.id()));
            return;
        }
        plugin.announceIncoming(strike, target);
    }

    private void list(CommandSender sender) {
        plugin.send(sender, "list-header", Placeholder.unparsed("count", String.valueOf(plugin.strikes().size())));
        for (Strike strike : plugin.strikes().all()) {
            plugin.send(sender, "list-entry",
                    Placeholder.unparsed("id", strike.id()),
                    Placeholder.parsed("name", strike.displayName()),
                    Placeholder.unparsed("description", strike.description()));
        }
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission(RELOAD_PERMISSION)) {
            plugin.send(sender, "no-permission");
            return;
        }
        plugin.loadSettings();
        plugin.send(sender, "reloaded",
                Placeholder.unparsed("count", String.valueOf(plugin.strikes().size())),
                Placeholder.unparsed("active", String.valueOf(plugin.strikeManager().activeCount())));
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                      @NotNull String label, String @NotNull [] args) {
        boolean canUseArsenal = sender.hasPermission(StrikeMenu.MENU_PERMISSION);
        if (args.length == 1) {
            List<String> allowed = new ArrayList<>();
            for (String sub : SUBCOMMANDS) {
                if (sub.equals("list")
                        || (sub.equals("reload") ? sender.hasPermission(RELOAD_PERMISSION) : canUseArsenal)) {
                    allowed.add(sub);
                }
            }
            return CommandArgs.prefixed(allowed, args[0]);
        }
        if (!canUseArsenal) {
            return Collections.emptyList();
        }
        String sub = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2 && (sub.equals("give") || sub.equals("fire"))) {
            return CommandArgs.prefixed(plugin.strikes().ids(), args[1]);
        }
        if (args.length == 3 && sub.equals("give")) {
            List<String> names = new ArrayList<>();
            plugin.getServer().getOnlinePlayers().forEach(p -> names.add(p.getName()));
            return CommandArgs.prefixed(names, args[2]);
        }
        if (args.length == 6 && sub.equals("fire")) {
            List<String> worlds = new ArrayList<>();
            plugin.getServer().getWorlds().forEach(w -> worlds.add(w.getName()));
            return CommandArgs.prefixed(worlds, args[5]);
        }
        return Collections.emptyList();
    }
}
