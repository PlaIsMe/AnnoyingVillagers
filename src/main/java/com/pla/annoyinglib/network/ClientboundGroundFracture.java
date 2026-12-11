package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundGroundFracture(Vec3 location, double radius, boolean noSound, boolean noParticle) implements CustomPacketPayload {

    public static final Type<ClientboundGroundFracture> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_ground_fracture"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundGroundFracture> STREAM_CODEC = StreamCodec.ofMember(ClientboundGroundFracture::encode, ClientboundGroundFracture::decode);

    @Override
    public Type<ClientboundGroundFracture> type() {
        return TYPE;
    }

    public static void encode(ClientboundGroundFracture msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.location.x);
        buf.writeDouble(msg.location.y);
        buf.writeDouble(msg.location.z);
        buf.writeDouble(msg.radius);
        buf.writeBoolean(msg.noSound);
        buf.writeBoolean(msg.noParticle);
    }

    public static ClientboundGroundFracture decode(FriendlyByteBuf buf) {
        return new ClientboundGroundFracture(new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()), buf.readDouble(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(ClientboundGroundFracture msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> ClientPacketHandlers.handleGroundFracture(msg));
    }
}
