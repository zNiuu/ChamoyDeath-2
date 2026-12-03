package io.github.zniuu.chamoydeath.listeners;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Las perlas de ender arrojadas normalmente teletransportan al golpear un bloque
 * sólido, pero si caen en agua profunda pueden quedar flotando/atascadas sin
 * llegar nunca a tocar fondo, acumulándose como entidades fantasma. Esta clase
 * revisa cada segundo todas las perlas en vuelo y elimina las que llevan más de
 * 5 segundos seguidos dentro del agua.
 *
 * También aplica el debuff de uso de perla: 40% de chance de Instant Damage II
 * (1s) + Darkness (5s) al jugador que se teletransporta.
 */
public class EnderPearlWaterCleaner implements Listener {

    private static final int SEGUNDOS_LIMITE = 2;
    private static final double CHANCE_DEBUFF = 0.40;

    private final Map<UUID, Integer> segundosEnAgua = new HashMap<>();

    public EnderPearlWaterCleaner(JavaPlugin plugin) {
        Bukkit.getScheduler().runTaskTimer(plugin, this::revisar, 20L, 20L);
    }

    private void revisar() {
        Map<UUID, Integer> actualizado = new HashMap<>();

        for (World world : Bukkit.getWorlds()) {
            for (EnderPearl perla : world.getEntitiesByClass(EnderPearl.class)) {
                if (!perla.isInWater()) continue;

                int segundos = segundosEnAgua.getOrDefault(perla.getUniqueId(), 0) + 1;

                if (segundos >= SEGUNDOS_LIMITE) {
                    perla.remove();
                    continue;
                }

                actualizado.put(perla.getUniqueId(), segundos);
            }
        }

        // Solo se conservan las perlas que siguen en agua; las demás se olvidan solas.
        segundosEnAgua.clear();
        segundosEnAgua.putAll(actualizado);
    }

    // ================== Debuff al usar una perla de ender ==================

    @EventHandler
    public void onPearlTeleport(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) return;
        if (ThreadLocalRandom.current().nextDouble() >= CHANCE_DEBUFF) return;

        Player player = event.getPlayer();
        player.addPotionEffect(new PotionEffect(PotionEffectType.INSTANT_DAMAGE, 20, 1, false, true, true)); // Instant Damage II, 1s
        player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0, false, true, true));      // Darkness, 5s
    }
}