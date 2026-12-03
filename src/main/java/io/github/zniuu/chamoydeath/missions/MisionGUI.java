package io.github.zniuu.chamoydeath.missions;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

/** Menú de misiones: muestra el progreso de cada una y permite reclamar la recompensa con un click. */
public class MisionGUI implements Listener {

    private static final int SLOT_OBLIGATORIA = 11;
    private static final int SLOT_SCULK_EXTERMINATOR = 13;
    private static final int SLOT_OPCIONAL = 15;
    private static final int SLOT_ALTAR_NETHER = 17;
    private static final int SLOT_FAIRY_WORLD = 21;

    private static final LegacyComponentSerializer LEGACY_SECCION = LegacyComponentSerializer.legacySection();

    private final MisionManager misionManager;

    public MisionGUI(MisionManager misionManager) {
        this.misionManager = misionManager;
    }

    public void abrir(Player player) {
        MisionGUIHolder holder = new MisionGUIHolder();
        Inventory inv = Bukkit.createInventory(holder, 27,
                Component.text("Misiones - ChamoyDeath", NamedTextColor.DARK_AQUA));
        holder.setInventory(inv);

        ItemStack relleno = relleno();
        for (int i = 0; i < 27; i++) {
            inv.setItem(i, relleno);
        }

        inv.setItem(SLOT_OBLIGATORIA, itemObligatoria(player));
        inv.setItem(SLOT_SCULK_EXTERMINATOR, itemSculkExterminator(player));
        inv.setItem(SLOT_OPCIONAL, itemOpcional(player));
        inv.setItem(SLOT_ALTAR_NETHER, itemAltarNether(player));
        inv.setItem(SLOT_FAIRY_WORLD, itemFairyWorld(player));

        player.openInventory(inv);
    }

