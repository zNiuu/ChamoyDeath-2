package io.github.zniuu.chamoydeath.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.inventory.meta.components.EquippableComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GiveGUI {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    public static void abrir(Player player) {
        List<GiveItem> items = GiveItemsRegistry.getAll();

        int filas = (int) Math.ceil(items.size() / 9.0);
        GiveGUIHolder holder = new GiveGUIHolder(items);

        Inventory inv = Bukkit.createInventory(holder, filas * 9, Component.text("Dar Ítems"));
        holder.setInventory(inv);

        for (int i = 0; i < items.size(); i++) {
            inv.setItem(i, construirItem(items.get(i)));
        }

        player.openInventory(inv);
    }

    public static ItemStack construirItem(GiveItem giveItem) {
        ItemStack item = new ItemStack(giveItem.getMaterial());
        ItemMeta meta = item.getItemMeta();

        Component nombre = LEGACY.deserialize(giveItem.getRawDisplayName()).decoration(TextDecoration.ITALIC, false);
        meta.displayName(nombre);

        if (!giveItem.getRawLore().isEmpty()) {
            List<Component> lore = new ArrayList<>();
            for (String linea : giveItem.getRawLore()) {
                lore.add(LEGACY.deserialize(linea).decoration(TextDecoration.ITALIC, false));
            }
            meta.lore(lore);
        }

        CustomModelDataComponent cmd = meta.getCustomModelDataComponent();
        cmd.setStrings(List.of(giveItem.getCustomModelData()));
        meta.setCustomModelDataComponent(cmd);

        if (giveItem.isIrrompible()) {
            meta.setUnbreakable(true);
        }

        if (giveItem.getEquipmentModel() != null) {
            NamespacedKey assetId = NamespacedKey.fromString(giveItem.getEquipmentModel());
            if (assetId != null) {
                EquippableComponent equippable = meta.getEquippable();
                equippable.setModel(assetId);
                // Fijamos el slot explícitamente según el material: sin esto, el componente
                // "equippable" puede quedar mal inferido (por ejemplo, tratando pecheras,
                // pantalones o botas como si fueran cascos) y el cliente no deja equipar
                // la pieza en su slot correcto.
                EquipmentSlot slotCorrecto = slotParaMaterial(giveItem.getMaterial());
                if (slotCorrecto != null) {
                    equippable.setSlot(slotCorrecto);
                }
                meta.setEquippable(equippable);
            }
        }

        item.setItemMeta(meta);

        for (Map.Entry<Enchantment, Integer> entry : giveItem.getEnchantments().entrySet()) {
            item.addUnsafeEnchantment(entry.getKey(), entry.getValue());
        }

        return item;
    }

    /** Determina el EquipmentSlot correcto (HEAD/CHEST/LEGS/FEET) según el tipo de pieza de armadura. */
    private static EquipmentSlot slotParaMaterial(Material material) {
        String nombre = material.name();
        if (nombre.endsWith("_HELMET")) return EquipmentSlot.HEAD;
        if (nombre.endsWith("_CHESTPLATE")) return EquipmentSlot.CHEST;
        if (nombre.endsWith("_LEGGINGS")) return EquipmentSlot.LEGS;
        if (nombre.endsWith("_BOOTS")) return EquipmentSlot.FEET;
        return null;
    }
}