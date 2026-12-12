package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.util.ForceTickEntityData;
import com.pla.annoyinglib.util.ProgressionData;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.stream.Collectors;

@EventBusSubscriber(modid = AnnoyingVillagers.MODID)
public final class LegacyContentMigration {
    private LegacyContentMigration() {}

    public static void registerAliases(IEventBus bus) {
        addAliases(bus, Registries.ITEM, "annoyinglib",
                "diamond_armblade", "diamond_attractor_sword", "diamond_battleaxe", "diamond_blaster_sword",
                "diamond_blaster_sword_ability", "diamond_chipped_longsword", "diamond_claw", "diamond_falchion",
                "diamond_great_falchion", "diamond_greataxe", "diamond_greatsword", "diamond_halberd",
                "diamond_knife", "diamond_knight_sword", "diamond_laevateinn", "diamond_longsword", "diamond_mace",
                "diamond_moon_blade", "diamond_sabre", "diamond_sickle", "diamond_warblade",
                "double_diamond_glaive", "enchanted_arrow", "golden_longsword", "golden_mace", "golden_moon_blade",
                "hooked_diamond_sword", "hooked_golden_sword", "hooked_iron_sword", "inventory_viewer",
                "iron_cleaver", "iron_longsword", "iron_sickle", "jade_sword", "jessica_the_dark_shield", "knife",
                "red_diamond_sword", "ruby_greatsword", "ruby_longsword", "twin_diamond_spear");
        addAliases(bus, Registries.ITEM, "herobrine_vessels",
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
                "null_spawn_egg", "null_sword", "null_weapon", "obsidian_sledgehammer", "obsidian_weapon",
                "reaper_herobrine_spawn_egg", "shadow_herobrine_clone_spawn_egg", "shadow_herobrine_spawn_egg",
                "shadow_obsidian_burst", "shadow_obsidian_pillar", "shadow_obsidian_straight",
                "shadow_obsidian_sword", "shadow_obsidian_weapon", "sledgehammer_herobrine_spawn_egg",
                "swordsman_herobrine_spawn_egg", "transporter_fragment", "transporter_herobrine_clone_spawn_egg",
                "warden_axe", "obsidian", "shadow_obsidian", "shadow_obsidian_long_pillar",
                "shadow_obsidian_middle_pillar", "shadow_obsidian_short_pillar");
        addAliases(bus, Registries.ENTITY_TYPE, "annoyinglib",
                "block_projectile", "enchanted_arrow", "floating_look_block", "item_projectile",
                "rising_wall_block", "shockwave_block");
        addAliases(bus, Registries.ENTITY_TYPE, "herobrine_vessels",
                "aegis_herobrine", "armored_herobrine", "av_warden", "black_hole", "dragon_beam=dragon_thunder",
                "dragon_meteorite=herobrine_meteorite", "elite_herobrine_knocked", "ender_aegis_projectile",
                "glaive_herobrine", "herobrine_7", "herobrine_clone", "herobrine_dragon", "herobrine_greg",
                "infected_chris", "infected_player_npc", "infected_the_most_moist_burrit0", "low_herobrine_clone",
                "low_shadow_herobrine_clone", "null", "null_axe", "null_hoe", "null_pickaxe", "null_shovel",
                "null_skeleton", "null_sword", "portal", "projectile_enchanted_ender_pearl", "reaper_herobrine",
                "shadow_herobrine", "shadow_herobrine_clone", "sledgehammer_herobrine", "snake_blade",
                "swordsman_herobrine", "transporter_herobrine_clone", "vacuum_slice=void_slash");
        addAliases(bus, Registries.BLOCK, "annoyinglib",
                "fracture_block");
        addAliases(bus, Registries.BLOCK, "herobrine_vessels",
                "crying_obsidian", "end_fire", "obsidian", "shadow_obsidian", "shadow_obsidian_long_pillar",
                "shadow_obsidian_middle_pillar", "shadow_obsidian_short_pillar");
        addAliases(bus, Registries.BLOCK_ENTITY_TYPE, "annoyinglib",
                "fracture_block");
        addAliases(bus, Registries.BLOCK_ENTITY_TYPE, "herobrine_vessels",
                "crying_obsidian", "obsidian", "shadow_obsidian", "shadow_obsidian_long_pillar",
                "shadow_obsidian_middle_pillar", "shadow_obsidian_short_pillar");
        addAliases(bus, Registries.PARTICLE_TYPE, "annoyinglib",
                "big_splash", "ground_slam", "hit_blunt", "smoke_wave", "spark", "white_afterimage");
        addAliases(bus, Registries.PARTICLE_TYPE, "herobrine_vessels",
                "ender", "full_cowl", "glowing_eyes", "light", "meteorite_trail", "null", "pe");
        addAliases(bus, Registries.SOUND_EVENT, "annoyinglib",
                "blade_hit", "blunt_hit", "clash", "diamond_attractor", "electric_shoot", "ender_shot",
                "ground_slam", "hard_greatsword_skill", "heavy_attack_start", "heavy_hit", "muffled_boom",
                "ob_place", "obsidian_hit", "obsidian_place", "pop", "roll", "sword_whoosh", "whoosh",
                "whoosh_sharp", "zombie_say");
        addAliases(bus, Registries.SOUND_EVENT, "herobrine_vessels",
                "armored_herobrine_say", "armored_herobrine_say_on_death", "beam_breath=thunder_breath",
                "elite_herobrine_say", "elite_herobrine_say_second_form_release",
                "elite_herobrine_weapon_screaming", "entity.black_hole.ambient", "entity.black_hole.charge",
                "entity.black_hole.vanish", "entity.dragon.ambient", "entity.dragon.death", "entity.dragon.step",
                "entity.dragon.thunder_shoot", "greg_requesting_assistance", "herobrine_clone_say",
                "herobrine_clone_say_on_death", "herobrine_clone_say_on_hurt", "herobrine_clone_say_on_spawn",
                "herobrine_understood", "infected_the_most_moisburrit0_say_on_spawn",
                "knocked_elite_herobrine_say_on_being_eaten", "knocked_elite_herobrine_say_on_spawn", "null_say",
                "portal_ambient", "portal_enter", "portal_exit", "portal_fizzle", "portal_natural", "portal_open",
                "portal_summon", "reaper_fire", "reaper_summon", "self_requesting_assistance",
                "shadow_herobrine_say_obsidian_machine_gun", "shadow_herobrine_say_on_phase_2",
                "shadow_herobrine_say_on_spawn", "sledge_hammer");
        addAliases(bus, Registries.MOB_EFFECT, "herobrine_vessels",
                "ground_stuck", "herobrine");
        addAliases(bus, Registries.MENU, "annoyinglib",
                "inventory_viewer");
    }

