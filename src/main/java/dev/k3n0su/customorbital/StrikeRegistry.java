package dev.k3n0su.customorbital;

import dev.k3n0su.customorbital.strikes.AcidRainStrike;
import dev.k3n0su.customorbital.strikes.ArrowRainStrike;
import dev.k3n0su.customorbital.strikes.BlackHoleStrike;
import dev.k3n0su.customorbital.strikes.BreezeBarrageStrike;
import dev.k3n0su.customorbital.strikes.CarpetRunStrike;
import dev.k3n0su.customorbital.strikes.ChickenBombStrike;
import dev.k3n0su.customorbital.strikes.ClusterStrike;
import dev.k3n0su.customorbital.strikes.CreeperRainStrike;
import dev.k3n0su.customorbital.strikes.CryoStrike;
import dev.k3n0su.customorbital.strikes.DropPodsStrike;
import dev.k3n0su.customorbital.strikes.FireballBarrageStrike;
import dev.k3n0su.customorbital.strikes.FirestormStrike;
import dev.k3n0su.customorbital.strikes.GhastFleetStrike;
import dev.k3n0su.customorbital.strikes.GlassCannonStrike;
import dev.k3n0su.customorbital.strikes.LevitateSlamStrike;
import dev.k3n0su.customorbital.strikes.LightningStormStrike;
import dev.k3n0su.customorbital.strikes.MassDriverStrike;
import dev.k3n0su.customorbital.strikes.MeteorShowerStrike;
import dev.k3n0su.customorbital.strikes.NukeStrike;
import dev.k3n0su.customorbital.strikes.RailgunStrike;
import dev.k3n0su.customorbital.strikes.SculkBloomStrike;
import dev.k3n0su.customorbital.strikes.ShulkerSwarmStrike;
import dev.k3n0su.customorbital.strikes.SkullHaloStrike;
import dev.k3n0su.customorbital.strikes.SonicBoomStrike;
import dev.k3n0su.customorbital.strikes.SpiralDrillStrike;
import dev.k3n0su.customorbital.strikes.StabStrike;
import dev.k3n0su.customorbital.strikes.TerrainFlipStrike;
import dev.k3n0su.customorbital.strikes.TridentStormStrike;
import dev.k3n0su.customorbital.strikes.TsunamiStrike;
import dev.k3n0su.customorbital.strikes.WitherStormStrike;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class StrikeRegistry {

    private final Map<String, Strike> byId = new LinkedHashMap<>();

    public StrikeRegistry() {
        register(
                new NukeStrike(),
                new StabStrike(),
                new ClusterStrike(),
                new CarpetRunStrike(),
                new SpiralDrillStrike(),
                new MassDriverStrike(),
                new CreeperRainStrike(),
                new ChickenBombStrike(),
                new GhastFleetStrike(),
                new DropPodsStrike(),
                new WitherStormStrike(),
                new BreezeBarrageStrike(),
                new SkullHaloStrike(),
                new RailgunStrike(),
                new ArrowRainStrike(),
                new TridentStormStrike(),
                new FireballBarrageStrike(),
                new ShulkerSwarmStrike(),
                new LightningStormStrike(),
                new MeteorShowerStrike(),
                new FirestormStrike(),
                new TsunamiStrike(),
                new CryoStrike(),
                new AcidRainStrike(),
                new BlackHoleStrike(),
                new TerrainFlipStrike(),
                new LevitateSlamStrike(),
                new SonicBoomStrike(),
                new GlassCannonStrike(),
                new SculkBloomStrike());
    }

    private void register(Strike... strikes) {
        for (Strike strike : strikes) {
            byId.put(strike.id(), strike);
        }
    }

    public Strike get(String id) {
        return id == null ? null : byId.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Strike> all() {
        return byId.values();
    }

    public List<Strike> ordered() {
        return List.copyOf(byId.values());
    }

    public List<String> ids() {
        return List.copyOf(byId.keySet());
    }

    public int size() {
        return byId.size();
    }
}
