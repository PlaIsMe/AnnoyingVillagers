package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.item.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

public class AnnoyingVillagersModItems {
    public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(BuiltInRegistries.ITEM, AnnoyingVillagers.MODID);

    private static DeferredHolder<Item, Item> registerSpawnEgg(String name, Supplier<? extends EntityType<? extends Mob>> entityType) {
        return REGISTRY.register(name, () -> new DeferredSpawnEggItem(entityType, 0xFFFFFF, 0xFFFFFF, new Properties()));
    }

    // Spawn egg
    public static final DeferredHolder<Item, Item> BLUE_DEMON_SPAWN_EGG = registerSpawnEgg("blue_demon_spawn_egg", AnnoyingVillagersModEntities.BLUE_DEMON);
    public static final DeferredHolder<Item, Item> VILLAGER_SCOUT_SPAWN_EGG = registerSpawnEgg("villager_scout_spawn_egg", AnnoyingVillagersModEntities.VILLAGER_SCOUT);
    public static final DeferredHolder<Item, Item> VILLAGER_SCOUT_CAPTAIN_SPAWN_EGG = registerSpawnEgg("villager_scout_captain_spawn_egg", AnnoyingVillagersModEntities.VILLAGER_SCOUT_CAPTAIN);
    public static final DeferredHolder<Item, Item> BLUE_VILLAGER_KNIGHT_SPAWN_EGG = registerSpawnEgg("blue_villager_knight_spawn_egg", AnnoyingVillagersModEntities.BLUE_VILLAGER_KNIGHT);
    public static final DeferredHolder<Item, Item> GREEN_VILLAGER_KNIGHT_SPAWN_EGG = registerSpawnEgg("green_villager_knight_spawn_egg", AnnoyingVillagersModEntities.GREEN_VILLAGER_KNIGHT);
    public static final DeferredHolder<Item, Item> RED_VILLAGER_KNIGHT_SPAWN_EGG = registerSpawnEgg("red_villager_knight_spawn_egg", AnnoyingVillagersModEntities.RED_VILLAGER_KNIGHT);
    public static final DeferredHolder<Item, Item> PURPLE_VILLAGER_KNIGHT_SPAWN_EGG = registerSpawnEgg("purple_villager_knight_spawn_egg", AnnoyingVillagersModEntities.PURPLE_VILLAGER_KNIGHT);
    public static final DeferredHolder<Item, Item> STEVE_SPAWN_EGG = registerSpawnEgg("steve_spawn_egg", AnnoyingVillagersModEntities.STEVE);
    public static final DeferredHolder<Item, Item> ANGRY_STEVE_SPAWN_EGG = registerSpawnEgg("angry_steve_spawn_egg", AnnoyingVillagersModEntities.ANGRY_STEVE);
    public static final DeferredHolder<Item, Item> ALEX_SPAWN_EGG = registerSpawnEgg("alex_spawn_egg", AnnoyingVillagersModEntities.ALEX);
    public static final DeferredHolder<Item, Item> JEV_SPAWN_EGG = registerSpawnEgg("jev_spawn_egg", AnnoyingVillagersModEntities.JEV);
    public static final DeferredHolder<Item, Item> CHRIS_SPAWN_EGG = registerSpawnEgg("chris_spawn_egg", AnnoyingVillagersModEntities.CHRIS);
    public static final DeferredHolder<Item, Item> IRON_GOLEM_WARRIOR_SPAWN_EGG = registerSpawnEgg("iron_golem_warrior_spawn_egg", AnnoyingVillagersModEntities.IRON_GOLEM_WARRIOR);
    // ------------------------------

