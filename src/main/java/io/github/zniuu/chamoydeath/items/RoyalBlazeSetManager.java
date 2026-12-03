package io.github.zniuu.chamoydeath.items;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Bonus del set Royal Blaze (helmet+chestplate+leggings+boots, todas Royal Blaze).
 * Proteccion VII, el encantamiento propio de cada pieza y lo irrompible ya vienen
 * horneados en cada GiveItem; esto solo gestiona el bonus de set completo:
 * +10 corazones (20 HP) y limpieza del efecto Darkness mientras el set esté puesto.
 */
public class RoyalBlazeSetManager {

    private static final String CMD_HELMET = "royal_blaze_helmet";
    private static final String CMD_CHESTPLATE = "royal_blaze_chestplate";
    private static final String CMD_LEGGINGS = "royal_blaze_leggings";
    private static final String CMD_BOOTS = "royal_blaze_boots";

    private static final double BONUS_VIDA = 20.0; // +10 corazones

    private final NamespacedKey llaveVida;

    public RoyalBlazeSetManager(JavaPlugin plugin) {
        this.llaveVida = new NamespacedKey(plugin, "royal_blaze_set_bonus");

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    actualizarJugador(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }

    private void actualizarJugador(Player player) {
        boolean setCompleto = tieneSetCompleto(player);

        AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) {
            AttributeModifier existente = attr.getModifiers().stream()
                    .filter(m -> m.getKey().equals(llaveVida))
                    .findFirst()
                    .orElse(null);

            if (existente != null) {
                attr.removeModifier(existente);
            }

            if (setCompleto) {
                attr.addModifier(new AttributeModifier(llaveVida, BONUS_VIDA, AttributeModifier.Operation.ADD_NUMBER));

                double max = attr.getValue();
                if (player.getHealth() > max) {
                    player.setHealth(max);
                }
            }
        }

        if (setCompleto) {
            player.removePotionEffect(PotionEffectType.DARKNESS);
        }
    }

    private boolean tieneSetCompleto(Player player) {
        PlayerInventory inv = player.getInventory();

        return coincide(inv.getHelmet(), Material.NETHERITE_HELMET, CMD_HELMET)
                && coincide(inv.getChestplate(), Material.NETHERITE_CHESTPLATE, CMD_CHESTPLATE)
                && coincide(inv.getLeggings(), Material.NETHERITE_LEGGINGS, CMD_LEGGINGS)
                && coincide(inv.getBoots(), Material.NETHERITE_BOOTS, CMD_BOOTS);
    }

    private boolean coincide(ItemStack item, Material materialEsperado, String cmdEsperado) {
        if (item == null || item.getType() != materialEsperado) return false;
        return cmdEsperado.equals(obtenerCustomModelData(item));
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