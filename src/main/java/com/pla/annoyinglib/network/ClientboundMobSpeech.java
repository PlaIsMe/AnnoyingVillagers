package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.speech.MobSpeechClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import java.util.UUID;

public record ClientboundMobSpeech(ResourceLocation dimension, int entityId, UUID uuid, ResourceLocation line,
                                   ResourceLocation sound, int durationTicks, int elapsedTicks, float volume, float pitch) implements CustomPacketPayload {

    public static final Type<ClientboundMobSpeech> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_mob_speech"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundMobSpeech> STREAM_CODEC = StreamCodec.ofMember(ClientboundMobSpeech::encode, ClientboundMobSpeech::decode);

    @Override
    public Type<ClientboundMobSpeech> type() {
        return TYPE;
    }

    public static void encode(ClientboundMobSpeech m, FriendlyByteBuf b) {
        b.writeResourceLocation(m.dimension); b.writeVarInt(m.entityId); b.writeUUID(m.uuid);
        b.writeResourceLocation(m.line); b.writeResourceLocation(m.sound); b.writeVarInt(m.durationTicks);
        b.writeVarInt(m.elapsedTicks); b.writeFloat(m.volume); b.writeFloat(m.pitch);
    }
    public static ClientboundMobSpeech decode(FriendlyByteBuf b) {
        return new ClientboundMobSpeech(b.readResourceLocation(), b.readVarInt(), b.readUUID(), b.readResourceLocation(),
                b.readResourceLocation(), b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat());
    }
    public static void handle(ClientboundMobSpeech message, IPayloadContext context) {
        context.enqueueWork(() -> MobSpeechClient.receive(message));
    }
}
