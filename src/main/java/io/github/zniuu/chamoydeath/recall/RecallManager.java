package io.github.zniuu.chamoydeath.recall;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Maneja los canales de la Recall Potion: cuenta atrás de 10s, cancelable por daño, teletransporta al spawn. */
public class RecallManager {

    private static final int SEGUNDOS_CANAL = 10;

    private final JavaPlugin plugin;
    private final Map<UUID, BukkitTask> canalesActivos = new HashMap<>();

    public RecallManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean tieneCanalActivo(Player player) {
        return canalesActivos.containsKey(player.getUniqueId());
    }

    public void iniciarCanal(Player player) {
        player.sendMessage(Component.text(
                "Recordando tu hogar... no recibas daño durante " + SEGUNDOS_CANAL + "s.",
                NamedTextColor.AQUA));

        BukkitTask tarea = new BukkitRunnable() {
            int restante = SEGUNDOS_CANAL;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    canalesActivos.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                if (restante <= 0) {
                    completarCanal(player);
                    this.cancel();
                    return;
                }

                player.sendActionBar(Component.text("Recall: " + restante + "s", NamedTextColor.AQUA));
                player.getWorld().playSound(player.getLocation(), "minecraft:block.beacon.ambient", SoundCategory.PLAYERS, 0.4f, 1.6f);

                restante--;
            }
        }.runTaskTimer(plugin, 0L, 20L);

        canalesActivos.put(player.getUniqueId(), tarea);
    }

    private void completarCanal(Player player) {
        canalesActivos.remove(player.getUniqueId());

        Location destino = player.getBedSpawnLocation();
        if (destino == null) {
            destino = Bukkit.getWorlds().get(0).getSpawnLocation();
        }

        player.teleport(destino);
        player.getWorld().playSound(destino, "minecraft:entity.enderman.teleport", SoundCategory.PLAYERS, 1f, 1f);
        player.sendMessage(Component.text("¡Volviste a tu hogar!", NamedTextColor.AQUA));
    }

    public void cancelarCanal(Player player, String motivo) {
        BukkitTask tarea = canalesActivos.remove(player.getUniqueId());
        if (tarea == null) return;

        tarea.cancel();

        player.sendMessage(Component.text("Tu Recall se canceló: " + motivo, NamedTextColor.RED));
        player.getWorld().playSound(player.getLocation(), "minecraft:entity.enderman.teleport", SoundCategory.PLAYERS, 0.6f, 0.4f);
    }
}