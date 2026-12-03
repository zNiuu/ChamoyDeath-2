package io.github.zniuu.chamoydeath.soullink;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Menú que lista a todos los jugadores muertos (baneados por ChamoyDeath) para revivirlos con el Soul Link. */
public class SoulLinkGUI implements Listener {

    private static final int TAMAÑO = 54;

    private final SoulLinkManager soulLinkManager;

    public SoulLinkGUI(SoulLinkManager soulLinkManager) {
        this.soulLinkManager = soulLinkManager;
    }

    public void abrir(Player player) {
        SoulLinkGUIHolder holder = new SoulLinkGUIHolder();
        Inventory inv = Bukkit.createInventory(holder, TAMAÑO,
                Component.text("Soul Link - Revivir", NamedTextColor.LIGHT_PURPLE));
        holder.setInventory(inv);

        Map<UUID, String> muertos = soulLinkManager.getMuertos();
        List<UUID> orden = new ArrayList<>(muertos.keySet());
        holder.setOrden(orden);

        if (orden.isEmpty()) {
            inv.setItem(22, itemVacio());
        } else {
            for (int i = 0; i < orden.size() && i < TAMAÑO; i++) {
                inv.setItem(i, itemCabeza(orden.get(i), muertos.get(orden.get(i))));
            }
        }

        player.openInventory(inv);
    }

    private ItemStack itemCabeza(UUID uuid, String nombre) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        OfflinePlayer offline = Bukkit.getOfflinePlayer(uuid);
        meta.setOwningPlayer(offline);

        meta.displayName(Component.text(nombre, NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Click para revivirlo con tu Soul Link.", NamedTextColor.GRAY));
        lore.add(sinItalica("Sus vidas quedarán vinculadas: si uno", NamedTextColor.DARK_GRAY));
        lore.add(sinItalica("muere, el otro muere también.", NamedTextColor.DARK_GRAY));
        meta.lore(lore);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemVacio() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("No hay nadie para revivir.", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private Component sinItalica(String texto, NamedTextColor color) {
        return Component.text(texto, color).decoration(TextDecoration.ITALIC, false);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof SoulLinkGUIHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player reviver)) return;

        int slot = event.getRawSlot();
        List<UUID> orden = holder.getOrden();
        if (orden == null || slot < 0 || slot >= orden.size()) return;

        UUID objetivoId = orden.get(slot);
        String nombre = soulLinkManager.getMuertos().get(objetivoId);
        if (nombre == null) return;

        if (objetivoId.equals(reviver.getUniqueId())) {
            reviver.sendMessage(Component.text("No podés revivirte a vos mismo.", NamedTextColor.RED));
            return;
        }

        if (!consumirSoulLink(reviver)) {
            reviver.sendMessage(Component.text("Ya no tenés un Soul Link en tu inventario.", NamedTextColor.RED));
            reviver.closeInventory();
            return;
        }

        Bukkit.getBanList(BanList.Type.NAME).pardon(nombre);
        soulLinkManager.quitarMuerto(objetivoId);
        soulLinkManager.enlazar(reviver.getUniqueId(), objetivoId);

        reviver.closeInventory();

        // Sonido de totem audible para todos, sin importar dónde estén.
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), "minecraft:item.totem.use", SoundCategory.PLAYERS, 100f, 0.4f);
        }

        // La víctima queda en survival al reconectar (si por algún motivo ya está online, se aplica al toque).
        Player objetivoOnline = Bukkit.getPlayer(objetivoId);
        if (objetivoOnline != null) {
            objetivoOnline.setGameMode(GameMode.SURVIVAL);
        } else {
            soulLinkManager.marcarPendienteSurvival(objetivoId);
        }

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(Component.text(
                    "[ChamoyGod] " + reviver.getName() + " vinculó su alma con " + nombre
                            + " y lo trajo de vuelta. Si uno muere, el otro también.",
                    NamedTextColor.LIGHT_PURPLE));
        }
    }

    /** Busca y consume 1 Soul Link del inventario del jugador (mano principal, secundaria, o el resto del inventario). */
    private boolean consumirSoulLink(Player player) {
        ItemStack[] contenidos = player.getInventory().getContents();
        for (ItemStack item : contenidos) {
            if (item != null && item.getType() == Material.AMETHYST_SHARD
                    && "soul_link".equals(obtenerCustomModelData(item))) {
                item.setAmount(item.getAmount() - 1);
                return true;
            }
        }
        return false;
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