    // Misc item
    public static final DeferredHolder<Item, Item> ENCHANT_BED_ITEM = AnnoyingVillagersModItems.REGISTRY.register("enchant_bed_item", EnchantBedItem::new);
    public static final DeferredHolder<Item, Item> ADVANCED_FISHING_ROD = AnnoyingVillagersModItems.REGISTRY.register("advanced_fishing_rod", AdvancedFishingRod::new);
    public static final DeferredHolder<Item, Item> TONY_THE_FISHING_ROD = AnnoyingVillagersModItems.REGISTRY.register("tony_the_fishing_rod", TonyTheFishingRod::new);
    public static final DeferredHolder<Item, Item> HOOK_GUN = AnnoyingVillagersModItems.REGISTRY.register("hook_gun", HookGunItem::new);
    public static final DeferredHolder<Item, Item> VILLAGER_HEAD = AnnoyingVillagersModItems.REGISTRY.register("villager_head", VillagerHeadItem::new);
    public static final DeferredHolder<Item, Item> JEV_GLASSES = AnnoyingVillagersModItems.REGISTRY.register("jev_glasses", JevGlassesItem::new);
    public static final DeferredHolder<Item, Item> JEV_BOOK = AnnoyingVillagersModItems.REGISTRY.register("jev_book", JevBookItem::new);
    public static final DeferredHolder<Item, Item> JEV_PENCIL = AnnoyingVillagersModItems.REGISTRY.register("jev_pencil", JevPencilItem::new);
    public static final DeferredHolder<Item, Item> POISON_EGG_ITEM = AnnoyingVillagersModItems.REGISTRY.register("poison_egg", PoisonEggItem::new);
    public static final DeferredHolder<Item, Item> VILLAGER_SCOUT_HELMET_FIX = AnnoyingVillagersModItems.REGISTRY.register("villager_scout_helmet_fix", VillagerScoutHelmetFixItem::new);
    public static final DeferredHolder<Item, Item> RED_VILLAGER_KNIGHT_HELMET_FIX = AnnoyingVillagersModItems.REGISTRY.register("red_villager_knight_helmet_fix", RedVillagerKnightHelmetFixItem::new);
    public static final DeferredHolder<Item, Item> BLUE_VILLAGER_KNIGHT_HELMET_FIX = AnnoyingVillagersModItems.REGISTRY.register("blue_villager_knight_helmet_fix", BlueVillagerKnightHelmetFixItem::new);
    public static final DeferredHolder<Item, Item> GREEN_VILLAGER_KNIGHT_HELMET_FIX = AnnoyingVillagersModItems.REGISTRY.register("green_villager_knight_helmet_fix", GreenVillagerKnightHelmetFixItem::new);
    public static final DeferredHolder<Item, Item> PURPLE_VILLAGER_KNIGHT_HELMET_FIX = AnnoyingVillagersModItems.REGISTRY.register("purple_villager_knight_helmet_fix", PurpleVillagerKnightHelmetFixItem::new);
    // ------------------------------

    // Gems
    public static final DeferredHolder<Item, Item> COMPRESSED_DIAMOND = AnnoyingVillagersModItems.REGISTRY.register("compressed_diamond", CompressedDiamondItem::new);
    public static final DeferredHolder<Item, Item> RUBY = AnnoyingVillagersModItems.REGISTRY.register("ruby", RubyItem::new);
    public static final DeferredHolder<Item, Item> DARK_NETHERITE = AnnoyingVillagersModItems.REGISTRY.register("dark_netherite", DarkNetheriteItem::new);
    public static final DeferredHolder<Item, Item> PURPLE_GEM = AnnoyingVillagersModItems.REGISTRY.register("purple_gem", PurpleGemItem::new);
    // ------------------------------

