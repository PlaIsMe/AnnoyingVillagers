package com.pla.annoyinglib.loot;

import com.mojang.serialization.MapCodec;

import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.init.AnnoyingLibModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class EndCityTotemLootModifier extends LootModifier {
    private static final MapCodec<EndCityTotemLootModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            codecStart(instance).apply(instance, EndCityTotemLootModifier::new));
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> REGISTRY =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, AnnoyingLib.MODID);

    static {
        REGISTRY.register("end_city_totem", () -> CODEC);
    }

    private EndCityTotemLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        loot.add(new ItemStack(AnnoyingLibModItems.ENCHANTED_TOTEM_OF_UNDYING.get()));
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
