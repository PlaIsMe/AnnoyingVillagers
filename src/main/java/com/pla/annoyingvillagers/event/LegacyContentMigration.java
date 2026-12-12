package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.util.ForceTickEntityData;
import com.pla.annoyinglib.util.ProgressionData;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = AnnoyingVillagers.MODID)
public final class LegacyContentMigration {
    private static final String LIBRARY = "annoyinglib";
    private static final String VESSELS = "herobrine_vessels";
    private static final Map<String, String> RENAMED = Map.of(
            "vacuum_slice", "void_slash",
            "dragon_beam", "dragon_thunder",
            "dragon_meteorite", "herobrine_meteorite",
            "beam_breath", "thunder_breath"
    );

    private LegacyContentMigration() {}

    @SubscribeEvent
    public static void remapContent(MissingMappingsEvent event) {
        remap(event, ForgeRegistries.ITEMS, LIBRARY, Set.of(
                "diamond_armblade", "diamond_attractor_sword", "diamond_battleaxe", "diamond_blaster_sword",
                "diamond_blaster_sword_ability", "diamond_chipped_longsword", "diamond_claw",
                "diamond_falchion", "diamond_great_falchion", "diamond_greataxe", "diamond_greatsword",
                "diamond_halberd", "diamond_knife", "diamond_knight_sword", "diamond_laevateinn",
                "diamond_longsword", "diamond_mace", "diamond_moon_blade", "diamond_sabre", "diamond_sickle",
                "diamond_warblade", "double_diamond_glaive", "enchanted_arrow", "golden_longsword",
                "golden_mace", "golden_moon_blade", "hooked_diamond_sword", "hooked_golden_sword",
                "hooked_iron_sword", "inventory_viewer", "iron_cleaver", "iron_longsword", "iron_sickle",
                "jade_sword", "jessica_the_dark_shield", "knife", "red_diamond_sword", "ruby_greatsword",
                "ruby_longsword", "twin_diamond_spear"
        ));
        remap(event, ForgeRegistries.ENTITY_TYPES, LIBRARY, Set.of(
                "enchanted_arrow", "floating_look_block", "item_projectile", "rising_wall_block",
                "shockwave_block"
        ));
        remap(event, ForgeRegistries.MENU_TYPES, LIBRARY, Set.of("inventory_viewer"));
        remap(event, ForgeRegistries.BLOCKS, LIBRARY, Set.of("fracture_block"));
        remap(event, ForgeRegistries.BLOCK_ENTITY_TYPES, LIBRARY, Set.of("fracture_block"));
        remap(event, ForgeRegistries.PARTICLE_TYPES, LIBRARY, Set.of(
                "big_splash", "ground_slam", "hit_blunt", "smoke_wave", "spark", "white_afterimage"
        ));
        remap(event, ForgeRegistries.SOUND_EVENTS, LIBRARY, Set.of(
                "blade_hit", "blunt_hit", "clash", "diamond_attractor", "electric_shoot", "ender_shot",
                "ground_slam", "hard_greatsword_skill", "heavy_attack_start", "heavy_hit", "muffled_boom", "ob_place", "pop", "roll",
                "sword_whoosh", "whoosh", "whoosh_sharp", "zombie_say"
        ));

        remap(event, ForgeRegistries.ITEMS, Set.of(
                "aegis_herobrine_spawn_egg", "armored_herobrine_spawn_egg", "bedrock_weapon",
                "broken_diamond_boots", "broken_diamond_chestplate", "broken_diamond_helmet",
                "broken_diamond_leggings", "demoniac_voltage_reaver", "demoniac_voltage_reaver_blade",
                "demoniac_voltage_reaver_fragment", "demoniac_voltage_reaver_hilt", "elite_obsidian",
                "elite_obsidian_big", "elite_obsidian_body", "elite_obsidian_long", "enchanted_ender_pearl",
                "ender_aegis", "ender_aegis_projectile", "ender_glaive", "ender_slayer_scythe",
                "glaive_herobrine_spawn_egg", "herobrine_7_spawn_egg", "herobrine_clone_spawn_egg",
                "herobrine_ender_eye", "herobrine_greg_spawn_egg", "herobrine_obsidian_diamond_chestplate",
                "herobrine_obsidian_diamond_helmet", "low_herobrine_clone_spawn_egg",
                "low_shadow_herobrine_clone_spawn_egg", "null_axe", "null_hoe", "null_pickaxe", "null_shovel",
                "null_spawn_egg", "null_sword", "null_weapon", "obsidian", "obsidian_sledgehammer",
                "obsidian_weapon", "reaper_herobrine_spawn_egg", "shadow_herobrine_clone_spawn_egg",
                "shadow_herobrine_spawn_egg", "shadow_obsidian_burst", "shadow_obsidian",
                "shadow_obsidian_long_pillar", "shadow_obsidian_middle_pillar", "shadow_obsidian_pillar",
                "shadow_obsidian_short_pillar", "shadow_obsidian_straight", "shadow_obsidian_sword",
                "shadow_obsidian_weapon", "sledgehammer_herobrine_spawn_egg", "swordsman_herobrine_spawn_egg",
                "transporter_fragment", "transporter_herobrine_clone_spawn_egg", "warden_axe",
                "crying_obsidian"
        ));
        remap(event, ForgeRegistries.BLOCKS, Set.of(
                "crying_obsidian", "end_fire", "obsidian", "shadow_obsidian", "shadow_obsidian_long_pillar",
                "shadow_obsidian_middle_pillar", "shadow_obsidian_short_pillar"
        ));
        remap(event, ForgeRegistries.BLOCK_ENTITY_TYPES, Set.of(
                "crying_obsidian", "obsidian", "shadow_obsidian", "shadow_obsidian_long_pillar",
                "shadow_obsidian_middle_pillar", "shadow_obsidian_short_pillar"
        ));
        remap(event, ForgeRegistries.ENTITY_TYPES, Set.of(
                "aegis_herobrine", "armored_herobrine", "av_warden", "black_hole", "dragon_beam",
                "dragon_meteorite", "elite_herobrine_knocked", "ender_aegis_projectile", "glaive_herobrine",
                "herobrine_7", "herobrine_clone", "herobrine_dragon", "herobrine_greg", "infected_chris",
                "infected_player_npc", "infected_the_most_moist_burrit0", "low_herobrine_clone",
                "low_shadow_herobrine_clone", "null", "null_axe", "null_hoe", "null_pickaxe", "null_shovel",
                "null_skeleton", "null_sword", "portal", "projectile_enchanted_ender_pearl",
                "reaper_herobrine", "shadow_herobrine", "shadow_herobrine_clone", "sledgehammer_herobrine",
                "snake_blade", "swordsman_herobrine", "transporter_herobrine_clone", "vacuum_slice"
        ));
        remap(event, ForgeRegistries.MOB_EFFECTS, Set.of(
                "ground_stuck", "herobrine"
        ));
        remap(event, ForgeRegistries.SOUND_EVENTS, Set.of(
                "armored_herobrine_say", "armored_herobrine_say_on_death", "beam_breath",
                "elite_herobrine_say", "elite_herobrine_say_second_form_release",
                "elite_herobrine_weapon_screaming", "entity.black_hole.ambient", "entity.black_hole.charge",
                "entity.black_hole.vanish", "entity.dragon.ambient", "entity.dragon.death",
                "entity.dragon.step", "entity.dragon.thunder_shoot", "greg_requesting_assistance",
                "herobrine_clone_say", "herobrine_clone_say_on_death", "herobrine_clone_say_on_hurt",
                "herobrine_clone_say_on_spawn", "herobrine_understood",
                "infected_the_most_moisburrit0_say_on_spawn", "knocked_elite_herobrine_say_on_being_eaten",
                "knocked_elite_herobrine_say_on_spawn", "null_say", "portal_ambient", "portal_enter",
                "portal_exit", "portal_fizzle", "portal_natural", "portal_open", "portal_summon",
                "reaper_fire", "reaper_summon", "self_requesting_assistance",
                "shadow_herobrine_say_obsidian_machine_gun", "shadow_herobrine_say_on_phase_2",
                "shadow_herobrine_say_on_spawn", "sledge_hammer"
        ));
        remap(event, ForgeRegistries.PARTICLE_TYPES, Set.of(
                "ender", "full_cowl", "glowing_eyes", "light", "meteorite_trail", "null", "pe"
        ));
    }

