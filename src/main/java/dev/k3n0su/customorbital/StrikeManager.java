package dev.k3n0su.customorbital;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public final class StrikeManager {

    private final CustomOrbitalPlugin plugin;
    private final List<StrikeSession> sessions = new ArrayList<>();

    private BukkitTask task;
    private int budget;

    StrikeManager(CustomOrbitalPlugin plugin) {
        this.plugin = plugin;
    }

    void start() {
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    void cancelAll() {
        if (task != null) {
            task.cancel();
            task = null;
        }
        for (StrikeSession session : sessions) {
            try {
                session.cancel();
            } catch (RuntimeException e) {
                plugin.getLogger().log(Level.WARNING, "Failed to clean up a cancelled strike", e);
            }
        }
        sessions.clear();
    }

    public enum Result {
        OK,
        DISABLED_WORLD,
        DISABLED_STRIKE,
        TOO_MANY_STRIKES
    }

    public Result launch(Strike strike, Location target, Player caster) {
        Settings settings = plugin.settings();
        if (!target.isWorldLoaded() || !settings.worldAllowed(target.getWorld().getName())) {
            return Result.DISABLED_WORLD;
        }
        if (!plugin.getConfig().getBoolean("strikes." + strike.id() + ".enabled", true)) {
            return Result.DISABLED_STRIKE;
        }
        if (settings.maxConcurrentStrikes() > 0 && sessions.size() >= settings.maxConcurrentStrikes()) {
            return Result.TOO_MANY_STRIKES;
        }
        StrikeContext ctx = new StrikeContext(plugin, this, strike, target, caster);
        sessions.add(new StrikeSession(plugin, strike, ctx, settings.impactDelayTicks()));
        return Result.OK;
    }

    public int activeCount() {
        return sessions.size();
    }

    boolean takeBudget() {
        if (budget <= 0) {
            return false;
        }
        budget--;
        return true;
    }

    private void tick() {
        budget = plugin.settings().entitiesPerTick();
                        for (int i = sessions.size() - 1; i >= 0; i--) {
            if (sessions.get(i).tick()) {
                sessions.remove(i);
            }
        }
    }
}
