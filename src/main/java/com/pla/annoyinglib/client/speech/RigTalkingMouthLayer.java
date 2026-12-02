package com.pla.annoyinglib.client.speech;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.annoyinglib.client.model.ModelRig;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Opt-in elastic face for a standard 64-unit humanoid skin; dimensions are model pixels. */
public final class RigTalkingMouthLayer<T extends Mob> extends RenderLayer<T, ModelRig<T>> {
    public record Profile(float centerX, float centerY, float frontZ, float width, float maxOpening,
                          int cavity, int teeth, int tongue) {}
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("annoyinglib", "textures/misc/solid_white.png");
    private final Profile profile;
    public RigTalkingMouthLayer(RenderLayerParent<T, ModelRig<T>> parent, Profile profile) {
        super(parent);
        this.profile = profile;
        parent.getModel().setTalkingFaceProfile(profile);
    }
    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float swing, float amount,
                                 float partial, float age, float yaw, float pitch) {
        ElasticFaceMesh.Shape shape = getParentModel().talkingFaceShape();
        if (entity.isInvisible() || shape == null || shape.weight() <= 0 || getParentModel().young) return;
        pose.pushPose();
        ((HumanoidModel<T>)getParentModel()).head.translateAndRotate(pose);
        VertexConsumer vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        float width = ElasticFaceMesh.halfWidth(profile, shape), height = ElasticFaceMesh.halfHeight(profile, shape);
        float cy = ElasticFaceMesh.centerY(profile, shape);
        // A recessed, smoothly shaded bowl; the surrounding skin is genuinely open.
        for (int ring = 0; ring < 6; ring++) {
            float inner = ring / 6F, outer = (ring + 1) / 6F;
            for (int i = 0; i < ElasticFaceMesh.SEGMENTS; i++) {
                float a = ElasticFaceMesh.angle(profile, i), b = ElasticFaceMesh.angle(profile, i + 1);
                bowl(pose, vertices, a, inner, width, height, cy, light, overlay);
                bowl(pose, vertices, b, inner, width, height, cy, light, overlay);
                bowl(pose, vertices, b, outer, width, height, cy, light, overlay);
                bowl(pose, vertices, a, outer, width, height, cy, light, overlay);
            }
        }
        // A curved, tapered dental surface, without square painted teeth or a bright rectangular bar.
        if (shape.opening() > .06F) for (int i = 0; i < 40; i++) {
            float x1 = -.91F + i * 1.82F / 40, x2 = -.91F + (i + 1) * 1.82F / 40;
            tooth(pose, vertices, x1, false, width, height, cy, light, overlay);
            tooth(pose, vertices, x1, true, width, height, cy, light, overlay);
            tooth(pose, vertices, x2, true, width, height, cy, light, overlay);
            tooth(pose, vertices, x2, false, width, height, cy, light, overlay);
        }
        if (shape.opening() > .16F) for (int i = 0; i < 40; i++) {
            float x1 = -.9F + i * 1.8F / 40, x2 = -.9F + (i + 1) * 1.8F / 40;
            lowerTooth(pose, vertices, x1, false, width, height, cy, shape.opening(), light, overlay);
            lowerTooth(pose, vertices, x1, true, width, height, cy, shape.opening(), light, overlay);
            lowerTooth(pose, vertices, x2, true, width, height, cy, shape.opening(), light, overlay);
            lowerTooth(pose, vertices, x2, false, width, height, cy, shape.opening(), light, overlay);
        }
        pose.popPose();
    }
    private void bowl(PoseStack pose, VertexConsumer v, float angle, float radius, float width, float height, float cy, int light, int overlay) {
        float x = Mth.cos(angle) * radius, y = Mth.sin(angle) * radius;
        float lower = Mth.clamp((y - .1F) * 1.1F, 0, 1);
        int color = blend(profile.cavity(), profile.tongue(), lower * .32F);
        color = blend(color, 0x130E16, (1 - radius) * .6F);
        colored(pose, v, profile.centerX() + x * width, cy + y * height, profile.frontZ() + .32F * (1 - radius * radius), color, light, overlay);
    }
    private void tooth(PoseStack pose, VertexConsumer v, float x, boolean bottom, float width, float height, float cy, int light, int overlay) {
        float arc = (float)Math.sqrt(Math.max(0, 1 - x * x));
        float top = -height * arc * .94F;
        float thickness = Math.min(.115F, height * .52F) * (float)Math.pow(arc, 3);
        int color = blend(profile.teeth(), 0x41424F, bottom ? .38F : .10F);
        colored(pose, v, profile.centerX() + x * width, cy + top + (bottom ? thickness : 0), profile.frontZ() + .025F, color, light, overlay);
    }
    private void lowerTooth(PoseStack pose, VertexConsumer v, float x, boolean bottom, float width, float height, float cy, float opening, int light, int overlay) {
        float arc = (float)Math.sqrt(1 - x * x);
        float edge = height * .91F * arc;
        float reveal = Mth.clamp((opening - .16F) * 2.2F, 0, 1);
        float top = Mth.lerp(reveal, edge, height * (.24F + .12F * (1 - arc)));
        // Recessed lower dental curve fades into shadow towards the lip, without individual square teeth.
        int color = blend(profile.teeth(), 0x363342, bottom ? .78F : .30F);
        colored(pose, v, profile.centerX() + x * width, cy + (bottom ? edge : top), profile.frontZ() + .075F, color, light, overlay);
    }
    private static int blend(int a, int b, float t) {
        return (int)Mth.lerp(t, a >> 16 & 255, b >> 16 & 255) << 16
                | (int)Mth.lerp(t, a >> 8 & 255, b >> 8 & 255) << 8 | (int)Mth.lerp(t, a & 255, b & 255);
    }
    private static void colored(PoseStack p, VertexConsumer v, float x, float y, float z, int color, int light, int overlay) {
        ElasticFaceMesh.vertex(p, v, x, y, z, .5F, .5F, light, overlay,
                (color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1);
    }
}
