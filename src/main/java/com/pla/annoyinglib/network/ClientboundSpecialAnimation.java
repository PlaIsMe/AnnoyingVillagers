package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.animation.SpecialClientAnimationState;
import com.pla.annoyinglib.specialanimation.SpecialAnimationId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundSpecialAnimation(int entityId, SpecialAnimationId animationId, int durationTicks) implements CustomPacketPayload {

    public static final Type<ClientboundSpecialAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_special_animation"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundSpecialAnimation> STREAM_CODEC = StreamCodec.ofMember(ClientboundSpecialAnimation::encode, ClientboundSpecialAnimation::decode);

    @Override
    public Type<ClientboundSpecialAnimation> type() {
        return TYPE;
    }

    public static void encode(ClientboundSpecialAnimation msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.animationId.networkId());
        buf.writeVarInt(msg.durationTicks);
    }

    public static ClientboundSpecialAnimation decode(FriendlyByteBuf buf) {
        return new ClientboundSpecialAnimation(buf.readVarInt(), SpecialAnimationId.fromNetworkId(buf.readVarInt()), buf.readVarInt());
    }

    public static void handle(ClientboundSpecialAnimation msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> SpecialClientAnimationState.start(msg.entityId(), msg.animationId(), msg.durationTicks()));
    }
}
