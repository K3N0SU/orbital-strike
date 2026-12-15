package dev.k3n0su.customorbital;

import dev.k3n0su.customorbital.pattern.Ballistics;
import dev.k3n0su.customorbital.pattern.Offset;
import dev.k3n0su.customorbital.pattern.Patterns;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.logging.Level;

public final class StrikeContext {

    public static final int MAX_SPHERE_BLOCKS = 80_000;

    private static final class Landing {
        final Entity entity;
        final Consumer<Location> onLand;
        final int expiresAt;
        Location lastSeen;

        Landing(Entity entity, Consumer<Location> onLand, int expiresAt) {
            this.entity = entity;
            this.onLand = onLand;
            this.expiresAt = expiresAt;
            this.lastSeen = entity.getLocation();
        }
    }

    private final CustomOrbitalPlugin plugin;
    private final StrikeManager manager;
    private final Strike strike;
    private final Location target;
    private final World world;
    private final UUID casterId;
    private final ConfigurationSection section;
    private final Settings settings;
    private final Random rng = new Random();
    private final List<Landing> landings = new ArrayList<>();
    private final Set<Entity> temporary = new LinkedHashSet<>();
    private final List<Runnable> cancelCleanups = new ArrayList<>();

    private Timeline timeline;
    private int currentTick;
    private int spawned;

    StrikeContext(CustomOrbitalPlugin plugin, StrikeManager manager, Strike strike, Location target, Player caster) {
        this.plugin = plugin;
        this.manager = manager;
        this.strike = strike;
        this.target = target.clone();
        this.world = target.getWorld();
        this.casterId = caster == null ? null : caster.getUniqueId();
        this.settings = plugin.settings();
        this.section = plugin.getConfig().getConfigurationSection("strikes." + strike.id());
    }

    public World world() {
        return world;
    }

    public Location target() {
        return target.clone();
    }

    public Player caster() {
        return casterId == null ? null : plugin.getServer().getPlayer(casterId);
    }

    public Settings settings() {
        return settings;
    }

    public Random rng() {
        return rng;
    }

    public int currentTick() {
        return currentTick;
    }

    public boolean breakBlocks() {
        return settings.breakBlocks();
    }

    public int getInt(String key, int def) {
        return section == null ? def : section.getInt(key, def);
    }

    public double getDouble(String key, double def) {
        return section == null ? def : section.getDouble(key, def);
    }

    public boolean getBool(String key, boolean def) {
        return section == null ? def : section.getBoolean(key, def);
    }

    public int spawnHeight() {
        return getInt("height", settings.spawnHeight());
    }

    public void later(int delay, Runnable action) {
        timeline.at(currentTick + Math.max(0, delay), action);
    }

    public void onLand(Entity entity, int lifetimeTicks, Consumer<Location> onLand) {
        if (entity == null) {
            return;
        }
        landings.add(new Landing(entity, onLand, currentTick + Math.max(1, lifetimeTicks)));
    }

    public void onLand(Entity entity, Consumer<Location> onLand) {
        onLand(entity, 400, onLand);
    }

    public void removeLater(Entity entity, int delay) {
        if (entity == null) {
            return;
        }
        temporary.add(entity);
        later(delay, () -> {
            temporary.remove(entity);
            entity.remove();
        });
    }

    public void holdUntilReleased(Entity entity) {
        if (entity != null) {
            temporary.add(entity);
        }
    }

    public void release(Entity entity) {
        temporary.remove(entity);
    }

    public void onCancel(Runnable cleanup) {
        cancelCleanups.add(cleanup);
    }

    public <T extends Entity> T spawn(Location loc, Class<T> type, Consumer<T> init) {
        if (spawned >= settings.maxEntitiesPerStrike() || !manager.takeBudget()) {
            return null;
        }
        spawned++;
        return world.spawn(loc, type, entity -> {
            if (init != null) {
                init.accept(entity);
            }
        });
    }

    public <T extends Entity> T spawn(Location loc, Class<T> type) {
        return spawn(loc, type, null);
    }

    public TNTPrimed tnt(Location loc, int fuseTicks, double yield) {
        int fuse = Math.max(1, fuseTicks);
        if (!breakBlocks()) {
            later(fuse, () -> explode(loc, yield, false));
            return null;
        }
        return spawn(loc, TNTPrimed.class, t -> {
            t.setFuseTicks(fuse);
            t.setYield((float) yield);
        });
    }

    public TNTPrimed dropTnt(Location from, double dropDistance, double yield, double speed, int extraTicks) {
        int fuse = Math.max(1, fallTicks(dropDistance, speed) + extraTicks);
        if (!breakBlocks()) {
                                    Location impact = from.clone().subtract(0, dropDistance, 0);
            later(fuse, () -> explode(impact, yield, false));
            return null;
        }
        return spawn(from, TNTPrimed.class, t -> {
            t.setFuseTicks(fuse);
            t.setYield((float) yield);
            if (speed > 0) {
                t.setVelocity(new Vector(0, -speed, 0));
            }
        });
    }

    public static int fallTicks(double distance, double initialSpeed) {
        return Ballistics.fallTicks(distance, initialSpeed);
    }

