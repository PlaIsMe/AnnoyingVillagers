package com.pla.annoyinglib.util;

import net.minecraft.util.datafix.fixes.References;

import net.minecraft.util.datafix.DataFixers;

import net.minecraft.nbt.NbtOps;

import net.minecraft.nbt.ListTag;

import net.minecraft.core.HolderLookup;

import net.minecraft.SharedConstants;

import com.mojang.serialization.Dynamic;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/** Reads and updates the mod's existing keys in the vanilla custom-data component. */
public final class ItemStackData {
    private static final int MINECRAFT_1_20_1_DATA_VERSION = 3465;

    private ItemStackData() {}

    public static ItemStack parseSaved(HolderLookup.Provider registries, CompoundTag tag) {
        return ItemStack.parseOptional(registries, upgradeSavedTag(tag));
    }

    public static ListTag upgradeSavedInventory(ListTag inventory) {
        ListTag migrated = new ListTag();
        for (int i = 0; i < inventory.size(); i++) {
            migrated.add(upgradeSavedTag(inventory.getCompound(i)));
        }
        return migrated;
    }

    private static CompoundTag upgradeSavedTag(CompoundTag tag) {
        // Vanilla does not run the item data fixer on stacks in custom saved-data keys.
        if (!tag.contains("Count")) return tag;
        var result = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, tag),
                MINECRAFT_1_20_1_DATA_VERSION, SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        return result.getValue() instanceof CompoundTag fixed ? fixed : tag;
    }

    public static boolean hasData(ItemStack stack) {
        return stack.has(DataComponents.CUSTOM_DATA);
    }

    public static CompoundTag read(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static void update(ItemStack stack, Consumer<CompoundTag> update) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, update);
    }

    public static void write(ItemStack stack, CompoundTag data) {
        CustomData.set(DataComponents.CUSTOM_DATA, stack, data);
    }

    public static void remove(ItemStack stack, String key) {
        if (hasData(stack)) {
            update(stack, data -> data.remove(key));
        }
    }
}
