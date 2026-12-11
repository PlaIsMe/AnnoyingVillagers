package com.pla.annoyinglib.event;

import com.pla.annoyinglib.client.layer.HumanoidMobVanillaLayer;
import com.pla.annoyinglib.client.layer.IllagerMobVanillaLayer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

public final class VanillaMobOverlayLayerEvent {
    private VanillaMobOverlayLayerEvent() {
    }

    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.ZOMBIE));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.HUSK));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.DROWNED));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.ZOMBIE_VILLAGER));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.SKELETON));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.STRAY));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.WITHER_SKELETON));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.PIGLIN));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.PIGLIN_BRUTE));
        addHumanoidLayer((LivingEntityRenderer) event.getRenderer(EntityType.ZOMBIFIED_PIGLIN));
        addIllagerLayer((LivingEntityRenderer) event.getRenderer(EntityType.PILLAGER));
        addIllagerLayer((LivingEntityRenderer) event.getRenderer(EntityType.VINDICATOR));
        addIllagerLayer((LivingEntityRenderer) event.getRenderer(EntityType.EVOKER));
        addIllagerLayer((LivingEntityRenderer) event.getRenderer(EntityType.ILLUSIONER));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addHumanoidLayer(LivingEntityRenderer renderer) {
        if (renderer == null || !(renderer.getModel() instanceof HumanoidModel)) return;
        renderer.addLayer(new HumanoidMobVanillaLayer(renderer));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addIllagerLayer(LivingEntityRenderer renderer) {
        if (renderer == null || !(renderer.getModel() instanceof IllagerModel)) return;
        renderer.addLayer(new IllagerMobVanillaLayer(renderer));
    }
}
