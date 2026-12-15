# CustomOrbital

CustomOrbital is a Paper plugin that adds an orbital strike cannon with 30 payloads. Admins pick a payload from a chest menu and get a single-use targeting rod; right-clicking the rod marks whatever the player is looking at, a beam of light shows the impact point for a few seconds, and then the payload arrives. Payloads range from TNT bombardments and drill shafts to creeper rain, a black hole, a tsunami and a sculk infestation. Every payload is configurable, and server-wide switches control terrain damage, explosion power and how many entities strikes may spawn.

![The 30 payloads](docs/arsenal.png)

## Features

- 30 payloads in six families: explosive, mob, projectile and beam, elemental and weather, physics, and transmutation (see the image above, or run `/orbital list`).
- Targeting rods (blaze rods) that carry the payload id in the item's persistent data, so renaming an item in an anvil does not create or change a rod.
- Paged arsenal menu: click an icon for one rod, shift-click for 16.
- `/orbital fire` to launch at the crosshair or at explicit coordinates, from a player or the console.
- When the crosshair is not on a block, the target is the point `max-target-range` blocks along the look direction, dropped onto the terrain.
- A warm-up period (`impact-delay-ticks`) with a column of particles and a repeating drum sound at the impact point. Everyone within twice `max-target-range` of the target is told a strike is incoming.
- `break-blocks: false` turns every payload into a terrain-safe version: explosions keep their entity damage and knockback but break no blocks and start no fires, TNT is replaced by equivalent explosions, block-placing payloads do nothing to the terrain, and thrown or falling blocks vanish when they land. Mobs a payload leaves behind (withers, drop pod troopers, an optional warden) still behave like normal mobs.
- Lag limits: a server-wide entity budget per tick, a per-strike entity cap, an optional cap on concurrent strikes, a ceiling of 20,000 scheduled actions per strike, and a cap of 80,000 blocks for sphere-shaped effects.
- All strikes run from one repeating task. On reload they keep the settings they started with; on plugin disable every strike in flight is cancelled, temporary entities (ghast fleet, chickens, breeze escort, held wither skulls, payloads still falling) are removed and tsunami water is drained.
- Every message is MiniMessage and can be changed in `config.yml`.

## Requirements

- Paper 1.21.11 (the plugin is compiled against the Paper 1.21.11 API; other 1.21.x builds are untested)
- Java 21
- No other plugins required

## Installation

1. Download `CustomOrbital-<version>.jar` or build it (see below).
2. Put it in the server's `plugins/` folder.
3. Start the server once to generate `plugins/CustomOrbital/config.yml`.
4. Edit the config if needed and run `/orbital reload`.

## Commands and permissions

The command is `/orbital`, with aliases `/os` and `/strike`. Running it with no arguments opens the menu.

| Command | Permission | Description |
| --- | --- | --- |
| `/orbital` or `/orbital menu` | `customorbital.menu` | Opens the arsenal menu (players only). Taking a rod from the menu also needs this permission. |
| `/orbital give <type> [player]` | `customorbital.menu` | Gives one rod of a payload to yourself or to an online player. The console must name a player. |
| `/orbital fire <type>` | `customorbital.menu` | Fires a payload at your crosshair. |
| `/orbital fire <type> <x> <y> <z> [world]` | `customorbital.menu` | Fires a payload at coordinates. Players default to their own world; the console must give a world. |
| `/orbital list` | none | Lists every payload id with its description. |
| `/orbital reload` | `customorbital.reload` | Reloads `config.yml`. |

| Permission | Default | Description |
| --- | --- | --- |
| `customorbital.use` | op | Fire a targeting rod by right-clicking it. |
| `customorbital.menu` | op | Open the menu, take rods from it, use `/orbital give` and `/orbital fire`. |
| `customorbital.reload` | op | Use `/orbital reload`. |

Coordinates must be finite numbers within the world border limit (29,999,984 horizontally, 4096 vertically). Tab completion offers subcommands, payload ids, online players and world names, filtered by the sender's permissions.