    private static <T> void remap(MissingMappingsEvent event, IForgeRegistry<T> registry, Set<String> movedPaths) {
        remap(event, registry, VESSELS, movedPaths);
    }

    private static <T> void remap(MissingMappingsEvent event, IForgeRegistry<T> registry, String namespace, Set<String> movedPaths) {
        for (var mapping : event.getMappings(registry.getRegistryKey(), AnnoyingVillagers.MODID)) {
            String path = mapping.getKey().getPath();
            if (!movedPaths.contains(path)) continue;
            ResourceLocation destination = ResourceLocation.fromNamespaceAndPath(namespace, RENAMED.getOrDefault(path, path));
            if (registry.containsKey(destination)) mapping.remap(registry.getValue(destination));
        }
    }

    @SubscribeEvent
    public static void migrateProgression(ServerStartingEvent event) {
        var storage = event.getServer().overworld().getDataStorage();
        LegacyProgression legacy = storage.get(LegacyProgression::new, "annoyingvillagers_progression");
        if (legacy == null || legacy.tag.getBoolean("MigratedToAnnoyingLib")) return;

        ProgressionData old = ProgressionData.load(legacy.tag);
        ProgressionData current = ProgressionData.get(event.getServer());
        if (!current.isManualDifficulty()) {
            if (old.isManualDifficulty()) {
                current.setDifficulty(old.getDifficulty());
            } else {
                current.increaseDifficulty(old.getDifficulty());
            }
        }
        storage.save();
        legacy.tag.putBoolean("MigratedToAnnoyingLib", true);
        legacy.setDirty();
    }

    private static final class LegacyProgression extends SavedData {
        private final CompoundTag tag;

        private LegacyProgression(CompoundTag tag) {
            this.tag = tag;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            return tag.merge(this.tag);
        }
    }

    @SubscribeEvent
    public static void migrateForceTickData(ServerStartingEvent event) {
        var server = event.getServer();
        var storage = server.overworld().getDataStorage();
        ForceTickEntityData old = storage.get(ForceTickEntityData::load, "annoyingvillagers_force_tick_entities");
        if (old == null) return;
        List<ForceTickEntityData.Entry> entries = old.entries();
        if (entries.isEmpty()) return;

        ForceTickEntityData current = ForceTickEntityData.get(server);
        var known = current.entries().stream().map(ForceTickEntityData.Entry::id).collect(Collectors.toSet());
        for (var entry : entries) {
            if (known.add(entry.id())) current.put(entry.id(), entry.dimension(), entry.center());
        }

        // Persist the imported coordinates before clearing the legacy record.
        storage.save();
        for (var entry : entries) old.remove(entry.id());
    }
}
