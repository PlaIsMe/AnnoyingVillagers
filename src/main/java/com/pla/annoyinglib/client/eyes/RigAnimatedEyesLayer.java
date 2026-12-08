package com.pla.annoyinglib.client.eyes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.annoyinglib.client.model.ModelRig;
import com.pla.annoyinglib.client.speech.ElasticFaceMesh;
import com.pla.annoyinglib.client.speech.MobSpeechClient;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import java.util.UUID;
import java.util.function.Function;

/** Skin-preserving eye replacement. Content chooses eye bounds, eyelid samples, glow and animation. */
public class RigAnimatedEyesLayer<T extends Mob> extends RenderLayer<T, ModelRig<T>> {
    /** Head-local pixels; lidV is the lower lid patch's end row in the 64-unit skin atlas. */
    public record Eye(float left, float top, float right, float bottom, float lidV) {}
    public record Profile(Eye left, Eye right, boolean emissive) {}
    public record Expression(float leftOpen, float rightOpen, float innerDrop) {}
    @FunctionalInterface public interface Animation {
        Expression sample(UUID id, float age, float speech, boolean alive);
    }
    private final Function<T, Profile> profiles;
    private final Animation animation;

    public RigAnimatedEyesLayer(RenderLayerParent<T, ModelRig<T>> parent, Function<T, Profile> profiles, Animation animation) {
        super(parent); this.profiles = profiles; this.animation = animation;
    }

    /** Content can keep self-lit eyes untinted without suppressing damage feedback on the skin. */
    protected int eyeOverlay(T entity, int skinOverlay) { return skinOverlay; }

    @Override public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity,
                                 float swing, float amount, float partial, float age, float yaw, float pitch) {
        if (entity.isInvisible() || getParentModel().young || !getParentModel().getHead().visible) return;
        Profile profile = profiles.apply(entity);
        if (profile == null) return;
        ResourceLocation skin = getTextureLocation(entity);
        Expression expression = animation.sample(entity.getUUID(), age, MobSpeechClient.openness(entity), entity.isAlive());
        int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
        RenderType cutout = RenderType.entityCutoutNoCull(skin);
        pose.pushPose();
        getParentModel().getHead().translateAndRotate(pose);
        // Reconstruct adjacent skin and carry the eyebrow with the lid. Never smear a cheek row over an eye.
        VertexConsumer lids = buffers.getBuffer(cutout);
        lids(pose, lids, profile.left(), expression.leftOpen(), expression.innerDrop(), true, light, overlay);
        lids(pose, lids, profile.right(), expression.rightOpen(), expression.innerDrop(), false, light, overlay);
        int eyeOverlay = eyeOverlay(entity, overlay);
        RenderType eyeType = profile.emissive() && eyeOverlay == OverlayTexture.NO_OVERLAY ? RenderType.eyes(skin) : cutout;
        VertexConsumer eyes = buffers.getBuffer(eyeType);
        int eyeLight = profile.emissive() ? LightTexture.FULL_BRIGHT : light;
        eye(pose, eyes, profile.left(), expression.leftOpen(), expression.innerDrop(), true, eyeLight, eyeOverlay);
        eye(pose, eyes, profile.right(), expression.rightOpen(), expression.innerDrop(), false, eyeLight, eyeOverlay);
        pose.popPose();
    }

    private record Opening(float leftTop, float rightTop, float bottom) {}
    private static Opening opening(Eye e, float open, float slant, boolean left) {
        float height = e.bottom()-e.top(), closing = (1-Mth.clamp(open,.15F,1))*height;
        float top = e.top()+closing*.8F, bottom=e.bottom()-closing*.2F;
        float drop=Math.min((bottom-top)*.25F,Math.max(0,slant)*height);
        return new Opening(top+(left?0:drop), top+(left?drop:0), bottom);
    }
    private static void lids(PoseStack p, VertexConsumer v, Eye e, float open, float slant, boolean left, int light, int overlay) {
        Opening o = opening(e, open, slant, left);
        float anchor = e.top()-1.5F, brow = e.top()-1;
        float browLeft = brow+o.leftTop()-e.top(), browRight = brow+o.rightTop()-e.top();
        // Stretch only the skin above the brow; the eyebrow/upper-lid band keeps its source height.
        strip(p,v,e,anchor,anchor,browLeft,browRight,anchor,brow,light,overlay);
        strip(p,v,e,browLeft,browRight,o.leftTop(),o.rightTop(),brow,e.top(),light,overlay);
        float lower = Math.max(e.bottom()+.125F,e.lidV()-16);
        strip(p,v,e,o.bottom(),o.bottom(),lower,lower,e.bottom(),lower,light,overlay);
    }
    private static void strip(PoseStack p, VertexConsumer v, Eye e, float topLeft, float topRight,
                              float bottomLeft, float bottomRight, float sourceTop, float sourceBottom, int light, int overlay) {
        point(p,v,e.left(),topLeft,-4.006F,e.left()+12,sourceTop+16,light,overlay);
        point(p,v,e.left(),bottomLeft,-4.006F,e.left()+12,sourceBottom+16,light,overlay);
        point(p,v,e.right(),bottomRight,-4.006F,e.right()+12,sourceBottom+16,light,overlay);
        point(p,v,e.right(),topRight,-4.006F,e.right()+12,sourceTop+16,light,overlay);
    }
    private static void eye(PoseStack pose, VertexConsumer v, Eye e, float open, float slant, boolean left, int light, int overlay) {
        Opening o = opening(e, open, slant, left);
        // Crop original eye pixels rather than compressing an entire NPC iris into a white slit.
        point(pose,v,e.left(),o.leftTop(),-4.018F,e.left()+12,o.leftTop()+16,light,overlay);
        point(pose,v,e.left(),o.bottom(),-4.018F,e.left()+12,o.bottom()+16,light,overlay);
        point(pose,v,e.right(),o.bottom(),-4.018F,e.right()+12,o.bottom()+16,light,overlay);
        point(pose,v,e.right(),o.rightTop(),-4.018F,e.right()+12,o.rightTop()+16,light,overlay);
    }
    private static void point(PoseStack p, VertexConsumer v, float x,float y,float z,float u,float w,int light, int overlay) {
        ElasticFaceMesh.vertex(p,v,x,y,z,u/64,w/64,light,overlay,1,1,1,1);
    }
}

