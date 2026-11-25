package com.pla.annoyinglib.event;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import com.pla.annoyinglib.init.AnnoyingLibModItems;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/** Preserve saved ammunition and projectiles after moving them out of VillagerKingdom. */
@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID)
public final class EnchantedArrowRegistryMigration {
    @SubscribeEvent
    public static void missingMappings(MissingMappingsEvent event) {
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, "villager_kingdom")) {
            if (mapping.getKey().getPath().equals("enchanted_arrow")) mapping.remap(AnnoyingLibModItems.ENCHANTED_ARROW.get());
        }
        for (var mapping : event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, "villager_kingdom")) {
            if (mapping.getKey().getPath().equals("enchanted_arrow")) mapping.remap(AnnoyingLibModEntities.ENCHANTED_ARROW.get());
        }
    }
}