A rod is consumed only when the strike actually launches; if there is no valid target, the world is disabled, the payload is disabled or too many strikes are running, the player keeps the rod.

## Configuration

The file is `plugins/CustomOrbital/config.yml`. Missing keys fall back to the defaults below. Times are in ticks (20 ticks = 1 second) unless the key says seconds.

### `global`

| Key | Default | Meaning |
| --- | --- | --- |
| `break-blocks` | `true` | Master switch for terrain damage. When `false`, payloads keep their particles, sounds, entity damage and knockback but leave terrain untouched and start no fires. |
| `power-scale` | `1.0` | Multiplier for every explosion power. Clamped to 0 to 10; the resulting power is capped at 200. |
| `max-target-range` | `200` | How far a rod or `/orbital fire` looks for a target, in blocks. Clamped to 1 to 512. |
| `impact-delay-ticks` | `60` | Warm-up between firing and the payload arriving. Clamped to 0 to 1200. |
| `spawn-height` | `50` | Default spawn altitude above the target for payloads that read `height` (nuke, cluster, carpet_run) when their own `height` is not set. Clamped to 1 to 320. |
| `entities-per-tick` | `40` | Server-wide limit on entities spawned per tick across all strikes. Clamped to 1 to 2000. |
| `max-entities-per-strike` | `600` | Limit on entities a single strike may spawn. Clamped to 1 to 20000. |
| `max-concurrent-strikes` | `0` | Limit on strikes running at once. `0` means no limit. |
| `consume-rod` | `true` | Whether firing a rod uses it up. |
| `disabled-worlds` | `[]` | World names (case-insensitive) where strikes are refused. |

### `messages`

All values are MiniMessage strings. Set a message to `""` to silence it.

| Key | Placeholders | Sent when |
| --- | --- | --- |
| `no-permission` | | The sender lacks the permission for an action. |
| `no-target` | `<range>` | Nothing could be targeted within range. |
| `unknown-strike` | `<strike>` | The payload id does not exist. |
| `unknown-player` | `<player>` | `/orbital give` names a player who is not online. |
| `player-only` | | A console sender uses a player-only form. |
| `bad-coords` | | Coordinates or world are missing or invalid. |
| `disabled-world` | | The target world is in `disabled-worlds`. |
| `disabled-strike` | `<strike>` | The payload has `enabled: false`. |
| `too-many-strikes` | | `max-concurrent-strikes` has been reached. |
| `rod-given` | `<amount>`, `<strike>` | A rod is handed out. |
| `incoming` | `<strike>`, `<x>`, `<y>`, `<z>` | A strike is launched (sent to nearby players). |
| `reloaded` | `<count>`, `<active>` | After `/orbital reload`. |
| `usage` | `<label>` | Unknown subcommand or missing payload id. |
| `list-header` | `<count>` | First line of `/orbital list`. |
| `list-entry` | `<id>`, `<name>`, `<description>` | One line per payload in `/orbital list`. |

### `strikes`

Each payload has a section under `strikes.<id>`. Every section accepts `enabled` (default `true`); a disabled payload still shows in the menu but refuses to fire. Heights are blocks above the target.

