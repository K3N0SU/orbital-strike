package dev.k3n0su.customorbital;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class StrikeMenu implements Listener {

    public static final String MENU_PERMISSION = "customorbital.menu";

    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final int PAGE_SIZE = 45;
    private static final int SLOT_PREV = 45;
    private static final int SLOT_INFO = 49;
    private static final int SLOT_NEXT = 53;
    private static final int BULK_AMOUNT = 16;

    private static final class MenuHolder implements InventoryHolder {
        private final int page;
        private Inventory inventory;

        MenuHolder(int page) {
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private final CustomOrbitalPlugin plugin;

    public StrikeMenu(CustomOrbitalPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player, int page) {
        List<Strike> strikes = plugin.strikes().ordered();
        int pages = Math.max(1, (strikes.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        int shown = Math.max(0, Math.min(page, pages - 1));

        MenuHolder holder = new MenuHolder(shown);
        Inventory inventory = Bukkit.createInventory(holder, 54,
                MINI.deserialize("<dark_gray>Orbital Arsenal <gray>(<white><page></white>/<white><pages></white>)",
                        Placeholder.unparsed("page", String.valueOf(shown + 1)),
                        Placeholder.unparsed("pages", String.valueOf(pages))));
        holder.inventory = inventory;

        int from = shown * PAGE_SIZE;
        int to = Math.min(strikes.size(), from + PAGE_SIZE);
        for (int i = from; i < to; i++) {
            inventory.setItem(i - from, icon(strikes.get(i)));
        }

        if (shown > 0) {
            inventory.setItem(SLOT_PREV, nav(Material.ARROW, "<yellow>Previous page"));
        }
        if (shown < pages - 1) {
            inventory.setItem(SLOT_NEXT, nav(Material.ARROW, "<yellow>Next page"));
        }
        inventory.setItem(SLOT_INFO, nav(Material.NETHER_STAR,
                "<gold>" + strikes.size() + " payloads<gray> — click for one rod, shift-click for " + BULK_AMOUNT));

        player.openInventory(inventory);
    }

    private ItemStack icon(Strike strike) {
        ItemStack icon = new ItemStack(strike.icon());
        ItemMeta meta = icon.getItemMeta();
        if (meta == null) {
            return icon;
        }
        meta.displayName(MINI.deserialize("<!i>" + strike.displayName()));
        List<Component> lore = new ArrayList<>();
        lore.add(Component.text(strike.description(), NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        lore.add(Component.text("/orbital fire " + strike.id(), NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    private ItemStack nav(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        meta.displayName(MINI.deserialize("<!i>" + name));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MenuHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (event.getClickedInventory() != event.getInventory()) {
            return;
        }

        int slot = event.getSlot();
        if (slot == SLOT_PREV) {
            open(player, holder.page - 1);
            return;
        }
        if (slot == SLOT_NEXT) {
            open(player, holder.page + 1);
            return;
        }
        if (slot >= PAGE_SIZE) {
            return;
        }

        List<Strike> strikes = plugin.strikes().ordered();
        int index = holder.page * PAGE_SIZE + slot;
        if (index >= strikes.size()) {
            return;
        }
        if (!player.hasPermission(MENU_PERMISSION)) {
            plugin.send(player, "no-permission");
            player.closeInventory();
            return;
        }

        Strike strike = strikes.get(index);
        ItemStack rod = plugin.rods().build(strike);
        rod.setAmount(event.isShiftClick() ? BULK_AMOUNT : 1);
        for (ItemStack leftover : player.getInventory().addItem(rod).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), leftover);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1.0f, 1.4f);
        plugin.send(player, "rod-given",
                Placeholder.unparsed("amount", String.valueOf(rod.getAmount())),
                Placeholder.parsed("strike", strike.displayName()));
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof MenuHolder) {
            event.setCancelled(true);
        }
    }
}
