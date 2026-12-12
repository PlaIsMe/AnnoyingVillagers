package com.pla.annoyingvillagers.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class AnnoyingVillagersConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    public static ModConfigSpec.BooleanValue NPC_PREFIX;
    public static ModConfigSpec.BooleanValue REMOTE_NPC_DEPARTURE_ENABLED;
    public static ModConfigSpec.IntValue REMOTE_NPC_DEPARTURE_MIN_MINUTES;
    public static ModConfigSpec.IntValue REMOTE_NPC_DEPARTURE_MAX_MINUTES;

    public static ModConfigSpec.ConfigValue<Double> ANGRY_STEVE_CHANCE;
    public static ModConfigSpec.ConfigValue<Integer> ANGRY_STEVE_LEAVE_MIN_TIME;
    public static ModConfigSpec.ConfigValue<Integer> ANGRY_STEVE_LEAVE_MAX_TIME;
    public static ModConfigSpec.ConfigValue<Integer> BLUE_DEMON_LEAVE_MIN_TIME;
    public static ModConfigSpec.ConfigValue<Integer> BLUE_DEMON_LEAVE_MAX_TIME;
    public static ModConfigSpec.ConfigValue<Boolean> TRIDENT_FESTIVAL_CAN_BREAK_BLOCK;
    public static ModConfigSpec.ConfigValue<Boolean> TURN_ON_NPC_CHAT;
    public static ModConfigSpec.ConfigValue<Boolean> TURN_ON_NPC_VOICE;
    public static ModConfigSpec.ConfigValue<Boolean> AV_MOB_CAN_BURN_ITEM;
    public static ModConfigSpec.ConfigValue<List<? extends String>> WEAPON_DISARMS_AFFECTED_ENTITY_TYPES;
    public static ModConfigSpec.ConfigValue<List<? extends String>> WEAPON_DISARMS_BLACKLIST;

    static {
        NPC_PREFIX = BUILDER.comment(
                        "Show the gray [NPC] prefix for Steve, Alex and Chris in the multiplayer player list.",
                        "Disabled by default so these NPCs look like normal players in the list.")
                .define("npcPrefix", false);

        BUILDER.push("remoteNpcDeparture");
        REMOTE_NPC_DEPARTURE_ENABLED = BUILDER.comment("Allow force-ticked NPCs to leave when no external chunk loader covers them.")
                .define("enabled", true);
        REMOTE_NPC_DEPARTURE_MIN_MINUTES = BUILDER.comment("Minimum unattended online simulation time in minutes. Counts only while this NPC owns a force ticket.")
                .defineInRange("minMinutes", 10, 1, 10080);
        REMOTE_NPC_DEPARTURE_MAX_MINUTES = BUILDER.comment("Maximum unattended time in minutes. External loading resets the timer; reversed bounds are normalized.")
                .defineInRange("maxMinutes", 30, 1, 10080);
        BUILDER.pop();

        ANGRY_STEVE_CHANCE = BUILDER.comment(
                        "Chance for Steve to be Angry after getting killed")
                .defineInRange("angrySteveChance", 0.2, 0, 1);

        ANGRY_STEVE_LEAVE_MIN_TIME = BUILDER.comment(
                        "The minimum value (in minutes) for Angry Steve's random leave time. This value should be lower than or equal the maximum. " +
                                "After a random time between min and max, Angry Steve will feel exhausted and leave the game.")
                .defineInRange("angrySteveLeaveMinTime", 60, 1, 10080);

        ANGRY_STEVE_LEAVE_MAX_TIME = BUILDER.comment(
                        "The maximum value (in minutes) for Angry Steve's random leave time. This value should be greater than or equal to the minimum. " +
                                "After a random time between min and max, Angry Steve will feel exhausted and leave the game.")
                .defineInRange("angrySteveLeaveMaxTime", 300, 1, 10080);

        BLUE_DEMON_LEAVE_MIN_TIME = BUILDER.comment(
                        "The minimum value (in minutes) for Blue Demon's random leave time. This value should be lower than or equal the maximum. " +
                                "After a random time between min and max, Blue Demon will feel bored and go away.\"")
                .defineInRange("blueDemonLeaveMinTime", 60, 1, 10080);

        BLUE_DEMON_LEAVE_MAX_TIME = BUILDER.comment(
                        "The maximum value (in minutes) for Blue Demon's random leave time. This value should be greater than or equal to the minimum. " +
                                "After a random time between min and max, Blue Demon will feel bored and go away.")
                .defineInRange("blueDemonLeaveMaxTime", 300, 1, 10080);

        TRIDENT_FESTIVAL_CAN_BREAK_BLOCK = BUILDER.comment(
                        "Make Trident Festival can break block")
                .define("tridentFestivalCanBreakBlock", true);

        TURN_ON_NPC_CHAT = BUILDER.comment(
                        "Turn on all chatting for NPC")
                .define("turnOnNpcChat", true);

        TURN_ON_NPC_VOICE = BUILDER.comment(
                        "Turn on all voice for NPC")
                .define("turnOnNpcVoice", true);

        AV_MOB_CAN_BURN_ITEM = BUILDER.comment(
                        "Enable burning items ability for all of Av NPCs and Mobs")
                .define("AvMobCanBurnItem", true);

        WEAPON_DISARMS_AFFECTED_ENTITY_TYPES = BUILDER.comment(
                        "Living entity types whose held weapons can be disarmed")
                .defineListAllowEmpty(
                        "affectedEntityTypes",
                        List.of(
                                "minecraft:player",
                                "minecraft:zombie",
                                "minecraft:skeleton",
                                "smart_npc:player_npc",
                                "herobrine_vessels:low_herobrine_clone",
                                "herobrine_vessels:low_shadow_herobrine_clone",
                                "annoyingvillagers:villager_scout",
                                "annoyingvillagers:villager_scout_captain",
                                "annoyingvillagers:blue_villager_knight",
                                "annoyingvillagers:green_villager_knight",
                                "annoyingvillagers:red_villager_knight",
                                "annoyingvillagers:purple_villager_knight"
                        ),
                        AnnoyingVillagersConfig::validResourceOrTagOrNamespace
                );

        WEAPON_DISARMS_BLACKLIST = BUILDER.comment(
                        "Weapons/items that cannot be disarmed")
                .defineListAllowEmpty(
                        "weaponBlacklist",
                        List.of(
                                "minecraft:wooden_sword",
                                "minecraft:wooden_shovel",
                                "minecraft:wooden_pickaxe",
                                "minecraft:wooden_axe",
                                "minecraft:wooden_hoe",
                                "minecraft:stone_sword",
                                "minecraft:stone_shovel",
                                "minecraft:stone_pickaxe",
                                "minecraft:stone_axe",
                                "minecraft:stone_hoe",
                                "annoyingvillagers:legendary_sword",
                                "herobrine_vessels:demoniac_voltage_reaver",
                                "herobrine_vessels:shadow_obsidian_weapon",
                                "herobrine_vessels:obsidian_weapon",
                                "herobrine_vessels:bedrock_weapon",
                                "annoyingvillagers:crafting_table",
                                "annoyingvillagers:wooden_door",
                                "annoyingvillagers:ladder",
                                "annoyingvillagers:trapdoor",
                                "herobrine_vessels:null_weapon",
                                "herobrine_vessels:shadow_obsidian_pillar",
                                "herobrine_vessels:ender_glaive",
                                "herobrine_vessels:ender_slayer_scythe",
                                "herobrine_vessels:demoniac_voltage_reaver",
                                "herobrine_vessels:obsidian_sledgehammer",
                                "herobrine_vessels:shadow_obsidian_sword",
                                "herobrine_vessels:warden_axe",
                                "annoyingvillagers:blue_demon_trident",
                                "annoyingvillagers:darkness_sword",
                                "annoyingvillagers:red_steel_axe",
                                "annoyingvillagers:holy_llama_hammer",
                                "annoyingvillagers:woopie_the_sword",
                                "annoyinglib:jessica_the_dark_shield"
                        ),
                        AnnoyingVillagersConfig::validResourceOrTagOrNamespace
                );
        SPEC = BUILDER.build();
    }

    private static boolean validResourceOrTagOrNamespace(Object object) {
        if (!(object instanceof String value)) {
            return false;
        }

        if (value.isBlank()) {
            return false;
        }

        if (value.startsWith("#")) {
            return ResourceLocation.tryParse(value.substring(1)) != null;
        }

        if (value.endsWith(":*")) {
            String namespace = value.substring(0, value.length() - 2);
            return ResourceLocation.isValidNamespace(namespace);
        }

        if (!value.contains(":")) {
            return ResourceLocation.isValidNamespace(value);
        }

        return ResourceLocation.tryParse(value) != null;
    }
}
