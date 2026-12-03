package io.github.zniuu.chamoydeath.items;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GiveItemsRegistry {

    private static final List<GiveItem> ITEMS = new ArrayList<>();

    static {
        ITEMS.add(new GiveItem(Material.TOTEM_OF_UNDYING, "diamond_totem",
                "&x&4&C&4&C&4&Cᴅɪᴀᴍᴏɴᴅ ᴛᴏᴛᴇᴍ",
                List.of(
                        "§7\"ꜰᴏʀᴊᴀᴅᴏ ᴘᴏʀ ᴍɪɴᴇʀᴏs ǫᴜᴇ sᴇ ɴᴇɢᴀʀᴏɴ",
                        "§7ᴀ ᴍᴏʀɪʀ ᴇɴ ʟᴀ ᴏsᴄᴜʀɪᴅᴀᴅ.\"",
                        "§f",
                        "§b+2 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇs ᴇxᴛʀᴀ",
                        "§fᴀʟ ᴀᴄᴛɪᴠᴀʀsᴇ: §fʀᴇsɪsᴛᴇɴᴄɪᴀ ɪ §7(15s) §f· ᴠᴇʟᴏᴄɪᴅᴀᴅ ɪ §7(15s)"
                )));

        ITEMS.add(new GiveItem(Material.TOTEM_OF_UNDYING, "netherite_totem",
                "&x&4&C&4&C&4&Cɴᴇᴛʜᴇʀɪᴛᴇ ᴛᴏᴛᴇᴍ",
                List.of(
                        "§7\"ɴɪ ʟᴀ ʟᴀᴠᴀ ɴɪ ᴇʟ ᴠᴀᴄɪᴏ ᴘᴜᴅɪᴇʀᴏɴ",
                        "§7ʀᴇᴄʟᴀᴍᴀʀ ᴀ sᴜ ᴘᴏʀᴛᴀᴅᴏʀ.\"",
                        "§f",
                        "§8+4 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇs ᴇxᴛʀᴀ",
                        "§fᴀʟ ᴀᴄᴛɪᴠᴀʀsᴇ: §fʀᴇsɪsᴛᴇɴᴄɪᴀ ɪ §7(25s) §f· ᴠᴇʟᴏᴄɪᴅᴀᴅ ɪɪ §7(15s) §f· ʀᴇɢᴇɴᴇʀᴀᴄɪᴏɴ ɪɪɪ §7(10s)"
                )));

        ITEMS.add(new GiveItem(Material.TOTEM_OF_UNDYING, "evoker_totem",
                "&x&F&C&D&D&8&Fᴇ&x&E&0&E&2&8&9ᴠ&x&C&3&E&6&8&3ᴏ&x&A&7&E&B&7&Dᴋ&x&8&A&E&F&7&6ᴇ&x&6&E&F&4&7&0ʀ &x&5&2&D&8&6&6ᴛ&x&5&4&B&8&6&3ᴏ&x&5&5&9&8&5&Fᴛ&x&5&7&7&8&5&Cᴇ&x&5&8&5&8&5&8ᴍ",
                List.of(
                        "§7\"ᴜɴ ꜰʀᴀɢᴍᴇɴᴛᴏ ᴅᴇʟ ʀɪᴛᴜᴀʟ ᴘʀᴏʜɪʙɪᴅᴏ",
                        "§7ᴅᴇ ʟᴏs ᴇᴠᴏᴄᴀᴅᴏʀᴇs, ʀᴏʙᴀᴅᴏ ᴀ ᴅᴜʀᴀs ᴘᴇɴᴀs.\"",
                        "§f",
                        "§a+5 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇs ᴇxᴛʀᴀ",
                        "§fᴀʟ ᴀᴄᴛɪᴠᴀʀsᴇ: §fʀᴇsɪsᴛᴇɴᴄɪᴀ ɪɪ §7(20s)",
                        "§8sᴏʟᴏ sᴇ ᴏʙᴛɪᴇɴᴇ ᴄᴏᴍᴘʟᴇᴛᴀɴᴅᴏ ᴍɪsɪᴏɴᴇs"
                )));

        ITEMS.add(new GiveItem(Material.TOTEM_OF_UNDYING, "demonic_totem",
                "&x&8&8&3&2&3&2ᴅᴇᴍᴏɴɪᴄ ᴛᴏᴛᴇᴍ",
                List.of(
                        "§7\"sᴜ ᴄᴀʟᴏʀ ɴᴏ ǫᴜᴇᴍᴀ ᴀ ǫᴜɪᴇɴ ʟᴏ ᴘᴏʀᴛᴀ,",
                        "§7sᴏʟᴏ ᴀ ǫᴜɪᴇɴ sᴇ ᴀᴛʀᴇᴠᴀ ᴀ ᴀᴄᴇʀᴄᴀʀsᴇ.\"",
                        "§f",
                        "§6+6 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇs ᴇxᴛʀᴀ",
                        "§fᴘᴀsɪᴠᴏ: §fɪɴᴍᴜɴɪᴅᴀᴅ ᴀʟ ꜰᴜᴇɢᴏ §f· §f+10% ᴠᴇʟᴏᴄɪᴅᴀᴅ",
                        "§8sᴏʟᴏ sᴇ ᴏʙᴛɪᴇɴᴇ ᴇɴ ᴅᴜɴɢᴇᴏɴs ᴅᴇʟ ɴᴇᴛʜᴇʀ"
                )));

        ITEMS.add(new GiveItem(Material.SADDLE, "enderbudle",
                "&x&9&8&6&3&E&9ᴇɴᴅᴇʀ ʙᴀɢ",
                List.of(
                        "§7\"ᴜɴ ᴘᴇᴅᴀᴢᴏ ᴅᴇʟ ᴇɴᴅ, ᴅᴏʙʟᴀᴅᴏ ʜᴀsᴛᴀ",
                        "§7ᴄᴀʙᴇʀ ᴇɴ ᴛᴜ ʙᴏʟsɪʟʟᴏ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴀʙʀᴇ ᴛᴜ ᴇɴᴅᴇʀ ᴄʜᴇsᴛ ᴘᴇʀsᴏɴᴀʟ",
                        "§fᴅᴇsᴅᴇ ᴄᴜᴀʟǫᴜɪᴇʀ ʟᴜɢᴀʀ, sɪɴ ɴᴇᴄᴇsɪᴛᴀʀ ᴜɴᴏ ᴄᴇʀᴄᴀ"
                )));

        ITEMS.add(new GiveItem(Material.ECHO_SHARD, "ancest_sculk",
                "&x&0&F&4&4&6&Eʀᴇʟɪǫᴜɪᴀ ᴅᴇʟ ᴡᴀʀᴅᴇɴ",
                List.of(
                        "§7\"ᴇʟ ᴄᴏʀᴀᴢᴏɴ ᴅᴇ ᴜɴᴀ ᴄʀɪᴀᴛᴜʀᴀ ǫᴜᴇ ɴᴜɴᴄᴀ ᴅᴇʙɪᴏ ᴛᴇɴᴇʀ ᴜɴᴏ.\"",
                        "§7\"ʟᴀᴛᴇ ᴇɴ ʟᴀ ᴏsᴄᴜʀɪᴅᴀᴅ, ᴀᴜɴ ᴅᴇsᴘᴜᴇs ᴅᴇ sᴇʀ ᴀʀʀᴀɴᴄᴀᴅᴏ.\"",
                        "§f",
                        "§dᴀʟ ᴄᴏɴsᴜᴍɪʀsᴇ:",
                        "§fꜰᴜᴇʀᴢᴀ ɪɪ §7(15s)",
                        "§fʜᴇᴀʟᴛʜ ʙᴏᴏsᴛ ɪɪɪ §7(30s)",
                        "§fʀᴇɢᴇɴᴇʀᴀᴄɪᴏɴ ɪɪ §7(20s)",
                        "§fsᴀᴛᴜʀᴀᴄɪᴏɴ 100 §7(1s)",
                        "§fsʟᴏᴡ ꜰᴀʟʟɪɴɢ ɪ §7(15s)",
                        "§fsᴘᴇᴇᴅ ɪɪ §7(20s)",
                        "§f",
                        "§cᴄᴏᴏʟᴅᴏᴡɴ: 5 ᴍɪɴᴜᴛᴏs"
                )));

        ITEMS.add(new GiveItem(Material.NETHERITE_SWORD, "watergodsword", "watergodsword",
                "&x&8&B&C&B&F&Fᴡᴀᴛᴇʀ'ѕ ɢᴏᴅ ѕᴡᴏʀᴅ",
                List.of(
                        "§7\"ꜰᴏʀᴊᴀᴅᴀ ᴇɴ ʟᴀs ᴘʀᴏꜰᴜɴᴅɪᴅᴀᴅᴇs ᴅᴇ ᴜɴ ᴏᴄᴇᴀɴᴏ",
                        "§7ǫᴜᴇ ɴɪɴɢᴜɴ ᴍᴏʀᴛᴀʟ ʜᴀ ᴠᴜᴇʟᴛᴏ ᴀ ᴠᴇʀ.\"",
                        "§f",
                        "§bѕʜᴀʀᴘɴᴇѕѕ ᴠɪɪɪ §f· §bꜰɪʀᴇ ᴀѕᴘᴇᴄᴛ ɪɪɪ",
                        "§bʟᴏᴏᴛɪɴɢ ɪᴠ §f· §bѕᴡᴇᴇᴘɪɴɢ ᴇᴅɢᴇ ɪᴠ",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴅᴀѕʜ ᴇɴ ʟᴀ ᴅɪʀᴇᴄᴄɪᴏɴ ǫᴜᴇ ᴍɪʀᴀѕ §7(8 ʙʟᴏǫᴜᴇѕ)",
                        "§7ᴅᴇsᴘʀᴇɴᴅᴇ ᴘᴀʀᴛɪᴄᴜʟᴀѕ ᴅᴇ ᴀɢᴜᴀ ᴀʟ ᴜѕᴀʀsᴇ",
                        "§cᴄᴏᴏʟᴅᴏᴡɴ: 8s",
                        "§f",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ"
                ),
                Map.of(
                        Enchantment.SHARPNESS, 8,
                        Enchantment.FIRE_ASPECT, 3,
                        Enchantment.LOOTING, 4,
                        Enchantment.SWEEPING_EDGE, 4
                ),
                true));

        ITEMS.add(new GiveItem(Material.TURTLE_SCUTE, "warden_heart",
                "&x&0&0&3&0&5&6ᴡᴀʀᴅᴇɴ'ѕ ʜᴇᴀʀᴛ", List.of()));

        ITEMS.add(new GiveItem(Material.QUARTZ, "haunted_echo_shard",
                "&x&1&5&5&E&9&8ᴇᴄʜᴏ ꜰʀᴀɢᴍᴇɴᴛ", List.of()));

        ITEMS.add(new GiveItem(Material.QUARTZ, "echo_shard_new",
                "&x&1&D&3&F&5&Aᴇᴄʜᴏ ᴘᴏᴡᴅᴇʀ", List.of()));

        ITEMS.add(new GiveItem(Material.AMETHYST_SHARD, "vex_angry_totem",
                "&x&F&5&9&9&9&9ᴇ&x&E&5&9&4&9&4ɴ&x&D&4&8&F&8&Fʀ&x&C&4&8&A&8&Aᴀ&x&B&4&8&6&8&6ɢ&x&A&3&8&1&8&1ᴇ&x&9&3&7&C&7&Cᴅ &x&7&2&7&2&7&2ᴠ&x&6&D&6&D&6&Dᴇ&x&6&8&6&8&6&8x &x&5&D&5&D&5&Dѕ&x&5&8&5&8&5&8ᴏ&x&5&3&5&3&5&3ᴜ&x&4&E&4&E&4&Eʟ", List.of()));

        ITEMS.add(new GiveItem(Material.AMETHYST_SHARD, "vex_totem",
                "&x&7&2&7&2&7&2ᴠᴇx ѕ&x&6&6&6&6&6&6ᴏ&x&5&A&5&A&5&Aᴜ&x&4&E&4&E&4&Eʟ", List.of()));

        ITEMS.add(new GiveItem(Material.AMETHYST_SHARD, "soul_link",
                "&x&B&A&5&5&D&3ѕ&x&A&3&4&A&B&Bᴏ&x&8&D&3&F&A&3ᴜ&x&7&7&3&4&8&Bʟ &x&6&0&2&A&7&4ʟ&x&4&A&1&F&5&Cɪ&x&3&4&1&4&4&4ɴ&x&1&E&0&A&2&Dᴋ",
                List.of(
                        "§7\"ᴅᴏs ᴀʟᴍᴀs, ᴜɴ ѕᴏʟᴏ ʜɪʟᴏ ᴅᴇ ᴠɪᴅᴀ.",
                        "§7ʟᴏ ǫᴜᴇ ʟᴇ ᴘᴀѕᴇ ᴀ ᴜɴᴏ, ʟᴇ ᴘᴀѕᴀ ᴀʟ ᴏᴛʀᴏ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: ᴀʙʀᴇ ᴇʟ ᴍᴇɴᴜ ᴅᴇ ʀᴇᴠɪᴠɪʀ",
                        "§7ʀᴇᴠɪᴠᴇ ᴀ ᴜɴ ᴊᴜɢᴀᴅᴏʀ ᴍᴜᴇʀᴛᴏ ʏ ᴠɪɴᴄᴜʟᴀ ѕᴜѕ ᴠɪᴅᴀs",
                        "§8sɪ ᴜɴᴏ ᴅᴇ ʟᴏs ᴅᴏs ᴍᴜᴇʀᴇ, ᴇʟ ᴏᴛʀᴏ ᴛᴀᴍʙɪᴇɴ",
                        "§8sᴇ ᴄᴏɴѕᴜᴍᴇ ᴀʟ ʀᴇᴠɪᴠɪʀ ᴀ ᴀʟɢᴜɪᴇɴ"
                )));

        // Reusa la textura del Warden's Heart (mismo material + customModelData) con un id propio,
        // así puede darse por separado desde /staff give y desde la recompensa de la misión.
        ITEMS.add(new GiveItem(Material.TURTLE_SCUTE, "warden_heart", "ultimate_warden_heart",
                "&x&0&4&2&8&4&5ᴜʟᴛɪᴍᴀᴛᴇ ᴡᴀʀᴅᴇɴ ʜᴇᴀʀᴛ",
                List.of(),
                Map.of(Enchantment.UNBREAKING, 10)));

        ITEMS.add(new GiveItem(Material.ENCHANTED_GOLDEN_APPLE, "sculk_apple",
                "&x&0&B&3&A&4&2ѕ&x&0&A&3&5&3&Cᴄ&x&0&9&3&0&3&6ᴜ&x&0&9&2&B&3&1ʟ&x&0&8&2&6&2&Bᴋ &x&0&7&2&2&2&5ᴀ&x&0&7&1&D&2&0ᴘ&x&0&6&1&8&1&Aᴘ&x&0&5&1&3&1&4ʟ&x&0&5&0&F&0&Fᴇ",
                List.of(
                        "§7\"ᴜɴ ᴇᴄᴏ ᴅᴇʟ ᴡᴀʀᴅᴇɴ ǫᴜᴇᴅᴏ ᴀᴛʀᴀᴘᴀᴅᴏ",
                        "§7ᴅᴇɴᴛʀᴏ ᴅᴇ ᴇѕᴛᴀ ᴍᴀɴᴢᴀɴᴀ.\"",
                        "§f",
                        "§cꜰᴜᴇʀᴢᴀ ɪ §7(10s)",
                        "§bѕᴘᴇᴇᴅ ɪɪ §7(5s)",
                        "§dʀᴇɢᴇɴᴇʀᴀᴄɪᴏɴ ɪᴠ §7(5s)",
                        "§eᴀʙѕᴏʀᴄɪᴏɴ ɪᴠ §7(20s)",
                        "§7ʀᴇѕɪѕᴛᴇɴᴄɪᴀ ɪɪ §7(30s)",
                        "§6ʀᴇѕɪѕᴛᴇɴᴄɪᴀ ᴀʟ ꜰᴜᴇɢᴏ ɪ §7(3ᴍ)",
                        "§9ʟɪᴍᴘɪᴀ ʟᴀ ᴏѕᴄᴜʀɪᴅᴀᴅ ᴀʟ ᴄᴏᴍᴇʀʟᴀ",
                        "§8sᴇ ᴄᴏɴѕᴜᴍᴇ ᴀʟ ᴜѕᴀʀѕᴇ"
                )));

        ITEMS.add(new GiveItem(Material.TURTLE_SCUTE, "golden_heart",
                "&x&F&F&C&4&0&0ɢ&x&F&F&C&8&1&4ᴏ&x&F&F&C&C&2&8ʟ&x&F&F&D&1&3&Cᴅ&x&F&F&D&5&5&0ᴇ&x&F&F&D&A&6&4ɴ &x&F&F&D&E&7&8ʜ&x&F&F&E&2&8&Cᴇ&x&F&F&E&7&A&0ᴀ&x&F&F&E&B&B&4ʀ&x&F&F&F&0&C&8ᴛ",
                List.of(
                        "§7\"ᴜɴ ꜰʀᴀɢᴍᴇɴᴛᴏ ᴅᴇ ᴠɪᴅᴀ ᴘᴜʀᴀ,",
                        "§7ꜰᴏʀᴊᴀᴅᴏ ᴇɴ ᴏʀᴏ ᴇᴛᴇʀɴᴏ.\"",
                        "§f",
                        "§6+4 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇs ᴇxᴛʀᴀ ᴀʟ ᴜsᴀʀʟᴏ",
                        "§8sᴏʟᴏ sᴇ ᴘᴜᴇᴅᴇ ᴜsᴀʀ ᴜɴᴀ ᴠᴇᴢ",
                        "§8sᴇ ᴄᴏɴsᴜᴍᴇ ᴀʟ ᴜsᴀʀsᴇ"
                )));

        ITEMS.add(new GiveItem(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, "paulos_netherite_upgrade",
                "&x&4&A&3&A&3&Aᴘ&x&4&7&3&8&3&8ᴀ&x&4&5&3&6&3&6ᴜ&x&4&2&3&4&3&4ʟ&x&4&0&3&2&3&2ᴏ'&x&3&B&2&E&2&Eѕ &x&3&8&2&C&2&Cɴ&x&3&6&2&B&2&Bᴇ&x&3&3&2&9&2&9ᴛ&x&3&1&2&7&2&7ʜ&x&2&F&2&5&2&5ᴇ&x&2&C&2&3&2&3ʀ&x&2&A&2&1&2&1ɪ&x&2&7&1&F&1&Fᴛ&x&2&5&1&E&1&Eᴇ &x&2&2&1&C&1&Cᴜ&x&2&0&1&A&1&Aᴘ&x&1&D&1&8&1&8ɢ&x&1&B&1&6&1&6ʀ&x&1&8&1&4&1&4ᴀ&x&1&6&1&2&1&2ᴅ&x&1&4&1&1&1&1ᴇ",
                List.of(
                        "§7\"ᴇʟ ᴍᴇᴛᴀʟ ᴍᴀs ʀᴇѕɪѕᴛᴇɴᴛᴇ ᴅᴇʟ ɴᴇᴛʜᴇʀ,",
                        "§7ᴄᴀᴘᴀᴢ ᴅᴇ ᴘᴏᴛᴇɴᴄɪᴀʀ ʟᴏ ʏᴀ ᴘᴏᴅᴇʀᴏѕᴏ.\"",
                        "§f",
                        "§8ᴜsᴀ ᴇѕᴛᴀ ᴘʟᴀɴᴛɪʟʟᴀ ᴘᴀʀᴀ ᴄᴏɴᴠᴇʀᴛɪʀ",
                        "§8ᴛᴏᴛᴇᴍs ᴅᴇ ᴅɪᴀᴍᴀɴᴛᴇ ᴇɴ ᴛᴏᴛᴇᴍs ᴅᴇ ɴᴇᴛʜᴇʀɪᴛᴇ",
                        "§7ʏ ᴘᴀʀᴀ ꜰᴜᴛᴜʀᴏs ᴜsᴏs ᴇѕᴘᴇᴄɪᴀʟᴇs"
                )));

        ITEMS.add(new GiveItem(Material.POTION, "wormhole_potion",
                "&x&5&9&B&4&F&Cᴡᴏʀᴍ ʜᴏʟᴇ ᴘᴏᴛɪᴏɴ",
                List.of(
                        "§7\"ᴜɴ sᴏʀʙᴏ ᴅᴇ ᴏᴛʀᴏ ʟᴜɢᴀʀ,",
                        "§7sᴜꜰɪᴄɪᴇɴᴛᴇ ᴘᴀʀᴀ ᴅᴏʙʟᴀʀ ᴇʟ ᴇsᴘᴀᴄɪᴏ",
                        "§7ʜᴀsᴛᴀ ᴅᴏɴᴅᴇ ʟᴀᴛᴇ ᴜɴ ᴀʟᴍᴀ ᴄᴏɴᴏᴄɪᴅᴀ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴀʙʀᴇ ᴜɴ ᴍᴇɴᴜ ᴄᴏɴ ᴛᴜ ᴛᴇᴀᴍ",
                        "§7ᴇʟᴇɢɪ ᴀ ǫᴜɪᴇɴ ɪʀ ʏ ᴇsᴘᴇʀᴀ §b10s",
                        "§7sɪɴ ʀᴇᴄɪʙɪʀ ᴅᴀɴᴏ ᴘᴀʀᴀ ᴄᴏᴍᴘʟᴇᴛᴀʀ ᴇʟ ᴠɪᴀᴊᴇ",
                        "§f",
                        "§csɪ ᴛᴇ ɢᴏʟᴘᴇᴀɴ ᴅᴜʀᴀɴᴛᴇ ᴇʟ ᴄᴀɴᴀʟ, sᴇ ᴄᴀɴᴄᴇʟᴀ",
                        "§f",
                        "§bᴀʟ ʟʟᴇɢᴀʀ: §fsʟᴏᴡ ꜰᴀʟʟɪɴɢ ɪ §7(5s)",
                        "§8sᴇ ᴄᴏɴsᴜᴍᴇ ᴀʟ ᴇʟᴇɢɪʀ ᴜɴ ᴅᴇsᴛɪɴᴏ"
                )));

        ITEMS.add(new GiveItem(Material.BOW, "ice_bow", "ice_bow",
                "&x&C&6&D&E&F&1ɪᴄᴇ ʙᴏᴡ",
                List.of(
                        "§7\"ᴛᴀʟʟᴀᴅᴏ ᴇɴ ʜɪᴇʟᴏ ǫᴜᴇ ɴᴜɴᴄᴀ ѕᴇ ᴅᴇʀʀɪᴛᴇ,",
                        "§7ᴄᴀᴘᴀᴢ ᴅᴇ ᴀᴛʀᴀᴠᴇѕᴀʀ ʟᴏ ǫᴜᴇ ᴏᴛʀᴀѕ ꜰʟᴇᴄʜᴀѕ ɴᴏ ᴘᴜᴇᴅᴇɴ.\"",
                        "§f",
                        "§bᴘᴏᴅᴇʀ x §7· §bɪɴꜰɪɴɪᴅᴀᴅ §7· §bʟʟᴀᴍᴀ",
                        "§fᴀʟ ɪᴍᴘᴀᴄᴛᴀʀ ᴀ ᴜɴ ᴍᴏʙ: §fʙʀɪʟʟᴏ §f· §fʟᴇɴᴛɪᴛᴜᴅ ɪɪ §7(5s)",
                        "§dᴜɴɪᴄᴏ ᴀʀᴄᴏ ᴄᴀᴘᴀᴢ ᴅᴇ ʜᴇʀɪʀ ᴀʟ §bʟᴏʙᴏᴛᴏᴍʏ ɢʜᴀѕᴛ",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ"
                ),
                Map.of(Enchantment.POWER, 10, Enchantment.INFINITY, 1, Enchantment.FLAME, 1),
                true));

        // ================== ROYAL BLAZE SET ==================
        // Set completo (helmet+chestplate+leggings+boots) da +10 corazones e inmunidad al
        // darkness vía RoyalBlazeSetManager. Proteccion VII va en cada pieza además del
        // encantamiento propio de cada una.

        ITEMS.add(new GiveItem(Material.NETHERITE_HELMET, "royal_blaze_helmet", "royal_blaze_helmet",
                "&x&D&6&6&5&4&8ʀᴏʏᴀʟ ʙʟᴀᴢᴇ ʜᴇʟᴍᴇᴛ",
                List.of(
                        "§7\"ꜰᴏʀᴊᴀᴅᴏ ᴇɴ ʟᴀ ᴄᴏʀᴏɴᴀ ᴅᴇ ᴜɴ ʀᴇʏ",
                        "§7ǫᴜᴇ ɢᴏʙᴇʀɴᴏ ᴇɴᴛʀᴇ ᴄᴇɴɪᴢᴀs ʏ ꜰᴜᴇɢᴏ.\"",
                        "§f",
                        "§6ѕᴇᴛ: §fʀᴏʏᴀʟ ʙʟᴀᴢᴇ",
                        "§7ᴘʀᴏᴛᴇᴄᴄɪᴏɴ ᴠɪɪ §f· §7ʀᴇѕᴘɪʀᴀᴄɪᴏɴ ɪᴠ §f· §7ᴀꜰɪɴɪᴅᴀᴅ ᴀᴄᴜᴀᴛɪᴄᴀ",
                        "§f",
                        "§dᴀʟ ᴄᴏᴍᴘʟᴇᴛᴀʀ ᴇʟ ѕᴇᴛ:",
                        "§b+10 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇѕ ᴇxᴛʀᴀ",
                        "§fɪɴᴍᴜɴɪᴅᴀᴅ ᴀʟ §5ᴅᴀʀᴋɴᴇѕѕ",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ",
                        "§8ᴅʀᴏᴘ: ᴡɪᴛʜᴇʀ ѕᴋᴇʟᴇᴛᴏɴ ɴᴇᴄʀᴏᴍᴀɴᴄᴇʀ §7(10%)"
                ),
                Map.of(Enchantment.PROTECTION, 7, Enchantment.RESPIRATION, 4, Enchantment.AQUA_AFFINITY, 1),
                true, "chamoydeath:royal_blaze"));

        ITEMS.add(new GiveItem(Material.NETHERITE_CHESTPLATE, "royal_blaze_chestplate", "royal_blaze_chestplate",
                "&x&D&6&6&5&4&8ʀᴏʏᴀʟ ʙʟᴀᴢᴇ ᴄʜᴇѕᴛᴘʟᴀᴛᴇ",
                List.of(
                        "§7\"sᴜ ᴘᴇᴄʜᴏ ᴀʀᴅᴇ ᴄᴏɴ ᴇʟ ᴍɪѕᴍᴏ ꜰᴜᴇɢᴏ",
                        "§7ǫᴜᴇ ᴄᴏɴѕᴜᴍɪᴏ sᴜ ʀᴇɪɴᴏ.\"",
                        "§f",
                        "§6ѕᴇᴛ: §fʀᴏʏᴀʟ ʙʟᴀᴢᴇ",
                        "§7ᴘʀᴏᴛᴇᴄᴄɪᴏɴ ᴠɪɪ",
                        "§f",
                        "§dᴀʟ ᴄᴏᴍᴘʟᴇᴛᴀʀ ᴇʟ ѕᴇᴛ:",
                        "§b+10 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇѕ ᴇxᴛʀᴀ",
                        "§fɪɴᴍᴜɴɪᴅᴀᴅ ᴀʟ §5ᴅᴀʀᴋɴᴇѕѕ",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ",
                        "§8ᴅʀᴏᴘ: ᴍᴀɢᴍᴀʟɪᴛʜ §7(10%)"
                ),
                Map.of(Enchantment.PROTECTION, 7),
                true, "chamoydeath:royal_blaze"));

        ITEMS.add(new GiveItem(Material.NETHERITE_LEGGINGS, "royal_blaze_leggings", "royal_blaze_leggings",
                "&x&D&6&6&5&4&8ʀᴏʏᴀʟ ʙʟᴀᴢᴇ ʟᴇɢɢɪɴɢѕ",
                List.of(
                        "§7\"ѕᴜѕ ᴘᴀѕᴏѕ ɴᴏ ʜᴀᴄᴇɴ ʀᴜɪᴅᴏ,",
                        "§7ɴɪ sɪǫᴜɪᴇʀᴀ ᴇɴ ʟᴏ ᴍᴀѕ ᴘʀᴏꜰᴜɴᴅᴏ ᴅᴇ ʟᴀ ᴍɪɴᴀ.\"",
                        "§f",
                        "§6ѕᴇᴛ: §fʀᴏʏᴀʟ ʙʟᴀᴢᴇ",
                        "§7ᴘʀᴏᴛᴇᴄᴄɪᴏɴ ᴠɪɪ §f· §7ѕᴡɪꜰᴛ ѕɴᴇᴀᴋ ɪɪɪ",
                        "§f",
                        "§dᴀʟ ᴄᴏᴍᴘʟᴇᴛᴀʀ ᴇʟ ѕᴇᴛ:",
                        "§b+10 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇѕ ᴇxᴛʀᴀ",
                        "§fɪɴᴍᴜɴɪᴅᴀᴅ ᴀʟ §5ᴅᴀʀᴋɴᴇѕѕ",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ",
                        "§8ᴅʀᴏᴘ: ʟᴏʙᴏᴛᴏᴍʏ ɢʜᴀѕᴛ §7(10%)"
                ),
                Map.of(Enchantment.PROTECTION, 7, Enchantment.SWIFT_SNEAK, 3),
                true, "chamoydeath:royal_blaze"));

        ITEMS.add(new GiveItem(Material.NETHERITE_BOOTS, "royal_blaze_boots", "royal_blaze_boots",
                "&x&D&6&6&5&4&8ʀᴏʏᴀʟ ʙʟᴀᴢᴇ ʙᴏᴏᴛѕ",
                List.of(
                        "§7\"ᴄᴀᴍɪɴᴀ ѕᴏʙʀᴇ ʟᴀᴠᴀ ᴄᴏᴍᴏ sɪ ꜰᴜᴇʀᴀ ᴛɪᴇʀʀᴀ ꜰɪʀᴍᴇ,",
                        "§7sɪɴ ᴛᴇᴍᴇʀʟᴇ ᴀ ʟᴀ ᴄᴀɪᴅᴀ.\"",
                        "§f",
                        "§6ѕᴇᴛ: §fʀᴏʏᴀʟ ʙʟᴀᴢᴇ",
                        "§7ᴘʀᴏᴛᴇᴄᴄɪᴏɴ ᴠɪɪ §f· §7ꜰᴇᴀᴛʜᴇʀ ꜰᴀʟʟɪɴɢ ᴠ",
                        "§f",
                        "§dᴀʟ ᴄᴏᴍᴘʟᴇᴛᴀʀ ᴇʟ ѕᴇᴛ:",
                        "§b+10 §c❤ §fᴄᴏʀᴀᴢᴏɴᴇѕ ᴇxᴛʀᴀ",
                        "§fɪɴᴍᴜɴɪᴅᴀᴅ ᴀʟ §5ᴅᴀʀᴋɴᴇѕѕ",
                        "§8ɪɴᴅᴇѕᴛʀᴜᴄᴛɪʙʟᴇ",
                        "§8ᴅʀᴏᴘ: ʜᴏɢʟɪɴ ʙʀᴜᴛᴇ §7(10%)"
                ),
                Map.of(Enchantment.PROTECTION, 7, Enchantment.FEATHER_FALLING, 5),
                true, "chamoydeath:royal_blaze_heels"));

        // ================== WEAPONS AND TOOLS UPGRADE ==================
        ITEMS.add(new GiveItem(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE, "weapons_tools_template",
                "&x&A&C&8&D&8&Dᴡ&x&A&3&8&7&9&2ᴇ&x&9&B&8&1&9&8ᴀ&x&9&2&7&A&9&Dᴘ&x&8&9&7&4&A&2ᴏ&x&8&0&6&E&A&7ɴ&x&7&8&6&8&A&Dѕ &x&6&6&5&B&B&7ᴀ&x&5&D&5&5&B&Cɴ&x&5&5&4&F&C&2ᴅ &x&4&3&4&2&C&Cᴛ&x&4&E&4&4&B&Cᴏ&x&5&A&4&6&A&Dᴏ&x&6&5&4&9&9&Dʟ&x&7&0&4&B&8&Dѕ &x&8&7&4&F&6&Eᴜ&x&9&2&5&1&5&Eᴘ&x&9&D&5&3&4&Fɢ&x&A&8&5&6&3&Fʀ&x&B&4&5&8&2&Fᴀ&x&B&F&5&A&2&0ᴅ&x&C&A&5&C&1&0ᴇ",
                List.of(
                        "§7\"ᴜɴ ᴘʟᴀɴᴏ ꜰᴏʀᴊᴀᴅᴏ ᴇɴ ᴇʟ ᴀʟᴍᴀ ᴅᴇ ᴜɴ ᴡɪᴛʜᴇʀ,",
                        "§7ᴄᴀᴘᴀᴢ ᴅᴇ ʟʟᴇᴠᴀʀ ᴀʀᴍᴀs ʏ ʜᴇʀʀᴀᴍɪᴇɴᴛᴀs ᴍᴀs ᴀʟʟᴀ ᴅᴇ sᴜ ʟɪᴍɪᴛᴇ.\"",
                        "§f",
                        "§8ᴜsᴀ ᴇѕᴛᴀ ᴘʟᴀɴᴛɪʟʟᴀ ᴘᴀʀᴀ ᴘᴏᴛᴇɴᴄɪᴀʀ",
                        "§8ᴀʀᴍᴀs ʏ ʜᴇʀʀᴀᴍɪᴇɴᴛᴀs ᴍᴀs ᴀʟʟᴀ ᴅᴇ ʟᴏ ɴᴏʀᴍᴀʟ",
                        "§7ᴇɴ ʟᴀ ᴍᴇѕᴀ ᴅᴇ ʜᴇʀʀᴇʀɪᴀ"
                )));

        ITEMS.add(new GiveItem(Material.WIND_CHARGE, "Breeze Staff", "Breeze Staff",
                "&x&B&9&E&9&F&Fʙʀᴇᴇᴢᴇ sᴛᴀꜰꜰ",
                List.of(
                        "§7\"ᴇʟ ᴠɪᴇɴᴛᴏ ᴅᴇ ᴜɴ ʙʀᴇᴇᴢᴇ, ᴀᴛʀᴀᴘᴀᴅᴏ",
                        "§7ᴘᴀʀᴀ sɪᴇᴍᴘʀᴇ ᴇɴ ᴜɴ sᴏʟᴏ ʙᴀsᴛᴏɴ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fʟᴀɴᴢᴀ ᴜɴᴀ ᴡɪɴᴅ ᴄʜᴀʀɢᴇ",
                        "§7ɴᴜɴᴄᴀ sᴇ ᴀɢᴏᴛᴀ, ᴜsᴀʟᴀ ʟᴀs ᴠᴇᴄᴇs ǫᴜᴇ ǫᴜɪᴇʀᴀs"
                ),
                Map.of(Enchantment.WIND_BURST, 1)));

        ITEMS.add(new GiveItem(Material.POTION, "recall_potion",
                "&x&5&9&F&C&B&4ʀᴇᴄᴀʟʟ ᴘᴏᴛɪᴏɴ",
                List.of(
                        "§7\"ᴄɪᴇʀʀᴀ ʟᴏs ᴏᴊᴏs ʏ ᴘɪᴇɴsᴀ ᴇɴ ᴄᴀsᴀ,",
                        "§7ᴇʟʟᴀ sᴇ ᴇɴᴄᴀʀɢᴀ ᴅᴇʟ ʀᴇsᴛᴏ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fsᴇ ᴄᴏɴsᴜᴍᴇ ᴀʟ ɪɴsᴛᴀɴᴛᴇ",
                        "§7ʏ ᴇsᴘᴇʀᴀ §b10s§7 sɪɴ ʀᴇᴄɪʙɪʀ ᴅᴀɴᴏ",
                        "§7ᴘᴀʀᴀ ᴠᴏʟᴠᴇʀ ᴀ ᴛᴜ ᴘᴜɴᴛᴏ ᴅᴇ ʀᴇsᴘᴀᴡɴ",
                        "§f",
                        "§csɪ ᴛᴇ ɢᴏʟᴘᴇᴀɴ ᴅᴜʀᴀɴᴛᴇ ᴇʟ ᴄᴀɴᴀʟ, sᴇ ᴄᴀɴᴄᴇʟᴀ",
                        "§8sᴇ ᴄᴏɴsᴜᴍᴇ ᴀʟ ᴛᴏᴍᴀʀʟᴀ"
                )));

        // ================== COCONUT ==================
        // Click derecho: aplica "luck" propio que cancela TODO tipo de dano.
        // Si ya tenias el efecto activo, el tiempo se suma en vez de reiniciarse.
        ITEMS.add(new GiveItem(Material.TURTLE_SCUTE, "coconut", "coconut",
                "&x&8&B&5&A&2&Bᴄ&x&9&E&7&4&4&8ᴏ&x&B&2&8&D&6&6ᴄ&x&C&5&A&6&8&4ᴏ&x&D&8&C&0&A&1ɴ&x&E&C&D&A&B&Eᴜ&x&F&F&F&3&D&Cᴛ",
                List.of(
                        "§7\"ᴄᴀʏᴏ ᴅᴇ ᴜɴᴀ ᴘᴀʟᴍᴇʀᴀ ǫᴜᴇ ɴᴜɴᴄᴀ",
                        "§7ᴄʀᴇᴄɪᴏ ᴇɴ ᴇsᴛᴇ ᴍᴜɴᴅᴏ.\"",
                        "§f",
                        "§dᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴀᴄᴛɪᴠᴀ §aᴄᴏᴄᴏɴᴇᴀᴅᴏ §7(7s)",
                        "§fᴍɪᴇɴᴛʀᴀs ᴇsᴛᴇ ᴀᴄᴛɪᴠᴏ ɴᴏ ʀᴇᴄɪʙᴇs §cɴɪɴɢᴜɴ ᴛɪᴘᴏ ᴅᴇ ᴅᴀɴᴏ",
                        "§f",
                        "§7sɪ ʟᴏ ᴜsᴀs ᴅᴇ ɴᴜᴇᴠᴏ, ᴇʟ ᴛɪᴇᴍᴘᴏ §fsᴇ sᴜᴍᴀ",
                        "§8ᴇᴊ: 4s ʀᴇsᴛᴀɴᴛᴇs + 7s = 11s",
                        "§cᴄᴏᴏʟᴅᴏᴡɴ: 1s",
                        "§8sᴇ ᴄᴏɴsᴜᴍᴇ ᴀʟ ᴜsᴀʀsᴇ"
                ),
                Map.of(Enchantment.UNBREAKING, 10)));

        // ================== FYRITE SHIELD ==================
        ITEMS.add(new GiveItem(Material.SHIELD, "fyrite_shield", "fyrite_shield",
                "&x&F&F&D&1&6&6ꜰ&x&F&9&C&4&5&Eʏ&x&F&4&B&7&5&6ʀ&x&E&E&A&B&4&Eɪ&x&E&8&9&E&4&6ᴛ&x&E&3&9&1&3&Eᴇ &x&D&D&8&4&3&6s&x&D&8&7&7&2&Eʜ&x&D&2&6&A&2&6ɪ&x&C&C&5&E&1&Eᴇ&x&C&7&5&1&1&6ʟ&x&C&1&4&4&0&Eᴅ",
                List.of(
                        "§7\"ꜰᴏʀᴊᴀᴅᴏ ᴄᴏɴ ᴇʟ ɴᴜᴄʟᴇᴏ ᴅᴇ ᴜɴ ᴠᴏʟᴄᴀɴ,",
                        "§7ᴅᴇᴠᴜᴇʟᴠᴇ ᴇʟ ɢᴏʟᴘᴇ ᴇɴ ʟʟᴀᴍᴀs.\"",
                        "§f",
                        "§6ᴘᴀsɪᴠᴏ: §fǫᴜɪᴇɴ ᴛᴇ ɢᴏʟᴘᴇᴇ sᴇ §cᴘʀᴇɴᴅᴇ ᴇɴ ꜰᴜᴇɢᴏ",
                        "§7ᴛᴇɴɪᴇɴᴅᴏʟᴏ ᴇɴ ʟᴀ ᴍᴀɴᴏ: §f5s ᴅᴇ ꜰᴜᴇɢᴏ",
                        "§7ʙʟᴏǫᴜᴇᴀɴᴅᴏ ᴀᴄᴛɪᴠᴀᴍᴇɴᴛᴇ: §f8s ᴅᴇ ꜰᴜᴇɢᴏ",
                        "§f",
                        "§8ɪɴᴅᴇsᴛʀᴜᴄᴛɪʙʟᴇ"
                ),
                Map.of(Enchantment.UNBREAKING, 10),
                true));

        // ================== FAIRY PICKAXE (2 variantes) ==================
        // Shift + clic derecho alterna entre la variante fortune (mk2) y silk touch (mk3).
        ITEMS.add(new GiveItem(Material.NETHERITE_PICKAXE, "fairy_pickaxe_mk2", "fairy_pickaxe_mk2",
                "&x&B&9&F&B&C&0ꜰ&x&A&C&F&2&B&7ᴀ&x&A&0&E&A&A&Dɪ&x&9&3&E&1&A&4ʀ&x&8&6&D&8&9&Bʏ &x&7&9&C&F&9&2ᴘ&x&6&D&C&7&8&8ɪ&x&6&0&B&E&7&Fᴄ&x&5&3&B&5&7&6ᴋ&x&4&6&A&C&6&Dᴀ&x&3&A&A&4&6&3x&x&2&D&9&B&5&Aᴇ",
                List.of(
                        "§7\"ᴜɴ ʜᴀᴅᴀ ʙᴇɴᴅɪᴊᴏ ᴇsᴛᴇ ᴘɪᴄᴏ",
                        "§7ᴘᴀʀᴀ ǫᴜᴇ ʟᴀ ᴘɪᴇᴅʀᴀ ᴅᴇ ᴍᴀs ᴅᴇ ʟᴏ ǫᴜᴇ ᴛɪᴇɴᴇ.\"",
                        "§f",
                        "§aᴠᴀʀɪᴀɴᴛᴇ: §fꜰᴏʀᴛᴜɴᴇ",
                        "§7ᴇꜰɪᴄɪᴇɴᴄɪᴀ ᴠɪɪ §f· §7ꜰᴏʀᴛᴜɴᴀ ᴠ",
                        "§f",
                        "§dsʜɪꜰᴛ + ᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴄᴀᴍʙɪᴀ ᴀ §5sɪʟᴋ ᴛᴏᴜᴄʜ",
                        "§cᴄᴏᴏʟᴅᴏᴡɴ ᴅᴇ ᴄᴀᴍʙɪᴏ: 5s",
                        "§8ɪɴᴅᴇsᴛʀᴜᴄᴛɪʙʟᴇ"
                ),
                Map.of(Enchantment.EFFICIENCY, 7, Enchantment.FORTUNE, 5),
                true));

        ITEMS.add(new GiveItem(Material.NETHERITE_PICKAXE, "fairy_pickaxe_mk3", "fairy_pickaxe_mk3",
                "&x&F&9&C&5&F&Fꜰ&x&E&F&B&8&F&Aᴀ&x&E&5&A&A&F&5ɪ&x&D&B&9&D&F&0ʀ&x&D&1&9&0&E&Bʏ &x&C&7&8&2&E&6ᴘ&x&B&D&7&5&E&2ɪ&x&B&3&6&7&D&Dᴄ&x&A&9&5&A&D&8ᴋ&x&9&F&4&D&D&3ᴀ&x&9&5&3&F&C&Ex&x&8&B&3&2&C&9ᴇ",
                List.of(
                        "§7\"ᴜɴ ʜᴀᴅᴀ ʙᴇɴᴅɪᴊᴏ ᴇsᴛᴇ ᴘɪᴄᴏ",
                        "§7ᴘᴀʀᴀ ǫᴜᴇ ɴᴀᴅᴀ sᴇ ʀᴏᴍᴘᴀ ᴀʟ ᴛᴏᴄᴀʀʟᴏ.\"",
                        "§f",
                        "§5ᴠᴀʀɪᴀɴᴛᴇ: §fsɪʟᴋ ᴛᴏᴜᴄʜ",
                        "§7ᴇꜰɪᴄɪᴇɴᴄɪᴀ ᴠɪɪ §f· §7ᴛᴏǫᴜᴇ ᴅᴇ sᴇᴅᴀ",
                        "§f",
                        "§dsʜɪꜰᴛ + ᴄʟɪᴄ ᴅᴇʀᴇᴄʜᴏ: §fᴄᴀᴍʙɪᴀ ᴀ §aꜰᴏʀᴛᴜɴᴇ",
                        "§cᴄᴏᴏʟᴅᴏᴡɴ ᴅᴇ ᴄᴀᴍʙɪᴏ: 5s",
                        "§8ɪɴᴅᴇsᴛʀᴜᴄᴛɪʙʟᴇ"
                ),
                Map.of(Enchantment.EFFICIENCY, 7, Enchantment.SILK_TOUCH, 1),
                true));
    }

    public static List<GiveItem> getAll() {
        return ITEMS;
    }

    /** Busca un item por su id interno (normalmente el customModelData, salvo que reuse una textura). */
    public static Optional<GiveItem> getById(String id) {
        return ITEMS.stream().filter(item -> item.getId().equalsIgnoreCase(id)).findFirst();
    }
}