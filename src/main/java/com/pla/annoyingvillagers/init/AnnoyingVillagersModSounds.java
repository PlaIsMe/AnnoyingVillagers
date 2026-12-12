package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

public class AnnoyingVillagersModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, AnnoyingVillagers.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> ALEX_SAY = register("alex_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> BBQ_SAY = register("bbq_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUE_DEMON_SAY = register("blue_demon_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUE_DEMON_SAY_TRIDENT_FESTIVAL = register("blue_demon_say_trident_festival");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUE_DEMON_SAY_PHASE_2_RELEASE = register("blue_demon_say_phase_2_release");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLUE_DEMON_SAY_WHEN_RETREAT = register("blue_demon_say_retreat");
    public static final DeferredHolder<SoundEvent, SoundEvent> CHRIS_SAY_ON_SPAWN = register("chris_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> JEV_SAY_ON_SPAWN = register("jev_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> JEV_SAY_WHEN_SUPPORT_ALEX = register("jev_say_when_support_alex");
    public static final DeferredHolder<SoundEvent, SoundEvent> JEV_SAY_WHEN_ALEX_SECOND_PHASE = register("jev_say_when_alex_second_phase");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY_ON_SPAWN = register("steve_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANGRY_STEVE_SAY_ON_SPAWN = register("angry_steve_say_on_spawn");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY_ON_DEATH = register("steve_say_on_death");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY_WHAT = register("steve_say_what");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY_I_NOT_BELIEVE = register("steve_say_i_not_believe");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY_ON_ATTACK = register("steve_say_on_attack");
    public static final DeferredHolder<SoundEvent, SoundEvent> STEVE_SAY = register("steve_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> ANGRY_STEVE_SAY = register("angry_steve_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> VILLAGER_KNIGHTS_SAY_ON_FIRE = register("villager_knights_say_on_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> VILLAGER_KNIGHTS_SAY = register("villager_knights_say");
    public static final DeferredHolder<SoundEvent, SoundEvent> VILLAGER_SCOUTS_SAY_ON_FIRE = register("villager_scouts_say_on_fire");
    public static final DeferredHolder<SoundEvent, SoundEvent> VILLAGER_SCOUTS_SAY = register("villager_scouts_say");

    public static final DeferredHolder<SoundEvent, SoundEvent> ELECTRIFY = register("electrify");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAVY_ATTACK_LEGENDARY_SWORD = register("heavy_attack_legendary_sword");
    public static final DeferredHolder<SoundEvent, SoundEvent> HEAVY_ATTACK_LEGENDARY_SWORD_2 = register("heavy_attack_legendary_sword_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> WOOPIE_WIND = register("woopie_wind");
    public static final DeferredHolder<SoundEvent, SoundEvent> BLACK_FIRE = register("black_fire");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, name)));
    }

    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
