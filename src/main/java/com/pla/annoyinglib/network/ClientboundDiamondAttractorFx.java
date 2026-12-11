package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.ClientPacketHandlers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundDiamondAttractorFx(int entityId) implements CustomPacketPayload {

    public static final Type<ClientboundDiamondAttractorFx> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_diamond_attractor_fx"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundDiamondAttractorFx> STREAM_CODEC = StreamCodec.ofMember(ClientboundDiamondAttractorFx::encode, ClientboundDiamondAttractorFx::decode);

    @Override
    public Type<ClientboundDiamondAttractorFx> type() {
        return TYPE;
    }


    public ClientboundDiamondAttractorFx(Entity entity) {
        this(entity.getId());
    }

    public static void encode(ClientboundDiamondAttractorFx msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
    }

    public static ClientboundDiamondAttractorFx decode(FriendlyByteBuf buf) {
        return new ClientboundDiamondAttractorFx(buf.readVarInt());
    }

    public static void handle(ClientboundDiamondAttractorFx msg, IPayloadContext ctx) {
        IPayloadContext c = ctx;

        c.enqueueWork(() -> {
            ClientPacketHandlers.handleDiamondAttractor(msg);
        });

    }
}
