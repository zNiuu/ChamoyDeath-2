package io.github.zniuu.chamoydeath.listeners;

import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.items.GiveItem;
import io.github.zniuu.chamoydeath.items.GiveItemsRegistry;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Items agregados en el Day 4: Coconut, Fyrite Shield y Fairy Pickaxe (2 variantes).
 */
public class ExtraItemsListener implements Listener {

    private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    // ---- ids (customModelData del resource pack) ----
    private static final String ID_COCONUT = "coconut";
    private static final String ID_FYRITE_SHIELD = "fyrite_shield";
    private static final String ID_FAIRY_FORTUNE = "fairy_pickaxe_mk2";
    private static final String ID_FAIRY_SILK = "fairy_pickaxe_mk3";

    // ---- balance ----
    private static final int COCONUT_DURACION_SEGUNDOS = 7;
    private static final int COCONUT_COOLDOWN_SEGUNDOS = 1;
    private static final int FYRITE_FUEGO_SEGUNDOS = 5;
    private static final int FYRITE_FUEGO_BLOQUEANDO_SEGUNDOS = 8;
    private static final int FAIRY_SWAP_COOLDOWN_SEGUNDOS = 5;

    private final JavaPlugin plugin;

    /** Momento (millis) en el que se acaba la inmunidad del Coconut para cada jugador. */
    private final Map<UUID, Long> luckHasta = new HashMap<>();
    /** Momento (millis) en el que el jugador puede volver a usar un Coconut. */
    private final Map<UUID, Long> coconutCooldown = new HashMap<>();
    /** Momento (millis) en el que el jugador puede volver a alternar la Fairy Pickaxe. */
    private final Map<UUID, Long> fairyCooldown = new HashMap<>();

    public ExtraItemsListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    // ==================================================================
    //                            COCONUT
    // ==================================================================

