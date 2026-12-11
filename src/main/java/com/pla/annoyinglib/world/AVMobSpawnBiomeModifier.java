package com.pla.annoyinglib.world;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class AVMobSpawnBiomeModifier implements BiomeModifier {

    private static final DeferredHolder<MapCodec<? extends BiomeModifier>, MapCodec<? extends BiomeModifier>> SERIALIZER = DeferredHolder.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "av_mob_spawns"));

    @Override
    public void modify(Holder<Biome> biomeHolder, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) {
            return;
        }
        if (!biomeHolder.is(BiomeTags.IS_OVERWORLD)) return;
        AVWorldSpawns.addBiomeSpawns(builder);
    }

    @Override public MapCodec<? extends BiomeModifier> codec() {
        return SERIALIZER.get();
    }
    public static MapCodec<AVMobSpawnBiomeModifier> makeCodec() {
        return MapCodec.unit(AVMobSpawnBiomeModifier::new);
    }
}
