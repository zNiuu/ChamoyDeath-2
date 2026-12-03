package io.github.zniuu.chamoydeath.listeners;

import io.github.zniuu.chamoydeath.boss.BossManager;
import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.items.GiveItemsRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.concurrent.ThreadLocalRandom;

public class WardenBossListener implements Listener {

    private final JavaPlugin plugin;
    private final BossManager bossManager;

    public WardenBossListener(JavaPlugin plugin, BossManager bossManager) {
        this.plugin = plugin;
        this.bossManager = bossManager;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDamageByBoss(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Warden warden) || !bossManager.isBoss(warden)) return;
        if (!(event.getEntity() instanceof Player victim)) return;

        BossManager.BossData data = bossManager.getData(warden.getUniqueId());
        if (data == null) return;

        boolean esSonicBoom = event.getCause() == EntityDamageEvent.DamageCause.SONIC_BOOM;

        if (!esSonicBoom) {
            event.setDamage(BossManager.MELEE_DAMAGE);
            victim.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0, false, false));
            victim.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, 60, 0, false, false));
            return;
        }

        if (ThreadLocalRandom.current().nextDouble() < 0.30) {
            Location destino = warden.getLocation().clone().add(
                    warden.getLocation().getDirection().normalize().multiply(-2)
            );
            destino.setY(warden.getLocation().getY());
            Bukkit.getScheduler().runTask(plugin, () -> victim.teleport(destino));
        }

        if (data.fase3) {
            double daño = event.getDamage();
            for (Entity e : warden.getNearbyEntities(15, 15, 15)) {
                if (e instanceof Player otro && !otro.equals(victim)) {
                    otro.damage(daño, warden);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDamageToBoss(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Warden warden) || !bossManager.isBoss(warden)) return;

        Player atacante = null;
        if (event.getDamager() instanceof Player p) {
            atacante = p;
        } else if (event.getDamager() instanceof AbstractArrow arrow && arrow.getShooter() instanceof Player p) {
            atacante = p;
        }
        if (atacante == null) return;

        BossManager.BossData data = bossManager.getData(warden.getUniqueId());
        if (data == null) return;

        data.ultimaActividad = System.currentTimeMillis();
        data.ultimoGolpeJugador.put(atacante.getUniqueId(), System.currentTimeMillis());

        Vector direccion = atacante.getLocation().toVector().subtract(warden.getLocation().toVector()).normalize();
        long tickActual = warden.getWorld().getFullTime();

        if (data.ultimoAtacante != null
                && !data.ultimoAtacante.equals(atacante.getUniqueId())
                && (tickActual - data.ultimoAtaqueTick) <= 20
                && data.ultimaDireccionAtaque != null
                && data.ultimaDireccionAtaque.dot(direccion) < -0.3) {

            event.setDamage(event.getDamage() + 15);
            atacante.sendMessage(Component.text("¡Ataque cruzado! Daño extra.", NamedTextColor.AQUA));
            atacante.getWorld().playSound(warden.getLocation(), "minecraft:entity.warden.hurt", SoundCategory.HOSTILE, 1f, 1.5f);
        }

        data.ultimoAtacante = atacante.getUniqueId();
        data.ultimaDireccionAtaque = direccion;
        data.ultimoAtaqueTick = tickActual;
    }

    @EventHandler
    public void onMinionDamaged(EntityDamageByEntityEvent event) {
        if (!bossManager.isMinion(event.getEntity())) return;
        if (event.getDamager() instanceof AbstractArrow) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Warden warden) || !bossManager.isBoss(warden)) return;

        BossManager.BossData data = bossManager.getData(warden.getUniqueId());
        if (data == null) return;

        for (var minionUuid : data.minions) {
            Entity minion = Bukkit.getEntity(minionUuid);
            if (minion != null) minion.remove();
        }

        // Dropea de 2 a 5 Warden Heart, 100% garantizado
        GiveItemsRegistry.getById("warden_heart").ifPresent(wardenHeart -> {
            int cantidad = ThreadLocalRandom.current().nextInt(2, 6); // 2,3,4,5
            for (int i = 0; i < cantidad; i++) {
                warden.getWorld().dropItemNaturally(warden.getLocation(), GiveGUI.construirItem(wardenHeart));
            }
        });

        // Dropea de 3 a 10 Sculk Apple, 100% garantizado
        GiveItemsRegistry.getById("sculk_apple").ifPresent(sculkApple -> {
            int cantidad = ThreadLocalRandom.current().nextInt(3, 11); // 3..10
            for (int i = 0; i < cantidad; i++) {
                warden.getWorld().dropItemNaturally(warden.getLocation(), GiveGUI.construirItem(sculkApple));
            }
        });

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(Component.text("[ChamoyGod] " + BossManager.BOSS_NAME + " ha sido derrotado.", NamedTextColor.DARK_AQUA));
        }

        bossManager.limpiar(data);
    }
}