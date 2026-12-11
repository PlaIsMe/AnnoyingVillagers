package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.camera.CinematicCameraController;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

public record ClientboundCinematicCamera(ResourceLocation dimension, int subjectId, UUID subjectUuid,
                                         Vec3 focus, float facingYaw, int durationTicks, int approachTicks, boolean refocusable) implements CustomPacketPayload {

    public static final Type<ClientboundCinematicCamera> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_cinematic_camera"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundCinematicCamera> STREAM_CODEC = StreamCodec.ofMember(ClientboundCinematicCamera::encode, ClientboundCinematicCamera::decode);

    @Override
    public Type<ClientboundCinematicCamera> type() {
        return TYPE;
    }

    public ClientboundCinematicCamera(ResourceLocation dimension, int subjectId, UUID subjectUuid, Vec3 focus, float facingYaw, int durationTicks, int approachTicks) {
        this(dimension, subjectId, subjectUuid, focus, facingYaw, durationTicks, approachTicks, false);
    }
    public ClientboundCinematicCamera(ResourceLocation dimension, int subjectId, UUID subjectUuid,
                                      Vec3 focus, float facingYaw, int durationTicks) {
        this(dimension, subjectId, subjectUuid, focus, facingYaw, durationTicks, Math.max(1, Math.round(durationTicks * 0.18F)));
    }
    public static void encode(ClientboundCinematicCamera message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.dimension);
        buffer.writeVarInt(message.subjectId);
        buffer.writeUUID(message.subjectUuid);
        buffer.writeDouble(message.focus.x);
        buffer.writeDouble(message.focus.y);
        buffer.writeDouble(message.focus.z);
        buffer.writeFloat(message.facingYaw);
        buffer.writeVarInt(message.durationTicks);
        buffer.writeVarInt(message.approachTicks);
        buffer.writeBoolean(message.refocusable);
    }

    public static ClientboundCinematicCamera decode(FriendlyByteBuf buffer) {
        return new ClientboundCinematicCamera(buffer.readResourceLocation(), buffer.readVarInt(), buffer.readUUID(),
                new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()), buffer.readFloat(), buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(ClientboundCinematicCamera message, IPayloadContext context) {
        context.enqueueWork(() -> CinematicCameraController.start(message));
    }
}
