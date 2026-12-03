package io.github.zniuu.chamoydeath.boss;

import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Silverfish;
import org.bukkit.entity.Warden;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class BossManager {

    public static final String BOSS_NAME = "WarSONion";

    // Vida "de diseño" que se muestra en el boss bar y en los mensajes.
    public static final double MAX_HP = 2000.0;

    // Vida REAL que Minecraft acepta como máximo (límite duro del juego: 1024).
    private static final double REAL_MAX_HP = 1024.0;

    public static final double MELEE_DAMAGE = 60.0;
    public static final double NEARBY_RADIUS = 30.0;
    public static final double MINION_MAX_HP = 40.0;
    public static final int MAX_MINIONS = 3;

    private final JavaPlugin plugin;
    private final NamespacedKey keyBoss;
    private final NamespacedKey keyMinion;

    private final Map<UUID, BossData> bosses = new HashMap<>();

    public BossManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.keyBoss = new NamespacedKey(plugin, "warden_boss");
        this.keyMinion = new NamespacedKey(plugin, "warden_boss_minion");
    }

    public boolean isBoss(Entity entity) {
        return entity instanceof Warden w && w.getPersistentDataContainer().has(keyBoss, PersistentDataType.STRING);
    }

    public boolean isMinion(Entity entity) {
        return entity.getPersistentDataContainer().has(keyMinion, PersistentDataType.STRING);
    }

    public BossData getData(UUID wardenUuid) {
        return bosses.get(wardenUuid);
    }

    /**
     * Invoca al boss en la ubicación dada. Solo bloquea si YA hay un boss activo en ese mismo
     * mundo/dimensión: al haber varias dimensiones de boss fight, pueden convivir varios
     * WarSONion a la vez, uno por dimensión.
     *
     * @return el Warden invocado, o {@code null} si ya había un boss activo en ese mundo.
     */
    public Warden spawnWarden(Location loc) {
        for (BossData data : bosses.values()) {
            if (data.warden.isValid() && data.warden.getWorld().equals(loc.getWorld())) {
                return null; // ya hay uno activo en esa dimensión
            }
        }

        Warden warden = loc.getWorld().spawn(loc, Warden.class);
        warden.getPersistentDataContainer().set(keyBoss, PersistentDataType.STRING, BOSS_NAME);
        warden.customName(LegacyComponentSerializer.legacyAmpersand().deserialize("&x&0&0&2&0&4&0" + BOSS_NAME));
        warden.setCustomNameVisible(true);

        AttributeInstance maxHealth = warden.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) {
            maxHealth.setBaseValue(REAL_MAX_HP);
        }
        warden.setHealth(REAL_MAX_HP);

        BossData data = new BossData(warden);
        data.bossBar = BossBar.bossBar(bossBarTitulo(MAX_HP), 1.0f, BossBar.Color.BLUE, BossBar.Overlay.PROGRESS);

        // Solo se muestra a los jugadores que ya están en esa dimensión; el resto la recibe
        // automáticamente en tick() apenas entre al mundo del boss.
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getWorld().equals(warden.getWorld())) {
                online.showBossBar(data.bossBar);
            }
        }

        bosses.put(warden.getUniqueId(), data);
        iniciarTarea(data);
        return warden;
    }

    public boolean killBoss(String name) {
        for (BossData data : bosses.values()) {
            if (data.name.equalsIgnoreCase(name) && data.warden.isValid()) {
                data.warden.damage(99999.0);
                return true;
            }
        }
        return false;
    }

    public void limpiar(BossData data) {
        if (data.tarea != null) {
            data.tarea.cancel();
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.hideBossBar(data.bossBar);
        }
        bosses.remove(data.warden.getUniqueId());
    }

    private Component bossBarTitulo(double hpActual) {
        return Component.text(BOSS_NAME + " - ", NamedTextColor.DARK_BLUE)
                .append(Component.text((int) Math.ceil(hpActual) + " / " + (int) MAX_HP + " HP", NamedTextColor.AQUA));
    }

    /** Convierte una cantidad pensada en la escala de diseño (0-2000) a la escala real de Minecraft (0-1024). */
    private double escalarAReal(double valorDisplay) {
        return valorDisplay * (REAL_MAX_HP / MAX_HP);
    }

    private void iniciarTarea(BossData data) {
        data.tarea = new org.bukkit.scheduler.BukkitRunnable() {
            @Override
            public void run() {
                if (!data.warden.isValid() || data.warden.isDead()) {
                    limpiar(data);
                    this.cancel();
                    return;
                }
                data.segundos++;
                tick(data);
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void tick(BossData data) {
        Warden warden = data.warden;
        double hpReal = warden.getHealth();
        double porcentaje = Math.max(0, Math.min(1, hpReal / REAL_MAX_HP));
        double hpDisplay = porcentaje * MAX_HP;

        data.bossBar.name(bossBarTitulo(hpDisplay));
        data.bossBar.progress((float) porcentaje);

        sincronizarVisibilidadBossBar(data);
        checkearFases(data, porcentaje);

        data.minions.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        boolean regenPorMinions = !data.minions.isEmpty();
        boolean regenPorSilencio = !regenPorMinions && (System.currentTimeMillis() - data.ultimaActividad) > 8000;

        if (regenPorMinions) {
            warden.setHealth(Math.min(REAL_MAX_HP, hpReal + escalarAReal(20)));
        } else if (regenPorSilencio) {
            warden.setHealth(Math.min(REAL_MAX_HP, hpReal + escalarAReal(15)));
        }

        buffearMobsCercanos(warden);
        acumularCeguera(data);

        if (data.segundos % 45 == 0) invocarMinions(data);
        if (data.segundos % 30 == 0) sculkEnPiso(warden);
        if (data.segundos % 25 == 0) sonicBoomFalso(warden);
    }

    /**
     * Muestra la bossbar solo a quienes están en la misma dimensión que el boss y se la
     * oculta a cualquiera que no lo esté (por ejemplo, si se fue de esa dimensión). Así,
     * con varias boss fights simultáneas en distintas dimensiones, cada una solo ve su
     * propia bossbar y no hay confusión entre fights.
     */
    private void sincronizarVisibilidadBossBar(BossData data) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getWorld().equals(data.warden.getWorld())) {
                online.showBossBar(data.bossBar);
            } else {
                online.hideBossBar(data.bossBar);
            }
        }
    }

    private void checkearFases(BossData data, double porcentaje) {
        if (!data.fase2 && porcentaje <= 0.5) {
            data.fase2 = true;
            anunciarFase(data);
            var attr = data.warden.getAttribute(Attribute.ATTACK_SPEED);
            if (attr != null) attr.setBaseValue(attr.getBaseValue() * 1.2);
        }
        if (!data.fase3 && porcentaje <= 0.2) {
            data.fase3 = true;
            anunciarFase(data);
        }
    }

    private void anunciarFase(BossData data) {
        Warden warden = data.warden;
        Location loc = warden.getLocation();

        warden.getWorld().spawnParticle(Particle.SCULK_SOUL, loc, 60, 1, 1, 1, 0.05);

        Component title = LegacyComponentSerializer.legacyAmpersand().deserialize(
                "&x&1&6&4&C&7&Aѕ&x&1&5&4&B&7&8ᴏ&x&1&4&4&A&7&7ɴ&x&1&4&4&9&7&5ɪ&x&1&3&4&7&7&4ᴄ &x&1&1&4&5&7&0ᴄ&x&1&0&4&4&6&Fʜ&x&1&0&4&3&6&Dᴀ&x&0&F&4&2&6&Cᴏ&x&0&E&4&1&6&Aѕ &x&0&C&3&E&6&7ʙ&x&0&C&3&D&6&5ᴏ&x&0&B&3&C&6&4ᴏ&x&0&A&3&B&6&2ᴍ"
        );
        Component subtitle = LegacyComponentSerializer.legacyAmpersand().deserialize(
                "&x&5&4&A&0&E&0ᴛ&x&4&E&9&5&D&0ʜ&x&4&8&8&9&C&0ᴇ &x&3&C&7&2&A&0ʟ&x&3&6&6&7&9&0ᴀ&x&3&0&5&B&8&0ѕ&x&2&A&5&0&7&0ᴛ &x&1&E&3&9&5&0ʙ&x&1&8&2&E&4&0ʀ&x&1&2&2&2&3&0ᴇ&x&0&C&1&7&2&0ᴀ&x&0&6&0&B&1&0ᴛ&x&0&0&0&0&0&0ʜ"
        );

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getWorld().equals(warden.getWorld()) && online.getLocation().distance(loc) <= 100) {
                online.showTitle(Title.title(title, subtitle,
                        Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
                online.playSound(online.getLocation(), "minecraft:entity.warden.sonic_charge", SoundCategory.MASTER, 0.6f, 1f);
            }
        }
    }

    private void buffearMobsCercanos(Warden warden) {
        for (Entity e : warden.getNearbyEntities(NEARBY_RADIUS, NEARBY_RADIUS, NEARBY_RADIUS)) {
            if (e instanceof Creeper) continue;
            if (e instanceof Monster mob) {
                mob.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1, false, false));
                mob.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 40, 1, false, false));
            }
        }
    }

    private void acumularCeguera(BossData data) {
        Warden warden = data.warden;
        long ahora = System.currentTimeMillis();

        for (Entity e : warden.getNearbyEntities(8, 8, 8)) {
            if (!(e instanceof Player player)) continue;

            Long ultimoGolpe = data.ultimoGolpeJugador.get(player.getUniqueId());
            boolean golpeoRecientemente = ultimoGolpe != null && (ahora - ultimoGolpe) < 1000;

            int stack = data.cercaniaStacks.getOrDefault(player.getUniqueId(), 0);
            stack = golpeoRecientemente ? 0 : Math.min(stack + 1, 6);
            data.cercaniaStacks.put(player.getUniqueId(), stack);

            if (stack >= 5) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, false, false));
            } else if (stack > 0) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 40, 0, false, false));
            }
        }
    }

    private void invocarMinions(BossData data) {
        int actuales = data.minions.size();
        if (actuales >= MAX_MINIONS) return;

        int aInvocar = Math.min(MAX_MINIONS - actuales, ThreadLocalRandom.current().nextInt(2, 4));
        Location base = data.warden.getLocation();

        data.warden.getWorld().playSound(base, "minecraft:entity.warden.roar", SoundCategory.HOSTILE, 2f, 1f);

        for (int i = 0; i < aInvocar; i++) {
            double dx = ThreadLocalRandom.current().nextDouble(-4, 4);
            double dz = ThreadLocalRandom.current().nextDouble(-4, 4);
            Location spawnLoc = base.clone().add(dx, 0, dz);

            Silverfish minion = base.getWorld().spawn(spawnLoc, Silverfish.class);
            minion.customName(Component.text("Warden's Sonion", NamedTextColor.DARK_AQUA));
            minion.setCustomNameVisible(true);
            minion.getPersistentDataContainer().set(keyMinion, PersistentDataType.STRING, data.warden.getUniqueId().toString());

            AttributeInstance hpAttr = minion.getAttribute(Attribute.MAX_HEALTH);
            if (hpAttr != null) hpAttr.setBaseValue(MINION_MAX_HP);
            minion.setHealth(MINION_MAX_HP);

            // Más grandes: atributo de escala (disponible desde 1.20.5+)
            AttributeInstance scaleAttr = minion.getAttribute(Attribute.SCALE);
            if (scaleAttr != null) scaleAttr.setBaseValue(2.0);

            // Glowing permanente mientras esté vivo
            minion.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, Integer.MAX_VALUE, 0, false, false));

            data.minions.add(minion.getUniqueId());
        }

        anunciarInvocacion(base);
    }

    private void anunciarInvocacion(Location loc) {
        Component title = LegacyComponentSerializer.legacyAmpersand().deserialize(
                "&x&C&6&D&E&F&1ѕ&x&B&D&D&6&E&9ᴏ&x&B&5&C&E&E&2ɴ&x&A&C&C&6&D&Aɪ&x&A&4&B&E&D&3ᴏ&x&9&B&B&6&C&Bɴ&x&9&2&A&E&C&3ѕ &x&8&1&9&E&B&4ɢ&x&7&8&9&6&A&Cᴏ &x&6&7&8&5&9&Dᴀ&x&5&F&7&D&9&6ɴ&x&5&6&7&5&8&Eᴅ &x&4&5&6&5&7&Fʜ&x&3&C&5&D&7&7ᴇ&x&3&3&5&5&6&Fᴀ&x&2&B&4&D&6&8ʟ &x&1&A&3&D&5&9ᴍ&x&1&1&3&5&5&1ᴇ"
        );
        Component subtitle = LegacyComponentSerializer.legacyAmpersand().deserialize(
                "&x&C&6&D&E&F&1ѕ&x&C&6&D&E&F&2ᴘ&x&C&6&D&F&F&2ᴀ&x&C&6&D&F&F&3ᴡ&x&C&6&D&F&F&4ɴ&x&C&6&E&0&F&5ɴᴇ&x&C&6&E&0&F&6ᴅ &x&C&5&E&1&F&73 &x&C&5&E&2&F&9ѕᴏ&x&C&5&E&3&F&Aɴ&x&C&5&E&3&F&Bɪ&x&C&5&E&3&F&Cᴏ&x&C&5&E&4&F&Cɴ&x&C&5&E&4&F&Dѕ"
        );

        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getWorld().equals(loc.getWorld()) && online.getLocation().distance(loc) <= 100) {
                online.showTitle(Title.title(title, subtitle,
                        Title.Times.times(Duration.ofMillis(500), Duration.ofSeconds(3), Duration.ofMillis(500))));
            }
        }
    }

    private void sculkEnPiso(Warden warden) {
        for (Entity e : warden.getNearbyEntities(NEARBY_RADIUS, NEARBY_RADIUS, NEARBY_RADIUS)) {
            if (!(e instanceof Player player)) continue;
            player.getWorld().spawnParticle(Particle.SCULK_SOUL, player.getLocation(), 15, 0.5, 0.1, 0.5, 0.02);
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 60, 0, false, false));
        }
    }

    private void sonicBoomFalso(Warden warden) {
        List<Player> cercanos = new ArrayList<>();
        for (Entity e : warden.getNearbyEntities(NEARBY_RADIUS, NEARBY_RADIUS, NEARBY_RADIUS)) {
            if (e instanceof Player player) cercanos.add(player);
        }
        if (cercanos.isEmpty()) return;

        Player elegido = cercanos.get(ThreadLocalRandom.current().nextInt(cercanos.size()));
        elegido.getWorld().playSound(elegido.getLocation(), "minecraft:entity.warden.sonic_boom", SoundCategory.MASTER, 0.4f, 1f);
    }

    public static class BossData {
        public final Warden warden;
        public final String name = BOSS_NAME;
        public BossBar bossBar;
        public BukkitTask tarea;
        public int segundos = 0;
        public boolean fase2 = false;
        public boolean fase3 = false;
        public long ultimaActividad = System.currentTimeMillis();
        public final Set<UUID> minions = new HashSet<>();
        public final Map<UUID, Long> ultimoGolpeJugador = new HashMap<>();
        public final Map<UUID, Integer> cercaniaStacks = new HashMap<>();

        public UUID ultimoAtacante;
        public org.bukkit.util.Vector ultimaDireccionAtaque;
        public long ultimoAtaqueTick;

        public BossData(Warden warden) {
            this.warden = warden;
        }
    }
}