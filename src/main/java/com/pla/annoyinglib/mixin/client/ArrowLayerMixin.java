package com.pla.annoyinglib.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pla.annoyinglib.client.renderer.StuckArrowRenderHelper;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArrowLayer.class)
public abstract class ArrowLayerMixin {
    @Shadow @Final private EntityRenderDispatcher dispatcher;

    @Inject(method = "renderStuckItem", at = @At("HEAD"), cancellable = true)
    private void av$renderColoredStuckArrow(PoseStack poseStack, MultiBufferSource buffer, int packedLight, Entity entity,
            float x, float y, float z, float partialTick, CallbackInfo ci) {
        if (!StuckArrowRenderHelper.usesEnchantedArrows(entity)) return;
        Arrow arrow = StuckArrowRenderHelper.create(entity, x, y, z);
        arrow.setYRot((float) Math.toDegrees(Math.atan2(x, z)));
        arrow.setXRot((float) Math.toDegrees(Math.atan2(y, Mth.sqrt(x * x + z * z))));
        arrow.yRotO = arrow.getYRot();
        arrow.xRotO = arrow.getXRot();
        dispatcher.render(arrow, 0, 0, 0, 0, partialTick, poseStack, buffer, packedLight);
        ci.cancel();
    }
}
