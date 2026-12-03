package io.github.zniuu.chamoydeath.boss;

import io.github.zniuu.chamoydeath.teams.PlayerTeam;
import io.github.zniuu.chamoydeath.teams.TeamManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Warden;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Sistema de "boss fight" del WarSONIOn vía /cd wardenboss:
 * <p>
 * 1. Alguien invoca la pelea: se le reparte una cabeza a cada miembro online de su team
 *    (menos a sí mismo, que ya queda anotado) y hay 60s para unirse con click derecho.
 *    Durante esa espera, todos los anotados ven en la actionbar cuánto tiempo falta.
 * 2. Pasados los 60s, se cierra el join y se teletransporta a todos los anotados a la
 *    dimensión asignada para esa fight con /dimension teleport (comando externo).
 * 3. Ahí arranca una cuenta regresiva de 30s en la actionbar de cada uno; al llegar a 0
 *    se invoca al WarSONIOn en esa misma dimensión y coordenadas.
 * 4. Al morir el boss: quien inició la fight entra en cooldown de 30 minutos, se avisa
 *    en el chat global y 30s después (con actionbar de cuenta regresiva) se teletransporta
 *    a todos los anotados de vuelta al overworld (0, 100, 0).
 * <p>
 * Hay 3 dimensiones/arenas independientes, así que pueden convivir hasta 3 boss fights
 * al mismo tiempo (una por dimensión). La bossbar de cada WarSONion solo se le muestra a
 * los jugadores que están en su misma dimensión (ver BossManager) para no mezclar fights.
 */
public class WardenBossFightManager implements Listener {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();

    /** Una arena = una dimensión de boss fight con sus coordenadas de invocación. */
    private enum Arena {
        BOSSWARDEN_1("cdim-bosswarden", "minecraft:cdim-bosswarden", 218.5, 264, 110.5),
        BOSSWARDEN_2("cdim-wardenboss2", "minecraft:cdim-wardenboss2", 170, 203, 101),
        BOSSWARDEN_3("cdim-wardenboss3", "minecraft:cdim-wardenboss3", 170, 126, 101);

        /** Nombre del mundo de Bukkit (para Bukkit.getWorld, ubicar jugadores, etc). */
        final String mundo;
        /** ID namespaced de la dimensión (para /execute in ... run teleport). */
        final String dimensionId;
        final double x;
        final double y;
        final double z;

        Arena(String mundo, String dimensionId, double x, double y, double z) {
            this.mundo = mundo;
            this.dimensionId = dimensionId;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        /** Comando para teletransportar a un jugador a esta arena cruzando de dimensión. */
        String comandoTeleport(String nombreJugador) {
            return "execute in " + dimensionId + " run teleport " + nombreJugador + " "
                    + (int) x + " " + (int) y + " " + (int) z;
        }
    }

    private static final int SEGUNDOS_JOIN = 60;
    private static final int SEGUNDOS_PRE_FIGHT = 30;
    private static final int SEGUNDOS_REGRESO = 30;
    private static final int COOLDOWN_MINUTOS = 30;

    private final JavaPlugin plugin;
    private final BossManager bossManager;
    private final TeamManager teamManager;
    private final NamespacedKey keySesionCabeza;

    private final Map<UUID, Long> cooldownFin = new HashMap<>();
    private File archivoCooldowns;

    /** Fights activas en este momento (como máximo una por Arena, es decir, hasta 3). */
    private final List<Fight> fights = new ArrayList<>();

    public WardenBossFightManager(JavaPlugin plugin, BossManager bossManager, TeamManager teamManager) {
        this.plugin = plugin;
        this.bossManager = bossManager;
        this.teamManager = teamManager;
        this.keySesionCabeza = new NamespacedKey(plugin, "wardenboss_fight_session");
    }

    private static class Fight {
        final UUID id = UUID.randomUUID();
        final UUID iniciador;
        final Arena arena;
        final Set<UUID> participantes = new LinkedHashSet<>();
        boolean joinAbierto = true;
        UUID wardenUuid;

