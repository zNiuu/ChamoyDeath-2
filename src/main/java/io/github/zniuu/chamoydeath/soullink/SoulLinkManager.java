package io.github.zniuu.chamoydeath.soullink;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class SoulLinkManager {

    private final Map<UUID, UUID> enlaces = new HashMap<>();
    private final Set<UUID> muertesPendientes = new HashSet<>();
    private final Map<UUID, String> muertos = new LinkedHashMap<>(); // pendientes de revivir vía GUI
    private final Set<UUID> pendientesSurvival = new HashSet<>(); // revividos que deben pasar a SURVIVAL al reconectar

    // ---------- Enlaces ----------

    public void enlazar(UUID a, UUID b) {
        // Si alguno ya tenía pareja de un enlace anterior, la limpiamos primero
        // para que no quede una referencia "colgada" apuntando a este jugador.
        romperEnlace(a);
        romperEnlace(b);
        enlaces.put(a, b);
        enlaces.put(b, a);
    }

    public Optional<UUID> getPareja(UUID jugador) {
        return Optional.ofNullable(enlaces.get(jugador));
    }

    public boolean tieneEnlace(UUID jugador) {
        return enlaces.containsKey(jugador);
    }

    public void romperEnlace(UUID jugador) {
        UUID pareja = enlaces.remove(jugador);
        if (pareja != null) {
            enlaces.remove(pareja);
        }
    }

    // ---------- Muertes pendientes (jugador offline que debe morir al reconectar) ----------

    public void marcarMuertePendiente(UUID jugador) {
        muertesPendientes.add(jugador);
    }

    public boolean tieneMuertePendiente(UUID jugador) {
        return muertesPendientes.contains(jugador);
    }

    public void limpiarMuertePendiente(UUID jugador) {
        muertesPendientes.remove(jugador);
    }

    // ---------- Pase a SURVIVAL pendiente (revividos offline al momento del Soul Link) ----------

    public void marcarPendienteSurvival(UUID jugador) {
        pendientesSurvival.add(jugador);
    }

    public boolean tienePendienteSurvival(UUID jugador) {
        return pendientesSurvival.contains(jugador);
    }

    public void limpiarPendienteSurvival(UUID jugador) {
        pendientesSurvival.remove(jugador);
    }

    // ---------- Registro de muertos disponibles para revivir por GUI ----------

    public void registrarMuerto(UUID jugador, String nombre) {
        muertos.put(jugador, nombre);
    }

    public void quitarMuerto(UUID jugador) {
        muertos.remove(jugador);
    }

    public Map<UUID, String> getMuertos() {
        return muertos;
    }

    // ---------- Persistencia ----------

    public void load(File file) {
        enlaces.clear();
        muertesPendientes.clear();
        muertos.clear();
        pendientesSurvival.clear();

        if (!file.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(file);

        if (config.isConfigurationSection("enlaces")) {
            for (String key : config.getConfigurationSection("enlaces").getKeys(false)) {
                try {
                    UUID a = UUID.fromString(key);
                    UUID b = UUID.fromString(config.getString("enlaces." + key));
                    enlaces.put(a, b);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        for (String uuidStr : config.getStringList("muertesPendientes")) {
            try {
                muertesPendientes.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }

        for (String uuidStr : config.getStringList("pendientesSurvival")) {
            try {
                pendientesSurvival.add(UUID.fromString(uuidStr));
            } catch (IllegalArgumentException ignored) {
            }
        }

        if (config.isConfigurationSection("muertos")) {
            for (String key : config.getConfigurationSection("muertos").getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    String nombre = config.getString("muertos." + key);
                    muertos.put(uuid, nombre);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save(File file) {
        FileConfiguration config = new YamlConfiguration();

        for (Map.Entry<UUID, UUID> entry : enlaces.entrySet()) {
            config.set("enlaces." + entry.getKey(), entry.getValue().toString());
        }

        config.set("muertesPendientes", muertesPendientes.stream().map(UUID::toString).toList());
        config.set("pendientesSurvival", pendientesSurvival.stream().map(UUID::toString).toList());

        for (Map.Entry<UUID, String> entry : muertos.entrySet()) {
            config.set("muertos." + entry.getKey(), entry.getValue());
        }

        try {
            config.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}