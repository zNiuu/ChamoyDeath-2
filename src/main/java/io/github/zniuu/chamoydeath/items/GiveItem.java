package io.github.zniuu.chamoydeath.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.List;
import java.util.Map;

public class GiveItem {
    private final Material material;
    private final String customModelData;
    private final String id;
    private final String rawDisplayName;
    private final List<String> rawLore;
    private final Map<Enchantment, Integer> enchantments;
    private final boolean irrompible;
    private final String equipmentModel;

    /** Constructor simple: el id interno es el mismo customModelData, sin encantamientos. */
    public GiveItem(Material material, String customModelData, String rawDisplayName, List<String> rawLore) {
        this(material, customModelData, customModelData, rawDisplayName, rawLore, Map.of(), false, null);
    }

    /** Constructor completo: permite un id distinto del customModelData (para reusar una textura en dos ítems) y encantamientos. */
    public GiveItem(Material material, String customModelData, String id, String rawDisplayName,
                    List<String> rawLore, Map<Enchantment, Integer> enchantments) {
        this(material, customModelData, id, rawDisplayName, rawLore, enchantments, false, null);
    }

    /** Constructor completo + flag de irrompible (oculta/evita el desgaste del ítem). */
    public GiveItem(Material material, String customModelData, String id, String rawDisplayName,
                    List<String> rawLore, Map<Enchantment, Integer> enchantments, boolean irrompible) {
        this(material, customModelData, id, rawDisplayName, rawLore, enchantments, irrompible, null);
    }

    /**
     * Constructor completo + asset de equipo (armadura).
     * @param equipmentModel id del asset de equipment del resource pack, ej. "chamoydeath:royal_blaze"
     *                        (namespace:ruta de assets/&lt;namespace&gt;/equipment/&lt;ruta&gt;.json). Null si el
     *                        ítem no es armadura o no tiene textura de cuerpo propia.
     */
    public GiveItem(Material material, String customModelData, String id, String rawDisplayName,
                    List<String> rawLore, Map<Enchantment, Integer> enchantments, boolean irrompible,
                    String equipmentModel) {
        this.material = material;
        this.customModelData = customModelData;
        this.id = id;
        this.rawDisplayName = rawDisplayName;
        this.rawLore = rawLore;
        this.enchantments = enchantments;
        this.irrompible = irrompible;
        this.equipmentModel = equipmentModel;
    }

    public Material getMaterial() { return material; }
    public String getCustomModelData() { return customModelData; }
    public String getId() { return id; }
    public String getRawDisplayName() { return rawDisplayName; }
    public List<String> getRawLore() { return rawLore; }
    public Map<Enchantment, Integer> getEnchantments() { return enchantments; }
    public boolean isIrrompible() { return irrompible; }
    public String getEquipmentModel() { return equipmentModel; }
}