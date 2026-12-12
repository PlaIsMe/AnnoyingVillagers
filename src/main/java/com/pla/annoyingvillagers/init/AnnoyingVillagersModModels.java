package com.pla.annoyingvillagers.init;

import com.pla.annoyingvillagers.client.model.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class AnnoyingVillagersModModels {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions registerlayerdefinitions) {
        registerlayerdefinitions.registerLayerDefinition(ModelVillagerScoutHelmet.LAYER_LOCATION, ModelVillagerScoutHelmet::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelBlueDemonTrident.LAYER_LOCATION, ModelBlueDemonTrident::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelGreenVillagerKnightArmor.LAYER_LOCATION, ModelGreenVillagerKnightArmor::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelVillagerKnightArmor.LAYER_LOCATION, ModelVillagerKnightArmor::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelAvGolem.LAYER_LOCATION, ModelAvGolem::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelAvGolemArmor.LAYER_LOCATION, ModelAvGolemArmor::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelGolemArm.LAYER_LOCATION, ModelGolemArm::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelFlyingShockwave.LAYER_LOCATION, ModelFlyingShockwave::createBodyLayer);
    }
}
