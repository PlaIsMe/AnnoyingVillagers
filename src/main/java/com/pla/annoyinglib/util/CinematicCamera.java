package com.pla.annoyinglib.util;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

/** Server-side presentation API. It never teleports, freezes or grants protection to a player. */
public final class CinematicCamera {
    private CinematicCamera() {}

    public static void focusNearby(Entity subject, Vec3 focus, float facingYaw, double radius, int durationTicks) {
        focusNearby(subject, focus, facingYaw, radius, durationTicks, Math.max(1, Math.round(durationTicks * 0.18F)));
    }

    /** Explicit approach duration lets an event open its portal only after the camera reaches its shot. */
    public static void focusNearby(Entity subject, Vec3 focus, float facingYaw, double radius, int durationTicks, int approachTicks) {
        if (!(subject.level() instanceof ServerLevel level) || !subject.isAlive()) return;
        focusNearby(level, subject.getId(), subject.getUUID(), focus, facingYaw, radius, durationTicks, approachTicks);
    }

    /** A negative network ID frames the location until the scheduled subject is tracked by UUID. */
    public static void focusNearby(ServerLevel level, int subjectId, java.util.UUID subjectUuid, Vec3 focus, float facingYaw,
                                   double radius, int durationTicks, int approachTicks) {
        if (!Double.isFinite(focus.x) || !Double.isFinite(focus.y) || !Double.isFinite(focus.z)
                || !Float.isFinite(facingYaw) || !Double.isFinite(radius)) return;
        double range = Mth.clamp(radius, 1.0D, 64.0D);
        ClientboundCinematicCamera message = new ClientboundCinematicCamera(level.dimension().location(),
                subjectId, subjectUuid, focus, facingYaw, Mth.clamp(durationTicks, 30, 1200),
                Mth.clamp(approachTicks, 1, Mth.clamp(durationTicks, 30, 1200) / 2), true);
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceToSqr(focus) <= range * range) {
                AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), message);
            }
        }
    }
}