        Fight(UUID iniciador, Arena arena) {
            this.iniciador = iniciador;
            this.arena = arena;
            participantes.add(iniciador);
        }
    }

    public boolean hayFightActiva() {
        return !fights.isEmpty();
    }

    public boolean enCooldown(UUID uuid) {
        Long fin = cooldownFin.get(uuid);
        return fin != null && fin > System.currentTimeMillis();
    }

    public long minutosCooldownRestantes(UUID uuid) {
        Long fin = cooldownFin.get(uuid);
        if (fin == null) return 0;
        long restanteMs = fin - System.currentTimeMillis();
        return restanteMs <= 0 ? 0 : (long) Math.ceil(restanteMs / 60000.0);
    }

    private boolean jugadorEnFightActiva(UUID uuid) {
        return fights.stream().anyMatch(f -> f.participantes.contains(uuid));
    }

    private Optional<Arena> arenaLibre() {
        Set<Arena> ocupadas = new HashSet<>();
        for (Fight fight : fights) ocupadas.add(fight.arena);
        for (Arena arena : Arena.values()) {
            if (!ocupadas.contains(arena)) return Optional.of(arena);
        }
        return Optional.empty();
    }

    /** Punto de entrada desde /cd wardenboss. */
    public void iniciarFight(Player iniciador) {
        if (jugadorEnFightActiva(iniciador.getUniqueId())) {
            iniciador.sendMessage(Component.text("Ya estás participando en una boss fight.", NamedTextColor.RED));
            return;
        }

        if (enCooldown(iniciador.getUniqueId())) {
            iniciador.sendMessage(Component.text(
                    "Tenés que esperar " + minutosCooldownRestantes(iniciador.getUniqueId()) + " minuto(s) para iniciar otra boss fight.",
                    NamedTextColor.RED));
            return;
        }

        Optional<Arena> arenaOpt = arenaLibre();
        if (arenaOpt.isEmpty()) {
            iniciador.sendMessage(Component.text(
                    "Ya hay " + Arena.values().length + " boss fights en curso a la vez (el máximo). Esperá a que termine alguna.",
                    NamedTextColor.RED));
            return;
        }

        Fight fight = new Fight(iniciador.getUniqueId(), arenaOpt.get());
        fights.add(fight);

        iniciador.sendMessage(Component.text(
                "Invocaste la boss fight del " + BossManager.BOSS_NAME + ". Tenés " + SEGUNDOS_JOIN + "s para que tu team se una.",
                NamedTextColor.DARK_AQUA));

        Optional<PlayerTeam> teamOpt = teamManager.getPlayerTeam(iniciador.getUniqueId());
        if (teamOpt.isPresent()) {
            PlayerTeam team = teamOpt.get();
            for (UUID uuid : team.getMembers()) {
                if (uuid.equals(iniciador.getUniqueId())) continue;
                Player miembro = Bukkit.getPlayer(uuid);
                if (miembro == null || !miembro.isOnline()) continue;
                if (jugadorEnFightActiva(uuid)) continue;

                entregarCabeza(miembro, fight.id);
                miembro.sendMessage(Component.text(
                        iniciador.getName() + " invocó al " + BossManager.BOSS_NAME + ". Click derecho a la cabeza para unirte (" + SEGUNDOS_JOIN + "s).",
                        NamedTextColor.DARK_AQUA));
            }
        } else {
            iniciador.sendMessage(Component.text(
                    "No estás en ningún team, solo vos podrás participar en esta boss fight.", NamedTextColor.GRAY));
        }

        iniciarCuentaRegresivaJoin(fight);
    }