    public FallingBlock falling(Location loc, Material material, Vector velocity) {
        BlockData data = material.createBlockData();
        return spawn(loc, FallingBlock.class, block -> {
            block.setBlockData(data);
            block.setDropItem(false);
            block.setCancelDrop(!breakBlocks());
            block.setHurtEntities(true);
            if (velocity != null) {
                block.setVelocity(velocity);
            }
        });
    }

    public void explode(Location loc, double power, boolean fire) {
        world.createExplosion(loc, settings.scale(power), fire && breakBlocks(), breakBlocks(), caster());
    }

    public void setBlock(Location loc, Material material) {
        if (!breakBlocks() || !world.isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
            return;
        }
        loc.getBlock().setType(material, false);
    }

    public void setBlock(Block block, Material material) {
        if (breakBlocks()) {
            block.setType(material, false);
        }
    }

    public void clearBlock(Location loc) {
        setBlock(loc, Material.AIR);
    }

    public Location ring(double radius, int index, int count) {
        return ringAt(target, radius, index, count);
    }

    public Location ringAt(Location centre, double radius, int index, int count) {
        Offset offset = Patterns.ring(radius, index, count);
        return centre.clone().add(offset.x(), 0, offset.z());
    }

    public Location disk(double radius) {
        Offset offset = randomDisk(radius);
        return target.clone().add(offset.x(), 0, offset.z());
    }

    private Offset randomDisk(double radius) {
        return Patterns.disk(radius, rng.nextDouble(), rng.nextDouble());
    }

    public Location surfaceNear(double dx, double dz) {
        int x = target.getBlockX() + (int) Math.round(dx);
        int z = target.getBlockZ() + (int) Math.round(dz);
        return new Location(world, x + 0.5, world.getHighestBlockYAt(x, z) + 1, z + 0.5);
    }

    public Location surfaceRing(double radius, int index, int count) {
        Offset offset = Patterns.ring(radius, index, count);
        return surfaceNear(offset.x(), offset.z());
    }

    public Location surfaceDisk(double radius) {
        Offset offset = randomDisk(radius);
        return surfaceNear(offset.x(), offset.z());
    }

    public void forEachInSphere(double radius, Consumer<Block> action) {
        int r = (int) Math.min(radius, 48);
        double rSquared = radius * radius;
        List<Block> blocks = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dy * dy + dz * dz > rSquared) {
                        continue;
                    }
                    Location loc = target.clone().add(dx, dy, dz);
                    if (loc.getBlockY() < world.getMinHeight() || loc.getBlockY() >= world.getMaxHeight()) {
                        continue;
                    }
                    if (!world.isChunkLoaded(loc.getBlockX() >> 4, loc.getBlockZ() >> 4)) {
                        continue;
                    }
                    blocks.add(loc.getBlock());
                }
            }
        }
        Location centre = target;
        blocks.sort((a, b) -> Double.compare(
                a.getLocation().distanceSquared(centre), b.getLocation().distanceSquared(centre)));
        int limit = Math.min(blocks.size(), MAX_SPHERE_BLOCKS);
        for (int i = 0; i < limit; i++) {
            action.accept(blocks.get(i));
        }
    }

    public List<LivingEntity> livingIn(double radius) {
        return livingIn(target, radius);
    }

    public List<LivingEntity> livingIn(Location centre, double radius) {
        List<LivingEntity> found = new ArrayList<>();
        for (Entity entity : world.getNearbyEntities(centre, radius, radius, radius)) {
            if (entity instanceof LivingEntity living) {
                found.add(living);
            }
        }
        return found;
    }

    public void particle(Particle particle, Location loc, int count, double spread) {
        world.spawnParticle(particle, loc, count, spread, spread, spread, 0);
    }

    public void particle(Particle particle, Location loc, int count, double spread, double extra) {
        world.spawnParticle(particle, loc, count, spread, spread, spread, extra);
    }

    public void sound(Sound sound, float volume, float pitch) {
        soundAt(target, sound, volume, pitch);
    }

    public void soundAt(Location loc, Sound sound, float volume, float pitch) {
        world.playSound(loc, sound, volume, pitch);
    }

    void bind(Timeline timeline) {
        this.timeline = timeline;
    }

    void setCurrentTick(int tick) {
        this.currentTick = tick;
    }

    Strike strike() {
        return strike;
    }

    void releaseAll() {
        for (Landing landing : landings) {
            landing.entity.remove();
        }
        landings.clear();
        for (Entity entity : temporary) {
            entity.remove();
        }
        temporary.clear();
        for (Runnable cleanup : cancelCleanups) {
            cleanup.run();
        }
        cancelCleanups.clear();
    }

    boolean tickLandings() {
        for (int i = landings.size() - 1; i >= 0; i--) {
            Landing landing = landings.get(i);
            Entity entity = landing.entity;
            boolean gone = !entity.isValid();
            if (gone || entity.isOnGround()) {
                landings.remove(i);
                Location where = gone ? landing.lastSeen : entity.getLocation();
                try {
                    landing.onLand.accept(where);
                } catch (RuntimeException e) {
                    plugin.getLogger().log(Level.WARNING,
                            "Strike '" + strike.id() + "' threw while handling a landing", e);
                }
            } else if (currentTick >= landing.expiresAt) {
                landings.remove(i);
            } else {
                landing.lastSeen = entity.getLocation();
            }
        }
        return !landings.isEmpty();
    }
}
