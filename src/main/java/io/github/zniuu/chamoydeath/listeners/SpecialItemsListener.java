package io.github.zniuu.chamoydeath.listeners;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SpecialItemsListener implements Listener {

    private static final Component MENSAJE_YA_USADO =
            LegacyComponentSerializer.legacySection().deserialize(
                    "§x§C§9§E§4§D§E[ChamoyGod]: No puedes volver a usar este item sagrado.");

    private static final String ID_WATER_GODS_SWORD = "watergodsword";
    private static final int DASH_DISTANCIA_BLOQUES = 8;
    private static final int DASH_COOLDOWN_SEGUNDOS = 8;

    private final JavaPlugin plugin;
    private final NamespacedKey keyGoldenHeartUsado;
    private final NamespacedKey keyGoldenHeartBonus;
    private final Map<UUID, Long> dashCooldowns = new HashMap<>();

    public SpecialItemsListener(JavaPlugin plugin) {
        this.plugin = plugin;
        this.keyGoldenHeartUsado = new NamespacedKey(plugin, "golden_heart_used");
        this.keyGoldenHeartBonus = new NamespacedKey(plugin, "golden_heart_bonus");
    }

    // ================== WATER GOD'S SWORD (DASH) ==================

    @EventHandler
    public void onDash(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.NETHERITE_SWORD) return;
        if (!ID_WATER_GODS_SWORD.equals(obtenerCustomModelData(item))) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long ahora = System.currentTimeMillis();
        Long finCooldown = dashCooldowns.get(uuid);

        if (finCooldown != null && finCooldown > ahora) {
            long segundosRestantes = (long) Math.ceil((finCooldown - ahora) / 1000.0);
            player.sendActionBar(Component.text("Water God's Sword en cooldown: " + segundosRestantes + "s", NamedTextColor.AQUA));
            return;
        }

        dashCooldowns.put(uuid, ahora + DASH_COOLDOWN_SEGUNDOS * 1000L);
        player.setCooldown(Material.NETHERITE_SWORD, DASH_COOLDOWN_SEGUNDOS * 20);

        Vector direccion = player.getLocation().getDirection().normalize();
        player.setVelocity(direccion.multiply(DASH_DISTANCIA_BLOQUES / 5.0));

        Location loc = player.getLocation();
        player.getWorld().spawnParticle(Particle.SPLASH, loc, 40, 0.4, 0.4, 0.4, 0.1);
        player.getWorld().spawnParticle(Particle.BUBBLE_POP, loc, 25, 0.4, 0.4, 0.4, 0.05);
        player.getWorld().playSound(loc, "minecraft:entity.dolphin.jump", SoundCategory.PLAYERS, 1f, 1f);
        player.getWorld().playSound(loc, "minecraft:entity.fishing_bobber.splash", SoundCategory.PLAYERS, 1f, 0.8f);

        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 8) {
                    this.cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.SPLASH, player.getLocation(), 10, 0.3, 0.3, 0.3, 0.05);
                ticks++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    // ================== SCULK APPLE ==================

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item.getType() != Material.ENCHANTED_GOLDEN_APPLE) return;
        if (!"sculk_apple".equals(obtenerCustomModelData(item))) return;

        Player player = event.getPlayer();

        // 1 tick después de que el juego aplique sus efectos base de la manzana dorada encantada,
        // aplicamos los nuestros para que no queden pisados por los vanilla.
        Bukkit.getScheduler().runTask(plugin, () -> {
            player.removePotionEffect(PotionEffectType.DARKNESS);

            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 10 * 20, 0, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 5 * 20, 1, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 5 * 20, 3, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 20, 3, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 30 * 20, 1, false, true, true));
            player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 3 * 60 * 20, 0, false, true, true));

            player.playSound(player.getLocation(), "minecraft:entity.warden.heartbeat", SoundCategory.PLAYERS, 1f, 1.4f);
        });
    }

    // ================== GOLDEN HEART ==================

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null) return;
        if (item.getType() != Material.TURTLE_SCUTE) return;

        String cmd = obtenerCustomModelData(item);
        if (!"golden_heart".equals(cmd)) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        if (player.getPersistentDataContainer().has(keyGoldenHeartUsado, PersistentDataType.BYTE)) {
            player.sendMessage(MENSAJE_YA_USADO);
            return;
        }

        player.getPersistentDataContainer().set(keyGoldenHeartUsado, PersistentDataType.BYTE, (byte) 1);

        AttributeInstance maxHealth = player.getAttribute(Attribute.MAX_HEALTH);
        if (maxHealth != null) {
            double bonus = 8.0; // +4 corazones
            maxHealth.addModifier(new AttributeModifier(keyGoldenHeartBonus, bonus, AttributeModifier.Operation.ADD_NUMBER));
            player.setHealth(Math.min(maxHealth.getValue(), player.getHealth() + bonus));
        }

        item.setAmount(item.getAmount() - 1);

        player.getWorld().playSound(player.getLocation(), "minecraft:item.totem.use", SoundCategory.PLAYERS, 1f, 1.3f);
        player.sendMessage(Component.text("Sientes un poder cálido recorrer tu cuerpo... +4 corazones permanentes.", NamedTextColor.GOLD));
    }

    // ================== ENDER BAG (ender chest portátil) ==================

    private static final String ID_ENDER_BAG = "enderbudle";

    @EventHandler
    public void onEnderBagUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.SADDLE) return;
        if (!ID_ENDER_BAG.equals(obtenerCustomModelData(item))) return;

        Player player = event.getPlayer();
        event.setCancelled(true);

        player.openInventory(player.getEnderChest());
        player.playSound(player.getLocation(), "minecraft:block.ender_chest.open", SoundCategory.PLAYERS, 1f, 1f);
    }

    // ================== BREEZE STAFF (wind charge infinita) ==================

    private static final String ID_BREEZE_STAFF = "Breeze Staff";

    @EventHandler
    public void onBreezeStaffUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (item == null || item.getType() != Material.WIND_CHARGE) return;
        if (!ID_BREEZE_STAFF.equals(obtenerCustomModelData(item))) return;

        Player player = event.getPlayer();
        EquipmentSlot mano = event.getHand();
        if (mano == null) return;

        // Dejamos que Minecraft la lance normal (trayectoria, física y sonido reales
        // de la wind charge). Un tick después, cuando ya se descontó la unidad usada,
        // reponemos esa mano con una copia nueva del item para que nunca se agote.
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            io.github.zniuu.chamoydeath.items.GiveItemsRegistry.getById(ID_BREEZE_STAFF).ifPresent(giveItem -> {
                ItemStack itemFresco = io.github.zniuu.chamoydeath.items.GiveGUI.construirItem(giveItem);
                if (mano == EquipmentSlot.OFF_HAND) {
                    player.getInventory().setItemInOffHand(itemFresco);
                } else {
                    player.getInventory().setItemInMainHand(itemFresco);
                }
            });
        });
    }

    // ================== UTILIDAD ==================

    private String obtenerCustomModelData(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        var strings = meta.getCustomModelDataComponent().getStrings();
        if (strings.isEmpty()) return null;

        return strings.get(0);
    }
}