    private void entregarCabeza(Player jugador, UUID sesionId) {
        ItemStack cabeza = new ItemStack(Material.WITHER_SKELETON_SKULL);
        ItemMeta meta = cabeza.getItemMeta();
        meta.displayName(LEGACY.deserialize("&x&0&0&2&0&4&0Cabeza del " + BossManager.BOSS_NAME)
                .decoration(TextDecoration.ITALIC, false));
        meta.lore(List.of(
                Component.text("Click derecho para unirte a la boss fight.", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));
        meta.getPersistentDataContainer().set(keySesionCabeza, PersistentDataType.STRING, sesionId.toString());
        cabeza.setItemMeta(meta);

        Map<Integer, ItemStack> sobrante = jugador.getInventory().addItem(cabeza);
        sobrante.values().forEach(restante -> jugador.getWorld().dropItemNaturally(jugador.getLocation(), restante));
    }

    @EventHandler
    public void onClickCabeza(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.WITHER_SKELETON_SKULL) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;
        String sesionStr = meta.getPersistentDataContainer().get(keySesionCabeza, PersistentDataType.STRING);
        if (sesionStr == null) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        Fight fight = fights.stream().filter(f -> f.id.toString().equals(sesionStr)).findFirst().orElse(null);
        if (fight == null || !fight.joinAbierto) {
            player.sendMessage(Component.text("Esta boss fight ya no está disponible.", NamedTextColor.RED));
            item.setAmount(item.getAmount() - 1);
            return;
        }

        if (jugadorEnFightActiva(player.getUniqueId())) {
            player.sendMessage(Component.text("Ya estás participando en otra boss fight.", NamedTextColor.RED));
            item.setAmount(item.getAmount() - 1);
            return;
        }

        Optional<PlayerTeam> teamIniciador = teamManager.getPlayerTeam(fight.iniciador);
        Optional<PlayerTeam> teamJugador = teamManager.getPlayerTeam(player.getUniqueId());
        boolean mismoTeam = teamIniciador.isPresent() && teamJugador.isPresent() && teamIniciador.get() == teamJugador.get();

        if (!mismoTeam) {
            player.sendMessage(Component.text("Solo el team de quien invocó la boss fight puede unirse.", NamedTextColor.RED));
            return;
        }

        item.setAmount(item.getAmount() - 1);

        if (fight.participantes.add(player.getUniqueId())) {
            player.sendMessage(Component.text("Te uniste a la boss fight del " + BossManager.BOSS_NAME + ".", NamedTextColor.DARK_AQUA));

            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), fight.arena.comandoTeleport(player.getName()));