    private ItemStack itemObligatoria(Player player) {
        boolean reclamada = misionManager.yaReclamoObligatoria(player);
        boolean completa = misionManager.cumpleObligatoria(player);
        int piezas = misionManager.contarPiezasDiamante(player);

        ItemStack item = new ItemStack(reclamada ? Material.GRAY_DYE : Material.DIAMOND_CHESTPLATE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Misión Obligatoria: Set de Diamante", NamedTextColor.YELLOW, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Conseguí un set completo de diamante:", NamedTextColor.GRAY));
        lore.add(sinItalica("• Casco, Pechera, Pantalón y Botas", NamedTextColor.WHITE));
        lore.add(sinItalica("• Espada, Pico y Hacha", NamedTextColor.WHITE));
        lore.add(Component.empty());
        lore.add(sinItalica("Progreso: " + piezas + "/7", NamedTextColor.AQUA));
        lore.add(Component.empty());
        agregarEstado(lore, reclamada, completa);

        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemSculkExterminator(Player player) {
        boolean reclamada = misionManager.yaReclamoSculkExterminator(player);
        boolean completa = misionManager.cumpleSculkExterminator(player);

        ItemStack item = new ItemStack(reclamada ? Material.GRAY_DYE : Material.ECHO_SHARD);
        ItemMeta meta = item.getItemMeta();

        Component nombre = LEGACY_SECCION.deserialize("§x§5§9§7§5§8§Cѕᴄᴜʟᴋ ᴇxᴛᴇʀᴍɪɴᴀᴛᴏʀ")
                .decoration(TextDecoration.ITALIC, false)
                .decorate(TextDecoration.BOLD);
        meta.displayName(nombre);

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Objetivos:", NamedTextColor.GRAY));
        lore.add(progreso("Sculk Spider", misionManager.killsSculk(player, io.github.zniuu.chamoydeath.mobs.SculkMobType.SCULK_SPIDER), MisionManager.SCULK_SPIDER_KILLS_REQUERIDOS));
        lore.add(progreso("Sculk Creeper", misionManager.killsSculk(player, io.github.zniuu.chamoydeath.mobs.SculkMobType.SCULK_CREEPER), MisionManager.SCULK_CREEPER_KILLS_REQUERIDOS));
        lore.add(progreso("Sculk Zombie", misionManager.killsSculk(player, io.github.zniuu.chamoydeath.mobs.SculkMobType.SCULK_ZOMBIE), MisionManager.SCULK_ZOMBIE_KILLS_REQUERIDOS));
        lore.add(progreso("Sculk Skeleton", misionManager.killsSculk(player, io.github.zniuu.chamoydeath.mobs.SculkMobType.SCULK_SKELETON), MisionManager.SCULK_SKELETON_KILLS_REQUERIDOS));
        lore.add(Component.empty());
        lore.add(progreso("Totem Diamond", misionManager.contarItemPublico(player, "diamond_totem"), MisionManager.DIAMOND_TOTEM_REQUERIDOS));
        lore.add(progreso("Totem Netherite", misionManager.contarItemPublico(player, "netherite_totem"), MisionManager.NETHERITE_TOTEM_REQUERIDOS));
        lore.add(progreso("Echo Powder", misionManager.contarItemPublico(player, "echo_shard_new"), MisionManager.ECHO_POWDER_REQUERIDOS));
        lore.add(progreso("Echo Fragment", misionManager.contarItemPublico(player, "haunted_echo_shard"), MisionManager.ECHO_FRAGMENT_REQUERIDOS));
        lore.add(progreso("Warden Heart", misionManager.contarItemPublico(player, "warden_heart"), MisionManager.WARDEN_HEART_REQUERIDOS));
        lore.add(Component.empty());
        agregarEstado(lore, reclamada, completa);

        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemOpcional(Player player) {
        boolean reclamada = misionManager.yaReclamoOpcional(player);
        boolean completa = misionManager.cumpleOpcional(player);

        ItemStack item = new ItemStack(reclamada ? Material.GRAY_DYE : Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Misión Opcional: Cazador Experto", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Objetivos:", NamedTextColor.GRAY));
        lore.add(progreso("Ravagers", misionManager.killsRavager(player), MisionManager.RAVAGERS_REQUERIDOS));
        lore.add(progreso("Piglin Brutes", misionManager.killsPiglinBrute(player), MisionManager.PIGLIN_BRUTES_REQUERIDOS));
        lore.add(progreso("Breezes", misionManager.killsBreeze(player), MisionManager.BREEZES_REQUERIDOS));
        lore.add(progreso("Totems", misionManager.totemsEnInventario(player), MisionManager.TOTEMS_REQUERIDOS));
        lore.add(progreso("Ominous Keys", misionManager.llavesEnInventario(player), MisionManager.LLAVES_REQUERIDAS));
        lore.add(Component.empty());
        agregarEstado(lore, reclamada, completa);

        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemAltarNether(Player player) {
        boolean reclamada = misionManager.yaReclamoAltarNether(player);
        boolean completa = misionManager.cumpleAltarNether(player);

        ItemStack item = new ItemStack(reclamada ? Material.GRAY_DYE : Material.NETHER_BRICKS);
        ItemMeta meta = item.getItemMeta();

        // Nether Bricks "encantado": brillo de encantamiento oculto, solo para estética.
        if (!reclamada) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
        }

        Component nombre = LEGACY_SECCION.deserialize("§x§C§4§3§0§2§0ᴀʟᴛᴀʀ ᴅᴇʟ ɴᴇᴛʜᴇʀ")
                .decoration(TextDecoration.ITALIC, false)
                .decorate(TextDecoration.BOLD);
        meta.displayName(nombre);

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Objetivos:", NamedTextColor.GRAY));
        lore.add(progreso("Magmalith", misionManager.killsNether(player, io.github.zniuu.chamoydeath.mobs.NetherMobType.MAGMALITH), MisionManager.MAGMALITH_KILLS_REQUERIDOS));
        lore.add(progreso("Lobotomy Ghast", misionManager.killsNether(player, io.github.zniuu.chamoydeath.mobs.NetherMobType.LOBOTOMY_GHAST), MisionManager.LOBOTOMY_GHAST_KILLS_REQUERIDOS));
        lore.add(progreso("Wither Skeleton Necromancer", misionManager.killsNether(player, io.github.zniuu.chamoydeath.mobs.NetherMobType.WITHER_SKELETON_NECROMANCER), MisionManager.WITHER_SKELETON_NECROMANCER_KILLS_REQUERIDOS));
        lore.add(progreso("Hoglin Brute", misionManager.killsNether(player, io.github.zniuu.chamoydeath.mobs.NetherMobType.HOGLIN_BRUTE), MisionManager.HOGLIN_BRUTE_KILLS_REQUERIDOS));
        lore.add(Component.empty());
        lore.add(progreso("Ice Bow", misionManager.contarItemPublico(player, "ice_bow"), MisionManager.ICE_BOW_REQUERIDOS));
        lore.add(progreso("Demonic Totem", misionManager.contarItemPublico(player, "demonic_totem"), MisionManager.DEMONIC_TOTEM_ALTAR_REQUERIDOS));
        lore.add(progreso("Water's God Sword", misionManager.contarItemPublico(player, "watergodsword"), MisionManager.WATER_GOD_SWORD_REQUERIDOS));
        lore.add(Component.empty());
        agregarEstado(lore, reclamada, completa);

        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemFairyWorld(Player player) {
        boolean reclamada = misionManager.yaReclamoFairyWorld(player);
        boolean completa = misionManager.cumpleFairyWorld(player);

        ItemStack item = new ItemStack(reclamada ? Material.GRAY_DYE : Material.NETHERITE_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        Component nombre = LEGACY_SECCION.deserialize("§x§B§9§F§B§C§0ꜰᴀɪʀʏ ᴡᴏʀʟᴅ")
                .decoration(TextDecoration.ITALIC, false)
                .decorate(TextDecoration.BOLD);
        meta.displayName(nombre);

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Conseguí los objetos del mundo de las hadas:", NamedTextColor.GRAY));
        lore.add(Component.empty());
        lore.add(progreso("Fairy Pickaxe", misionManager.fairyPickaxesEnInventario(player), MisionManager.FAIRY_PICKAXE_REQUERIDOS));
        lore.add(progreso("Fyrite Shield", misionManager.contarItemPublico(player, "fyrite_shield"), MisionManager.FYRITE_SHIELD_REQUERIDOS));
        lore.add(progreso("Breeze Staff", misionManager.contarItemPublico(player, "Breeze Staff"), MisionManager.BREEZE_STAFF_REQUERIDOS));
        lore.add(Component.empty());
        agregarEstado(lore, reclamada, completa);

        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private void agregarEstado(List<Component> lore, boolean reclamada, boolean completa) {
        if (reclamada) {
            lore.add(sinItalica("Recompensa ya reclamada", NamedTextColor.DARK_GRAY));
        } else if (completa) {
            lore.add(sinItalica("¡Click para reclamar tu recompensa!", NamedTextColor.GREEN));
        } else {
            lore.add(sinItalica("Todavía te faltan objetivos.", NamedTextColor.RED));
        }
    }

    private Component progreso(String nombre, int actual, int requerido) {
        NamedTextColor color = actual >= requerido ? NamedTextColor.GREEN : NamedTextColor.RED;
        return sinItalica("• " + nombre + ": " + Math.min(actual, requerido) + "/" + requerido, color);
    }

    private Component sinItalica(String texto, NamedTextColor color) {
        return Component.text(texto, color).decoration(TextDecoration.ITALIC, false);
    }

    private ItemStack relleno() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(" "));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof MisionGUIHolder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;

        int slot = event.getRawSlot();
        if (slot == SLOT_OBLIGATORIA) {
            manejarReclamo(player, misionManager.reclamarObligatoria(player));
            abrir(player);
        } else if (slot == SLOT_SCULK_EXTERMINATOR) {
            manejarReclamo(player, misionManager.reclamarSculkExterminator(player));
            abrir(player);
        } else if (slot == SLOT_OPCIONAL) {
            manejarReclamo(player, misionManager.reclamarOpcional(player));
            abrir(player);
        } else if (slot == SLOT_ALTAR_NETHER) {
            manejarReclamo(player, misionManager.reclamarAltarNether(player));
            abrir(player);
        } else if (slot == SLOT_FAIRY_WORLD) {
            manejarReclamo(player, misionManager.reclamarFairyWorld(player));
            abrir(player);
        }
    }

    private void manejarReclamo(Player player, MisionManager.ResultadoReclamo resultado) {
        switch (resultado) {
            case YA_RECLAMADA -> player.sendMessage(Component.text("Ya reclamaste esta recompensa.", NamedTextColor.GRAY));
            case INCOMPLETA -> player.sendMessage(Component.text("Todavía no cumplís los requisitos de esta misión.", NamedTextColor.RED));
            case OK -> { /* el mensaje de éxito ya lo manda MisionManager al entregar los items */ }
        }
    }
}