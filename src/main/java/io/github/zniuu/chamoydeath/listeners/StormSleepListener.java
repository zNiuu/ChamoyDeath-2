package io.github.zniuu.chamoydeath.listeners;

import io.github.zniuu.chamoydeath.StormManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.SoundCategory;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;

/**
 * Mientras haya una Chamoy Rain activa, nadie puede dormir.
 * El intento de dormir igual reinicia el contador de phantoms del jugador
 * (como si hubiera dormido) y le avisa solo a él, con mensaje y sonido.
 */
public class StormSleepListener implements Listener {

    private static final LegacyComponentSerializer HEX_LEGACY = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();

    private static final Component MENSAJE_PHANTOM_RESET = HEX_LEGACY.deserialize(
            "&x&9&B&3&3&3&7ᴄʜᴀᴍᴏʏɢᴏᴅ] ᴛᴜ ᴄᴏɴᴛᴀᴅᴏʀ ᴅᴇ ᴘʜᴀɴᴛᴏᴍѕ ꜰᴜᴇ ʀᴇɪɴɪᴄɪᴀᴅᴏ"
    );

    private final StormManager stormManager;

    public StormSleepListener(StormManager stormManager) {
        this.stormManager = stormManager;
    }

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent event) {
        if (event.isCancelled()) return;
        if (!stormManager.hayTormentaActiva()) return;

        // Solo intervenimos si el jugador de verdad hubiera podido dormir
        // (no si ya iba a fallar por estar muy lejos, ser de día, etc).
        if (event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK) return;

        event.setCancelled(true);

        Player player = event.getPlayer();

        player.setStatistic(Statistic.TIME_SINCE_REST, 0);
        player.sendMessage(MENSAJE_PHANTOM_RESET);
        player.playSound(player.getLocation(), "minecraft:entity.generic.explode", SoundCategory.AMBIENT, 100f, 2f);
    }
}
