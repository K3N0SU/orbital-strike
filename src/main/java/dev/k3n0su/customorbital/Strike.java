package dev.k3n0su.customorbital;

import org.bukkit.Material;

public interface Strike {

    String id();

    String displayName();

    String description();

    Material icon();

    void build(Timeline timeline, StrikeContext ctx);
}
