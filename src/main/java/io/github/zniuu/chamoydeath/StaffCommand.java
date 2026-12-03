package io.github.zniuu.chamoydeath;

import io.github.zniuu.chamoydeath.boss.BossManager;
import io.github.zniuu.chamoydeath.boss.WardenBossFightManager;
import io.github.zniuu.chamoydeath.items.GiveGUI;
import io.github.zniuu.chamoydeath.mobs.NetherMobManager;
import io.github.zniuu.chamoydeath.mobs.NetherMobType;
import io.github.zniuu.chamoydeath.mobs.SculkMobManager;
import io.github.zniuu.chamoydeath.mobs.SculkMobType;
import io.github.zniuu.chamoydeath.ranks.Rank;
import io.github.zniuu.chamoydeath.ranks.RankManager;
import io.github.zniuu.chamoydeath.teams.PlayerTeam;
import io.github.zniuu.chamoydeath.teams.TeamManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class StaffCommand implements CommandExecutor, TabCompleter {

    private final StormManager stormManager;
    private final TeamManager teamManager;
    private final RankManager rankManager;
    private final BossManager bossManager;
    private final WardenBossFightManager wardenBossFightManager;
    private final SculkMobManager sculkMobManager;
    private final NetherMobManager netherMobManager;

    public StaffCommand(StormManager stormManager, TeamManager teamManager, RankManager rankManager,
                        BossManager bossManager, WardenBossFightManager wardenBossFightManager,
                        SculkMobManager sculkMobManager, NetherMobManager netherMobManager) {
        this.stormManager = stormManager;
        this.teamManager = teamManager;
        this.rankManager = rankManager;
        this.bossManager = bossManager;
        this.wardenBossFightManager = wardenBossFightManager;
        this.sculkMobManager = sculkMobManager;
        this.netherMobManager = netherMobManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage(Component.text("No tienes permisos para usar este comando.", NamedTextColor.RED));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "chamoyrain" -> handleChamoyRain(sender, args);
            case "team" -> handleTeam(sender, args);
            case "rank" -> handleRank(sender, args);
            case "give" -> handleGive(sender);
            case "boss" -> handleBoss(sender, args);
            case "summon" -> handleSummon(sender, args);
            default -> sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("=== Comandos de /staff ===", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("/staff chamoyrain on <minutos>", NamedTextColor.YELLOW)
                .append(Component.text(" - Inicia o extiende la tormenta", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff chamoyrain off", NamedTextColor.YELLOW)
                .append(Component.text(" - Detiene la tormenta activa", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff team join <team> <jugador>", NamedTextColor.YELLOW)
                .append(Component.text(" - Añade un jugador a un team", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff team list", NamedTextColor.YELLOW)
                .append(Component.text(" - Muestra los teams existentes", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff rank give <rango> <jugador>", NamedTextColor.YELLOW)
                .append(Component.text(" - Asigna un rango a un jugador", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff give", NamedTextColor.YELLOW)
                .append(Component.text(" - Abre la GUI para darte ítems especiales", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff boss spawn " + BossManager.BOSS_NAME, NamedTextColor.YELLOW)
                .append(Component.text(" - Invoca al boss", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff boss kill " + BossManager.BOSS_NAME, NamedTextColor.YELLOW)
                .append(Component.text(" - Elimina al boss activo", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff boss resetcooldown <jugador>", NamedTextColor.YELLOW)
                .append(Component.text(" - Le quita el cooldown de la boss fight a un jugador", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff boss stopfights", NamedTextColor.YELLOW)
                .append(Component.text(" - Detiene a la fuerza todas las boss fights activas (por bugs)", NamedTextColor.GRAY)));
        sender.sendMessage(Component.text("/staff summon <mob>", NamedTextColor.YELLOW)
                .append(Component.text(" - Invoca un mob sculk en tu ubicación", NamedTextColor.GRAY)));
    }

    private void handleChamoyRain(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Uso: /staff chamoyrain <on <minutos>|off>", NamedTextColor.GRAY));
            return;
        }

        if (args[1].equalsIgnoreCase("on")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Especificá el tiempo en minutos. Ej: /staff chamoyrain on 30", NamedTextColor.GRAY));
                return;
            }

            int minutos;
            try {
                minutos = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(Component.text("El tiempo tiene que ser un número entero de minutos.", NamedTextColor.RED));
                return;
            }

            if (minutos <= 0) {
                sender.sendMessage(Component.text("El tiempo tiene que ser mayor a 0.", NamedTextColor.RED));
                return;
            }

            stormManager.iniciarOSumarTormenta(minutos * 60);
            sender.sendMessage(Component.text("Tormenta activada/extendida por " + minutos + " minutos.", NamedTextColor.GRAY));
            return;
        }

        if (args[1].equalsIgnoreCase("off")) {
            if (!stormManager.hayTormentaActiva()) {
                sender.sendMessage(Component.text("No hay ninguna tormenta activa.", NamedTextColor.GRAY));
                return;
            }
            stormManager.finalizarTormenta();
            return;
        }

        sender.sendMessage(Component.text("Uso: /staff chamoyrain <on <minutos>|off>", NamedTextColor.GRAY));
    }

    private void handleTeam(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text("Uso: /staff team <join <team> <jugador>|list>", NamedTextColor.GRAY));
            return;
        }

        if (args[1].equalsIgnoreCase("list")) {
            if (teamManager.getAllTeams().isEmpty()) {
                sender.sendMessage(Component.text("No hay teams creados.", NamedTextColor.GRAY));
                return;
            }
            sender.sendMessage(Component.text("Teams:", NamedTextColor.YELLOW));
            for (PlayerTeam team : teamManager.getAllTeams()) {
                sender.sendMessage(Component.text(
                        "- " + team.getName() + " (" + team.getMembers().size() + " miembros)", team.getColor()));
            }
            return;
        }

        if (args[1].equalsIgnoreCase("join")) {
            if (args.length < 4) {
                sender.sendMessage(Component.text("Uso: /staff team join <team> <jugador>", NamedTextColor.GRAY));
                return;
            }

            Optional<PlayerTeam> teamOpt = teamManager.getTeam(args[2]);
            if (teamOpt.isEmpty()) {
                sender.sendMessage(Component.text("No existe ese team.", NamedTextColor.RED));
                return;
            }

            Player target = Bukkit.getPlayer(args[3]);
            if (target == null) {
                sender.sendMessage(Component.text("Ese jugador no está online.", NamedTextColor.RED));
                return;
            }

            PlayerTeam team = teamOpt.get();
            teamManager.addPlayerToTeam(target.getUniqueId(), team);
            rankManager.actualizarVisual(target);

            sender.sendMessage(Component.text(
                    target.getName() + " fue añadido al team " + team.getName() + ".", team.getColor()));
            target.sendMessage(Component.text(
                    "Fuiste añadido al team " + team.getName() + ".", team.getColor()));
            return;
        }

        sender.sendMessage(Component.text("Uso: /staff team <join <team> <jugador>|list>", NamedTextColor.GRAY));
    }

    private void handleRank(CommandSender sender, String[] args) {
        if (args.length < 2 || !args[1].equalsIgnoreCase("give")) {
            sender.sendMessage(Component.text("Uso: /staff rank give <rango> <jugador>", NamedTextColor.GRAY));
            return;
        }

        if (args.length < 4) {
            sender.sendMessage(Component.text("Uso: /staff rank give <rango> <jugador>", NamedTextColor.GRAY));
            return;
        }

        Rank rank = Rank.fromString(args[2]);
        if (rank == null) {
            sender.sendMessage(Component.text("Rango invalido. Usa: Owner, Staff, Vip o Vivo.", NamedTextColor.RED));
            return;
        }

        Player target = Bukkit.getPlayer(args[3]);
        if (target == null) {
            sender.sendMessage(Component.text("Ese jugador no está online.", NamedTextColor.RED));
            return;
        }

        rankManager.setRank(target.getUniqueId(), rank);

        sender.sendMessage(Component.text(
                target.getName() + " ahora tiene el rango " + rank.getIcon() + " " + rank.getDisplayName() + ".",
                rank.getColor()));
        target.sendMessage(Component.text(
                "Tu rango ahora es " + rank.getIcon() + " " + rank.getDisplayName() + ".", rank.getColor()));
    }

    private void handleGive(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Este comando solo puede usarse en el juego.", NamedTextColor.RED));
            return;
        }
        GiveGUI.abrir(player);
    }

    private void handleBoss(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(Component.text(
                    "Uso: /staff boss <spawn|kill> " + BossManager.BOSS_NAME + "|resetcooldown <jugador>|stopfights",
                    NamedTextColor.GRAY));
            return;
        }

        if (args[1].equalsIgnoreCase("resetcooldown")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Uso: /staff boss resetcooldown <jugador>", NamedTextColor.GRAY));
                return;
            }

            Player target = Bukkit.getPlayer(args[2]);
            if (target == null) {
                sender.sendMessage(Component.text("Ese jugador no está online.", NamedTextColor.RED));
                return;
            }

            wardenBossFightManager.quitarCooldown(target.getUniqueId());
            sender.sendMessage(Component.text(
                    "Le quitaste el cooldown de la boss fight a " + target.getName() + ".", NamedTextColor.DARK_AQUA));
            target.sendMessage(Component.text(
                    "Un staff te quitó el cooldown de la boss fight, ya podés volver a iniciarla.", NamedTextColor.DARK_AQUA));
            return;
        }

        if (args[1].equalsIgnoreCase("stopfights")) {
            int detenidas = wardenBossFightManager.detenerTodasLasFights();
            sender.sendMessage(detenidas > 0
                    ? Component.text("Se detuvieron " + detenidas + " boss fight(s) activa(s).", NamedTextColor.DARK_AQUA)
                    : Component.text("No había ninguna boss fight activa.", NamedTextColor.GRAY));
            return;
        }

        if (args.length < 3) {
            sender.sendMessage(Component.text("Uso: /staff boss <spawn|kill> " + BossManager.BOSS_NAME, NamedTextColor.GRAY));
            return;
        }

        String nombre = args[2];
        if (!nombre.equalsIgnoreCase(BossManager.BOSS_NAME)) {
            sender.sendMessage(Component.text("Ese boss no existe.", NamedTextColor.RED));
            return;
        }

        if (args[1].equalsIgnoreCase("spawn")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Este comando solo puede usarse en el juego.", NamedTextColor.RED));
                return;
            }
            Location loc = player.getLocation();
            boolean ok = bossManager.spawnWarden(loc) != null;
            sender.sendMessage(ok
                    ? Component.text(BossManager.BOSS_NAME + " invocado.", NamedTextColor.DARK_AQUA)
                    : Component.text("Ya hay un " + BossManager.BOSS_NAME + " activo en esta dimensión.", NamedTextColor.RED));
            return;
        }

        if (args[1].equalsIgnoreCase("kill")) {
            boolean ok = bossManager.killBoss(nombre);
            sender.sendMessage(ok
                    ? Component.text(BossManager.BOSS_NAME + " eliminado.", NamedTextColor.GRAY)
                    : Component.text("No hay ningún " + BossManager.BOSS_NAME + " activo.", NamedTextColor.RED));
            return;
        }

        sender.sendMessage(Component.text(
                "Uso: /staff boss <spawn|kill> " + BossManager.BOSS_NAME + "|resetcooldown <jugador>|stopfights",
                NamedTextColor.GRAY));
    }

    private void handleSummon(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Este comando solo puede usarse en el juego.", NamedTextColor.RED));
            return;
        }

        if (args.length < 2) {
            sender.sendMessage(Component.text("Uso: /staff summon <mob>", NamedTextColor.GRAY));
            return;
        }

        Optional<SculkMobType> sculkOpt = SculkMobType.fromComandoNombre(args[1]);
        if (sculkOpt.isPresent()) {
            sculkMobManager.invocar(player.getLocation(), sculkOpt.get());
            sender.sendMessage(Component.text(sculkOpt.get().getDisplayName() + " invocado.", NamedTextColor.DARK_AQUA));
            return;
        }

        Optional<NetherMobType> netherOpt = NetherMobType.fromComandoNombre(args[1]);
        if (netherOpt.isPresent()) {
            netherMobManager.invocar(player.getLocation(), netherOpt.get());
            sender.sendMessage(Component.text(netherOpt.get().getDisplayName() + " invocado.", NamedTextColor.DARK_AQUA));
            return;
        }

        String opciones = Arrays.stream(SculkMobType.values()).map(SculkMobType::getComandoNombre)
                .collect(Collectors.joining(", "))
                + ", "
                + Arrays.stream(NetherMobType.values()).map(NetherMobType::getComandoNombre).collect(Collectors.joining(", "));

        sender.sendMessage(Component.text("Mob inválido. Opciones: " + opciones, NamedTextColor.RED));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("chamoyrain", "team", "rank", "give", "boss", "summon"));
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("chamoyrain")) {
                completions.addAll(Arrays.asList("on", "off"));
            } else if (args[0].equalsIgnoreCase("team")) {
                completions.addAll(Arrays.asList("join", "list"));
            } else if (args[0].equalsIgnoreCase("rank")) {
                completions.add("give");
            } else if (args[0].equalsIgnoreCase("boss")) {
                completions.addAll(Arrays.asList("spawn", "kill", "resetcooldown", "stopfights"));
            } else if (args[0].equalsIgnoreCase("summon")) {
                for (SculkMobType tipo : SculkMobType.values()) completions.add(tipo.getComandoNombre());
                for (NetherMobType tipo : NetherMobType.values()) completions.add(tipo.getComandoNombre());
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("team") && args[1].equalsIgnoreCase("join")) {
            completions.addAll(teamManager.getAllTeams().stream()
                    .map(PlayerTeam::getName)
                    .collect(Collectors.toList()));
        } else if (args.length == 3 && args[0].equalsIgnoreCase("rank") && args[1].equalsIgnoreCase("give")) {
            for (Rank rank : Rank.values()) completions.add(rank.getDisplayName());
        } else if (args.length == 3 && args[0].equalsIgnoreCase("boss")
                && (args[1].equalsIgnoreCase("spawn") || args[1].equalsIgnoreCase("kill"))) {
            completions.add(BossManager.BOSS_NAME);
        } else if (args.length == 3 && args[0].equalsIgnoreCase("boss") && args[1].equalsIgnoreCase("resetcooldown")) {
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
        } else if (args.length == 4 && args[0].equalsIgnoreCase("team") && args[1].equalsIgnoreCase("join")) {
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
        } else if (args.length == 4 && args[0].equalsIgnoreCase("rank") && args[1].equalsIgnoreCase("give")) {
            Bukkit.getOnlinePlayers().forEach(p -> completions.add(p.getName()));
        }

        String actual = args[args.length - 1].toLowerCase();
        return completions.stream()
                .filter(c -> c.toLowerCase().startsWith(actual))
                .collect(Collectors.toList());
    }
}