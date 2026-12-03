package io.github.zniuu.chamoydeath.wormhole;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class WormholeListener implements Listener {

    private final WormholeGUI wormholeGUI;
    private final WormholeManager wormholeManager;

    public WormholeListener(WormholeGUI wormholeGUI, WormholeManager wormholeManager) {
        this.wormholeGUI = wormholeGUI;
        this.wormholeManager = wormholeManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.POTION) return;
        if (!"wormhole_potion".equals(obtenerCustomModelData(item))) return;

        event.setCancelled(true);
        wormholeGUI.abrir(event.getPlayer());
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!wormholeManager.tieneCanalActivo(player)) return;

        wormholeManager.cancelarCanal(player, "recibiste daño.");
    }

    private String obtenerCustomModelData(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        var strings = meta.getCustomModelDataComponent().getStrings();
        if (strings.isEmpty()) return null;

        return strings.get(0);
    }
}