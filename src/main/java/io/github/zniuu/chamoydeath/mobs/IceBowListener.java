package io.github.zniuu.chamoydeath.mobs;

import org.bukkit.Material;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

/**
 * Comportamiento del Ice Bow: marca las flechas que dispara (para que puedan dañar
 * al Lobotomy Ghast, ver NetherMobManager/NetherMobListener) y aplica glowing +
 * lentitud a los mobs golpeados con esas flechas.
 */
public class IceBowListener implements Listener {

    private static final String ID_ICE_BOW = "ice_bow";

    private final NetherMobManager netherMobManager;

    public IceBowListener(NetherMobManager netherMobManager) {
        this.netherMobManager = netherMobManager;
    }

    /** Marca la flecha como "de hielo" si fue disparada con el Ice Bow. */
    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) return;

        ProjectileSource fuente = arrow.getShooter();
        if (!(fuente instanceof Player jugador)) return;

        boolean disparadaConIceBow = esIceBow(jugador.getInventory().getItemInMainHand())
                || esIceBow(jugador.getInventory().getItemInOffHand());
        if (!disparadaConIceBow) return;

        arrow.getPersistentDataContainer().set(
                netherMobManager.getIceBowArrowKey(), PersistentDataType.BYTE, (byte) 1);
    }

    /** Al golpear a un mob con una flecha de hielo: glowing + lentitud II por 5s. */
    @EventHandler(ignoreCancelled = true)
    public void onIceArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Arrow flecha)) return;
        if (!flecha.getPersistentDataContainer().has(netherMobManager.getIceBowArrowKey(), PersistentDataType.BYTE)) return;
        if (!(event.getEntity() instanceof LivingEntity victima) || victima instanceof Player) return;

        victima.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 100, 0, false, true, true)); // 5s
        victima.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, true, true)); // Lentitud II, 5s
    }

    private boolean esIceBow(ItemStack item) {
        if (item == null || item.getType() != Material.BOW) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        var strings = meta.getCustomModelDataComponent().getStrings();
        if (strings.isEmpty()) return false;

        return ID_ICE_BOW.equals(strings.get(0));
    }
}
