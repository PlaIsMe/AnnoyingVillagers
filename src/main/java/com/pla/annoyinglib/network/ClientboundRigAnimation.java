package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.ClientPacketHandlers;
import com.pla.annoyinglib.rig.RigAnimationId;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


/**
 * Server-authoritative rig animation timing. Trail timing is deliberately sent with the
 * animation instead of being hard-coded client-side: attacks emit continuously from the
 * first attack-window start through the final attack-window end.
 */
public record ClientboundRigAnimation(int entityId, RigAnimationId animationId, int durationTicks,
                                      int trailStartTick, int trailEndTickExclusive) implements CustomPacketPayload {

    public static final Type<ClientboundRigAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_rig_animation"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundRigAnimation> STREAM_CODEC = StreamCodec.ofMember(ClientboundRigAnimation::encode, ClientboundRigAnimation::decode);

    @Override
    public Type<ClientboundRigAnimation> type() {
        return TYPE;
    }

    public static final int NO_TRAIL_TICK = -1;

    public static void encode(ClientboundRigAnimation msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
        buf.writeVarInt(msg.animationId.networkId());
        buf.writeVarInt(msg.durationTicks);
        buf.writeInt(msg.trailStartTick);
        buf.writeInt(msg.trailEndTickExclusive);
    }

    public static ClientboundRigAnimation decode(FriendlyByteBuf buf) {
        return new ClientboundRigAnimation(
                buf.readVarInt(),
                RigAnimationId.fromNetworkId(buf.readVarInt()),
                buf.readVarInt(),
                buf.readInt(),
                buf.readInt()
        );
    }

    public static void handle(ClientboundRigAnimation msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;
        c.enqueueWork(() -> ClientPacketHandlers.handleRigAnimation(msg));
    }
}