    // Weapon
    public static final DeferredHolder<Item, Item> LEGENDARY_SWORD = AnnoyingVillagersModItems.REGISTRY.register("legendary_sword", LegendarySwordItem::new);
    public static final DeferredHolder<Item, Item> CRAFTING_TABLE = AnnoyingVillagersModItems.REGISTRY.register("crafting_table", CraftingTableItem::new);
    public static final DeferredHolder<Item, Item> WOODEN_DOOR = AnnoyingVillagersModItems.REGISTRY.register("wooden_door", WoodenDoorItem::new);
    public static final DeferredHolder<Item, Item> LADDER = AnnoyingVillagersModItems.REGISTRY.register("ladder", LadderItem::new);
    public static final DeferredHolder<Item, Item> TRAPDOOR = AnnoyingVillagersModItems.REGISTRY.register("trapdoor", TrapdoorItem::new);
    public static final DeferredHolder<Item, Item> DESTRUCTION_EYE = AnnoyingVillagersModItems.REGISTRY.register("destruction_eye", DestructionEyeItem::new);
    public static final DeferredHolder<Item, Item> BLUE_DEMON_TRIDENT = AnnoyingVillagersModItems.REGISTRY.register("blue_demon_trident", BlueDemonTridentItem::new);
    public static final DeferredHolder<Item, Item> DARKNESS_SWORD = AnnoyingVillagersModItems.REGISTRY.register("darkness_sword", DarknessSwordItem::new);
    public static final DeferredHolder<Item, Item> RED_STEEL_AXE = AnnoyingVillagersModItems.REGISTRY.register("red_steel_axe", RedSteelAxeItem::new);
    public static final DeferredHolder<Item, Item> RED_STEEL_AXE_FORKED = AnnoyingVillagersModItems.REGISTRY.register("red_steel_axe_forked", RedSteelAxeForkedItem::new);
    public static final DeferredHolder<Item, Item> RED_STEEL_AXE_SPEAR_SHORT = AnnoyingVillagersModItems.REGISTRY.register("red_steel_axe_spear_short", RedSteelAxeSpearShortItem::new);
    public static final DeferredHolder<Item, Item> RED_STEEL_AXE_SPEAR_MIDDLE = AnnoyingVillagersModItems.REGISTRY.register("red_steel_axe_spear_middle", RedSteelAxeSpearMiddleItem::new);
    public static final DeferredHolder<Item, Item> RED_STEEL_AXE_SPEAR_LONG = AnnoyingVillagersModItems.REGISTRY.register("red_steel_axe_spear_long", RedSteelAxeSpearLongItem::new);
    public static final DeferredHolder<Item, Item> HOLY_LLAMA_HAMMER = AnnoyingVillagersModItems.REGISTRY.register("holy_llama_hammer", HolyLlamaHammerItem::new);
    public static final DeferredHolder<Item, Item> BLACK_FIRE_SWORD = AnnoyingVillagersModItems.REGISTRY.register("black_fire_sword", BlackFireSwordItem::new);
    public static final DeferredHolder<Item, Item> BLUE_FLAME_SWORD = AnnoyingVillagersModItems.REGISTRY.register("blue_flame_sword", BlueFlameSwordItem::new);
    public static final DeferredHolder<Item, Item> CENTRANOS_SWORD = AnnoyingVillagersModItems.REGISTRY.register("centranos_sword", CentranosSwordItem::new);
    public static final DeferredHolder<Item, Item> CLOW_SWORD = AnnoyingVillagersModItems.REGISTRY.register("clow_sword", ClowSwordItem::new);
    public static final DeferredHolder<Item, Item> HACKER_SWORD = AnnoyingVillagersModItems.REGISTRY.register("hacker_sword", HackerSwordItem::new);
    public static final DeferredHolder<Item, Item> DNAX_HOOKED_SWORD = AnnoyingVillagersModItems.REGISTRY.register("dnax_hooked_sword", DNAxHookedSwordItem::new);
    public static final DeferredHolder<Item, Item> DNAX_HOOKED_SWORD_ABILITY = AnnoyingVillagersModItems.REGISTRY.register("dnax_hooked_sword_ability", DNAxHookedSwordAbilityItem::new);
    public static final DeferredHolder<Item, Item> FLANKER_HOOKED_SWORD = AnnoyingVillagersModItems.REGISTRY.register("flanker_hooked_sword", FlankerHookedSwordItem::new);
    public static final DeferredHolder<Item, Item> GREAT_SWORD = AnnoyingVillagersModItems.REGISTRY.register("great_sword", GreatSwordItem::new);
    public static final DeferredHolder<Item, Item> GREAT_SWORD_SKILL = AnnoyingVillagersModItems.REGISTRY.register("great_sword_skill", GreatSwordSkillItem::new);
    public static final DeferredHolder<Item, Item> IRON_TWIN_BLADE_KATANA = AnnoyingVillagersModItems.REGISTRY.register("iron_twin_blade_katana", IronTwinBladeKatanaItem::new);
    public static final DeferredHolder<Item, Item> PALADIN_SWORD = AnnoyingVillagersModItems.REGISTRY.register("paladin_sword", PaladinSwordItem::new);
    public static final DeferredHolder<Item, Item> RUBY_KNIGHT_SWORD = AnnoyingVillagersModItems.REGISTRY.register("ruby_knight_sword", RubyKnightSwordItem::new);
    public static final DeferredHolder<Item, Item> RUBY_SWORD = AnnoyingVillagersModItems.REGISTRY.register("ruby_sword", RubySwordItem::new);
    public static final DeferredHolder<Item, Item> THUNDER_DIAMOND_BLADE = AnnoyingVillagersModItems.REGISTRY.register("thunder_diamond_blade", ThunderDiamondBladeItem::new);
    public static final DeferredHolder<Item, Item> WOOPIE_THE_SWORD = AnnoyingVillagersModItems.REGISTRY.register("woopie_the_sword", WoopieTheSwordItem::new);
    public static final DeferredHolder<Item, Item> NETHERITE_SABRE = AnnoyingVillagersModItems.REGISTRY.register("netherite_sabre", NetheriteSabreItem::new);
    public static final DeferredHolder<Item, Item> NETHERITE_FALCHION = AnnoyingVillagersModItems.REGISTRY.register("netherite_falchion", NetheriteFalchionItem::new);
    public static final DeferredHolder<Item, Item> EARTH_AXE = AnnoyingVillagersModItems.REGISTRY.register("earth_axe", EarthAxeItem::new);
    public static final DeferredHolder<Item, Item> EXTERMINATOR_BATTLEAXE_GREEN = AnnoyingVillagersModItems.REGISTRY.register("exterminator_battleaxe_green", ExterminatorBattleaxeGreenItem::new);
    public static final DeferredHolder<Item, Item> EXTERMINATOR_BATTLEAXE = AnnoyingVillagersModItems.REGISTRY.register("exterminator_battleaxe", ExterminatorBattleaxeItem::new);
    public static final DeferredHolder<Item, Item> GIANT_NETHERITE_AXE = AnnoyingVillagersModItems.REGISTRY.register("giant_netherite_axe", GiantNetheriteAxeItem::new);
    public static final DeferredHolder<Item, Item> RED_AXE = AnnoyingVillagersModItems.REGISTRY.register("red_axe", RedAxeItem::new);
    public static final DeferredHolder<Item, Item> GIANT_RED_AXE = AnnoyingVillagersModItems.REGISTRY.register("giant_red_axe", GiantRedAxeItem::new);
    public static final DeferredHolder<Item, Item> IRON_DOUBLE_BLADED_HALBERD = AnnoyingVillagersModItems.REGISTRY.register("iron_double_bladed_halberd", IronDoubleBladedHalberdItem::new);
    public static final DeferredHolder<Item, Item> IRON_GREATAXE = AnnoyingVillagersModItems.REGISTRY.register("iron_greataxe", IronGreataxeItem::new);
    public static final DeferredHolder<Item, Item> IRON_HALBERD = AnnoyingVillagersModItems.REGISTRY.register("iron_halberd", IronHalberdItem::new);
    public static final DeferredHolder<Item, Item> NETHERITE_GREATAXE = AnnoyingVillagersModItems.REGISTRY.register("netherite_greataxe", NetheriteGreataxeItem::new);
    public static final DeferredHolder<Item, Item> SAMANTHA_THE_KILLER_AXE = AnnoyingVillagersModItems.REGISTRY.register("samantha_the_killer_axe", SamanthaTheKillerAxeItem::new);
    public static final DeferredHolder<Item, Item> SPEAR_AXE = AnnoyingVillagersModItems.REGISTRY.register("spear_axe", SpearAxeItem::new);
    public static final DeferredHolder<Item, Item> NETHERITE_KNIFE = AnnoyingVillagersModItems.REGISTRY.register("netherite_knife", NetheriteKnifeItem::new);
    public static final DeferredHolder<Item, Item> GEM_SHIELD = AnnoyingVillagersModItems.REGISTRY.register("gem_shield", GemShieldItem::new);
    public static final DeferredHolder<Item, Item> HEATER_SHIELD = AnnoyingVillagersModItems.REGISTRY.register("heater_shield", HeaterShield::new);
    public static final DeferredHolder<Item, Item> NETHERITE_SHIELD = AnnoyingVillagersModItems.REGISTRY.register("netherite_shield", NetheriteShield::new);
    public static final DeferredHolder<Item, Item> BLACKSCRATCHER = AnnoyingVillagersModItems.REGISTRY.register("blackscratcher", BlackscratcherItem::new);
    public static final DeferredHolder<Item, Item> BLACKSCRATCHER_TOP = AnnoyingVillagersModItems.REGISTRY.register("blackscratcher_top", BlackscratcherTopItem::new);
    public static final DeferredHolder<Item, Item> BLACKSCRATCHER_BOTTOM = AnnoyingVillagersModItems.REGISTRY.register("blackscratcher_bottom", BlackscratcherBottomItem::new);
    public static final DeferredHolder<Item, Item> DIAMOND_BOLT = AnnoyingVillagersModItems.REGISTRY.register("diamond_bolt", DiamondBoltItem::new);
    public static final DeferredHolder<Item, Item> DIAMOND_SPEAR = AnnoyingVillagersModItems.REGISTRY.register("diamond_spear", DiamondSpearItem::new);
    public static final DeferredHolder<Item, Item> NETHERITE_SPEAR = AnnoyingVillagersModItems.REGISTRY.register("netherite_spear", NetheriteSpearItem::new);
    // ------------------------------

