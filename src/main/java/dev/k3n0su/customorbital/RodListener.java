package dev.k3n0su.customorbital;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

public final class RodListener implements Listener {

    public static final String USE_PERMISSION = "customorbital.use";

    private final CustomOrbitalPlugin plugin;

    public RodListener(CustomOrbitalPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.useItemInHand() == Event.Result.DENY) {
            return;
        }
                                        EquipmentSlot hand = event.getHand();
        if (hand != EquipmentSlot.HAND && hand != EquipmentSlot.OFF_HAND) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack item = hand == EquipmentSlot.HAND
                ? player.getInventory().getItemInMainHand()
                : player.getInventory().getItemInOffHand();
        String strikeId = plugin.rods().read(item);
        if (strikeId == null) {
            return;
        }

        event.setCancelled(true);
        if (!player.hasPermission(USE_PERMISSION)) {
            plugin.send(player, "no-permission");
            return;
        }

        Strike strike = plugin.strikes().get(strikeId);
        if (strike == null) {
            plugin.send(player, "unknown-strike", Placeholder.unparsed("strike", strikeId));
            return;
        }

        Settings settings = plugin.settings();
        Location target = Targeting.resolve(player, settings.maxTargetRange());
        if (target == null) {
                        plugin.send(player, "no-target",
                    Placeholder.unparsed("range", String.valueOf((int) settings.maxTargetRange())));
            return;
        }

        StrikeManager.Result result = plugin.strikeManager().launch(strike, target, player);
        if (result != StrikeManager.Result.OK) {
            plugin.send(player, switch (result) {
                case DISABLED_WORLD -> "disabled-world";
                case DISABLED_STRIKE -> "disabled-strike";
                case TOO_MANY_STRIKES -> "too-many-strikes";
                default -> "no-target";
            }, Placeholder.unparsed("strike", strike.id()));
            return;
        }

        if (settings.consumeRod()) {
            item.setAmount(item.getAmount() - 1);
        }
        player.playSound(player.getLocation(), Sound.ITEM_FIRECHARGE_USE, 1.0f, 0.6f);
        plugin.announceIncoming(strike, target);
    }
}
