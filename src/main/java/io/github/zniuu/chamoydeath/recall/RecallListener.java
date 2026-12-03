package io.github.zniuu.chamoydeath.recall;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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

public class RecallListener implements Listener {

    private final RecallManager recallManager;

    public RecallListener(RecallManager recallManager) {
        this.recallManager = recallManager;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.POTION) return;
        if (!"recall_potion".equals(obtenerCustomModelData(item))) return;

        event.setCancelled(true);

        Player player = event.getPlayer();

        if (recallManager.tieneCanalActivo(player)) {
            player.sendMessage(Component.text("Ya estás canalizando un Recall.", NamedTextColor.RED));
            return;
        }

        // Se consume apenas se toma, antes de empezar la cuenta atrás.
        item.setAmount(item.getAmount() - 1);

        recallManager.iniciarCanal(player);
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!recallManager.tieneCanalActivo(player)) return;

        recallManager.cancelarCanal(player, "recibiste daño.");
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
