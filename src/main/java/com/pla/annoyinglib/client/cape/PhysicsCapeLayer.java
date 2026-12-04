package com.pla.annoyinglib.client.cape;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Predicate;

/** Reusable opt-in cloth layer for rig mobs and vanilla/slim player models alike. */
public class PhysicsCapeLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private final CapeType type;
    private final ResourceLocation texture;
    private final Predicate<T> equipped;
    private final Vec3 attachment;

    public PhysicsCapeLayer(RenderLayerParent<T, M> parent, CapeType type, ResourceLocation texture,
                            Predicate<T> equipped, Vec3 attachment) {
        super(parent);
        this.type=type;this.texture=texture;this.equipped=equipped;this.attachment=attachment;
    }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                                  float swing, float amount, float partial, float age, float yaw, float pitch) {
        if(entity.isInvisible() || !equipped.test(entity)) { PhysicsCapeRenderer.forget(entity);return; }
        pose.pushPose();
        try {
            attach(pose,entity,partial);
            PhysicsCapeRenderer.render(pose,buffers,light,entity,partial,type,texture);
        } finally { pose.popPose(); }
    }

    /** Override for a nonstandard attachment; the simulation consumes the resulting actual pose. */
    protected void attach(PoseStack pose, T entity, float partial) {
        getParentModel().body.translateAndRotate(pose);
        pose.translate(attachment.x,attachment.y,attachment.z);
    }
}
