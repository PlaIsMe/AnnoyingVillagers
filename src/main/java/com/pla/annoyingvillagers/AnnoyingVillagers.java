package com.pla.annoyingvillagers;

import com.mojang.serialization.MapCodec;
import com.pla.annoyingvillagers.config.AnnoyingVillagersSpawnConfig;
import com.pla.annoyingvillagers.config.AnnoyingVillagersConfig;
import com.pla.annoyingvillagers.event.LegacyContentMigration;
import com.pla.annoyingvillagers.init.*;
import com.pla.annoyinglib.item.FishingRodGrappleUtil;
import com.pla.annoyingvillagers.item.HookGunItem;
import com.pla.annoyingvillagers.network.NetworkRegister;
import com.pla.annoyingvillagers.util.LegacyItemData;
import com.pla.annoyingvillagers.world.AVMobSpawnBiomeModifier;
import net.minecraft.client.renderer.item.ItemProperties;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.ModContainer;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(AnnoyingVillagers.MODID)
public class AnnoyingVillagers {
    public static final Logger LOGGER = LogManager.getLogger(AnnoyingVillagers.class);
    public static final String MODID = "annoyingvillagers";

    public AnnoyingVillagers(IEventBus modEventBus, ModContainer modContainer) {
        LegacyContentMigration.registerAliases(modEventBus);
        modEventBus.addListener(NetworkRegister::register);

        AnnoyingVillagersModBlocks.REGISTRY.register(modEventBus);
        AnnoyingVillagersModItems.REGISTRY.register(modEventBus);
        AnnoyingVillagersModEntities.REGISTRY.register(modEventBus);
        AnnoyingVillagersModMobEffects.REGISTRY.register(modEventBus);
        AnnoyingVillagersModParticleTypes.REGISTRY.register(modEventBus);
        AnnoyingVillagersModCreativeTabs.register(modEventBus);
        AnnoyingVillagersModSounds.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, AnnoyingVillagersConfig.SPEC, "annoyingvillagers-server.toml");
        DeferredRegister<MapCodec<? extends BiomeModifier>> biomeModifiers =
                DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MODID);
        biomeModifiers.register(modEventBus);
        biomeModifiers.register("av_mob_spawns", AVMobSpawnBiomeModifier::makeCodec);
        modContainer.registerConfig(ModConfig.Type.COMMON, AnnoyingVillagersSpawnConfig.SPEC, "annoyingvillagers-spawns.toml");

    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {

                ItemProperties.register(
                        AnnoyingVillagersModItems.ADVANCED_FISHING_ROD.get(),
                        ResourceLocation.fromNamespaceAndPath("minecraft", "cast"),
                        (stack, level, entity, seed) -> FishingRodGrappleUtil.getCastProperty(stack, entity)
                );
                ItemProperties.register(
                        AnnoyingVillagersModItems.TONY_THE_FISHING_ROD.get(),
                        ResourceLocation.fromNamespaceAndPath("minecraft", "cast"),
                        (stack, level, entity, seed) -> FishingRodGrappleUtil.getCastProperty(stack, entity)
                );
                ItemProperties.register(
                        AnnoyingVillagersModItems.HOOK_GUN.get(),
                        ResourceLocation.fromNamespaceAndPath(MODID, "hook"),
                        (stack, level, entity, seed) -> LegacyItemData.has(stack) && LegacyItemData.get(stack).contains("hook") ? 1.0F : 0.0F
                );
                ItemProperties.register(
                        AnnoyingVillagersModItems.HOOK_GUN.get(),
                        ResourceLocation.fromNamespaceAndPath(MODID, "attached"),
                        (stack, level, entity, seed) -> entity != null
                                && HookGunItem.hasAttachedHook(entity.level(), entity) ? 1.0F : 0.0F
                );
            });
        }
    }
}
