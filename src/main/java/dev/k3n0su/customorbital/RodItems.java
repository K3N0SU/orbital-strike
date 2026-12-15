package dev.k3n0su.customorbital;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public final class RodItems {

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final Material ROD_MATERIAL = Material.BLAZE_ROD;
    private static final int LORE_WIDTH = 38;

    private final NamespacedKey key;

    RodItems(CustomOrbitalPlugin plugin) {
        this.key = new NamespacedKey(plugin, "strike");
    }

    public ItemStack build(Strike strike) {
        ItemStack rod = new ItemStack(ROD_MATERIAL);
        ItemMeta meta = rod.getItemMeta();
        if (meta == null) {
            return rod;
        }
        meta.displayName(MINI.deserialize("<!i>" + strike.displayName()));
        List<Component> lore = new ArrayList<>();
        for (String line : TextWrap.wrap(strike.description(), LORE_WIDTH)) {
            lore.add(Component.text(line, NamedTextColor.GRAY).decoration(TextDecoration.ITALIC, false));
        }
        lore.add(Component.empty());
        lore.add(Component.text("Right-click to designate a target.", NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.text("Single use.", NamedTextColor.DARK_RED)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE);
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, strike.id());
        rod.setItemMeta(meta);
        return rod;
    }

    public String read(ItemStack item) {
        if (item == null || item.getType() != ROD_MATERIAL || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta == null ? null : meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }
}
