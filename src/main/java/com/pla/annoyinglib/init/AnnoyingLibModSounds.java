package com.pla.annoyinglib.init;

import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class AnnoyingLibModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, AnnoyingLib.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> ZOMBIE_SAY = register("zombie_say");

    
    public static final DeferredHolder<SoundEvent, SoundEvent> ELECTRIC_SHOOT = register("electric_shoot");
    public static final DeferredHolder<SoundEvent, SoundEvent> OB_PLACE = register("ob_place");
    public static final DeferredHolder<SoundEvent, SoundEvent> CLASH = register("clash");
    public static final DeferredHolder<SoundEvent, SoundEvent> SWORD_WHOOSH = register("sword_whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> WHOOSH_SHARP = register("whoosh_sharp");
    public static final DeferredHolder<SoundEvent, SoundEvent> WHOOSH = register("whoosh");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_HIT = register("blade_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUNT_HIT = register("blunt_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ROLL = register("roll");
    
    
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAVY_ATTACK_START = register("heavy_attack_start");
    public static final DeferredHolder<SoundEvent, SoundEvent> HARD_GREATSWORD_SKILL = register("hard_greatsword_skill");;
    public static final DeferredHolder<SoundEvent, SoundEvent> OBSIDIAN_PLACE = register("obsidian_place");
    public static final DeferredHolder<SoundEvent, SoundEvent> POP = register("pop");
    public static final DeferredHolder<SoundEvent, SoundEvent> OBSIDIAN_HIT = register("obsidian_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAVY_HIT = register("heavy_hit");
    public static final DeferredHolder<SoundEvent, SoundEvent> ENDER_SHOT = register("ender_shot");

    public static final DeferredHolder<SoundEvent, SoundEvent> MUFFLED_BOOM = register("muffled_boom");

    public static final DeferredHolder<SoundEvent, SoundEvent> GROUND_SLAM = register("ground_slam");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }

public static final DeferredHolder<SoundEvent, SoundEvent> DIAMOND_ATTRACTOR = register("diamond_attractor");
}
