package io.github.zniuu.chamoydeath.mobs;

import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.items.GiveItemsRegistry;
import io.github.zniuu.chamoydeath.missions.MisionManager;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SmallFireball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class NetherMobListener implements Listener {

    private static final double RANGO_PILLAGER = 20.0;

    private final JavaPlugin plugin;
    private final NetherMobManager netherMobManager;
    private final MisionManager misionManager;

    // Netherite Brute: golpes recibidos por víctima en los últimos 10s -> combo al 3er golpe.
    // Clave: "uuidAtacante:uuidVictima".
    private final Map<String, List<Long>> golpesNetheriteBrute = new HashMap<>();

    public NetherMobListener(JavaPlugin plugin, NetherMobManager netherMobManager, MisionManager misionManager) {
        this.plugin = plugin;
        this.netherMobManager = netherMobManager;
        this.misionManager = misionManager;
    }

    // ================= Muerte: drops =================

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entidad = event.getEntity();
        netherMobManager.limpiarTareas(entidad.getUniqueId());

        Optional<NetherMobType> tipoOpt = netherMobManager.getTipo(entidad);
        if (tipoOpt.isEmpty()) return;
        NetherMobType tipo = tipoOpt.get();

        // Kills para la misión del Altar del Nether (Magmalith, Lobotomy Ghast,
        // Wither Skeleton Necromancer, Hoglin Brute).
        Player killer = entidad.getKiller();
        if (killer != null) {
            misionManager.incrementarKillNether(killer, tipo);
        }

        // Piezas Royal Blaze (Hoglin Brute, Lobotomy Ghast, Magmalith, Wither Skeleton Necromancer).
        if (tipo.getDropItemId() != null && ThreadLocalRandom.current().nextDouble() < tipo.getDropChance()) {
            ItemStack drop = netherMobManager.construirDropItem(tipo);
            if (drop != null) event.getDrops().add(drop);
        }

        // Drops especiales que no son piezas Royal Blaze registradas.
        if (tipo == NetherMobType.NETHERITE_BRUTE && chance(0.05)) {
            event.getDrops().add(new ItemStack(Material.NETHERITE_INGOT, 1));
        }
        if (tipo == NetherMobType.SOUL_WITHER_SKELETON && chance(0.05)) {
            int cantidad = ThreadLocalRandom.current().nextInt(1, 4); // 1-3
            GiveItemsRegistry.getById("weapons_tools_template").ifPresent(giveItem -> {
                ItemStack drop = GiveGUI.construirItem(giveItem);
                drop.setAmount(cantidad);
                event.getDrops().add(drop);
            });
        }
    }

    // ================= Fireballs: al lanzarlas =================

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (event.getEntity() instanceof Fireball fireball && fireball.getShooter() instanceof LivingEntity shooter) {
            netherMobManager.getTipo(shooter).ifPresent(tipo -> {
                switch (tipo) {
                    case SOUL_SAND_GHAST -> fireball.setYield(5f);
                    case LOBOTOMY_GHAST -> {
                        fireball.setYield(8f);
                        netherMobManager.marcarFireballLobotomy(fireball, shooter);
                    }
                    case MAGMALITH -> {
                        // El Blaze dispara SmallFireball, no LargeFireball: setYield() no genera
                        // explosión real en ese tipo de proyectil (solo Ghast/Wither Skull explotan
                        // solos). Por eso la explosión se crea a mano en onProjectileHit al impactar.
                        if (shooter instanceof Blaze blaze && blaze.getTarget() != null) {
                            // La IA vanilla del Blaze dispara con dispersión aleatoria (ligero
                            // desvío en X/Y/Z). Se sobreescribe la velocidad para que vaya
                            // directo al centro del objetivo, sin dispersión.
                            LivingEntity objetivoBlaze = blaze.getTarget();
                            Location origenTiro = fireball.getLocation();
                            Location puntoApuntado = objetivoBlaze.getLocation()
                                    .add(0, objetivoBlaze.getHeight() / 2.0, 0);
                            Vector direccionDirecta = puntoApuntado.toVector().subtract(origenTiro.toVector()).normalize();
                            fireball.setVelocity(direccionDirecta.multiply(1.5));
                        }
                    }
                    case OBSIDIAN_BLAZE -> {
                        fireball.setYield(0f); // el daño de este viene del rayo/sonic boom, no de explosión
                        if (shooter instanceof Blaze blaze && blaze.getTarget() instanceof LivingEntity victimaBlaze) {
                            // strikeLightningEffect = solo visual/sonido, sin daño ni fuego propios de
                            // Minecraft. El daño real se aplica a mano abajo para poder controlarlo
                            // exactamente y evitar que el rayo "vanilla" deje al jugador con i-frames
                            // que después le comían el daño del sonic boom.
                            shooter.getWorld().strikeLightningEffect(victimaBlaze.getLocation());
                            if (victimaBlaze instanceof Player jugadorRayo) {
                                jugadorRayo.setNoDamageTicks(0);
                                jugadorRayo.damage(2.0, shooter); // 1 corazón
                            }
                            if (chance(0.30)) {
                                dispararSonicBoom(shooter, victimaBlaze);
                            }
                        }
                    }
                    default -> {}
                }
            });
        }
    }

    // ================= Fireballs: al impactar =================

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Fireball fireball)) return;
        if (!(fireball.getShooter() instanceof LivingEntity shooter)) return;

        Optional<NetherMobType> tipoOpt = netherMobManager.getTipo(shooter);
        if (tipoOpt.isEmpty()) return;

        Location impacto = fireball.getLocation();

        if (tipoOpt.get() == NetherMobType.SOUL_SAND_GHAST) {
            crearAreaSoulSand(impacto);
        } else if (tipoOpt.get() == NetherMobType.LOBOTOMY_GHAST) {
            // Se teletransporta siempre a donde cae su fireball (antes era 30% de chance).
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (shooter.isValid() && !shooter.isDead()) {
                    shooter.teleport(impacto);
                }
            });
        } else if (tipoOpt.get() == NetherMobType.MAGMALITH) {
            World world = impacto.getWorld();
            if (world != null) {
                // nivel 8, rompe bloques (menos spawners, ver onMagmalithExplode), sin fuego
                world.createExplosion(impacto, 8f, false, true, shooter);
            }
        }
    }

    /** Área en el piso del Soul Sand Ghast: dura 10s, aplica los efectos por 10s al pisarla. */
    private void crearAreaSoulSand(Location centro) {
        World world = centro.getWorld();
        if (world == null) return;

        AreaEffectCloud nube = (AreaEffectCloud) world.spawnEntity(centro, EntityType.AREA_EFFECT_CLOUD);
        nube.setRadius(3.0f);
        nube.setRadiusPerTick(0f);
        nube.setDuration(200); // 10s
        nube.setColor(Color.fromRGB(60, 20, 60));
        nube.setParticle(Particle.SOUL);

        nube.addCustomEffect(new PotionEffect(PotionEffectType.LEVITATION, 200, 1, false, false), true); // Levitación 2, 10s
        nube.addCustomEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 2, false, false), true);   // Lentitud 3, 10s
        nube.addCustomEffect(new PotionEffect(PotionEffectType.POISON, 200, 3, false, false), true);     // Veneno 4, 10s
    }

    // ================= Inmunidades a daño (van antes del switch de golpes) =================

    @EventHandler(ignoreCancelled = true)
    public void onLobotomyGhastFireballDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity victim)) return;
        if (netherMobManager.getTipo(victim).filter(t -> t == NetherMobType.LOBOTOMY_GHAST).isEmpty()) return;
        if (esDanioDeSuFireball(event, victim)) {
            event.setCancelled(true);
        }
    }

    private boolean esDanioDeSuFireball(EntityDamageEvent event, LivingEntity ghast) {
        if (event instanceof EntityDamageByEntityEvent byEntity && byEntity.getDamager() instanceof Fireball fireball
                && netherMobManager.esFireballDelLobotomy(fireball, ghast)) {
            return true;
        }

        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                && cause != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION)
            return false;

        DamageSource source = event.getDamageSource();
        Entity causing = source.getCausingEntity();
        if (causing != null && causing.getUniqueId().equals(ghast.getUniqueId())) return true;

        Entity direct = source.getDirectEntity();
        return direct instanceof Fireball fireball && netherMobManager.esFireballDelLobotomy(fireball, ghast);
    }

    /** Magmalith es inmune a cualquier explosión (además de las suyas propias). */
    @EventHandler(ignoreCancelled = true)
    public void onExplosionDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity victima)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION
                && event.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION) return;

        netherMobManager.getTipo(victima).ifPresent(tipo -> {
            if (tipo == NetherMobType.MAGMALITH) event.setCancelled(true);
        });
    }

    /**
     * La explosión de la fireball del Magmalith rompe bloques normalmente, pero nunca
     * spawners (el "shooter" pasado a createExplosion es el propio Magmalith, así que
     * EntityExplodeEvent.getEntity() lo identifica acá).
     */
    @EventHandler(ignoreCancelled = true)
    public void onMagmalithExplode(EntityExplodeEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entidad)) return;
        if (netherMobManager.getTipo(entidad).filter(t -> t == NetherMobType.MAGMALITH).isEmpty()) return;

        event.blockList().removeIf(block -> block.getType() == Material.SPAWNER
                || block.getType() == Material.TRIAL_SPAWNER
                || block.getType() == Material.VAULT);
    }

    // ================= Blazes: no se atacan ni se apuntan entre sí =================

    /**
     * Un Blaze (Magmalith, Obsidian Blaze o Blaze vanilla) nunca elige a otro Blaze
     * como objetivo: solo debe trackear jugadores. Se cancela el target y, si hay un
     * jugador cerca, se le apunta a él en su lugar en el próximo tick (evita reentrancia
     * del propio evento al llamar setTarget dentro del handler).
     */
    @EventHandler(ignoreCancelled = true)
    public void onBlazeTargetBlaze(org.bukkit.event.entity.EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof Blaze blazeAtacante)) return;
        if (!(event.getTarget() instanceof Blaze)) return;

        event.setCancelled(true);

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!blazeAtacante.isValid() || blazeAtacante.isDead()) return;

            Player masCercano = blazeAtacante.getWorld()
                    .getNearbyEntities(blazeAtacante.getLocation(), 32, 32, 32).stream()
                    .filter(e -> e instanceof Player)
                    .map(e -> (Player) e)
                    .filter(p -> p.getGameMode() != GameMode.CREATIVE && p.getGameMode() != GameMode.SPECTATOR)
                    .min((a, b) -> Double.compare(
                            a.getLocation().distanceSquared(blazeAtacante.getLocation()),
                            b.getLocation().distanceSquared(blazeAtacante.getLocation())))
                    .orElse(null);

            if (masCercano != null) blazeAtacante.setTarget(masCercano);
        });
    }

    /**
     * Por si igual llega a impactar (splash de la explosión, etc.): un Blaze no le hace daño
     * a otro Blaze. Prioridad LOWEST para que corra antes que onEntityDamageByEntity (que usa
     * ignoreCancelled = true) y así no se disparen sus efectos con este daño ya cancelado.
     */
    @EventHandler(priority = org.bukkit.event.EventPriority.LOWEST, ignoreCancelled = true)
    public void onBlazeFriendlyFire(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Blaze)) return;

        Entity causante = event.getDamager();
        if (causante instanceof Fireball fireball && fireball.getShooter() instanceof Entity origenFireball) {
            causante = origenFireball;
        }
        if (causante instanceof Blaze) {
            event.setCancelled(true);
        }
    }

    // ================= Daño entre entidades: acá vive la mayoría de las habilidades =================

    @EventHandler(ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity damagerRaw = event.getDamager();
        Entity victimRaw = event.getEntity();

        // --- Lobotomy Ghast inmune a flechas de arco común (solo Ice Bow le hace daño) ---
        if (damagerRaw instanceof Arrow flechaLobotomy
                && victimRaw instanceof LivingEntity lobotomyGolpeado
                && netherMobManager.getTipo(lobotomyGolpeado).filter(t -> t == NetherMobType.LOBOTOMY_GHAST).isPresent()) {

            boolean esFlechaDeHielo = flechaLobotomy.getPersistentDataContainer()
                    .has(netherMobManager.getIceBowArrowKey(), PersistentDataType.BYTE);

            if (!esFlechaDeHielo) {
                event.setCancelled(true);
                return;
            }
        }

        // --- Obsidian Blaze y Pillager Piglin inmunes a flecha ---
        if (damagerRaw instanceof Arrow && victimRaw instanceof LivingEntity victimaFlecha) {
            Optional<NetherMobType> tipoVictima = netherMobManager.getTipo(victimaFlecha);
            if (tipoVictima.isPresent()
                    && (tipoVictima.get() == NetherMobType.OBSIDIAN_BLAZE || tipoVictima.get() == NetherMobType.PILLAGER_PIGLIN)) {
                event.setCancelled(true);
                return;
            }
        }

        // --- Obsidian Hoglin incendia al golpear ---
        if (damagerRaw instanceof LivingEntity hoglin
                && victimRaw instanceof LivingEntity victimaHoglin
                && netherMobManager.getTipo(hoglin).filter(t -> t == NetherMobType.OBSIDIAN_HOGLIN).isPresent()) {
            victimaHoglin.setFireTicks(100); // 5s
        }

        // --- Hoglin Brute: rompe escudo si el jugador está bloqueando ---
        if (damagerRaw instanceof LivingEntity bruteEscudo
                && victimRaw instanceof Player jugadorBloqueando
                && netherMobManager.getTipo(bruteEscudo).filter(t -> t == NetherMobType.HOGLIN_BRUTE).isPresent()
                && jugadorBloqueando.isBlocking()) {

            jugadorBloqueando.setCooldown(Material.SHIELD, 100); // 5s
            jugadorBloqueando.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 200, 0, false, false)); // 10s
        }

        // --- Hoglin Brute: 10% rayo + levitación + cooldown de perlas ---
        if (damagerRaw instanceof LivingEntity bruteAtaque
                && victimRaw instanceof Player victimaBrute
                && netherMobManager.getTipo(bruteAtaque).filter(t -> t == NetherMobType.HOGLIN_BRUTE).isPresent()
                && chance(0.10)) {

            victimaBrute.getWorld().strikeLightning(victimaBrute.getLocation());
            victimaBrute.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 100, 2, false, false)); // Levitación 3, 5s
            victimaBrute.setCooldown(Material.ENDER_PEARL, 200); // 10s
        }

        // --- Soul Sand Ghast: 5% de teletransportarse a quien le pega con flecha ---
        if (damagerRaw instanceof Arrow flechaGhast
                && victimRaw instanceof LivingEntity ghastGolpeado
                && netherMobManager.getTipo(ghastGolpeado).filter(t -> t == NetherMobType.SOUL_SAND_GHAST).isPresent()
                && flechaGhast.getShooter() instanceof Player tirador
                && chance(0.05)) {

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (ghastGolpeado.isValid() && !ghastGolpeado.isDead()) {
                    ghastGolpeado.teleport(tirador.getLocation());
                }
            });
        }

        // --- Hoglin Brute: 30% de teletransportarse a quien le pega con flecha ---
        if (damagerRaw instanceof Arrow flechaBrute
                && victimRaw instanceof LivingEntity bruteGolpeado
                && netherMobManager.getTipo(bruteGolpeado).filter(t -> t == NetherMobType.HOGLIN_BRUTE).isPresent()
                && flechaBrute.getShooter() instanceof Player tiradorBrute
                && chance(0.30)) {

            Bukkit.getScheduler().runTask(plugin, () -> {
                if (bruteGolpeado.isValid() && !bruteGolpeado.isDead()) {
                    bruteGolpeado.teleport(tiradorBrute.getLocation());
                }
            });
        }

        // --- Wither Skeleton Necromancer: teletransporte al recibir daño de flecha ---
        if (damagerRaw instanceof Arrow flechaWsn && flechaWsn.getShooter() instanceof LivingEntity tiradorWsn
                && victimRaw instanceof LivingEntity wsnGolpeado) {
            netherMobManager.getTipo(wsnGolpeado).ifPresent(tipo -> {
                if (tipo == NetherMobType.WITHER_SKELETON_NECROMANCER) {
                    wsnGolpeado.teleport(tiradorWsn.getLocation());
                }
            });
        }

        // --- Efectos al golpear cuerpo a cuerpo a un jugador (Minotaur, Netherite Brute, Wither Skeletons) ---
        if (!(victimRaw instanceof Player jugador)) return;
        if (!(damagerRaw instanceof LivingEntity atacante)) return;
        Optional<NetherMobType> tipoOpt = netherMobManager.getTipo(atacante);
        if (tipoOpt.isEmpty()) return;

        switch (tipoOpt.get()) {
            case MINOTAUR -> {
                jugador.setFireTicks(100); // 5s
                colocarCobwebTemporal(jugador.getLocation().getBlock());
                jugador.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 3, false, true));
            }
            case NETHERITE_BRUTE -> {
                jugador.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, true));
                jugador.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, 100, 0, false, true));
                registrarGolpeNetheriteBrute(atacante.getUniqueId(), jugador);
            }
            case WITHER_SKELETON_NECROMANCER -> {
                jugador.setCooldown(Material.SHIELD, 200); // 10s
                if (chance(0.20)) {
                    jugador.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 99, false, true)); // "stun"
                    jugador.setCooldown(Material.ENDER_PEARL, 140); // 7s
                }
            }
            case SOUL_WITHER_SKELETON -> {
                jugador.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 200, 3, false, true));
                if (chance(0.10)) {
                    curarPorRobo(atacante);
                }
            }
            default -> {}
        }
    }

    private void curarPorRobo(LivingEntity atacante) {
        var maxHealthAttr = atacante.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHealthAttr == null) return;
        double curacion = Math.min(4.0, maxHealthAttr.getValue() - atacante.getHealth());
        if (curacion > 0) atacante.setHealth(atacante.getHealth() + curacion);
    }

    // --- Netherite Brute: combo de 3 golpes en 10s -> lightning + instant damage 3 + levitation 4 ---
    private void registrarGolpeNetheriteBrute(UUID atacanteId, Player victima) {
        String clave = atacanteId + ":" + victima.getUniqueId();
        long ahora = System.currentTimeMillis();
        List<Long> golpes = golpesNetheriteBrute.computeIfAbsent(clave, k -> new java.util.ArrayList<>());
        golpes.removeIf(t -> ahora - t > 10_000L);
        golpes.add(ahora);

        if (golpes.size() >= 3) {
            golpesNetheriteBrute.remove(clave);
            victima.getWorld().strikeLightningEffect(victima.getLocation()); // visual, sin daño de rayo real
            // El golpe de espada que disparó este combo (el 3ro) le acaba de dar i-frames
            // a la víctima; sin este reset el Instant Damage se aplica en medio de esa
            // invulnerabilidad y Minecraft lo anula (o lo reduce casi a nada).
            victima.setNoDamageTicks(0);
            victima.addPotionEffect(new PotionEffect(PotionEffectType.INSTANT_DAMAGE, 1, 2, false, true));
            victima.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, 100, 3, false, true));
        }
    }

    private void colocarCobwebTemporal(org.bukkit.block.Block bloque) {
        if (bloque.getType() != Material.AIR) return;
        bloque.setType(Material.COBWEB);
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (bloque.getType() == Material.COBWEB) bloque.setType(Material.AIR);
        }, 100L); // revierte a los 5s
    }

    // ================= Pillager Piglin: disparo manual =================

    /** Llamado por la tarea repetitiva que arranca NetherMobManager al spawnear un Pillager Piglin. */
    static void dispararPillager(LivingEntity piglin) {
        Player objetivo = piglin.getWorld().getNearbyEntities(piglin.getLocation(), RANGO_PILLAGER, RANGO_PILLAGER, RANGO_PILLAGER)
                .stream()
                .filter(e -> e instanceof Player)
                .map(e -> (Player) e)
                .filter(p -> p.getGameMode() != GameMode.SPECTATOR && p.getGameMode() != GameMode.CREATIVE)
                .filter(piglin::hasLineOfSight)
                .min((a, b) -> Double.compare(a.getLocation().distanceSquared(piglin.getLocation()),
                        b.getLocation().distanceSquared(piglin.getLocation())))
                .orElse(null);
        if (objetivo == null) return;

        // 5%: rayo con explosión nivel 3 en vez de flechas.
        if (chance(0.05)) {
            Location punto = objetivo.getLocation();
            piglin.getWorld().strikeLightningEffect(punto);
            piglin.getWorld().createExplosion(punto, 3f, false, false, piglin); // sin romper bloques ni fuego
            return;
        }

        dispararFlecha(piglin, objetivo, 0);
        dispararFlecha(piglin, objetivo, -6); // Multishot 2: dos flechas extra desviadas
        dispararFlecha(piglin, objetivo, 6);
    }

    private static void dispararFlecha(LivingEntity piglin, Player objetivo, double desvioGrados) {
        Location origen = piglin.getEyeLocation();
        Vector direccion = objetivo.getEyeLocation().subtract(origen).toVector().normalize();
        if (desvioGrados != 0) direccion = direccion.rotateAroundY(Math.toRadians(desvioGrados));

        Arrow flecha = piglin.getWorld().spawnArrow(origen, direccion, 3.0f, 0f);
        flecha.setShooter(piglin);
        flecha.setPierceLevel(5);
        flecha.setDamage(flecha.getDamage() + 6.0); // aprox. de "power 15"
    }

    // ================= Utilidades =================

    private void dispararSonicBoom(LivingEntity origen, LivingEntity objetivo) {
        World world = objetivo.getWorld();
        world.playSound(objetivo.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.HOSTILE, 3f, 1f);
        world.spawnParticle(Particle.SONIC_BOOM, objetivo.getLocation(), 1);
        if (objetivo instanceof Player jugador) {
            // El rayo de arriba ya golpeó a "jugador" en el mismo tick, dejándolo con
            // i-frames (invulnerabilidad por daño reciente). Sin este reset, Minecraft
            // vanilla solo aplicaría la diferencia contra el daño del rayo (o nada si
            // la armadura absorbe el resto), por eso el sonic boom no bajaba vida.
            jugador.setNoDamageTicks(0);
            jugador.damage(12.0, origen); // 6 corazones
        }
    }

    private static boolean chance(double probabilidad) {
        return ThreadLocalRandom.current().nextDouble() < probabilidad;
    }
}