    private static <T> void addAliases(IEventBus bus, ResourceKey<Registry<T>> key, String owner, String... paths) {
        DeferredRegister<T> aliases = DeferredRegister.create(key, AnnoyingVillagers.MODID);
        for (String path : paths) {
            String[] names = path.split("=", 2);
            String target = names.length == 2 ? names[1] : names[0];
            aliases.addAlias(ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, names[0]),
                    ResourceLocation.fromNamespaceAndPath(owner, target));
        }
        aliases.register(bus);
    }

    @SubscribeEvent
    public static void migrateProgression(ServerStartingEvent event) {
        var storage = event.getServer().overworld().getDataStorage();
        LegacyProgression legacy = storage.get(new SavedData.Factory<>(LegacyProgression::new, (tag, registries) -> new LegacyProgression(tag), null), "annoyingvillagers_progression");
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

        private LegacyProgression() {
            this(new CompoundTag());
        }

        private LegacyProgression(CompoundTag tag) {
            this.tag = tag;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            return tag.merge(this.tag);
        }
    }

    @SubscribeEvent
    public static void migrateForceTickData(ServerStartingEvent event) {
        var server = event.getServer();
        var storage = server.overworld().getDataStorage();
        ForceTickEntityData old = storage.get(new SavedData.Factory<>(ForceTickEntityData::new, (tag, registries) -> ForceTickEntityData.load(tag), null), "annoyingvillagers_force_tick_entities");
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
