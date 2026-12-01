package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.speech.MobSpeechClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import java.util.UUID;
import java.util.function.Supplier;

public record ClientboundMobSpeech(ResourceLocation dimension, int entityId, UUID uuid, ResourceLocation line,
                                   ResourceLocation sound, int durationTicks, int elapsedTicks, float volume, float pitch) {
    public static void encode(ClientboundMobSpeech m, FriendlyByteBuf b) {
        b.writeResourceLocation(m.dimension); b.writeVarInt(m.entityId); b.writeUUID(m.uuid);
        b.writeResourceLocation(m.line); b.writeResourceLocation(m.sound); b.writeVarInt(m.durationTicks);
        b.writeVarInt(m.elapsedTicks); b.writeFloat(m.volume); b.writeFloat(m.pitch);
    }
    public static ClientboundMobSpeech decode(FriendlyByteBuf b) {
        return new ClientboundMobSpeech(b.readResourceLocation(), b.readVarInt(), b.readUUID(), b.readResourceLocation(),
                b.readResourceLocation(), b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat());
    }
    public static void handle(ClientboundMobSpeech message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MobSpeechClient.receive(message)));
        context.get().setPacketHandled(true);
    }
}
