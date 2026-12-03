package io.github.zniuu.chamoydeath;

import io.github.zniuu.chamoydeath.boss.BossManager;
import io.github.zniuu.chamoydeath.boss.WardenBossFightManager;
import io.github.zniuu.chamoydeath.chat.ChatModeManager;
import io.github.zniuu.chamoydeath.items.RoyalBlazeSetManager;
import io.github.zniuu.chamoydeath.items.TotemManager;
import io.github.zniuu.chamoydeath.listeners.AnimalRavagerListener;
import io.github.zniuu.chamoydeath.listeners.ChatListener;
import io.github.zniuu.chamoydeath.listeners.DeathBanListener;
import io.github.zniuu.chamoydeath.listeners.EnderPearlWaterCleaner;
import io.github.zniuu.chamoydeath.listeners.GiveGUIListener;
import io.github.zniuu.chamoydeath.listeners.ExtraItemsListener;
import io.github.zniuu.chamoydeath.listeners.PlayerListener;
import io.github.zniuu.chamoydeath.listeners.RelicCooldownManager;
import io.github.zniuu.chamoydeath.listeners.RelicListener;
import io.github.zniuu.chamoydeath.listeners.SpecialItemsListener;
import io.github.zniuu.chamoydeath.listeners.StormSleepListener;
import io.github.zniuu.chamoydeath.listeners.VillagerSpawnListener;
import io.github.zniuu.chamoydeath.listeners.WardenBossListener;
import io.github.zniuu.chamoydeath.missions.MisionGUI;
import io.github.zniuu.chamoydeath.missions.MisionManager;
import io.github.zniuu.chamoydeath.mobs.NetherMobListener;
import io.github.zniuu.chamoydeath.mobs.NetherMobManager;
import io.github.zniuu.chamoydeath.mobs.IceBowListener;
import io.github.zniuu.chamoydeath.mobs.NetherMobSpawnListener;
import io.github.zniuu.chamoydeath.mobs.SculkMobListener;
import io.github.zniuu.chamoydeath.mobs.SculkMobManager;
import io.github.zniuu.chamoydeath.ranks.RankManager;
import io.github.zniuu.chamoydeath.recall.RecallListener;
import io.github.zniuu.chamoydeath.recall.RecallManager;
import io.github.zniuu.chamoydeath.soullink.SoulLinkGUI;
import io.github.zniuu.chamoydeath.soullink.SoulLinkListener;
import io.github.zniuu.chamoydeath.soullink.SoulLinkManager;
import io.github.zniuu.chamoydeath.teams.TeamManager;
import io.github.zniuu.chamoydeath.wormhole.WormholeGUI;
import io.github.zniuu.chamoydeath.wormhole.WormholeListener;
import io.github.zniuu.chamoydeath.wormhole.WormholeManager;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public class ChamoyDeath extends JavaPlugin {

    private TeamManager teamManager;
    private ChatModeManager chatModeManager;
    private RankManager rankManager;
    private RelicCooldownManager relicCooldownManager;
    private SoulLinkManager soulLinkManager;
    private WardenBossFightManager wardenBossFightManager;

    @Override
    public void onEnable() {
        System.out.println("ChamoyDeath activado");

        saveDefaultConfig();

        getCommand("Ejemplo").setExecutor(new EjemploCMD());

        StormManager stormManager = new StormManager(this);
        DiscordNotifier discordNotifier = new DiscordNotifier(this);
        BossManager bossManager = new BossManager(this);

        getDataFolder().mkdirs();

        relicCooldownManager = new RelicCooldownManager();
        relicCooldownManager.load(new File(getDataFolder(), "relic_cooldowns.yml"));

        // --- Misiones (se crea antes que los mobs sculk porque estos le reportan kills) ---
        MisionManager misionManager = new MisionManager(this);

        getServer().getPluginManager().registerEvents(new DeathBanListener(this, stormManager, discordNotifier), this);
        getServer().getPluginManager().registerEvents(new StormSleepListener(stormManager), this);
        getServer().getPluginManager().registerEvents(new GiveGUIListener(), this);
        getServer().getPluginManager().registerEvents(new RelicListener(relicCooldownManager), this);
        getServer().getPluginManager().registerEvents(new SpecialItemsListener(this), this);
        getServer().getPluginManager().registerEvents(new ExtraItemsListener(this), this);
        getServer().getPluginManager().registerEvents(new WardenBossListener(this, bossManager), this);
        getServer().getPluginManager().registerEvents(new VillagerSpawnListener(), this);

        SculkMobManager sculkMobManager = new SculkMobManager(this);
        getServer().getPluginManager().registerEvents(new SculkMobListener(this, sculkMobManager, misionManager), this);

        NetherMobManager netherMobManager = new NetherMobManager(this);
        getServer().getPluginManager().registerEvents(new IceBowListener(netherMobManager), this);
        getServer().getPluginManager().registerEvents(new NetherMobListener(this, netherMobManager, misionManager), this);
        getServer().getPluginManager().registerEvents(new NetherMobSpawnListener(netherMobManager), this);

        TotemManager totemManager = new TotemManager(this);
        getServer().getPluginManager().registerEvents(totemManager, this);
        new RoyalBlazeSetManager(this);

        teamManager = new TeamManager();
        teamManager.load(new File(getDataFolder(), "teams.yml"));

        if (teamManager.getAllTeams().isEmpty()) {
            teamManager.createTeam("Azules", TextColor.fromHexString("#4498DB"));
        }

        // --- Boss fight del WarSONIOn (/cd wardenboss) ---
        WardenBossFightManager wardenBossFightManager = new WardenBossFightManager(this, bossManager, teamManager);
        wardenBossFightManager.load(new File(getDataFolder(), "wardenboss_cooldowns.yml"));
        this.wardenBossFightManager = wardenBossFightManager;
        getServer().getPluginManager().registerEvents(wardenBossFightManager, this);

        chatModeManager = new ChatModeManager();

        // --- Rangos ---
        rankManager = new RankManager(teamManager);
        rankManager.load(new File(getDataFolder(), "ranks.yml"));

        getServer().getPluginManager().registerEvents(new PlayerListener(rankManager), this);

        getServer().getOnlinePlayers().forEach(rankManager::actualizarVisual);

        getServer().getPluginManager().registerEvents(new ChatListener(teamManager, chatModeManager, rankManager), this);

        StaffCommand staffCommand = new StaffCommand(stormManager, teamManager, rankManager, bossManager,
                wardenBossFightManager, sculkMobManager, netherMobManager);
        getCommand("staff").setExecutor(staffCommand);
        getCommand("staff").setTabCompleter(staffCommand);

        CDCommand cdCommand = new CDCommand(chatModeManager, wardenBossFightManager);
        getCommand("cd").setExecutor(cdCommand);
        getCommand("cd").setTabCompleter(cdCommand);

        TeamCommand teamCommand = new TeamCommand(teamManager, rankManager);
        getCommand("cteams").setExecutor(teamCommand);
        getCommand("cteams").setTabCompleter(teamCommand);

        // --- GUI y comando de misiones (usa el mismo misionManager creado arriba) ---
        MisionGUI misionGUI = new MisionGUI(misionManager);
        getServer().getPluginManager().registerEvents(misionGUI, this);
        getCommand("misiones").setExecutor(new MisionCommand(misionGUI));

        // --- Animales -> Ravager salvaje (10%) ---
        getServer().getPluginManager().registerEvents(new AnimalRavagerListener(), this);

        // --- Limpieza de perlas de ender atascadas en agua + debuff al usarlas ---
        getServer().getPluginManager().registerEvents(new EnderPearlWaterCleaner(this), this);

        // --- Soul Link ---
        soulLinkManager = new SoulLinkManager();
        soulLinkManager.load(new File(getDataFolder(), "soul_links.yml"));

        SoulLinkGUI soulLinkGUI = new SoulLinkGUI(soulLinkManager);
        getServer().getPluginManager().registerEvents(soulLinkGUI, this);
        getServer().getPluginManager().registerEvents(new SoulLinkListener(this, soulLinkManager, soulLinkGUI), this);

        // --- Wormhole Potion ---
        WormholeManager wormholeManager = new WormholeManager(this);
        WormholeGUI wormholeGUI = new WormholeGUI(teamManager, wormholeManager);
        getServer().getPluginManager().registerEvents(wormholeGUI, this);
        getServer().getPluginManager().registerEvents(new WormholeListener(wormholeGUI, wormholeManager), this);

        // --- Recall Potion ---
        RecallManager recallManager = new RecallManager(this);
        getServer().getPluginManager().registerEvents(new RecallListener(recallManager), this);
    }

    @Override
    public void onDisable() {
        System.out.println("ChamoyDeath desactivado");

        if (teamManager != null) {
            teamManager.save(new File(getDataFolder(), "teams.yml"));
        }
        if (rankManager != null) {
            rankManager.save(new File(getDataFolder(), "ranks.yml"));
        }
        if (relicCooldownManager != null) {
            relicCooldownManager.save(new File(getDataFolder(), "relic_cooldowns.yml"));
        }
        if (soulLinkManager != null) {
            soulLinkManager.save(new File(getDataFolder(), "soul_links.yml"));
        }
        if (wardenBossFightManager != null) {
            wardenBossFightManager.save(new File(getDataFolder(), "wardenboss_cooldowns.yml"));
        }
    }
}