#### Explosive

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `nuke` | `rings` | `8` | Concentric rings of TNT. |
| | `tnt-per-ring` | `3` | Shells in the two innermost rings; further rings get `tnt-per-ring` times their index (counting from 0). |
| | `ring-spacing` | `4.0` | Blocks between rings. |
| | `drop-speed` | `1.0` | Initial downward speed of each shell. Fuses are computed from the drop. |
| | `fuse-jitter` | `20` | Random extra fuse ticks per shell. |
| | `shockwave-rings` | `6` | Rings of ground-level explosions after the bombardment. |
| | `height` | `spawn-height` | Release altitude. |
| `stab` | `depth` | `320` | Depth of the shaft in blocks. |
| | `spacing` | `3` | Blocks between charge groups. |
| | `tnt-per-step` | `5` | TNT per group. |
| | `fuse-ticks` | `10` | Fuse of each TNT. |
| `cluster` | `first-split` | `8` | Sub-munitions from the first split. |
| | `second-split` | `6` | Bomblets from each sub-munition. |
| | `spread` | `0.55` | Sideways speed of the split. |
| | `height` | `spawn-height` | Release altitude. |
| `carpet_run` | `length` | `120` | Length of the run in blocks, centred on the target, along the caster's facing (east for console). |
| | `step` | `4.0` | Blocks between drops. |
| | `width` | `4.0` | Sideways scatter. |
| | `tnt-per-step` | `2` | TNT per drop. |
| | `ticks-per-step` | `2` | Ticks between drops. |
| | `drop-speed` | `1.0` | Initial downward speed. |
| | `height` | `spawn-height` | Release altitude. |
| `spiral_drill` | `radius` | `3.5` | Helix radius. |
| | `degrees-per-step` | `25` | Rotation per step. |
| | `drop-per-step` | `2.0` | Blocks descended per step. |
| | `steps` | `100` | Number of steps. |
| | `arms` | `2` | Charges per step, spaced around the axis. |
| | `ticks-per-step` | `2` | Ticks between steps. |
| `mass_driver` | `power` | `25` | Explosion power of the impact. |
| | `descent-ticks` | `10` | Ticks the slug takes to arrive. |
| | `start-height` | `140` | Where the slug's trail starts. |
| | `debris-radius` | `9` | Radius at which surface blocks are thrown out. |
| | `debris-count` | `60` | Debris blocks thrown. |

#### Mob

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `creeper_rain` | `count` | `60` | Total creepers. |
| | `radius` | `14` | Spread radius. |
| | `per-wave` | `4` | Creepers per wave. |
| | `ticks-per-wave` | `3` | Ticks between waves. |
| | `charged` | `true` | Spawn charged creepers. |
| | `height` | `60` | Spawn altitude. |
| `chicken_bomb` | `count` | `40` | Total chickens (each riding a TNT). |
| | `radius` | `12` | Spread radius. |
| | `per-wave` | `4` | Chickens per wave. |
| | `ticks-per-wave` | `4` | Ticks between waves. |
| | `drop-speed` | `0.8` | Initial downward speed of the TNT. |
| | `fuse-jitter` | `12` | Random extra fuse ticks. |
| | `height` | `60` | Spawn altitude. |
| `ghast_fleet` | `ghasts` | `6` | Ghasts in the ring. They are invulnerable and removed when the run ends. |
| | `radius` | `18` | Ring radius. |
| | `height` | `40` | Altitude. |
| | `volleys` | `10` | Fireball volleys. |
| | `ticks-per-volley` | `20` | Ticks between volleys (minimum 5). |
| | `scatter` | `5.0` | Aim scatter around the target. |
| `drop_pods` | `pods` | `4` | Pods. |
| | `troops-per-pod` | `4` | Armoured husks per pod. They are persistent and drop no equipment. |
| | `radius` | `8` | Ring radius of the landing points. |
| | `descent-ticks` | `12` | Ticks each pod takes to land. |
| | `start-height` | `90` | Where the descent trail starts. |
| | `impact-power` | `3.0` | Explosion power at each landing. |
| `wither_storm` | `count` | `1` | Withers to spawn, clamped to 1 to 10. They stay after the strike. |
| | `height` | `12` | Spawn altitude. |
| | `radius` | `6` | Ring radius when more than one. |
| | `ticks-between` | `30` | Ticks between withers. |
| `breeze_barrage` | `wind-charges` | `90` | Total wind charges. |
| | `breezes` | `4` | Breezes spawned around the target. |
| | `radius` | `14` | Spread radius. |
| | `height` | `45` | Wind charge altitude. |
| | `per-wave` | `6` | Wind charges per wave. |
| | `ticks-per-wave` | `3` | Ticks between waves. |
| | `breeze-lifetime-ticks` | `300` | How long the breezes live. |

