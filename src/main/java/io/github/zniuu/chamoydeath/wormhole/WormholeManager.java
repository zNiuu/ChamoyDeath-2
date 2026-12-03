package io.github.zniuu.chamoydeath.wormhole;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Maneja los canales de teletransporte del Wormhole Potion: cuenta atrás de 10s, cancelable por daño. */
public class WormholeManager {

    private static final int SEGUNDOS_CANAL = 10;

    private final JavaPlugin plugin;
    private final Map<UUID, Canal> canalesActivos = new HashMap<>();

    public WormholeManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private static class Canal {
        final UUID targetUuid;
        final String targetNombre;
        BukkitTask tarea;

        Canal(UUID targetUuid, String targetNombre) {
            this.targetUuid = targetUuid;
            this.targetNombre = targetNombre;
        }
    }

    public boolean tieneCanalActivo(Player player) {
        return canalesActivos.containsKey(player.getUniqueId());
    }

    public void iniciarCanal(Player player, Player objetivo) {
        Canal canal = new Canal(objetivo.getUniqueId(), objetivo.getName());
        canalesActivos.put(player.getUniqueId(), canal);

        player.sendMessage(Component.text(
                "Abriendo un Wormhole hacia " + objetivo.getName() + "... no recibas daño durante "
                        + SEGUNDOS_CANAL + "s.", NamedTextColor.LIGHT_PURPLE));

        canal.tarea = new BukkitRunnable() {
            int restante = SEGUNDOS_CANAL;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    canalesActivos.remove(player.getUniqueId());
                    this.cancel();
                    return;
                }

                if (restante <= 0) {
                    completarCanal(player, canal);
                    this.cancel();
                    return;
                }

                player.sendActionBar(Component.text("Wormhole a " + canal.targetNombre + ": " + restante + "s", NamedTextColor.LIGHT_PURPLE));
                player.getWorld().playSound(player.getLocation(), "minecraft:block.portal.ambient", SoundCategory.PLAYERS, 0.4f, 1.6f);

                restante--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void completarCanal(Player player, Canal canal) {
        canalesActivos.remove(player.getUniqueId());

        Player objetivo = Bukkit.getPlayer(canal.targetUuid);
        if (objetivo == null || !objetivo.isOnline()) {
            player.sendMessage(Component.text("El Wormhole se cerró: tu compañero ya no está conectado.", NamedTextColor.RED));
            return;
        }

        Location destino = objetivo.getLocation().clone();
        player.teleport(destino);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 5 * 20, 0, false, true, true));

        player.getWorld().playSound(destino, "minecraft:entity.enderman.teleport", SoundCategory.PLAYERS, 1f, 1f);
        player.sendMessage(Component.text("¡Atravesaste el Wormhole hacia " + objetivo.getName() + "!", NamedTextColor.LIGHT_PURPLE));
    }

    public void cancelarCanal(Player player, String motivo) {
        Canal canal = canalesActivos.remove(player.getUniqueId());
        if (canal == null) return;

        if (canal.tarea != null) {
            canal.tarea.cancel();
        }

        player.sendMessage(Component.text("Tu Wormhole se canceló: " + motivo, NamedTextColor.RED));
        player.getWorld().playSound(player.getLocation(), "minecraft:entity.enderman.teleport", SoundCategory.PLAYERS, 0.6f, 0.4f);
    }
}