package com.pla.annoyinglib.network;

import com.pla.annoyinglib.clazz.Difficulty;
import com.pla.annoyinglib.client.gui.journal.JournalProgression;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record ClientboundProgression(Difficulty difficulty) {
    public static void encode(ClientboundProgression message, FriendlyByteBuf buffer) {
        buffer.writeEnum(message.difficulty);
    }

    public static ClientboundProgression decode(FriendlyByteBuf buffer) {
        return new ClientboundProgression(buffer.readEnum(Difficulty.class));
    }

    public static void handle(ClientboundProgression message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> JournalProgression.update(message.difficulty)));
        context.get().setPacketHandled(true);
    }
}
