package com.pla.annoyinglib.client.engine;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.client.renderer.AttractorAuraGeometry;
import com.pla.annoyinglib.client.renderer.AnimatedVfxRenderTypes;
import com.pla.annoyinglib.util.CommonUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.joml.Matrix4f;
import java.util.LinkedHashMap;
import java.util.Map;

/** Moving yellow-green crescents follow the wielder and sword throughout the cast. */
@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class DiamondAttractorVfx {
    private static final ResourceLocation AURA = ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID,
            "textures/vfx/attractor_detail.png");
    private static final Map<Integer, Cast> ACTIVE = new LinkedHashMap<>();
    private static ClientLevel currentLevel;
    private static final class Cast {
        final long start;
        Entity entity;
        Cast(long start) { this.start = start; }
    }
    private DiamondAttractorVfx() {}

    public static void start(Level level, int id) {
        if (!(level instanceof ClientLevel client)) return;
        reset(client);
        if (ACTIVE.size() >= 32) ACTIVE.remove(ACTIVE.keySet().iterator().next());
        ACTIVE.put(id, new Cast(level.getGameTime()));
    }

    private static void reset(ClientLevel level) {
        if (currentLevel != level) { ACTIVE.clear(); currentLevel = level; }
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { reset(null); }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {

        reset(Minecraft.getInstance().level);
        if (currentLevel == null) return;
        ACTIVE.entrySet().removeIf(entry -> {
            Cast cast = entry.getValue();
            if (cast.entity == null) cast.entity = currentLevel.getEntity(entry.getKey());
            return currentLevel.getGameTime() - cast.start >= 32
                    || cast.entity != null && (cast.entity.isRemoved() || !cast.entity.isAlive());
        });
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || currentLevel == null
                || currentLevel != Minecraft.getInstance().level || ACTIVE.isEmpty()) return;
        var pose = event.getPoseStack();
        Vec3 camera = event.getCamera().getPosition();
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        var type = AnimatedVfxRenderTypes.aura(AURA);
        VertexConsumer out = buffers.getBuffer(type);
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        Matrix4f matrix = pose.last().pose();
        for (Cast cast : ACTIVE.values()) {
            Entity owner = cast.entity;
            if (owner == null || owner.isRemoved() || owner.distanceToSqr(camera) > 96 * 96) continue;
            float age = (float) (currentLevel.getGameTime() - cast.start) + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            float strength = Mth.clamp(age / 4, 0, 1) * Mth.clamp((32 - age) / 9, 0, 1);
            Vec3 base = owner.getPosition(event.getPartialTick().getGameTimeDeltaPartialTick(false));
            boolean firstPerson = owner == Minecraft.getInstance().player && Minecraft.getInstance().options.getCameraType().isFirstPerson();
            float yaw = owner instanceof LivingEntity living
                    ? Mth.rotLerp(event.getPartialTick().getGameTimeDeltaPartialTick(false), living.yBodyRotO, living.yBodyRot) : owner.getYRot();
            Vec3 bodySide = new Vec3(Mth.cos(yaw * Mth.DEG_TO_RAD), 0, Mth.sin(yaw * Mth.DEG_TO_RAD));
            if (!firstPerson) {
                Vec3 center = base.add(0, owner.getBbHeight() * .52, 0).add(owner.getForward().scale(.12));
                float radius = Math.max(.7F, owner.getBbHeight() * .59F);
                aura(out, matrix, center, bodySide, new Vec3(0, 1, 0), radius, age, strength * .8F, owner.getId());
            }
            Vec3 sword = CommonUtil.getVanillaSwordOrBodyPosition(owner, event.getPartialTick().getGameTimeDeltaPartialTick(false));
            Vec3 forward = owner.getViewVector(event.getPartialTick().getGameTimeDeltaPartialTick(false)).normalize();
            Vec3 side = new Vec3(-forward.z, 0, forward.x).normalize();
            if (side.lengthSqr() < .001) side = new Vec3(1, 0, 0);
            Vec3 up = side.cross(forward).normalize();
            if (firstPerson && owner instanceof LivingEntity living) {
                // Keep the local weapon aura in front of the near plane, on the selected main-arm side.
                int arm = living.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
                sword = camera.add(forward.scale(.85)).add(side.scale(.33 * arm)).subtract(up.scale(.27));
            }
            aura(out, matrix, sword, side, up, firstPerson ? .32F : .52F, age, strength, owner.getId() + 7);
        }
        buffers.endBatch(type);
        pose.popPose();
    }

    private static void aura(VertexConsumer out, Matrix4f pose, Vec3 center, Vec3 axisX, Vec3 axisY,
                             float radius, float age, float alpha, int seed) {
        Vec3 normal = axisX.cross(axisY).normalize();
        AttractorAuraGeometry.emit((x, y, z, u, v, red, green, blue, opacity) ->
                out.addVertex(pose, (float) (center.x + axisX.x * x + axisY.x * y + normal.x * z),
                                (float) (center.y + axisX.y * x + axisY.y * y + normal.y * z),
                                (float) (center.z + axisX.z * x + axisY.z * y + normal.z * z)).setColor(red, green, blue, opacity).setUv(u, v), radius, age, alpha, seed & 255);
    }
}
