package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.ClientPacketHandlers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundMuteExplosionAtPos(BlockPos pos, int lifetimeTicks) implements CustomPacketPayload {

    public static final Type<ClientboundMuteExplosionAtPos> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_mute_explosion_at_pos"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundMuteExplosionAtPos> STREAM_CODEC = StreamCodec.ofMember(ClientboundMuteExplosionAtPos::encode, ClientboundMuteExplosionAtPos::decode);

    @Override
    public Type<ClientboundMuteExplosionAtPos> type() {
        return TYPE;
    }


    public static void encode(ClientboundMuteExplosionAtPos msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
        buf.writeVarInt(msg.lifetimeTicks);
    }

    public static ClientboundMuteExplosionAtPos decode(FriendlyByteBuf buf) {
        return new ClientboundMuteExplosionAtPos(buf.readBlockPos(), buf.readVarInt());
    }

    public static void handle(ClientboundMuteExplosionAtPos msg, IPayloadContext ctx) {
        var c = ctx;
        c.enqueueWork(() -> {
            ClientPacketHandlers.handleMuteExplosionAtPos(msg);
        });
    }
}
