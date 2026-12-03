package io.github.zniuu.chamoydeath.wormhole;

import io.github.zniuu.chamoydeath.teams.PlayerTeam;
import io.github.zniuu.chamoydeath.teams.TeamManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import java.util.Optional;
import java.util.UUID;

/** Menú que lista a los compañeros de team online para elegir a quién teletransportarse. */
public class WormholeGUI implements Listener {

    private static final int TAMAÑO = 27;

    private final TeamManager teamManager;
    private final WormholeManager wormholeManager;

    public WormholeGUI(TeamManager teamManager, WormholeManager wormholeManager) {
        this.teamManager = teamManager;
        this.wormholeManager = wormholeManager;
    }

    public void abrir(Player player) {
        WormholeGUIHolder holder = new WormholeGUIHolder();
        Inventory inv = Bukkit.createInventory(holder, TAMAÑO,
                Component.text("Wormhole Potion", NamedTextColor.LIGHT_PURPLE));
        holder.setInventory(inv);

        List<UUID> compañeros = new ArrayList<>();
        Optional<PlayerTeam> teamOpt = teamManager.getPlayerTeam(player.getUniqueId());

        if (teamOpt.isPresent()) {
            for (UUID miembroId : teamOpt.get().getMembers()) {
                if (miembroId.equals(player.getUniqueId())) continue;
                Player miembro = Bukkit.getPlayer(miembroId);
                if (miembro != null && miembro.isOnline()) {
                    compañeros.add(miembroId);
                }
            }
        }

        holder.setOrden(compañeros);

        if (compañeros.isEmpty()) {
            inv.setItem(13, itemVacio());
        } else {
            for (int i = 0; i < compañeros.size() && i < TAMAÑO; i++) {
                inv.setItem(i, itemCabeza(compañeros.get(i)));
            }
        }

        player.openInventory(inv);
    }

    private ItemStack itemCabeza(UUID uuid) {
        Player miembro = Bukkit.getPlayer(uuid);
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) item.getItemMeta();
        meta.setOwningPlayer(miembro);

        meta.displayName(Component.text(miembro.getName(), NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(sinItalica("Click para abrir un Wormhole", NamedTextColor.GRAY));
        lore.add(sinItalica("hacia este compañero.", NamedTextColor.GRAY));
        lore.add(Component.empty());
        lore.add(sinItalica("Canal de 10s. Si recibís daño", NamedTextColor.DARK_GRAY));
        lore.add(sinItalica("durante ese tiempo, se cancela.", NamedTextColor.DARK_GRAY));
        meta.lore(lore);

        item.setItemMeta(meta);
        return item;
    }

    private ItemStack itemVacio() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text("No hay compañeros de team conectados.", NamedTextColor.RED)
                .decoration(TextDecoration.ITALIC, false));
        item.setItemMeta(meta);
        return item;
    }

    private Component sinItalica(String texto, NamedTextColor color) {
        return Component.text(texto, color).decoration(TextDecoration.ITALIC, false);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof WormholeGUIHolder holder)) return;
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) return;

        int slot = event.getRawSlot();
        List<UUID> orden = holder.getOrden();
        if (orden == null || slot < 0 || slot >= orden.size()) return;

        UUID objetivoId = orden.get(slot);
        Player objetivo = Bukkit.getPlayer(objetivoId);

        if (objetivo == null || !objetivo.isOnline()) {
            player.sendMessage(Component.text("Ese compañero ya no está conectado.", NamedTextColor.RED));
            player.closeInventory();
            return;
        }

        if (wormholeManager.tieneCanalActivo(player)) {
            player.sendMessage(Component.text("Ya estás canalizando un Wormhole.", NamedTextColor.RED));
            player.closeInventory();
            return;
        }

        if (!consumirWormholePotion(player)) {
            player.sendMessage(Component.text("Ya no tenés una Wormhole Potion en tu inventario.", NamedTextColor.RED));
            player.closeInventory();
            return;
        }

        player.closeInventory();
        wormholeManager.iniciarCanal(player, objetivo);
    }

    private boolean consumirWormholePotion(Player player) {
        ItemStack[] contenidos = player.getInventory().getContents();
        for (ItemStack item : contenidos) {
            if (item != null && item.getType() == Material.POTION
                    && "wormhole_potion".equals(obtenerCustomModelData(item))) {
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