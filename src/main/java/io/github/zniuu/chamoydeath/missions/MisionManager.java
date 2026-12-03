package io.github.zniuu.chamoydeath.missions;

import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.items.GiveItemsRegistry;
import io.github.zniuu.chamoydeath.mobs.NetherMobType;
import io.github.zniuu.chamoydeath.mobs.SculkMobType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Statistic;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Maneja el progreso, los requisitos y las recompensas de las misiones del servidor.
 * Los kills vanilla se verifican con las estadísticas propias del juego; los kills de
 * mobs sculk (que reusan entidades vanilla) se cuentan aparte, guardados en el propio
 * jugador, porque la estadística vanilla no distingue un zombie normal de un Sculk Zombie.
 */
public class MisionManager {

    private final JavaPlugin plugin;
    private final File archivo;
    private final File archivoProgreso;
    private final Set<UUID> obligatoriaReclamada = new HashSet<>();
    private final Set<UUID> opcionalReclamada = new HashSet<>();
    private final Set<UUID> sculkExterminatorReclamada = new HashSet<>();
    private final Set<UUID> altarNetherReclamada = new HashSet<>();
    private final Set<UUID> fairyWorldReclamada = new HashSet<>();

    private static final Material[] SET_DIAMANTE = {
            Material.DIAMOND_HELMET,
            Material.DIAMOND_CHESTPLATE,
            Material.DIAMOND_LEGGINGS,
            Material.DIAMOND_BOOTS,
            Material.DIAMOND_SWORD,
            Material.DIAMOND_PICKAXE,
            Material.DIAMOND_AXE
    };

    public static final int RAVAGERS_REQUERIDOS = 5;
    public static final int PIGLIN_BRUTES_REQUERIDOS = 5;
    public static final int BREEZES_REQUERIDOS = 10;
    public static final int TOTEMS_REQUERIDOS = 7;
    public static final int LLAVES_REQUERIDAS = 5;

    // ---------- Sculk Exterminator ----------
    public static final int SCULK_SPIDER_KILLS_REQUERIDOS = 15;
    public static final int SCULK_CREEPER_KILLS_REQUERIDOS = 15;
    public static final int SCULK_ZOMBIE_KILLS_REQUERIDOS = 25;
    public static final int SCULK_SKELETON_KILLS_REQUERIDOS = 25;
    public static final int DIAMOND_TOTEM_REQUERIDOS = 1;
    public static final int NETHERITE_TOTEM_REQUERIDOS = 1;
    public static final int ECHO_POWDER_REQUERIDOS = 15;
    public static final int ECHO_FRAGMENT_REQUERIDOS = 15;
    public static final int WARDEN_HEART_REQUERIDOS = 1;

    // ---------- Altar del Nether ----------
    public static final int MAGMALITH_KILLS_REQUERIDOS = 5;
    public static final int LOBOTOMY_GHAST_KILLS_REQUERIDOS = 5;
    public static final int WITHER_SKELETON_NECROMANCER_KILLS_REQUERIDOS = 5;
    public static final int HOGLIN_BRUTE_KILLS_REQUERIDOS = 5;
    public static final int ICE_BOW_REQUERIDOS = 1;
    public static final int DEMONIC_TOTEM_ALTAR_REQUERIDOS = 1;
    public static final int WATER_GOD_SWORD_REQUERIDOS = 1;

    // ---------- Fairy World ----------
    public static final int FAIRY_PICKAXE_REQUERIDOS = 1;
    public static final int FYRITE_SHIELD_REQUERIDOS = 1;
    public static final int BREEZE_STAFF_REQUERIDOS = 1;

    private final NamespacedKey keySculkSpiderKills;
    private final NamespacedKey keySculkCreeperKills;
    private final NamespacedKey keySculkZombieKills;
    private final NamespacedKey keySculkSkeletonKills;

    private final NamespacedKey keyMagmalithKills;
    private final NamespacedKey keyLobotomyGhastKills;
    private final NamespacedKey keyWitherSkeletonNecromancerKills;
    private final NamespacedKey keyHoglinBruteKills;

    public MisionManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.archivo = new File(plugin.getDataFolder(), "misiones.yml");
        this.archivoProgreso = new File(plugin.getDataFolder(), "progreso.yml");

