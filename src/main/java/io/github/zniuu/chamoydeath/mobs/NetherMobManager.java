package io.github.zniuu.chamoydeath.mobs;

import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.items.GiveItem;
import io.github.zniuu.chamoydeath.items.GiveItemsRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Piglin;
import org.bukkit.entity.Player;
import org.bukkit.GameMode;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class NetherMobManager {

    private final JavaPlugin plugin;
    private final NamespacedKey keyTipo;
    /** Marca que una Arrow fue disparada por el (futuro) Ice Bow. La setea el ítem al dispararla. */
    private final NamespacedKey keyIceBowArrow;
    /** UUID del Lobotomy Ghast que disparó esta fireball. */
    private final NamespacedKey keyLobotomyFireball;

    // Tareas repetitivas vivas por entidad (aura/tracking del Necromancer, IA de disparo del Pillager).
    private final Map<UUID, BukkitTask> tareasActivas = new HashMap<>();
    // Tarea aparte de "forzar agresividad" (Piglin ignorando armadura dorada), separada para no pisar la anterior.
    private final Map<UUID, BukkitTask> tareasAgresividad = new HashMap<>();

    public NetherMobManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.keyTipo = new NamespacedKey(plugin, "nether_mob_type");
        this.keyIceBowArrow = new NamespacedKey(plugin, "ice_bow_arrow");
        this.keyLobotomyFireball = new NamespacedKey(plugin, "lobotomy_fireball");
    }

    public NamespacedKey getIceBowArrowKey() {
        return keyIceBowArrow;
    }

    public void marcarFireballLobotomy(Fireball fireball, LivingEntity shooter) {
        fireball.getPersistentDataContainer().set(keyLobotomyFireball, PersistentDataType.STRING, shooter.getUniqueId().toString());
    }

    public boolean esFireballDelLobotomy(Fireball fireball, LivingEntity ghast) {
        String uuid = fireball.getPersistentDataContainer().get(keyLobotomyFireball, PersistentDataType.STRING);
        if (uuid != null) return uuid.equals(ghast.getUniqueId().toString());
        return fireball.getShooter() instanceof Entity shooter
                && shooter.getUniqueId().equals(ghast.getUniqueId());
    }

    public boolean esNether(LivingEntity entity) {
        return entity.getPersistentDataContainer().has(keyTipo, PersistentDataType.STRING);
    }

    public Optional<NetherMobType> getTipo(LivingEntity entity) {
        String valor = entity.getPersistentDataContainer().get(keyTipo, PersistentDataType.STRING);
        if (valor == null) return Optional.empty();
        try {
            return Optional.of(NetherMobType.valueOf(valor));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Etiqueta una entidad ya spawneada como mob del Nether custom (le pone nombre visible también). */
    public void marcarComoNether(LivingEntity entity, NetherMobType tipo) {
        entity.getPersistentDataContainer().set(keyTipo, PersistentDataType.STRING, tipo.name());
        entity.customName(Component.text(tipo.getDisplayName(), NamedTextColor.RED));
        entity.setCustomNameVisible(true);
        aplicarEstadisticas(entity, tipo);
    }

    /** Invoca un mob del Nether nuevo en una ubicación (usado por /staff summon). */
    public LivingEntity invocar(Location location, NetherMobType tipo) {
        LivingEntity entidad = (LivingEntity) location.getWorld().spawnEntity(location, tipo.getBaseType());
        marcarComoNether(entidad, tipo);
        return entidad;
    }

    /** Arma el ItemStack de drop para un tipo de mob del Nether (null si no tiene o el ítem aún no existe). */
    public ItemStack construirDropItem(NetherMobType tipo) {
        if (tipo.getDropItemId() == null) return null;
        Optional<GiveItem> item = GiveItemsRegistry.getById(tipo.getDropItemId());
        return item.map(GiveGUI::construirItem).orElse(null);
    }

    /** Llamar desde EntityDeathEvent para cortar tareas repetitivas (evita fugas de memoria). */
    public void limpiarTareas(UUID entidadId) {
        BukkitTask tarea = tareasActivas.remove(entidadId);
        if (tarea != null) tarea.cancel();
        BukkitTask agresividad = tareasAgresividad.remove(entidadId);
        if (agresividad != null) agresividad.cancel();
    }

    // ==================== Estadísticas / equipo por tipo ====================

    private void aplicarEstadisticas(LivingEntity entity, NetherMobType tipo) {
        switch (tipo) {
            case OBSIDIAN_HOGLIN -> aplicarObsidianHoglin(entity);
            case HOGLIN_BRUTE -> aplicarHoglinBrute(entity);
            case SOUL_SAND_GHAST -> setVida(entity, 60.0);
            case LOBOTOMY_GHAST -> setVida(entity, 100.0);
            case OBSIDIAN_BLAZE -> aplicarObsidianBlaze(entity);
            case MAGMALITH -> aplicarMagmalith(entity); // inmunidad a explosión se maneja en NetherMobListener
            case MINOTAUR -> aplicarMinotaur(entity);
            case NETHERITE_BRUTE -> aplicarNetheriteBrute(entity);
            case PILLAGER_PIGLIN -> aplicarPillagerPiglin(entity);
            case PIGLIN_NECROMANCER -> aplicarPiglinNecromancer(entity);
            case SOUL_WITHER_SKELETON -> aplicarSoulWitherSkeleton(entity);
            case WITHER_SKELETON_NECROMANCER -> aplicarWitherSkeletonNecromancer(entity);
        }
    }

    private void setVida(LivingEntity entity, double vida) {
        AttributeInstance attr = entity.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) attr.setBaseValue(vida);
        entity.setHealth(vida);
    }

    private void setDanoBase(LivingEntity entity, double dano) {
        AttributeInstance attr = entity.getAttribute(Attribute.ATTACK_DAMAGE);
        if (attr != null) attr.setBaseValue(dano);
    }

    /** Fuerza 3 (Strength III): la usan todos los Piglin, Piglin Brute, Hoglin y Wither Skeleton custom. */
    private void aplicarFuerza3(LivingEntity entity) {
        entity.addPotionEffect(new PotionEffect(
                PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 2, false, false, false));
    }

    private void forzarAdulto(LivingEntity entity) {
        if (entity instanceof Ageable ageable) {
            ageable.setAdult();
            ageable.setAgeLock(true);
        }
    }

    /** Obsidian Hoglin: adulto, 60 HP, 10 de daño base, Strength 3, inmune total al knockback. */
    private void aplicarObsidianHoglin(LivingEntity entity) {
        forzarAdulto(entity);
        setVida(entity, 60.0);
        setDanoBase(entity, 10.0);
        aplicarFuerza3(entity);
        AttributeInstance knockback = entity.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (knockback != null) knockback.setBaseValue(1.0);
    }

    /** Hoglin Brute: adulto, 130 HP, 15 de daño base, Strength 3 y Speed 2. */
    private void aplicarHoglinBrute(LivingEntity entity) {
        forzarAdulto(entity);
        setVida(entity, 130.0);
        setDanoBase(entity, 15.0);
        aplicarFuerza3(entity);
        entity.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 1, false, false, false));
    }

    /** Nombre del equipo de scoreboard usado para pintar de dorado el glow del Magmalith. */
    private static final String EQUIPO_GLOW_MAGMALITH = "magmalith_glow";

    /** Magmalith: brillo (glowing) permanente en color dorado. */
    private void aplicarMagmalith(LivingEntity entity) {
        setVida(entity, 175.0);
        entity.addPotionEffect(new PotionEffect(
                PotionEffectType.GLOWING, PotionEffect.INFINITE_DURATION, 0, false, false));

        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        Team equipo = scoreboard.getTeam(EQUIPO_GLOW_MAGMALITH);
        if (equipo == null) {
            equipo = scoreboard.registerNewTeam(EQUIPO_GLOW_MAGMALITH);
            equipo.color(NamedTextColor.GOLD);
        }
        equipo.addEntry(entity.getUniqueId().toString());
    }

    /** Obsidian Blaze: inmune al knockback (las flechas se cancelan en NetherMobListener). */
    private void aplicarObsidianBlaze(LivingEntity entity) {
        setVida(entity, 70.0);
        AttributeInstance knockback = entity.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (knockback != null) knockback.setBaseValue(1.0);
    }

    private void aplicarMinotaur(LivingEntity entity) {
        setVida(entity, 110.0);
        setDanoBase(entity, 18.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo == null) return;
        ItemStack hacha = new ItemStack(org.bukkit.Material.NETHERITE_AXE);
        hacha.addUnsafeEnchantment(Enchantment.SHARPNESS, 8);
        equipo.setItemInMainHand(hacha);
        equipo.setItemInMainHandDropChance(0f);
    }

    private void aplicarNetheriteBrute(LivingEntity entity) {
        setVida(entity, 75.0);
        setDanoBase(entity, 12.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo == null) return;
        ItemStack hacha = new ItemStack(org.bukkit.Material.NETHERITE_AXE);
        hacha.addUnsafeEnchantment(Enchantment.SHARPNESS, 8);
        equipo.setItemInMainHand(hacha);
        equipo.setItemInMainHandDropChance(0f);
    }

    private void aplicarPillagerPiglin(LivingEntity entity) {
        setVida(entity, 75.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo != null) {
            ItemStack ballesta = new ItemStack(org.bukkit.Material.CROSSBOW);
            ballesta.addUnsafeEnchantment(Enchantment.PIERCING, 5);
            ballesta.addUnsafeEnchantment(Enchantment.QUICK_CHARGE, 3);
            ballesta.addUnsafeEnchantment(Enchantment.MULTISHOT, 2);
            // "Power 15" no existe en ballesta vanilla (Power es de arco) -> daño extra
            // plano al disparar manualmente, ver dispararPillager().
            equipo.setItemInMainHand(ballesta);
            equipo.setItemInMainHandDropChance(0f);
        }
        if (entity instanceof Piglin piglin) piglin.setImmuneToZombification(true);
        iniciarIaDisparo(entity);
        iniciarAgresividadForzada(entity);
    }

    private void aplicarPiglinNecromancer(LivingEntity entity) {
        setVida(entity, 100.0);
        setDanoBase(entity, 12.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo != null) {
            ItemStack espada = new ItemStack(org.bukkit.Material.DIAMOND_SWORD);
            espada.addUnsafeEnchantment(Enchantment.SHARPNESS, 12);
            equipo.setItemInMainHand(espada);
            equipo.setItemInMainHandDropChance(0f);
        }
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 2, false, false));
        entity.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, Integer.MAX_VALUE, 0, false, false));
        if (entity instanceof Piglin piglin) piglin.setImmuneToZombification(true);
        iniciarAuraYTracking(entity);
        iniciarAgresividadForzada(entity);
    }

    private void aplicarSoulWitherSkeleton(LivingEntity entity) {
        setVida(entity, 100.0);
        setDanoBase(entity, 10.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo == null) return;
        ItemStack espada = new ItemStack(org.bukkit.Material.DIAMOND_SWORD);
        espada.addUnsafeEnchantment(Enchantment.SHARPNESS, 14);
        equipo.setItemInMainHand(espada);
        equipo.setItemInMainHandDropChance(0f);
    }

    private void aplicarWitherSkeletonNecromancer(LivingEntity entity) {
        setVida(entity, 175.0);
        setDanoBase(entity, 20.0);
        aplicarFuerza3(entity);
        EntityEquipment equipo = entity.getEquipment();
        if (equipo == null) return;
        ItemStack espada = new ItemStack(org.bukkit.Material.NETHERITE_SWORD);
        espada.addUnsafeEnchantment(Enchantment.SHARPNESS, 25);
        espada.addUnsafeEnchantment(Enchantment.FIRE_ASPECT, 3);
        equipo.setItemInMainHand(espada);
        equipo.setItemInMainHandDropChance(0f);
    }

    // ==================== Tareas repetitivas ====================

    /** Piglin Necromancer: dejar de ser invisible al ver a un jugador + aura de buff a mobs infernales cercanos. */
    private void iniciarAuraYTracking(LivingEntity necromancer) {
        BukkitRunnable tarea = new BukkitRunnable() {
            @Override
            public void run() {
                if (!necromancer.isValid() || necromancer.isDead()) {
                    cancel();
                    tareasActivas.remove(necromancer.getUniqueId());
                    return;
                }

                necromancer.getWorld().getNearbyEntities(necromancer.getLocation(), 12, 12, 12).stream()
                        .filter(e -> e instanceof Player)
                        .map(e -> (Player) e)
                        .filter(necromancer::hasLineOfSight)
                        .findAny()
                        .ifPresent(p -> necromancer.removePotionEffect(PotionEffectType.INVISIBILITY));

                necromancer.getWorld().getNearbyEntities(necromancer.getLocation(), 10, 10, 10).stream()
                        .filter(e -> e instanceof LivingEntity && !e.getUniqueId().equals(necromancer.getUniqueId()))
                        .map(e -> (LivingEntity) e)
                        .filter(NetherMobManager.this::esNether)
                        .forEach(aliado -> {
                            aliado.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1, false, false));
                            aliado.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 100, 1, false, false));
                        });
            }
        };
        BukkitTask task = tarea.runTaskTimer(plugin, 20L, 60L); // cada 3s
        tareasActivas.put(necromancer.getUniqueId(), task);
    }

    /** Pillager Piglin: IA de disparo manual (los Piglin no usan ballesta activamente por API vanilla). */
    private void iniciarIaDisparo(LivingEntity piglin) {
        BukkitRunnable tarea = new BukkitRunnable() {
            @Override
            public void run() {
                if (!piglin.isValid() || piglin.isDead()) {
                    cancel();
                    tareasActivas.remove(piglin.getUniqueId());
                    return;
                }
                NetherMobListener.dispararPillager(piglin);
            }
        };
        // Quick Charge 3 vanilla ~= recarga rápida; 25 ticks (~1.25s) entre disparos.
        BukkitTask task = tarea.runTaskTimer(plugin, 40L, 25L);
        tareasActivas.put(piglin.getUniqueId(), task);
    }

    /**
     * Los Piglin vanilla ignoran a jugadores con armadura/ítems de oro (los "admiran" en vez de atacar).
     * Esta tarea fuerza cada 1s a que el Piglin apunte al jugador más cercano, sin importar el oro.
     */
    private void iniciarAgresividadForzada(LivingEntity piglin) {
        BukkitRunnable tarea = new BukkitRunnable() {
            @Override
            public void run() {
                if (!piglin.isValid() || piglin.isDead()) {
                    cancel();
                    tareasAgresividad.remove(piglin.getUniqueId());
                    return;
                }
                if (!(piglin instanceof Mob mob)) {
                    cancel();
                    return;
                }
                if (mob.getTarget() instanceof Player objetivoActual && objetivoActual.isValid()
                        && !objetivoActual.isDead()) {
                    return; // ya está atacando a alguien, no lo interrumpimos
                }

                piglin.getWorld().getNearbyEntities(piglin.getLocation(), 16, 16, 16).stream()
                        .filter(e -> e instanceof Player)
                        .map(e -> (Player) e)
                        .filter(p -> p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR)
                        .min(Comparator.comparingDouble(p -> p.getLocation().distanceSquared(piglin.getLocation())))
                        .ifPresent(mob::setTarget);
            }
        };
        BukkitTask task = tarea.runTaskTimer(plugin, 20L, 20L); // cada 1s
        tareasAgresividad.put(piglin.getUniqueId(), task);
    }
}