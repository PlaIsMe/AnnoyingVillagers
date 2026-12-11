package com.pla.annoyinglib;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import com.mojang.serialization.MapCodec;

import com.pla.annoyinglib.event.EnchantedArrowRegistryMigration;

import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.pla.annoyinglib.loot.EndCityTotemLootModifier;
import com.pla.annoyinglib.init.AnnoyingLibModSounds;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import com.pla.annoyinglib.init.AnnoyingLibModItems;
import com.pla.annoyinglib.network.ClientboundDiamondAttractorFx;
import com.pla.annoyinglib.client.gui.InventoryViewerScreen;
import com.pla.annoyinglib.client.engine.CameraEngine;
import com.pla.annoyinglib.client.engine.SpriteArrowsCommonEntrypoint;
import com.pla.annoyinglib.config.AnnoyingLibSpawnConfig;
import com.pla.annoyinglib.config.JournalConfig;
import com.pla.annoyinglib.config.AnnoyingLibConfig;
import com.pla.annoyinglib.init.*;
import com.pla.annoyinglib.network.*;
import com.pla.annoyinglib.world.AVMobSpawnBiomeModifier;
import com.pla.annoyinglib.world.structure.StructureWorldgen;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(AnnoyingLib.MODID)
public class AnnoyingLib {
    public static final Logger LOGGER = LogManager.getLogger(AnnoyingLib.class);
    public static final String MODID = "annoyinglib";

    public AnnoyingLib(IEventBus modEventBus, ModContainer context) {
        modEventBus.addListener(this::registerPayloads);
        EnchantedArrowRegistryMigration.register();
        modEventBus.addListener(this::commonSetup);
        EndCityTotemLootModifier.REGISTRY.register(modEventBus);
        StructureWorldgen.register(modEventBus);

        AnnoyingLibModBlocks.REGISTRY.register(modEventBus);
        AnnoyingLibModBlockEntities.REGISTRY.register(modEventBus);
        AnnoyingLibModItems.REGISTRY.register(modEventBus);
        AnnoyingLibModRecipes.REGISTRY.register(modEventBus);
        AnnoyingLibModCreativeTabs.register(modEventBus);
        AnnoyingLibModMenus.REGISTRY.register(modEventBus);
        AnnoyingLibModEntities.REGISTRY.register(modEventBus);
        AnnoyingLibModEntities.BLOCK_PROJECTILE_REGISTRY.register(modEventBus);
        AnnoyingLibModMobEffects.REGISTRY.register(modEventBus);
        AnnoyingLibModParticleTypes.REGISTRY.register(modEventBus);
        AnnoyingLibModSounds.register(modEventBus);
        context.registerConfig(ModConfig.Type.COMMON, AnnoyingLibConfig.SPEC, "annoyinglib-server.toml");
        DeferredRegister<MapCodec<? extends BiomeModifier>> biomeModifiers =
                DeferredRegister.create(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MODID);
        biomeModifiers.register(modEventBus);
        biomeModifiers.register("av_mob_spawns", AVMobSpawnBiomeModifier::makeCodec);
        context.registerConfig(ModConfig.Type.COMMON, AnnoyingLibSpawnConfig.SPEC, "annoyinglib-spawns.toml");

        if (FMLEnvironment.dist.isClient()) {
            context.registerConfig(ModConfig.Type.CLIENT, JournalConfig.SPEC, "annoyinglib-journal.toml");
            modEventBus.addListener(this::clientSetup);
            modEventBus.addListener(this::registerMenuScreens);
            modEventBus.addListener(EventPriority.LOWEST, ClassLoadingProtection::listen);
        }
    }

    private static class ClassLoadingProtection {
        private static void listen(FMLClientSetupEvent event) {
            event.enqueueWork(SpriteArrowsCommonEntrypoint::replace);
        }
    }

    private void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AnnoyingLibModMenus.INVENTORY_VIEWER.get(), InventoryViewerScreen::new);
    }

    private void clientSetup(final FMLClientSetupEvent event) {

        new CameraEngine();
    }


    private void commonSetup(final FMLCommonSetupEvent event) {
    }


    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("20");
        registrar.playToClient(ClientboundBossBarStyle.TYPE, ClientboundBossBarStyle.STREAM_CODEC, ClientboundBossBarStyle::handle);
        registrar.playToClient(ClientboundMobSpeech.TYPE, ClientboundMobSpeech.STREAM_CODEC, ClientboundMobSpeech::handle);
        registrar.playToClient(ClientboundCinematicCamera.TYPE, ClientboundCinematicCamera.STREAM_CODEC, ClientboundCinematicCamera::handle);
        registrar.playToClient(ClientboundMuteExplosionAtPos.TYPE, ClientboundMuteExplosionAtPos.STREAM_CODEC, ClientboundMuteExplosionAtPos::handle);
        registrar.playToClient(CPApplyShake.TYPE, CPApplyShake.STREAM_CODEC, CPApplyShake::handle);
        registrar.playToClient(ClientboundPlayerGroundTransitionPosition.TYPE, ClientboundPlayerGroundTransitionPosition.STREAM_CODEC, ClientboundPlayerGroundTransitionPosition::handle);
        registrar.playToClient(ClientboundRigAnimation.TYPE, ClientboundRigAnimation.STREAM_CODEC, ClientboundRigAnimation::handle);
        registrar.playToClient(ClientboundDiamondAttractorFx.TYPE, ClientboundDiamondAttractorFx.STREAM_CODEC, ClientboundDiamondAttractorFx::handle);
        registrar.playToClient(ClientboundSpecialAnimation.TYPE, ClientboundSpecialAnimation.STREAM_CODEC, ClientboundSpecialAnimation::handle);
        registrar.playToServer(ServerboundActivateArmor.TYPE, ServerboundActivateArmor.STREAM_CODEC, ServerboundActivateArmor::handle);
        registrar.playToClient(ClientboundBetterCombatAnimation.TYPE, ClientboundBetterCombatAnimation.STREAM_CODEC, ClientboundBetterCombatAnimation::handle);
        registrar.playToClient(ClientboundGroundFracture.TYPE, ClientboundGroundFracture.STREAM_CODEC, ClientboundGroundFracture::handle);
        registrar.playToClient(ClientboundProgression.TYPE, ClientboundProgression.STREAM_CODEC, ClientboundProgression::handle);
        registrar.playToServer(SpecialAttackMessage.TYPE, SpecialAttackMessage.STREAM_CODEC, SpecialAttackMessage::handle);
        registrar.playToServer(VanillaAttackKeyMessage.TYPE, VanillaAttackKeyMessage.STREAM_CODEC, VanillaAttackKeyMessage::handle);
    }
}
