package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundPlayerGroundTransitionPosition(double x, double y, double z) implements CustomPacketPayload {

    public static final Type<ClientboundPlayerGroundTransitionPosition> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_player_ground_transition_position"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundPlayerGroundTransitionPosition> STREAM_CODEC = StreamCodec.ofMember(ClientboundPlayerGroundTransitionPosition::encode, ClientboundPlayerGroundTransitionPosition::decode);

    @Override
    public Type<ClientboundPlayerGroundTransitionPosition> type() {
        return TYPE;
    }

    public static void encode(ClientboundPlayerGroundTransitionPosition msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
    }

    public static ClientboundPlayerGroundTransitionPosition decode(FriendlyByteBuf buf) {
        return new ClientboundPlayerGroundTransitionPosition(buf.readDouble(), buf.readDouble(), buf.readDouble());
    }

    public static void handle(ClientboundPlayerGroundTransitionPosition msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> ClientPacketHandlers.handlePlayerGroundTransitionPosition(msg));
    }
}