    @EventHandler
    public void onCoconutUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.TURTLE_SCUTE) return;
        if (!ID_COCONUT.equals(obtenerCustomModelData(item))) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long ahora = System.currentTimeMillis();

        Long finCooldown = coconutCooldown.get(uuid);
        if (finCooldown != null && finCooldown > ahora) {
            return;
        }
        coconutCooldown.put(uuid, ahora + COCONUT_COOLDOWN_SEGUNDOS * 1000L);
        // Cooldown visual (barrido gris sobre el item).
        player.setCooldown(Material.TURTLE_SCUTE, COCONUT_COOLDOWN_SEGUNDOS * 20);

        // El tiempo se SUMA al que quedaba, no se reinicia.
        long restanteMs = Math.max(0L, luckHasta.getOrDefault(uuid, 0L) - ahora);
        long totalMs = restanteMs + COCONUT_DURACION_SEGUNDOS * 1000L;
        luckHasta.put(uuid, ahora + totalMs);

        int totalTicks = (int) (totalMs / 50L);
        player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, totalTicks, 0, false, true, true));

        item.setAmount(item.getAmount() - 1);

        // Equivalente a: /playsound minecraft:item.totem.use master @s ~ ~ ~ 100 1.3
        player.playSound(player.getLocation(), "minecraft:item.totem.use", SoundCategory.MASTER, 100f, 1.3f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 25, 0.5, 0.8, 0.5, 0.05);

        Component anuncio = construirMensajeCoconut(player);
        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(anuncio);
        }
    }

    /** Arma el mensaje de chat que se anuncia a todo el server cuando alguien usa un Coconut. */
    private Component construirMensajeCoconut(Player player) {
        String nombreCoconut = GiveItemsRegistry.getById(ID_COCONUT)
                .map(GiveItem::getRawDisplayName)
                .orElse("&fCoconut");

        String texto = "&x&F&F&F&F&F&F[&x&F&F&D&9&6&6ᴄʜᴀᴍᴏʏᴅᴇᴀᴛʜ&x&F&F&F&F&F&F] "
                + "&7ᴇʟ ᴊᴜɢᴀᴅᴏʀ &e" + player.getName() + " &7ʜᴀ ᴜsᴀᴅᴏ ᴜɴ "
                + nombreCoconut;

        return LEGACY_AMPERSAND.deserialize(texto).decoration(TextDecoration.ITALIC, false);
    }

    /**
     * Mientras el Coconut este activo el jugador no recibe NINGUN tipo de dano
     * (mobs, jugadores, caida, lava, void, hambre, etc).
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onDamageConLuck(EntityDamageEvent event) {
        if (event.isCancelled()) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (!tieneLuckActivo(player)) return;

        event.setCancelled(true);
        player.setFireTicks(0);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 6, 0.4, 0.6, 0.4, 0.02);
    }

    private boolean tieneLuckActivo(Player player) {
        Long hasta = luckHasta.get(player.getUniqueId());
        if (hasta == null) return false;
        if (hasta <= System.currentTimeMillis()) {
            luckHasta.remove(player.getUniqueId());
            return false;
        }
        return true;
    }

    // ==================================================================
    //                         FYRITE SHIELD
    // ==================================================================

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFyriteShieldHit(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        LivingEntity atacante = resolverAtacante(event.getDamager());
        if (atacante == null || atacante.getUniqueId().equals(player.getUniqueId())) return;

        if (!tieneFyriteEnMano(player)) return;

        int segundos = player.isBlocking() ? FYRITE_FUEGO_BLOQUEANDO_SEGUNDOS : FYRITE_FUEGO_SEGUNDOS;
        int ticks = segundos * 20;
        if (atacante.getFireTicks() < ticks) {
            atacante.setFireTicks(ticks);
        }

        atacante.getWorld().spawnParticle(Particle.FLAME, atacante.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.02);
        atacante.getWorld().playSound(atacante.getLocation(), "minecraft:item.firecharge.use", SoundCategory.PLAYERS, 0.8f, 1.2f);
    }

    /** Devuelve el atacante real: si el dano vino de una flecha/proyectil, devuelve quien la disparo. */
    private LivingEntity resolverAtacante(Entity damager) {
        if (damager instanceof Projectile proyectil) {
            ProjectileSource shooter = proyectil.getShooter();
            return shooter instanceof LivingEntity vivo ? vivo : null;
        }
        return damager instanceof LivingEntity vivo ? vivo : null;
    }

    private boolean tieneFyriteEnMano(Player player) {
        return esFyriteShield(player.getInventory().getItemInMainHand())
                || esFyriteShield(player.getInventory().getItemInOffHand());
    }

    private boolean esFyriteShield(ItemStack item) {
        if (item == null || item.getType() != Material.SHIELD) return false;
        return ID_FYRITE_SHIELD.equals(obtenerCustomModelData(item));
    }

    // ==================================================================
    //                         FAIRY PICKAXE
    // ==================================================================

    @EventHandler
    public void onFairyPickaxeSwap(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.NETHERITE_PICKAXE) return;

        String actual = obtenerCustomModelData(item);
        String destino;
        if (ID_FAIRY_FORTUNE.equals(actual)) {
            destino = ID_FAIRY_SILK;
        } else if (ID_FAIRY_SILK.equals(actual)) {
            destino = ID_FAIRY_FORTUNE;
        } else {
            return;
        }

        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long ahora = System.currentTimeMillis();
        Long finCooldown = fairyCooldown.get(uuid);
        if (finCooldown != null && finCooldown > ahora) {
            long restantes = (long) Math.ceil((finCooldown - ahora) / 1000.0);
            player.sendActionBar(Component.text("Fairy Pickaxe en cooldown: " + restantes + "s", NamedTextColor.LIGHT_PURPLE));
            return;
        }
        fairyCooldown.put(uuid, ahora + FAIRY_SWAP_COOLDOWN_SEGUNDOS * 1000L);
        // Cooldown visual (barrido gris sobre el item). No afecta el picar bloques.
        player.setCooldown(Material.NETHERITE_PICKAXE, FAIRY_SWAP_COOLDOWN_SEGUNDOS * 20);

        GiveItemsRegistry.getById(destino).ifPresent(giveItem -> {
            ItemStack nuevo = GiveGUI.construirItem(giveItem);
            nuevo.setAmount(item.getAmount());
            player.getInventory().setItemInMainHand(nuevo);

            boolean esSilk = ID_FAIRY_SILK.equals(destino);
            player.sendActionBar(Component.text(
                    esSilk ? "Fairy Pickaxe: Silk Touch" : "Fairy Pickaxe: Fortune",
                    esSilk ? NamedTextColor.LIGHT_PURPLE : NamedTextColor.GREEN));
            player.getWorld().playSound(player.getLocation(), "minecraft:block.amethyst_block.chime", SoundCategory.PLAYERS, 1f, esSilk ? 0.9f : 1.4f);
            player.getWorld().spawnParticle(Particle.END_ROD, player.getLocation().add(0, 1, 0), 20, 0.35, 0.5, 0.35, 0.02);
        });
    }

    // ==================================================================
    //                            UTILIDAD
    // ==================================================================

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        luckHasta.remove(uuid);
        coconutCooldown.remove(uuid);
        fairyCooldown.remove(uuid);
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
