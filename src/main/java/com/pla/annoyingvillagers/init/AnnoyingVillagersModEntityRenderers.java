package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

@EventBusSubscriber(bus = Bus.MOD, value = {Dist.CLIENT})
public class AnnoyingVillagersModEntityRenderers {

    @SubscribeEvent
    public static void registerEntityRenderers(RegisterRenderers registerrenderers) {
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BLUE_DEMON.get(), BlueDemonRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.VILLAGER_SCOUT.get(), VillagerScoutRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.VILLAGER_SCOUT_CAPTAIN.get(), VillagerScoutCaptainRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BLUE_VILLAGER_KNIGHT.get(), BlueVillagerKnightRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.GREEN_VILLAGER_KNIGHT.get(), GreenVillagerKnightRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.RED_VILLAGER_KNIGHT.get(), RedVillagerKnightRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.PURPLE_VILLAGER_KNIGHT.get(), PurpleVillagerKnightRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.THROWN_POISON_EGG.get(), ThrownItemRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.HOOK_GUN_HOOK.get(), HookGunHookRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.ALEX.get(), AlexRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.JEV.get(), JevRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BBQ.get(), BbqRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.CHRIS.get(), ChrisRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.STEVE.get(), SteveRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.ANGRY_STEVE.get(), AngrySteveRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.IRON_GOLEM_WARRIOR.get(), AvGolemRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.GOLEM_ARMS.get(), GolemArmsRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BLUE_DEMON_THUNDER_BEAM.get(), BlueDemonThunderBeamRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.TRIDENT_LIGHTNING_BOLT.get(), LightningBoltRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BLUE_DEMON_THROWN_TRIDENT.get(), ThrownTridentRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.DIAMOND_BOLT_PROJECTILE.get(), DiamondBoltProjectileRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.ELECTRIC_AREA.get(), ElectricAreaRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.BLACK_FIRE.get(), BlackFireRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.FLYING_SHOCKWAVE.get(), FlyingShockwaveRenderer::new);
        registerrenderers.registerEntityRenderer(AnnoyingVillagersModEntities.ELECTRIC_PHASE.get(), ElectricPhaseRenderer::new);
    }
}
