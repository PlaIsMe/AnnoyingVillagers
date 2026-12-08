package com.pla.annoyinglib.client.animation;

import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@OnlyIn(Dist.CLIENT)
public final class RigClientAnimationState {
    private static final int DEFAULT_BLEND_IN_TICKS = 2;
    private static final int DEFAULT_BLEND_OUT_TICKS = 4;
    private static final Map<Integer, Active> ACTIVE_ANIMATIONS = new ConcurrentHashMap<>();
    private static final ThreadLocal<LocalPose> LOCAL_POSE = new ThreadLocal<>();
    private record LocalPose(Entity entity, Active active, float elapsed) {}

    /** Render-only actor pose. Never inserts a fake network animation or changes a live entity. */
    public static void withPose(Entity entity, RigAnimationId animation, float elapsedTicks, Runnable render) {
        if (!Float.isFinite(elapsedTicks)) throw new IllegalArgumentException("Nonfinite scene clock");
        LocalPose previous = LOCAL_POSE.get();
        Active active = new Active(animation, entity.getUUID(), 0, RigAnimationSpecs.get(animation).durationTicks(), 0, 0, -1, -1);
        LOCAL_POSE.set(new LocalPose(entity, active, Math.max(0, elapsedTicks)));
        try { render.run(); }
        finally { if (previous == null) LOCAL_POSE.remove(); else LOCAL_POSE.set(previous); }
    }

    private RigClientAnimationState() {
    }

    /** Reconcile a persistent content-owned scene clock, including late entity tracking and reload. */
    public static void synchronizeScene(Entity entity, RigAnimationId animation, int elapsedTicks) {
        int start = entity.tickCount - Math.max(0, elapsedTicks);
        Active old = ACTIVE_ANIMATIONS.get(entity.getId());
        if (old != null && old.animationId() == animation && entity.getUUID().equals(old.entityUuid())
                && old.startedAtTick() == start) return;
        ACTIVE_ANIMATIONS.put(entity.getId(), new Active(animation, entity.getUUID(), start,
                RigAnimationSpecs.get(animation).durationTicks(), DEFAULT_BLEND_IN_TICKS, 0, -1, -1));
    }

    public static void start(int entityId, RigAnimationId animationId, int durationTicks,
                             int trailStartTick, int trailEndTickExclusive) {
        if (durationTicks <= 0) {
            ACTIVE_ANIMATIONS.remove(entityId);
            return;
        }

        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(entityId);
        int startTick = entity == null ? 0 : entity.tickCount;
        UUID entityUuid = entity == null ? null : entity.getUUID();
        Active active = new Active(animationId, entityUuid, startTick, durationTicks,
                DEFAULT_BLEND_IN_TICKS, DEFAULT_BLEND_OUT_TICKS, trailStartTick, trailEndTickExclusive);
        ACTIVE_ANIMATIONS.put(entityId, active);
    }

    public static void clear() {
        ACTIVE_ANIMATIONS.clear();
    }

    public static Map<Integer, Active> snapshot() {
        return Map.copyOf(ACTIVE_ANIMATIONS);
    }

    public static Active getActive(Entity entity, float ageInTicks) {
        LocalPose local = LOCAL_POSE.get();
        if (local != null && local.entity == entity) return local.active;
        Active active = ACTIVE_ANIMATIONS.get(entity.getId());
        if (active == null) {
            return null;
        }

        if (active.entityUuid() != null && !active.entityUuid().equals(entity.getUUID())) {
            ACTIVE_ANIMATIONS.remove(entity.getId(), active);
            return null;
        }

        if (active.expired(ageInTicks)) {
            ACTIVE_ANIMATIONS.remove(entity.getId(), active);
            return null;
        }

        return active;
    }

    public static boolean isToolHidden(Entity entity, HumanoidArm arm) {
        Active active = getActive(entity, entity.tickCount);
        return active != null && RigAnimationSpecs.get(active.animationId()).isToolHidden(arm, active.elapsedTicks(entity.tickCount));
    }

    public record Active(RigAnimationId animationId, UUID entityUuid, int startedAtTick, int durationTicks,
                         int blendInTicks, int blendOutTicks, int trailStartTick, int trailEndTickExclusive) {
        public boolean hasTrailWindow() {
            return this.trailStartTick >= 0 && this.trailEndTickExclusive > this.trailStartTick;
        }

        public boolean trailWindowContains(float elapsedTicks) {
            return this.hasTrailWindow() && elapsedTicks >= this.trailStartTick && elapsedTicks < this.trailEndTickExclusive;
        }
        public float elapsedTicks(float ageInTicks) {
            LocalPose local = LOCAL_POSE.get();
            if (local != null && local.active == this) return local.elapsed;
            return Math.max(0.0F, ageInTicks - this.startedAtTick);
        }

        public float sampleTicks(float ageInTicks) {
            return Math.min(this.elapsedTicks(ageInTicks), this.durationTicks);
        }

        public float weight(float ageInTicks) {
            float elapsedTicks = this.elapsedTicks(ageInTicks);
            if (animationId == RigAnimationId.ELITE_PHASE_WORLD || animationId == RigAnimationId.ELITE_PHASE_SPIRIT
                    || animationId == RigAnimationId.ELITE_PHASE_SUPPORT) {
                float entry = blendInTicks == 0 ? 1 : smoothStep(elapsedTicks / blendInTicks);
                return entry; // Hold the authored pose until the scene releases AI and camera together.
            }
            if (this.blendInTicks > 0 && elapsedTicks < this.blendInTicks) {
                return smoothStep(elapsedTicks / this.blendInTicks);
            }
            if (this.blendOutTicks > 0 && elapsedTicks > this.durationTicks) {
                return 1.0F - smoothStep((elapsedTicks - this.durationTicks) / this.blendOutTicks);
            }

            return elapsedTicks <= this.durationTicks ? 1.0F : 0.0F;
        }

        public boolean expired(float ageInTicks) {
            return this.elapsedTicks(ageInTicks) > this.durationTicks + this.blendOutTicks;
        }

        private static float smoothStep(float value) {
            float clamped = Math.max(0.0F, Math.min(1.0F, value));
            return clamped * clamped * (3.0F - 2.0F * clamped);
        }
    }
}
