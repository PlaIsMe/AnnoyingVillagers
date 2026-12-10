package com.pla.annoyinglib.rig.pose;

import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigColliderAnchor;
import com.pla.annoyinglib.rig.pose.generated.RigGeneratedPoseRegistry;
import net.minecraft.world.phys.Vec3;
import java.util.EnumMap;
import java.util.Map;

public final class RigPoseLibrary {
    private static final double MODEL_UNITS_PER_BLOCK = 16.0D;
    private static final double EPSILON = 1.0E-6D;
    private static final Map<RigAnimationId, RigPoseClip> CLIPS = new EnumMap<>(RigAnimationId.class);

    static {
        RigGeneratedPoseRegistry.register(CLIPS);

    }

    private RigPoseLibrary() {}

    public static RigPoseClip get(RigAnimationId animationId) {
        RigPoseClip clip = CLIPS.get(animationId);
        if (clip == null) throw new IllegalArgumentException("No collider pose data for " + animationId);
        return clip;
    }

    public static RigPoseClip find(RigAnimationId animationId) {
        return CLIPS.get(animationId);
    }

    public static boolean hasMotion(RigAnimationId animationId) {
        RigPoseClip clip = CLIPS.get(animationId);
        return animationId != RigAnimationId.CAST_BACK && clip != null && clip.has(RigColliderAnchor.BODY);
    }

    public static Vec3 modelMotion(RigAnimationId animationId, float elapsedTicks) {
        // CAST_BACK leans the torso locally. Its offsets never translate the legs or the entity.
        if (animationId == RigAnimationId.CAST_BACK) return Vec3.ZERO;
        RigPoseClip clip = CLIPS.get(animationId);
        if (clip == null) return Vec3.ZERO;
        RigPoseClip.Pose body = clip.sample(RigColliderAnchor.BODY, elapsedTicks);
        return new Vec3(body.x(), body.y(), body.z());
    }

    public static Vec3 worldMotionDelta(RigAnimationId animationId, float previousElapsedTicks, float elapsedTicks, Vec3 forward, boolean moveVertical) {
        Vec3 previous = serverMotion(animationId, previousElapsedTicks);
        Vec3 current = serverMotion(animationId, elapsedTicks);
        double sideBlocks = (previous.x - current.x) / MODEL_UNITS_PER_BLOCK;
        double verticalBlocks = moveVertical ? (previous.y - current.y) / MODEL_UNITS_PER_BLOCK : 0.0D;
        double forwardBlocks = (previous.z - current.z) / MODEL_UNITS_PER_BLOCK;
        if (Math.abs(sideBlocks) < EPSILON && Math.abs(verticalBlocks) < EPSILON && Math.abs(forwardBlocks) < EPSILON) return Vec3.ZERO;
        Vec3 horizontalForward = horizontalForward(forward);
        Vec3 right = new Vec3(-horizontalForward.z, 0.0D, horizontalForward.x);
        return right.scale(sideBlocks).add(0.0D, verticalBlocks, 0.0D).add(horizontalForward.scale(forwardBlocks));
    }

    private static Vec3 serverMotion(RigAnimationId animationId, float elapsedTicks) {
        RigPoseClip clip = CLIPS.get(animationId);
        if (clip == null) return Vec3.ZERO;
        RigPoseClip.Pose body = animationId.isAttack() ? clip.sampleNonReversingRootMotion(RigColliderAnchor.BODY, elapsedTicks) : clip.sample(RigColliderAnchor.BODY, elapsedTicks);
        return new Vec3(body.x(), body.y(), body.z());
    }

    public static double maxHorizontalMotionBlocks(RigAnimationId animationId) {
        RigPoseClip clip = CLIPS.get(animationId);
        if (clip == null) return 0.0D;
        return clip.maxHorizontalDistanceModelUnits(RigColliderAnchor.BODY) / MODEL_UNITS_PER_BLOCK;
    }

    private static Vec3 horizontalForward(Vec3 forward) {
        Vec3 horizontal = new Vec3(forward.x, 0.0D, forward.z);
        return horizontal.lengthSqr() < EPSILON ? new Vec3(0.0D, 0.0D, 1.0D) : horizontal.normalize();
    }
}