#### Projectile and beam

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `skull_halo` | `skulls` | `20` | Skulls in the inner ring; ring *n* has `skulls * n`. |
| | `radius` | `12` | Inner ring radius; ring *n* has `radius * n`. |
| | `height` | `100` | Halo altitude. |
| | `speed` | `2.0` | Downward speed on release. |
| | `charged` | `true` | Blue (charged) skulls. |
| | `ticks-between-skulls` | `2` | Ticks between skulls appearing. |
| | `hold-ticks` | `20` | Pause after a ring is complete before it fires. |
| | `rings` | `1` | Number of rings. |
| `railgun` | `width` | `3` | Width of the square shaft. |
| | `damage` | `200` | Damage to living entities in the shaft. |
| | `beam-top` | `200` | Blocks above the target where the shaft starts. It runs down to the world floor. |
| `arrow_rain` | `count` | `600` | Total arrows. |
| | `radius` | `12` | Spread radius. |
| | `height` | `60` | Spawn altitude. |
| | `per-wave` | `25` | Arrows per wave. |
| | `ticks-per-wave` | `2` | Ticks between waves. |
| | `speed` | `2.5` | Downward speed. |
| | `damage` | `6.0` | Arrow base damage. |
| | `poison-seconds` | `6` | Poison II duration on hit. |
| `trident_storm` | `count` | `40` | Total tridents. |
| | `radius` | `12` | Spread radius. |
| | `height` | `55` | Spawn altitude. |
| | `ticks-between` | `4` | Ticks between tridents. |
| | `speed` | `2.5` | Downward speed. |
| | `damage` | `12.0` | Trident damage. |
| | `lightning` | `true` | Strike lightning where each trident lands (visual only when `break-blocks` is off). |
| `fireball_barrage` | `count` | `30` | Total fireballs. |
| | `ticks-between` | `4` | Ticks between fireballs. |
| | `standoff` | `70` | Horizontal distance the run launches from, on a random bearing. |
| | `height` | `45` | Launch altitude. |
| | `scatter` | `7.0` | Aim scatter around the target. |
| | `yield` | `3.0` | Fireball explosion yield (0 when `break-blocks` is off). |
| `shulker_swarm` | `waves` | `8` | Waves of bullets. |
| | `ticks-per-wave` | `10` | Ticks between waves. |
| | `bullets-per-target` | `2` | Bullets per living entity in range, per wave. |
| | `radius` | `16` | Radius in which entities are targeted. |
| | `height` | `30` | Bullet spawn altitude. |
| | `slam-speed` | `3.0` | Downward speed applied when levitation is removed at the end. |

#### Elemental and weather

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `lightning_storm` | `bolts` | `70` | Total bolts. |
| | `radius` | `20` | Starting radius of the spiral. |
| | `degrees-per-bolt` | `47` | Rotation between bolts. |
| | `start-period` | `8` | Ticks between the first bolts. |
| | `end-period` | `1` | Ticks between the last bolts. |
| `meteor_shower` | `count` | `35` | Meteors. |
| | `radius` | `18` | Spread radius. |
| | `height` | `70` | Spawn altitude. |
| | `ticks-between` | `5` | Ticks between meteors. |
| | `power` | `4.0` | Explosion power on landing. |
| | `lean` | `0.45` | Sideways drift, shared by all meteors. |
| | `fire` | `true` | Explosions start fires (only when `break-blocks` is on). |
| `firestorm` | `radius` | `20` | Final radius. |
| | `ring-step` | `2.0` | Blocks between rings. |
| | `ticks-per-ring` | `4` | Ticks between rings. |
| | `lava-chance` | `0.06` | Chance a ring position gets lava instead of fire. |
| | `burn-seconds` | `10` | Fire duration applied to entities caught. |
| `tsunami` | `radius` | `22` | Final radius. |
| | `ring-step` | `2.0` | Blocks between rings. |
| | `ticks-per-ring` | `3` | Ticks between rings. |
| | `wall-height` | `4` | Height of the water wall. |
| | `push` | `1.1` | Outward push on entities. |
| | `drain` | `true` | Remove the placed water afterwards. |
| | `drain-after-seconds` | `12` | Delay before draining. |
| `cryo_strike` | `radius` | `16` | Final radius. |
| | `ring-step` | `1.5` | Blocks between rings. |
| | `ticks-per-ring` | `2` | Ticks between rings. |
| | `freeze-seconds` | `10` | Freeze, slowness and mining fatigue duration. |
| | `slowness-amplifier` | `3` | Slowness amplifier. |
| | `blue-ice-chance` | `0.35` | Chance ground becomes blue ice instead of packed ice. |
| `acid_rain` | `clouds` | `24` | Acid clouds. |
| | `radius` | `16` | Spread radius. |
| | `ticks-between-clouds` | `8` | Ticks between clouds. |
| | `cloud-seconds` | `20` | Cloud lifetime. |
| | `cloud-radius` | `3.5` | Starting cloud radius. |
| | `corrosion-passes` | `4` | Passes of terrain decay (stone to gravel to sand to air). |
| | `ticks-per-corrosion-pass` | `30` | Ticks between passes. |
| | `corrosion-chance` | `0.5` | Chance each sampled block decays one step. |

