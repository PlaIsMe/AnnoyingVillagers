package com.pla.annoyinglib.event;

import net.minecraft.util.FastColor.ARGB32;
import com.pla.annoyinglib.init.AnnoyingLibModItems;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(value = Dist.CLIENT, modid = "annoyinglib", bus = EventBusSubscriber.Bus.MOD)
public class ShieldRendererEvent extends BlockEntityWithoutLevelRenderer {
    public static ShieldRendererEvent instance;

    public ShieldRendererEvent(BlockEntityRenderDispatcher blockEntityRenderDispatcher, EntityModelSet entityModelSet) {
        super(blockEntityRenderDispatcher, entityModelSet);
    }

    @SubscribeEvent
    public static void onRegisterReloadListener(RegisterClientReloadListenersEvent event) {
        instance = new ShieldRendererEvent(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        event.registerReloadListener(instance);
    }

    @Override
    public void renderByItem(ItemStack stack, @NotNull ItemDisplayContext itemDisplayContext, PoseStack matrixStack, @NotNull MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        matrixStack.pushPose();
        matrixStack.scale(1, -1, -1);
        Material renderMaterial = ModelBakery.NO_PATTERN_SHIELD;

        Item shield = stack.getItem();
        if (shield == AnnoyingLibModItems.JESSICA_THE_DARK_SHIELD.get()) {
            renderMaterial = ModModelPredicateProvider.LOCATION_JESSICA_THE_DARK_SHIELD;
        }
        VertexConsumer ivertexBuilder = renderMaterial.sprite().wrap(ItemRenderer.getFoilBufferDirect(buffer, shieldModel.renderType(renderMaterial.atlasLocation()), true, stack.hasFoil()));
        this.shieldModel.handle().render(matrixStack, ivertexBuilder, combinedLight, combinedOverlay, ARGB32.color((int) (255 * (1.0F)), (int) (255 * (1.0F)), (int) (255 * (1.0F)), (int) (255 * (1.0F))));
        this.shieldModel.plate().render(matrixStack, ivertexBuilder, combinedLight, combinedOverlay, ARGB32.color((int) (255 * (1.0F)), (int) (255 * (1.0F)), (int) (255 * (1.0F)), (int) (255 * (1.0F))));
        matrixStack.popPose();
    }
}