        this.keySculkSpiderKills = new NamespacedKey(plugin, "kills_sculk_spider");
        this.keySculkCreeperKills = new NamespacedKey(plugin, "kills_sculk_creeper");
        this.keySculkZombieKills = new NamespacedKey(plugin, "kills_sculk_zombie");
        this.keySculkSkeletonKills = new NamespacedKey(plugin, "kills_sculk_skeleton");

        this.keyMagmalithKills = new NamespacedKey(plugin, "kills_magmalith");
        this.keyLobotomyGhastKills = new NamespacedKey(plugin, "kills_lobotomy_ghast");
        this.keyWitherSkeletonNecromancerKills = new NamespacedKey(plugin, "kills_wither_skeleton_necromancer");
        this.keyHoglinBruteKills = new NamespacedKey(plugin, "kills_hoglin_brute");

        cargar();

        // Refresca el progreso de todos los jugadores conectados cada 5 minutos,
        // aunque no hayan abierto el menú de misiones.
        Bukkit.getScheduler().runTaskTimer(plugin, this::actualizarProgresoTodosOnline, 20L * 30, 20L * 60 * 5);
    }

    // ---------- Misión obligatoria: set de diamante ----------

    public int contarPiezasDiamante(Player player) {
        int encontradas = 0;
        for (Material pieza : SET_DIAMANTE) {
            if (contarMaterial(player, pieza) >= 1) encontradas++;
        }
        return encontradas;
    }

    public boolean cumpleObligatoria(Player player) {
        return contarPiezasDiamante(player) == SET_DIAMANTE.length;
    }

    public boolean yaReclamoObligatoria(Player player) {
        return obligatoriaReclamada.contains(player.getUniqueId());
    }

    public ResultadoReclamo reclamarObligatoria(Player player) {
        if (yaReclamoObligatoria(player)) return ResultadoReclamo.YA_RECLAMADA;
        if (!cumpleObligatoria(player)) return ResultadoReclamo.INCOMPLETA;

        List<ItemStack> recompensa = new ArrayList<>();
        recompensa.add(libro("Protección IV / Unbreaking III / Mending",
                enc(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        recompensa.add(libro("Protección IV / Unbreaking III / Mending",
                enc(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        recompensa.add(libro("Prot. IV / Unb. III / Mending / Aqua Affinity / Resp. III",
                enc(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1,
                        Enchantment.AQUA_AFFINITY, 1, Enchantment.RESPIRATION, 3)));
        recompensa.add(libro("Prot. IV / Unb. III / Mending / Feather Falling IV",
                enc(Enchantment.PROTECTION, 4, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1,
                        Enchantment.FEATHER_FALLING, 4)));

        entregar(player, recompensa);
        obligatoriaReclamada.add(player.getUniqueId());
        guardar();
        return ResultadoReclamo.OK;
    }

    // ---------- Misión opcional: cazador experto ----------

    public int killsRavager(Player player) {
        return player.getStatistic(Statistic.KILL_ENTITY, EntityType.RAVAGER);
    }

    public int killsPiglinBrute(Player player) {
        return player.getStatistic(Statistic.KILL_ENTITY, EntityType.PIGLIN_BRUTE);
    }

    public int killsBreeze(Player player) {
        return player.getStatistic(Statistic.KILL_ENTITY, EntityType.BREEZE);
    }

    public int totemsEnInventario(Player player) {
        return contarMaterial(player, Material.TOTEM_OF_UNDYING);
    }

    public int llavesEnInventario(Player player) {
        return contarMaterial(player, Material.OMINOUS_TRIAL_KEY);
    }

    public boolean cumpleOpcional(Player player) {
        return killsRavager(player) >= RAVAGERS_REQUERIDOS
                && killsPiglinBrute(player) >= PIGLIN_BRUTES_REQUERIDOS
                && killsBreeze(player) >= BREEZES_REQUERIDOS
                && totemsEnInventario(player) >= TOTEMS_REQUERIDOS
                && llavesEnInventario(player) >= LLAVES_REQUERIDAS;
    }

    public boolean yaReclamoOpcional(Player player) {
        return opcionalReclamada.contains(player.getUniqueId());
    }

    public ResultadoReclamo reclamarOpcional(Player player) {
        if (yaReclamoOpcional(player)) return ResultadoReclamo.YA_RECLAMADA;
        if (!cumpleOpcional(player)) return ResultadoReclamo.INCOMPLETA;

        List<ItemStack> recompensa = new ArrayList<>();
        recompensa.add(libro("Eficiencia V / Unbreaking III / Mending / Silk Touch",
                enc(Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1,
                        Enchantment.SILK_TOUCH, 1)));
        recompensa.add(libro("Eficiencia V / Unbreaking III / Mending / Fortuna III",
                enc(Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1,
                        Enchantment.FORTUNE, 3)));
        recompensa.add(libro("Eficiencia V / Unbreaking III / Mending",
                enc(Enchantment.EFFICIENCY, 5, Enchantment.UNBREAKING, 3, Enchantment.MENDING, 1)));
        recompensa.add(libro("Poder V / Infinidad / Unbreaking III / Fuego",
                enc(Enchantment.POWER, 5, Enchantment.INFINITY, 1, Enchantment.UNBREAKING, 3,
                        Enchantment.FLAME, 1)));
        recompensa.add(libro("Looting III / Sharpness V / Unbreaking III / Mending / Sweeping Edge III",
                enc(Enchantment.LOOTING, 3, Enchantment.SHARPNESS, 5, Enchantment.UNBREAKING, 3,
                        Enchantment.MENDING, 1, Enchantment.SWEEPING_EDGE, 3)));
        recompensa.add(new ItemStack(Material.TOTEM_OF_UNDYING, 2));
        recompensa.add(new ItemStack(Material.GOLDEN_APPLE, 10));

        entregar(player, recompensa);
        opcionalReclamada.add(player.getUniqueId());
        guardar();
        return ResultadoReclamo.OK;
    }

    // ---------- Misión: Sculk Exterminator ----------

    public void incrementarKillSculk(Player killer, SculkMobType tipo) {
        NamespacedKey key = keyDeKillsSculk(tipo);
        if (key == null) return;
        int actual = killer.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
        killer.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, actual + 1);
    }

    public int killsSculk(Player player, SculkMobType tipo) {
        NamespacedKey key = keyDeKillsSculk(tipo);
        if (key == null) return 0;
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    private NamespacedKey keyDeKillsSculk(SculkMobType tipo) {
        return switch (tipo) {
            case SCULK_SPIDER -> keySculkSpiderKills;
            case SCULK_CREEPER -> keySculkCreeperKills;
            case SCULK_ZOMBIE -> keySculkZombieKills;
            case SCULK_SKELETON -> keySculkSkeletonKills;
        };
    }

    public boolean cumpleSculkExterminator(Player player) {
        return killsSculk(player, SculkMobType.SCULK_SPIDER) >= SCULK_SPIDER_KILLS_REQUERIDOS
                && killsSculk(player, SculkMobType.SCULK_CREEPER) >= SCULK_CREEPER_KILLS_REQUERIDOS
                && killsSculk(player, SculkMobType.SCULK_ZOMBIE) >= SCULK_ZOMBIE_KILLS_REQUERIDOS
                && killsSculk(player, SculkMobType.SCULK_SKELETON) >= SCULK_SKELETON_KILLS_REQUERIDOS
                && contarItemPorRegistryId(player, "diamond_totem") >= DIAMOND_TOTEM_REQUERIDOS
                && contarItemPorRegistryId(player, "netherite_totem") >= NETHERITE_TOTEM_REQUERIDOS
                && contarItemPorRegistryId(player, "echo_shard_new") >= ECHO_POWDER_REQUERIDOS
                && contarItemPorRegistryId(player, "haunted_echo_shard") >= ECHO_FRAGMENT_REQUERIDOS
                && contarItemPorRegistryId(player, "warden_heart") >= WARDEN_HEART_REQUERIDOS;
    }

    public boolean yaReclamoSculkExterminator(Player player) {
        return sculkExterminatorReclamada.contains(player.getUniqueId());
    }

    public ResultadoReclamo reclamarSculkExterminator(Player player) {
        if (yaReclamoSculkExterminator(player)) return ResultadoReclamo.YA_RECLAMADA;
        if (!cumpleSculkExterminator(player)) return ResultadoReclamo.INCOMPLETA;

        List<ItemStack> recompensa = new ArrayList<>();
        recompensa.add(itemDeRegistro("evoker_totem", 1));
        recompensa.add(itemDeRegistro("diamond_totem", 2));
        recompensa.add(itemDeRegistro("ultimate_warden_heart", 1));
        recompensa.add(new ItemStack(Material.NETHERITE_INGOT, 4));

        entregar(player, recompensa);
        sculkExterminatorReclamada.add(player.getUniqueId());
        guardar();
        return ResultadoReclamo.OK;
    }

    // ---------- Misión: Altar del Nether ----------

    public void incrementarKillNether(Player killer, NetherMobType tipo) {
        NamespacedKey key = keyDeKillsNether(tipo);
        if (key == null) return;
        int actual = killer.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
        killer.getPersistentDataContainer().set(key, PersistentDataType.INTEGER, actual + 1);
    }

    public int killsNether(Player player, NetherMobType tipo) {
        NamespacedKey key = keyDeKillsNether(tipo);
        if (key == null) return 0;
        return player.getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER, 0);
    }

    private NamespacedKey keyDeKillsNether(NetherMobType tipo) {
        return switch (tipo) {
            case MAGMALITH -> keyMagmalithKills;
            case LOBOTOMY_GHAST -> keyLobotomyGhastKills;
            case WITHER_SKELETON_NECROMANCER -> keyWitherSkeletonNecromancerKills;
            case HOGLIN_BRUTE -> keyHoglinBruteKills;
            default -> null;
        };
    }

    public boolean cumpleAltarNether(Player player) {
        return killsNether(player, NetherMobType.MAGMALITH) >= MAGMALITH_KILLS_REQUERIDOS
                && killsNether(player, NetherMobType.LOBOTOMY_GHAST) >= LOBOTOMY_GHAST_KILLS_REQUERIDOS
                && killsNether(player, NetherMobType.WITHER_SKELETON_NECROMANCER) >= WITHER_SKELETON_NECROMANCER_KILLS_REQUERIDOS
                && killsNether(player, NetherMobType.HOGLIN_BRUTE) >= HOGLIN_BRUTE_KILLS_REQUERIDOS
                && contarItemPorRegistryId(player, "ice_bow") >= ICE_BOW_REQUERIDOS
                && contarItemPorRegistryId(player, "demonic_totem") >= DEMONIC_TOTEM_ALTAR_REQUERIDOS
                && contarItemPorRegistryId(player, "watergodsword") >= WATER_GOD_SWORD_REQUERIDOS;
    }

    public boolean yaReclamoAltarNether(Player player) {
        return altarNetherReclamada.contains(player.getUniqueId());
    }

    public ResultadoReclamo reclamarAltarNether(Player player) {
        if (yaReclamoAltarNether(player)) return ResultadoReclamo.YA_RECLAMADA;
        if (!cumpleAltarNether(player)) return ResultadoReclamo.INCOMPLETA;

        List<ItemStack> recompensa = new ArrayList<>();
        recompensa.add(itemDeRegistro("demonic_totem", 3));
        recompensa.add(itemDeRegistro("evoker_totem", 3));
        recompensa.add(itemDeRegistro("enderbudle", 1));
        recompensa.add(itemDeRegistro("sculk_apple", 32));

        entregar(player, recompensa);
        altarNetherReclamada.add(player.getUniqueId());
        guardar();
        return ResultadoReclamo.OK;
    }

    // ---------- Misión: Fairy World ----------

    /** El pico cuenta sin importar en qué variante (fortune/silk touch) esté, ya que se alterna con el mismo item. */
    public int fairyPickaxesEnInventario(Player player) {
        return contarItemPorRegistryId(player, "fairy_pickaxe_mk2") + contarItemPorRegistryId(player, "fairy_pickaxe_mk3");
    }

    public boolean cumpleFairyWorld(Player player) {
        return fairyPickaxesEnInventario(player) >= FAIRY_PICKAXE_REQUERIDOS
                && contarItemPorRegistryId(player, "fyrite_shield") >= FYRITE_SHIELD_REQUERIDOS
                && contarItemPorRegistryId(player, "Breeze Staff") >= BREEZE_STAFF_REQUERIDOS;
    }

    public boolean yaReclamoFairyWorld(Player player) {
        return fairyWorldReclamada.contains(player.getUniqueId());
    }

    public ResultadoReclamo reclamarFairyWorld(Player player) {
        if (yaReclamoFairyWorld(player)) return ResultadoReclamo.YA_RECLAMADA;
        if (!cumpleFairyWorld(player)) return ResultadoReclamo.INCOMPLETA;

        List<ItemStack> recompensa = new ArrayList<>();
        recompensa.add(itemDeRegistro("evoker_totem", 2));
        recompensa.add(itemDeRegistro("coconut", 3));

        entregar(player, recompensa);
        fairyWorldReclamada.add(player.getUniqueId());
        guardar();
        return ResultadoReclamo.OK;
    }

    private ItemStack itemDeRegistro(String id, int cantidad) {
        return GiveItemsRegistry.getById(id).map(giveItem -> {
            ItemStack item = GiveGUI.construirItem(giveItem);
            item.setAmount(cantidad);
            return item;
        }).orElse(new ItemStack(Material.BARRIER));
    }

    // ---------- Utilidades de inventario ----------

    private int contarMaterial(Player player, Material material) {
        int total = 0;
        PlayerInventory inv = player.getInventory();
        for (ItemStack item : inv.getContents()) {
            if (item != null && item.getType() == material) total += item.getAmount();
        }
        ItemStack offhand = inv.getItemInOffHand();
        if (offhand.getType() == material) total += offhand.getAmount();
        return total;
    }

    /** Cuenta cuántos de un ítem de GiveItemsRegistry (identificado por su id) tiene el jugador. */
    private int contarItemPorRegistryId(Player player, String registryId) {
        return GiveItemsRegistry.getById(registryId)
                .map(giveItem -> contarItemConCmd(player, giveItem.getMaterial(), giveItem.getCustomModelData()))
                .orElse(0);
    }
    /** Versión pública del conteo por id, usada por el GUI para mostrar el progreso. */
    public int contarItemPublico(Player player, String registryId) {
        return contarItemPorRegistryId(player, registryId);
    }

    private int contarItemConCmd(Player player, Material material, String cmd) {
        int total = 0;
        PlayerInventory inv = player.getInventory();
        for (ItemStack item : inv.getContents()) {
            total += contarSiCoincide(item, material, cmd);
        }
        total += contarSiCoincide(inv.getItemInOffHand(), material, cmd);
        return total;
    }

    private int contarSiCoincide(ItemStack item, Material material, String cmd) {
        if (item == null || item.getType() != material) return 0;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return 0;
        List<String> strings = meta.getCustomModelDataComponent().getStrings();
        if (strings.isEmpty() || !strings.get(0).equalsIgnoreCase(cmd)) return 0;
        return item.getAmount();
    }

    private void entregar(Player player, List<ItemStack> items) {
        Map<Integer, ItemStack> sobrante = player.getInventory().addItem(items.toArray(new ItemStack[0]));
        for (ItemStack item : sobrante.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        }
        player.sendMessage(Component.text("¡Recompensa entregada! Revisá tu inventario.", NamedTextColor.GREEN));
    }

    private Map<Enchantment, Integer> enc(Object... paresEncantoNivel) {
        Map<Enchantment, Integer> mapa = new LinkedHashMap<>();
        for (int i = 0; i < paresEncantoNivel.length; i += 2) {
            mapa.put((Enchantment) paresEncantoNivel[i], (Integer) paresEncantoNivel[i + 1]);
        }
        return mapa;
    }

    private ItemStack libro(String nombre, Map<Enchantment, Integer> encantos) {
        ItemStack libro = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) libro.getItemMeta();
        for (Map.Entry<Enchantment, Integer> entry : encantos.entrySet()) {
            meta.addStoredEnchant(entry.getKey(), entry.getValue(), true);
        }
        meta.displayName(Component.text(nombre, NamedTextColor.AQUA));
        libro.setItemMeta(meta);
        return libro;
    }

    // ---------- progreso.yml: para que el staff pueda ver el avance de cada jugador ----------

    public void actualizarProgreso(Player player) {
        FileConfiguration config = cargarProgreso();
        escribirProgreso(config, player);
        guardarProgreso(config);
    }

    private void actualizarProgresoTodosOnline() {
        FileConfiguration config = cargarProgreso();
        for (Player online : Bukkit.getOnlinePlayers()) {
            escribirProgreso(config, online);
        }
        guardarProgreso(config);
    }

    private FileConfiguration cargarProgreso() {
        return archivoProgreso.exists() ? YamlConfiguration.loadConfiguration(archivoProgreso) : new YamlConfiguration();
    }

    private void escribirProgreso(FileConfiguration config, Player player) {
        String base = "jugadores." + player.getUniqueId();

        config.set(base + ".nombre", player.getName());

        config.set(base + ".obligatoria.piezas_actuales", contarPiezasDiamante(player));
        config.set(base + ".obligatoria.piezas_requeridas", SET_DIAMANTE.length);
        config.set(base + ".obligatoria.completa", cumpleObligatoria(player));
        config.set(base + ".obligatoria.reclamada", yaReclamoObligatoria(player));

        config.set(base + ".opcional.ravagers", killsRavager(player));
        config.set(base + ".opcional.ravagers_requeridos", RAVAGERS_REQUERIDOS);
        config.set(base + ".opcional.piglin_brutes", killsPiglinBrute(player));
        config.set(base + ".opcional.piglin_brutes_requeridos", PIGLIN_BRUTES_REQUERIDOS);
        config.set(base + ".opcional.breezes", killsBreeze(player));
        config.set(base + ".opcional.breezes_requeridos", BREEZES_REQUERIDOS);
        config.set(base + ".opcional.totems", totemsEnInventario(player));
        config.set(base + ".opcional.totems_requeridos", TOTEMS_REQUERIDOS);
        config.set(base + ".opcional.llaves", llavesEnInventario(player));
        config.set(base + ".opcional.llaves_requeridas", LLAVES_REQUERIDAS);
        config.set(base + ".opcional.completa", cumpleOpcional(player));
        config.set(base + ".opcional.reclamada", yaReclamoOpcional(player));

        config.set(base + ".sculk_exterminator.sculk_spider", killsSculk(player, SculkMobType.SCULK_SPIDER));
        config.set(base + ".sculk_exterminator.sculk_creeper", killsSculk(player, SculkMobType.SCULK_CREEPER));
        config.set(base + ".sculk_exterminator.sculk_zombie", killsSculk(player, SculkMobType.SCULK_ZOMBIE));
        config.set(base + ".sculk_exterminator.sculk_skeleton", killsSculk(player, SculkMobType.SCULK_SKELETON));
        config.set(base + ".sculk_exterminator.diamond_totem", contarItemPorRegistryId(player, "diamond_totem"));
        config.set(base + ".sculk_exterminator.netherite_totem", contarItemPorRegistryId(player, "netherite_totem"));
        config.set(base + ".sculk_exterminator.echo_powder", contarItemPorRegistryId(player, "echo_shard_new"));
        config.set(base + ".sculk_exterminator.echo_fragment", contarItemPorRegistryId(player, "haunted_echo_shard"));
        config.set(base + ".sculk_exterminator.warden_heart", contarItemPorRegistryId(player, "warden_heart"));
        config.set(base + ".sculk_exterminator.completa", cumpleSculkExterminator(player));
        config.set(base + ".sculk_exterminator.reclamada", yaReclamoSculkExterminator(player));

        config.set(base + ".altar_nether.magmalith", killsNether(player, NetherMobType.MAGMALITH));
        config.set(base + ".altar_nether.magmalith_requeridos", MAGMALITH_KILLS_REQUERIDOS);
        config.set(base + ".altar_nether.lobotomy_ghast", killsNether(player, NetherMobType.LOBOTOMY_GHAST));
        config.set(base + ".altar_nether.lobotomy_ghast_requeridos", LOBOTOMY_GHAST_KILLS_REQUERIDOS);
        config.set(base + ".altar_nether.wither_skeleton_necromancer", killsNether(player, NetherMobType.WITHER_SKELETON_NECROMANCER));
        config.set(base + ".altar_nether.wither_skeleton_necromancer_requeridos", WITHER_SKELETON_NECROMANCER_KILLS_REQUERIDOS);
        config.set(base + ".altar_nether.hoglin_brute", killsNether(player, NetherMobType.HOGLIN_BRUTE));
        config.set(base + ".altar_nether.hoglin_brute_requeridos", HOGLIN_BRUTE_KILLS_REQUERIDOS);
        config.set(base + ".altar_nether.ice_bow", contarItemPorRegistryId(player, "ice_bow"));
        config.set(base + ".altar_nether.ice_bow_requeridos", ICE_BOW_REQUERIDOS);
        config.set(base + ".altar_nether.demonic_totem", contarItemPorRegistryId(player, "demonic_totem"));
        config.set(base + ".altar_nether.demonic_totem_requeridos", DEMONIC_TOTEM_ALTAR_REQUERIDOS);
        config.set(base + ".altar_nether.water_god_sword", contarItemPorRegistryId(player, "watergodsword"));
        config.set(base + ".altar_nether.water_god_sword_requeridos", WATER_GOD_SWORD_REQUERIDOS);
        config.set(base + ".altar_nether.completa", cumpleAltarNether(player));
        config.set(base + ".altar_nether.reclamada", yaReclamoAltarNether(player));

        config.set(base + ".fairy_world.fairy_pickaxe", fairyPickaxesEnInventario(player));
        config.set(base + ".fairy_world.fairy_pickaxe_requeridos", FAIRY_PICKAXE_REQUERIDOS);
        config.set(base + ".fairy_world.fyrite_shield", contarItemPorRegistryId(player, "fyrite_shield"));
        config.set(base + ".fairy_world.fyrite_shield_requeridos", FYRITE_SHIELD_REQUERIDOS);
        config.set(base + ".fairy_world.breeze_staff", contarItemPorRegistryId(player, "Breeze Staff"));
        config.set(base + ".fairy_world.breeze_staff_requeridos", BREEZE_STAFF_REQUERIDOS);
        config.set(base + ".fairy_world.completa", cumpleFairyWorld(player));
        config.set(base + ".fairy_world.reclamada", yaReclamoFairyWorld(player));
    }

    private void guardarProgreso(FileConfiguration config) {
        try {
            plugin.getDataFolder().mkdirs();
            config.save(archivoProgreso);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ---------- Persistencia (quién ya reclamó cada misión) ----------

    private void cargar() {
        if (!archivo.exists()) return;
        FileConfiguration config = YamlConfiguration.loadConfiguration(archivo);

        for (String uuidStr : config.getStringList("obligatoria")) {
            try {
                obligatoriaReclamada.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String uuidStr : config.getStringList("opcional")) {
            try {
                opcionalReclamada.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String uuidStr : config.getStringList("sculk_exterminator")) {
            try {
                sculkExterminatorReclamada.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String uuidStr : config.getStringList("altar_nether")) {
            try {
                altarNetherReclamada.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
        for (String uuidStr : config.getStringList("fairy_world")) {
            try {
                fairyWorldReclamada.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private void guardar() {
        FileConfiguration config = new YamlConfiguration();

        List<String> obligatoriaList = new ArrayList<>();
        for (UUID uuid : obligatoriaReclamada) obligatoriaList.add(uuid.toString());

        List<String> opcionalList = new ArrayList<>();
        for (UUID uuid : opcionalReclamada) opcionalList.add(uuid.toString());

        List<String> sculkList = new ArrayList<>();
        for (UUID uuid : sculkExterminatorReclamada) sculkList.add(uuid.toString());

        List<String> altarNetherList = new ArrayList<>();
        for (UUID uuid : altarNetherReclamada) altarNetherList.add(uuid.toString());

        List<String> fairyWorldList = new ArrayList<>();
        for (UUID uuid : fairyWorldReclamada) fairyWorldList.add(uuid.toString());

        config.set("obligatoria", obligatoriaList);
        config.set("opcional", opcionalList);
        config.set("sculk_exterminator", sculkList);
        config.set("altar_nether", altarNetherList);
        config.set("fairy_world", fairyWorldList);

        try {
            plugin.getDataFolder().mkdirs();
            config.save(archivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public enum ResultadoReclamo {
        OK, INCOMPLETA, YA_RECLAMADA
    }

    // ---------- Reseteo manual (para testing / soporte de staff) ----------

    public void resetearObligatoria(UUID uuid) {
        obligatoriaReclamada.remove(uuid);
        guardar();
    }

    public void resetearOpcional(UUID uuid) {
        opcionalReclamada.remove(uuid);
        guardar();
    }

    public void resetearSculkExterminator(UUID uuid) {
        sculkExterminatorReclamada.remove(uuid);
        guardar();
    }

    public void resetearAltarNether(UUID uuid) {
        altarNetherReclamada.remove(uuid);
        guardar();
    }

    public void resetearFairyWorld(UUID uuid) {
        fairyWorldReclamada.remove(uuid);
        guardar();
    }

    public void resetearTodo(UUID uuid) {
        resetearObligatoria(uuid);
        resetearOpcional(uuid);
        resetearSculkExterminator(uuid);
        resetearAltarNether(uuid);
        resetearFairyWorld(uuid);
    }
}