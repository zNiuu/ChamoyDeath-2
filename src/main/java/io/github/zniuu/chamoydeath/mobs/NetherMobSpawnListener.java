package io.github.zniuu.chamoydeath.mobs;

import org.bukkit.World;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Reemplaza al 100% (natural + spawner) los mobs vanilla del Nether que tengan
 * variante infernal, eligiendo entre las variantes del mismo baseType según
 * su pesoSpawn. Zoglin y Zombified Piglin no están cubiertos -> quedan vanilla.
 */
public class NetherMobSpawnListener implements Listener {

    private static final Set<CreatureSpawnEvent.SpawnReason> RAZONES_CUBIERTAS =
            EnumSet.of(CreatureSpawnEvent.SpawnReason.NATURAL, CreatureSpawnEvent.SpawnReason.SPAWNER);

    private static final Set<EntityType> BASE_TYPES_ACTIVOS = EnumSet.of(
            EntityType.HOGLIN, EntityType.GHAST, EntityType.BLAZE,
            EntityType.PIGLIN, EntityType.PIGLIN_BRUTE, EntityType.WITHER_SKELETON
    );

    /** Hoglin y Piglin bebé no deben spawnear en absoluto. */
    private static final Set<EntityType> SIN_BEBES = EnumSet.of(
            EntityType.HOGLIN, EntityType.PIGLIN
    );

    private final NetherMobManager netherMobManager;

    public NetherMobSpawnListener(NetherMobManager netherMobManager) {
        this.netherMobManager = netherMobManager;
    }

    @EventHandler
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!RAZONES_CUBIERTAS.contains(event.getSpawnReason())) return;
        if (event.getLocation().getWorld().getEnvironment() != World.Environment.NETHER) return;
        if (!BASE_TYPES_ACTIVOS.contains(event.getEntityType())) return;

        LivingEntity entidad = event.getEntity();

        // Hoglin y Piglin bebé: cancelar el spawn por completo (no deben aparecer).
        if (SIN_BEBES.contains(event.getEntityType())
                && entidad instanceof Ageable ageable
                && !ageable.isAdult()) {
            event.setCancelled(true);
            return;
        }

        NetherMobType tipo = elegirVariante(event.getEntityType());
        if (tipo == null) return;

        netherMobManager.marcarComoNether(entidad, tipo);
    }

    private NetherMobType elegirVariante(EntityType baseType) {
        List<NetherMobType> candidatos = NetherMobType.delMismoBaseType(baseType);
        if (candidatos.isEmpty()) return null;

        int totalPeso = candidatos.stream().mapToInt(NetherMobType::getPesoSpawn).sum();
        int roll = ThreadLocalRandom.current().nextInt(totalPeso);
        int acumulado = 0;
        for (NetherMobType candidato : candidatos) {
            acumulado += candidato.getPesoSpawn();
            if (roll < acumulado) return candidato;
        }
        return candidatos.get(candidatos.size() - 1);
    }
}