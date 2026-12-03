package io.github.zniuu.chamoydeath.soullink;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SoulLinkListener implements Listener {

    private final JavaPlugin plugin;
    private final SoulLinkManager soulLinkManager;
    private final SoulLinkGUI soulLinkGUI;

    /** UUIDs cuya próxima muerte debe ignorar Totem of Undying (kill forzado por Soul Link). */
    private final Set<UUID> forzarMuerteSinTotem = new HashSet<>();

    public SoulLinkListener(JavaPlugin plugin, SoulLinkManager soulLinkManager, SoulLinkGUI soulLinkGUI) {
        this.plugin = plugin;
        this.soulLinkManager = soulLinkManager;
        this.soulLinkGUI = soulLinkGUI;
    }

    // ================== ABRIR LA GUI CON EL ITEM ==================

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.AMETHYST_SHARD) return;
        if (!"soul_link".equals(obtenerCustomModelData(item))) return;

        event.setCancelled(true);
        soulLinkGUI.abrir(event.getPlayer());
    }

    // ================== REGISTRAR AL JUGADOR COMO "MUERTO" PARA LA GUI ==================

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player muerto = event.getEntity();
        UUID id = muerto.getUniqueId();

        // Mismo delay (+un margen) que usa DeathBanListener para banearlo; si termina
        // baneado, lo sumamos a la lista de revivibles por Soul Link.
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (Bukkit.getBanList(BanList.Type.NAME).isBanned(muerto.getName())) {
                soulLinkManager.registrarMuerto(id, muerto.getName());
            }
        }, 110L);

        // Propagación del Soul Link: si tenía pareja, la mata también.
        if (!soulLinkManager.tieneEnlace(id)) return;

        UUID parejaId = soulLinkManager.getPareja(id).orElse(null);
        soulLinkManager.romperEnlace(id); // se rompe apenas uno muere

        if (parejaId == null) return;

        Player pareja = Bukkit.getPlayer(parejaId);

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(Component.text(
                    "[ChamoyGod] El vínculo de almas arrastró a "
                            + (pareja != null ? pareja.getName() : "su pareja")
                            + " a la muerte junto a " + muerto.getName() + ".",
                    NamedTextColor.DARK_PURPLE));
        }

        if (pareja != null && pareja.isOnline()) {
            forzarMuerteSinTotem.add(parejaId);
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (pareja.isOnline() && pareja.getHealth() > 0 && !pareja.isDead()) {
                    pareja.damage(pareja.getHealth() + 20);
                }
                forzarMuerteSinTotem.remove(parejaId);
            });
        } else {
            soulLinkManager.marcarMuertePendiente(parejaId);
        }
    }

    // ================== MATAR AL VOLVER SI TENÍA UNA MUERTE PENDIENTE ==================

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();

        if (soulLinkManager.tienePendienteSurvival(id)) {
            soulLinkManager.limpiarPendienteSurvival(id);
            player.setGameMode(GameMode.SURVIVAL);
        }

        if (!soulLinkManager.tieneMuertePendiente(id)) return;

        soulLinkManager.limpiarMuertePendiente(id);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && player.getHealth() > 0) {
                forzarMuerteSinTotem.add(player.getUniqueId());
                player.damage(player.getHealth() + 20);
                forzarMuerteSinTotem.remove(player.getUniqueId());
            }
        }, 20L);
    }

    // ================== IGNORAR TOTEM OF UNDYING EN EL KILL FORZADO DEL SOUL LINK ==================

    @EventHandler(ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (forzarMuerteSinTotem.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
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