package com.pla.annoyinglib.init;

import net.minecraft.network.codec.StreamCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;

import com.mojang.serialization.MapCodec;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.client.particle.HitParticleType;
import com.pla.annoyinglib.client.particle.smoke_wave.SmokeWaveOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

public class AnnoyingLibModParticleTypes {

    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.PARTICLE_TYPE, AnnoyingLib.MODID);
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SPARK =
            REGISTRY.register("spark", () -> new SimpleParticleType(true));

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BIG_SPLASH =
            REGISTRY.register("big_splash", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GROUND_SLAM =
            REGISTRY.register("ground_slam", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> WHITE_AFTERIMAGE =
            REGISTRY.register("white_afterimage", () -> new SimpleParticleType(true));
    public static final DeferredHolder<ParticleType<?>, ParticleType<SmokeWaveOptions>> SMOKE_WAVE =
            REGISTRY.register("smoke_wave", () -> new ParticleType<SmokeWaveOptions>(false) {
                @Override
                public @NotNull MapCodec<SmokeWaveOptions> codec() {
                    return SmokeWaveOptions.codec();
                }

                @Override
                public StreamCodec<? super RegistryFriendlyByteBuf, SmokeWaveOptions> streamCodec() {
                    return SmokeWaveOptions.STREAM_CODEC;
                }
            });
    public static final DeferredHolder<ParticleType<?>, HitParticleType> HIT_BLUNT =
            REGISTRY.register("hit_blunt", () -> new HitParticleType(true, HitParticleType.RANDOM_WITHIN_BOUNDING_BOX, HitParticleType.ZERO));
}
