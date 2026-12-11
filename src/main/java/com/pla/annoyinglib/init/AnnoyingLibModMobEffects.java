package com.pla.annoyinglib.init;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.potion.*;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;


public class AnnoyingLibModMobEffects {
    public static final DeferredRegister<MobEffect> REGISTRY = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, AnnoyingLib.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> CAPTIVE = AnnoyingLibModMobEffects.REGISTRY.register("captive", CaptiveMobEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> OBEDIENCE = AnnoyingLibModMobEffects.REGISTRY.register("obedience", ObedienceMobEffect::new);
}
