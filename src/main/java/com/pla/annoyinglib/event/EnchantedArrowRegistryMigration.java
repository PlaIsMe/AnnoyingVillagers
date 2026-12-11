package com.pla.annoyinglib.event;

import net.minecraft.resources.ResourceLocation;


import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import com.pla.annoyinglib.init.AnnoyingLibModItems;

/** Preserve saved ammunition and projectiles after moving them out of VillagerKingdom. */
public final class EnchantedArrowRegistryMigration {
    public static void register() {
        AnnoyingLibModItems.REGISTRY.addAlias(ResourceLocation.fromNamespaceAndPath("villager_kingdom", "enchanted_arrow"), ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "enchanted_arrow"));
        AnnoyingLibModEntities.REGISTRY.addAlias(ResourceLocation.fromNamespaceAndPath("villager_kingdom", "enchanted_arrow"), ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "enchanted_arrow"));
    }
}