#### Physics

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `black_hole` | `duration-ticks` | `100` | How long the pull lasts. |
| | `radius` | `20` | Pull radius. |
| | `pull` | `0.9` | Pull strength. |
| | `blocks-per-tick` | `6` | Surface blocks torn loose per tick. |
| | `implosion-power` | `12` | Explosion power of the final collapse. |
| `terrain_flip` | `radius` | `12` | Radius of ground thrown up. |
| | `depth` | `4` | Layers peeled up. |
| | `blocks-per-tick` | `30` | Blocks launched per tick (for 40 ticks). |
| | `lift` | `1.1` | Upward launch speed. |
| | `spread` | `0.35` | Sideways scatter. |
| `levitate_slam` | `radius` | `18` | Radius affected. |
| | `rise-seconds` | `5` | Levitation time before the slam. |
| | `levitation-amplifier` | `6` | Levitation amplifier. |
| | `slam-speed` | `3.5` | Downward speed at the slam. |
| | `slam-damage` | `0` | Extra damage at the slam. |
| `sonic_boom` | `waves` | `3` | Shockwaves. |
| | `ticks-between-waves` | `30` | Ticks between waves (minimum 4). |
| | `radius` | `26` | Final radius of each wave. |
| | `ring-step` | `2.5` | Blocks between rings. |
| | `ticks-per-ring` | `1` | Ticks between rings. |
| | `damage` | `14` | Damage per wave. |
| | `knockback` | `2.2` | Outward knockback. |

#### Transmutation

| Payload | Key | Default | Meaning |
| --- | --- | --- | --- |
| `glass_cannon` | `radius` | `12` | Sphere radius (capped at 48). |
| | `hold-ticks` | `30` | Time the glass sphere stands before shattering. |
| | `shatter-batches` | `10` | Batches the sphere is removed in, outside first, 2 ticks apart. |
| | `tinted` | `false` | Use tinted glass. |
| `sculk_bloom` | `radius` | `18` | Final radius. |
| | `ring-step` | `1.5` | Blocks between rings. |
| | `ticks-per-ring` | `3` | Ticks between rings. |
| | `sensor-chance` | `0.05` | Chance of a sculk sensor on a position. |
| | `shrieker-chance` | `0.03` | Chance of a sculk shrieker. |
| | `vein-chance` | `0.25` | Chance of sculk vein. |
| | `catalyst` | `true` | Place a sculk catalyst at the centre. |
| | `spawn-warden` | `false` | Spawn a persistent warden when the bloom finishes. |

## Building from source

```
./gradlew build
```

The jar is written to `build/libs/CustomOrbital-<version>.jar`. Unit tests run as part of the build.

```
./gradlew dist
```

copies the jar to `dist/CustomOrbital-<version>.jar`.

## License

MIT. See [LICENSE](LICENSE).
