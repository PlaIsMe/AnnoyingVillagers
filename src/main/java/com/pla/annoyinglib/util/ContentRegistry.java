package com.pla.annoyinglib.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

/** Runtime lookups for content supplied by optional companion mods. */
public final class ContentRegistry {
    private ContentRegistry() {}

    public static Item item(String id) {
        Item value = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        return value == null ? Items.AIR : value;
    }

    public static MobEffect effect(String id) {
        return BuiltInRegistries.MOB_EFFECT.get(ResourceLocation.parse(id));
    }

    public static SoundEvent sound(String id) {
        SoundEvent value = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(id));
        return value == null ? SoundEvents.EMPTY : value;
    }
}
