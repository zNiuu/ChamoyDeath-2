package io.github.zniuu.chamoydeath.mobs;

import org.bukkit.entity.EntityType;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Variantes infernales que reemplazan a los mobs vanilla del Nether.
 * Zoglin y Zombified Piglin quedan fuera (se dejan vanilla, sin variante aún).
 *
 * pesoSpawn: peso relativo dentro de su mismo baseType para el reemplazo
 * natural/spawner (no hace falta que sumen 100, NetherMobSpawnListener normaliza).
 * dropChance/dropItemId: SOLO para las piezas "Royal Blaze" registradas en
 * GiveItemsRegistry. Drops especiales (netherite ingot, templates) se manejan
 * aparte en NetherMobListener.onEntityDeath.
 */
public enum NetherMobType {

    // --- HOGLIN ---
    OBSIDIAN_HOGLIN(EntityType.HOGLIN, "Obsidian Hoglin", "obsidian_hoglin", 60, 0.0, null),
    HOGLIN_BRUTE(EntityType.HOGLIN, "Hoglin Brute", "hoglin_brute", 40, 0.10, "royal_blaze_boots"),

    // --- GHAST ---
    SOUL_SAND_GHAST(EntityType.GHAST, "Soul Sand Ghast", "soul_sand_ghast", 65, 0.0, null),
    LOBOTOMY_GHAST(EntityType.GHAST, "Lobotomy Ghast", "lobotomy_ghast", 35, 0.10, "royal_blaze_leggings"),

    // --- BLAZE ---
    OBSIDIAN_BLAZE(EntityType.BLAZE, "Obsidian Blaze", "obsidian_blaze", 75, 0.0, null),
    MAGMALITH(EntityType.BLAZE, "Magmalith", "magmalith", 25, 0.10, "royal_blaze_chestplate"),

    // --- PIGLIN_BRUTE ---
    NETHERITE_BRUTE(EntityType.PIGLIN_BRUTE, "Netherite Brute", "netherite_brute", 60, 0.0, null),
    MINOTAUR(EntityType.PIGLIN_BRUTE, "Minotaur", "minotaur", 40, 0.0, null),

    // --- PIGLIN ---
    PILLAGER_PIGLIN(EntityType.PIGLIN, "Pillager Piglin", "pillager_piglin", 40, 0.0, null),
    PIGLIN_NECROMANCER(EntityType.PIGLIN, "Piglin Necromancer", "piglin_necromancer", 60, 0.0, null),

    // --- WITHER_SKELETON ---
    SOUL_WITHER_SKELETON(EntityType.WITHER_SKELETON, "Soul Wither Skeleton", "soul_wither_skeleton", 70, 0.0, null),
    WITHER_SKELETON_NECROMANCER(EntityType.WITHER_SKELETON, "Wither Skeleton Necromancer", "wither_skeleton_necromancer", 30, 0.10, "royal_blaze_helmet");

    private final EntityType baseType;
    private final String displayName;
    private final String comandoNombre;
    private final int pesoSpawn;
    private final double dropChance;
    private final String dropItemId;

    NetherMobType(EntityType baseType, String displayName, String comandoNombre, int pesoSpawn,
                  double dropChance, String dropItemId) {
        this.baseType = baseType;
        this.displayName = displayName;
        this.comandoNombre = comandoNombre;
        this.pesoSpawn = pesoSpawn;
        this.dropChance = dropChance;
        this.dropItemId = dropItemId;
    }

    public EntityType getBaseType() { return baseType; }
    public String getDisplayName() { return displayName; }
    public String getComandoNombre() { return comandoNombre; }
    public int getPesoSpawn() { return pesoSpawn; }
    public double getDropChance() { return dropChance; }
    public String getDropItemId() { return dropItemId; }

    public static Optional<NetherMobType> fromComandoNombre(String nombre) {
        return Arrays.stream(values())
                .filter(t -> t.comandoNombre.equalsIgnoreCase(nombre))
                .findFirst();
    }

    /** Todas las variantes que comparten el mismo mob vanilla base (para el spawn ponderado). */
    public static List<NetherMobType> delMismoBaseType(EntityType baseType) {
        return Arrays.stream(values()).filter(t -> t.baseType == baseType).toList();
    }
}