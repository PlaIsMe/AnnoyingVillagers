package com.pla.annoyinglib.init;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.client.model.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD, value = {Dist.CLIENT})
public class AnnoyingLibModModels {
    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions registerlayerdefinitions) {

        registerlayerdefinitions.registerLayerDefinition(ModelRig.LAYER_LOCATION, ModelRig::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelRig.SLIM_LAYER_LOCATION, ModelRig::createSlimBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelRigVillager.LAYER_LOCATION, ModelRigVillager::createBodyLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelRigArmor.INNER_LAYER_LOCATION, ModelRigArmor::createInnerLayer);
        registerlayerdefinitions.registerLayerDefinition(ModelRigArmor.OUTER_LAYER_LOCATION, ModelRigArmor::createOuterLayer);
    }
}