            Component avisoUnion = Component.text(
                    player.getName() + " se unió a la boss fight del " + BossManager.BOSS_NAME + ".", NamedTextColor.DARK_AQUA);
            teamJugador.ifPresent(team -> {
                for (UUID uuid : team.getMembers()) {
                    if (uuid.equals(player.getUniqueId())) continue;
                    Player miembro = Bukkit.getPlayer(uuid);
                    if (miembro != null && miembro.isOnline()) {
                        miembro.sendMessage(avisoUnion);
                    }
                }
            });
        } else {
            player.sendMessage(Component.text("Ya estabas anotado en la boss fight.", NamedTextColor.GRAY));
        }
    }

    /** Cuenta regresiva de los 60s de join, mostrada en la actionbar de todos los anotados hasta el momento. */
    private void iniciarCuentaRegresivaJoin(Fight fight) {
        new BukkitRunnable() {
            int restante = SEGUNDOS_JOIN;

            @Override
            public void run() {
                if (!fights.contains(fight)) {
                    // La fight fue detenida a mano (ej: /staff boss stopfights) antes de que termine el join.
                    this.cancel();
                    return;
                }

                if (restante <= 0) {
                    cerrarJoinYTeleportar(fight);
                    this.cancel();
                    return;
                }

                for (UUID uuid : fight.participantes) {
                    Player jugador = Bukkit.getPlayer(uuid);
                    if (jugador != null && jugador.isOnline()) {
                        jugador.sendActionBar(Component.text(
                                "Tiempo para unirse a la boss fight: " + restante + "s", NamedTextColor.AQUA));
                    }
                }

                restante--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void cerrarJoinYTeleportar(Fight fight) {
        if (!fights.contains(fight)) return;

        fight.joinAbierto = false;

        limpiarCabezasSobrantes(fight.id);

        for (UUID uuid : fight.participantes) {
            Player jugador = Bukkit.getPlayer(uuid);
            if (jugador == null || !jugador.isOnline()) continue;

            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), fight.arena.comandoTeleport(jugador.getName()));
        }

        iniciarCuentaRegresivaPrePelea(fight);
    }

    /** Saca del inventario de todo el server cualquier cabeza sin usar de esta sesión, para que no quede "viva" después del join. */
    private void limpiarCabezasSobrantes(UUID sesionId) {
        for (Player online : Bukkit.getOnlinePlayers()) {
            ItemStack[] contenido = online.getInventory().getContents();
            for (int i = 0; i < contenido.length; i++) {
                ItemStack item = contenido[i];
                if (item == null || item.getType() != Material.WITHER_SKELETON_SKULL) continue;

                ItemMeta meta = item.getItemMeta();
                if (meta == null) continue;

                String sesionStr = meta.getPersistentDataContainer().get(keySesionCabeza, PersistentDataType.STRING);
                if (sesionId.toString().equals(sesionStr)) {
                    online.getInventory().setItem(i, null);
                }
            }
        }
    }

    private void iniciarCuentaRegresivaPrePelea(Fight fight) {
        new BukkitRunnable() {
            int restante = SEGUNDOS_PRE_FIGHT;

            @Override
            public void run() {
                if (!fights.contains(fight)) {
                    this.cancel();
                    return;
                }

                if (restante <= 0) {
                    spawnBossParaFight(fight);
                    this.cancel();
                    return;
                }

                for (UUID uuid : fight.participantes) {
                    Player jugador = Bukkit.getPlayer(uuid);
                    if (jugador != null && jugador.isOnline()) {
                        jugador.sendActionBar(Component.text("La boss fight comienza en: " + restante + "s", NamedTextColor.AQUA));
                    }
                }

                restante--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void spawnBossParaFight(Fight fight) {
        World mundo = Bukkit.getWorld(fight.arena.mundo);
        if (mundo == null) {
            Bukkit.getLogger().severe("[ChamoyDeath] No se encontró el mundo '" + fight.arena.mundo + "' para invocar al " + BossManager.BOSS_NAME + ".");
            avisarError(fight, "No se pudo invocar al boss: el mundo de la pelea no existe.");
            fights.remove(fight);
            return;
        }

        Location loc = new Location(mundo, fight.arena.x, fight.arena.y, fight.arena.z);
        Warden warden = bossManager.spawnWarden(loc);

        if (warden == null) {
            avisarError(fight, "No se pudo invocar al boss (ya había uno activo en esta dimensión).");
            fights.remove(fight);
        } else {
            fight.wardenUuid = warden.getUniqueId();
        }
        // Si warden != null, la fight sigue en 'fights' y se libera en onWardenBossDeath cuando muera
        // (o antes, si un staff la detiene a mano).
    }

    private void avisarError(Fight fight, String mensaje) {
        for (UUID uuid : fight.participantes) {
            Player jugador = Bukkit.getPlayer(uuid);
            if (jugador != null) {
                jugador.sendMessage(Component.text(mensaje, NamedTextColor.RED));
            }
        }
    }

    @EventHandler
    public void onWardenBossDeath(EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Warden warden) || !bossManager.isBoss(warden)) return;

        Fight fight = fights.stream().filter(f -> warden.getUniqueId().equals(f.wardenUuid)).findFirst().orElse(null);
        if (fight == null) return;

        fights.remove(fight);
        cooldownFin.put(fight.iniciador, System.currentTimeMillis() + COOLDOWN_MINUTOS * 60_000L);
        guardarCooldowns();

        Component mensaje = LEGACY.deserialize("&x&F&6&5&B&5&B[ᴄʜᴀᴍᴏʏɢᴏᴅ] ᴅᴇᴠᴏʟᴠɪᴇɴᴅᴏʟᴏѕ ᴀʟ ѕᴘᴀᴡɴ ᴇɴ: 30 ѕᴇɢᴜɴᴅᴏѕ")
                .decoration(TextDecoration.ITALIC, false);
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(mensaje);
        }

        iniciarCuentaRegresivaRegreso(fight);
    }

    /** Cuenta regresiva de los 30s de regreso al spawn, mostrada en la actionbar de los participantes. */
    private void iniciarCuentaRegresivaRegreso(Fight fight) {
        new BukkitRunnable() {
            int restante = SEGUNDOS_REGRESO;

            @Override
            public void run() {
                if (restante <= 0) {
                    World overworld = Bukkit.getWorlds().stream()
                            .filter(w -> w.getEnvironment() == World.Environment.NORMAL)
                            .findFirst()
                            .orElse(Bukkit.getWorlds().get(0));

                    Location destino = new Location(overworld, 0.5, 100, 0.5);

                    for (UUID uuid : fight.participantes) {
                        Player jugador = Bukkit.getPlayer(uuid);
                        if (jugador != null && jugador.isOnline()) {
                            jugador.teleport(destino);
                        }
                    }
                    this.cancel();
                    return;
                }

                for (UUID uuid : fight.participantes) {
                    Player jugador = Bukkit.getPlayer(uuid);
                    if (jugador != null && jugador.isOnline()) {
                        jugador.sendActionBar(Component.text("Volviendo al spawn en: " + restante + "s", NamedTextColor.AQUA));
                    }
                }

                restante--;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // ---------------------------------------------------------------------
    // Herramientas para /staff
    // ---------------------------------------------------------------------

    /** Le quita el cooldown de boss fight a un jugador. */
    public void quitarCooldown(UUID uuid) {
        cooldownFin.remove(uuid);
        guardarCooldowns();
    }

    /** Cantidad de boss fights activas en este momento (0 a 3). */
    public int cantidadFightsActivas() {
        return fights.size();
    }

    /**
     * Detiene a la fuerza todas las boss fights activas (por si queda alguna trabada por un bug):
     * elimina al/los WarSONion invocados, limpia cabezas pendientes y libera a los participantes
     * sin aplicarles cooldown. Devuelve la cantidad de fights detenidas.
     */
    public int detenerTodasLasFights() {
        List<Fight> aDetener = new ArrayList<>(fights);
        for (Fight fight : aDetener) {
            detenerFight(fight);
        }
        return aDetener.size();
    }

    private void detenerFight(Fight fight) {
        fight.joinAbierto = false;
        fights.remove(fight);

        if (fight.wardenUuid != null) {
            Entity entidad = Bukkit.getEntity(fight.wardenUuid);
            if (entidad instanceof Warden warden) {
                BossManager.BossData data = bossManager.getData(warden.getUniqueId());
                if (data != null) {
                    bossManager.limpiar(data);
                }
                if (warden.isValid()) {
                    warden.remove();
                }
            }
        }

        limpiarCabezasSobrantes(fight.id);

        for (UUID uuid : fight.participantes) {
            Player jugador = Bukkit.getPlayer(uuid);
            if (jugador != null && jugador.isOnline()) {
                jugador.sendMessage(Component.text(
                        "Un staff detuvo la boss fight en la que estabas (posible bug).", NamedTextColor.RED));
            }
        }
    }

    // ---------------------------------------------------------------------
    // Persistencia de cooldowns (sobreviven relogs y reinicios del server)
    // ---------------------------------------------------------------------

    /** Carga los cooldowns guardados. Llamar una vez en onEnable, antes de que algún jugador use /cd wardenboss. */
    public void load(File file) {
        this.archivoCooldowns = file;
        cooldownFin.clear();
        if (!file.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        if (!config.isConfigurationSection("cooldowns")) return;

        for (String uuidStr : config.getConfigurationSection("cooldowns").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                long fin = config.getLong("cooldowns." + uuidStr);
                cooldownFin.put(uuid, fin);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    /** Guarda los cooldowns en disco. Se llama sola cada vez que un cooldown cambia, y conviene llamarla también en onDisable. */
    public void save(File file) {
        FileConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, Long> entry : cooldownFin.entrySet()) {
            config.set("cooldowns." + entry.getKey(), entry.getValue());
        }
        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void guardarCooldowns() {
        if (archivoCooldowns != null) {
            save(archivoCooldowns);
        }
    }
}
