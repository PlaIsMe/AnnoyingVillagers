package com.pla.annoyinglib.network;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.client.gui.journal.JournalProgression;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundProgression(Difficulty difficulty) implements CustomPacketPayload {

    public static final Type<ClientboundProgression> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_progression"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundProgression> STREAM_CODEC = StreamCodec.ofMember(ClientboundProgression::encode, ClientboundProgression::decode);

    @Override
    public Type<ClientboundProgression> type() {
        return TYPE;
    }

    public static void encode(ClientboundProgression message, FriendlyByteBuf buffer) {
        buffer.writeEnum(message.difficulty);
    }

    public static ClientboundProgression decode(FriendlyByteBuf buffer) {
        return new ClientboundProgression(buffer.readEnum(Difficulty.class));
    }

    public static void handle(ClientboundProgression message, IPayloadContext context) {
        context.enqueueWork(() -> JournalProgression.update(message.difficulty));
    }
}