    // Item not shown in creative tab
    public static final DeferredHolder<Item, Item> ENCHANT_BED = block(AnnoyingVillagersModBlocks.ENCHANT_BED, null);
    public static final DeferredHolder<Item, Item> HEAVY_ATTACK_LEGENDARY_SWORD = AnnoyingVillagersModItems.REGISTRY.register("heavy_attack_legendary_sword", HeavyAttackLegendarySwordItem::new);

    // ------------------------------

    // Armor
    public static final DeferredHolder<Item, Item> BLUE_DEMON_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("blue_demon_chestplate", BlueDemonChestplateItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> COMPRESSED_DIAMOND_HELMET = AnnoyingVillagersModItems.REGISTRY.register("compressed_diamond_helmet", CompressedDiamondArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> COMPRESSED_DIAMOND_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("compressed_diamond_chestplate", CompressedDiamondArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> COMPRESSED_DIAMOND_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("compressed_diamond_leggings", CompressedDiamondArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> COMPRESSED_DIAMOND_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("compressed_diamond_boots", CompressedDiamondArmorItem.Boots::new);
    public static final DeferredHolder<Item, Item> RUBY_HELMET = AnnoyingVillagersModItems.REGISTRY.register("ruby_helmet", RubyArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> RUBY_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("ruby_chestplate", RubyArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> RUBY_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("ruby_leggings", RubyArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> RUBY_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("ruby_boots", RubyArmorItem.Boots::new);
    public static final DeferredHolder<Item, Item> EMERALD_HELMET = AnnoyingVillagersModItems.REGISTRY.register("emerald_helmet", EmeraldArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> EMERALD_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("emerald_chestplate", EmeraldArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> EMERALD_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("emerald_leggings", EmeraldArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> EMERALD_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("emerald_boots", EmeraldArmorItem.Boots::new);
    public static final DeferredHolder<Item, Item> VILLAGER_SCOUT_HELMET = AnnoyingVillagersModItems.REGISTRY.register("villager_scout_helmet", VillagerScoutHelmetItem.Helmet::new);
    public static final DeferredHolder<Item, Item> CLASSIC_GOLDEN_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("classic_golden_chestplate", ClassicGoldenSetArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> CLASSIC_GOLDEN_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("classic_golden_leggings", ClassicGoldenSetArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> CLASSIC_GOLDEN_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("classic_golden_boots", ClassicGoldenSetArmorItem.Boots::new);
    public static final DeferredHolder<Item, Item> RED_VILLAGER_KNIGHT_HELMET = AnnoyingVillagersModItems.REGISTRY.register("red_villager_knight_helmet", RedVillagerKnightArmorItem.Armor::new);
    public static final DeferredHolder<Item, Item> RED_VILLAGER_KNIGHT_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("red_villager_knight_chestplate", RedVillagerKnightArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> VILLAGER_KNIGHT_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("villager_knight_leggings", RedVillagerKnightArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> VILLAGER_KNIGHT_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("villager_knight_boots", RedVillagerKnightArmorItem.Boots::new);
    public static final DeferredHolder<Item, Item> BLUE_VILLAGER_KNIGHT_HELMET = AnnoyingVillagersModItems.REGISTRY.register("blue_villager_knight_helmet", BlueVillagerKnightArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> BLUE_VILLAGER_KNIGHT_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("blue_villager_knight_chestplate", BlueVillagerKnightArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> GREEN_VILLAGER_KNIGHT_HELMET = AnnoyingVillagersModItems.REGISTRY.register("green_villager_knight_helmet", GreenVillagerKnightArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> GREEN_VILLAGER_KNIGHT_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("green_villager_knight_chestplate", GreenVillagerKnightArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> PURPLE_VILLAGER_KNIGHT_HELMET = AnnoyingVillagersModItems.REGISTRY.register("purple_villager_knight_helmet", PurpleVillagerKnightArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> PURPLE_VILLAGER_KNIGHT_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("purple_villager_knight_chestplate", PurpleVillagerKnightArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> UNLIGHT_DIAMOND_HELMET = AnnoyingVillagersModItems.REGISTRY.register("unlight_diamond_helmet", UnlightDiamondArmorItem.Helmet::new);
    public static final DeferredHolder<Item, Item> UNLIGHT_DIAMOND_CHESTPLATE = AnnoyingVillagersModItems.REGISTRY.register("unlight_diamond_chestplate", UnlightDiamondArmorItem.Chestplate::new);
    public static final DeferredHolder<Item, Item> UNLIGHT_DIAMOND_LEGGINGS = AnnoyingVillagersModItems.REGISTRY.register("unlight_diamond_leggings", UnlightDiamondArmorItem.Leggings::new);
    public static final DeferredHolder<Item, Item> UNLIGHT_DIAMOND_BOOTS = AnnoyingVillagersModItems.REGISTRY.register("unlight_diamond_boots", UnlightDiamondArmorItem.Boots::new);

    private static DeferredHolder<Item, Item> block(DeferredHolder<Block, Block> registryobject, CreativeModeTab creativemodetab) {
        return AnnoyingVillagersModItems.REGISTRY.register(registryobject.getId().getPath(), () -> new BlockItem(registryobject.get(), (new Properties())));
    }
}
