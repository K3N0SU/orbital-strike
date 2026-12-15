package dev.k3n0su.customorbital;

import java.util.Map;

public final class Messages {

    public static final Map<String, String> DEFAULTS = Map.ofEntries(
            Map.entry("no-permission", "<red>You do not have permission to do that."),
            Map.entry("no-target", "<red>No valid target within <white><range></white> blocks."),
            Map.entry("unknown-strike", "<red>Unknown strike '<white><strike></white>'. Try <white>/orbital list</white>."),
            Map.entry("unknown-player", "<red>Player '<white><player></white>' is not online."),
            Map.entry("player-only", "<red>That has to be run by a player, or with explicit coordinates."),
                        Map.entry("bad-coords", "<red>Usage: <white>/orbital fire TYPE [x y z] [world]</white>"),
            Map.entry("disabled-world", "<red>Orbital strikes are disabled in this world."),
            Map.entry("disabled-strike", "<red>The <white><strike></white> payload is disabled in the config."),
            Map.entry("too-many-strikes", "<red>Too many strikes already in flight. Wait for one to finish."),
            Map.entry("rod-given", "<green>Received <white><amount></white>x <reset><strike><green>."),
            Map.entry("incoming", "<dark_red><bold>INCOMING</bold> <reset><strike> <gray>at <white><x> <y> <z>"),
            Map.entry("reloaded", "<green>CustomOrbital reloaded: <white><count></white> payloads, <white><active></white> in flight."),
            Map.entry("usage", "<gray>Usage: <white>/<label> menu | give TYPE [player] | fire TYPE [x y z] | list | reload</white>"),
            Map.entry("list-header", "<gold><count> orbital payloads:"),
            Map.entry("list-entry", "<gray>- <white><id> <dark_gray>— <gray><description>"));

    private Messages() {
    }
}
