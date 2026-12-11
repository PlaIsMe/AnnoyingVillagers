package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.compat.BetterCombatClientCompat;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public record ClientboundBetterCombatAnimation(
        int playerId,
        AnimatedHand animatedHand,
        String animation,
        float swingDurationTicks,
        float upswing
) implements CustomPacketPayload {

    public static final Type<ClientboundBetterCombatAnimation> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "clientbound_better_combat_animation"));
    public static final StreamCodec<FriendlyByteBuf, ClientboundBetterCombatAnimation> STREAM_CODEC = StreamCodec.ofMember(ClientboundBetterCombatAnimation::encode, ClientboundBetterCombatAnimation::decode);

    @Override
    public Type<ClientboundBetterCombatAnimation> type() {
        return TYPE;
    }

    public enum AnimatedHand {
        MAIN_HAND,
        OFF_HAND,
        TWO_HANDED
    }

    public static void encode(ClientboundBetterCombatAnimation msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.playerId);
        buf.writeEnum(msg.animatedHand);
        buf.writeUtf(msg.animation);
        buf.writeFloat(msg.swingDurationTicks);
        buf.writeFloat(msg.upswing);
    }

    public static ClientboundBetterCombatAnimation decode(FriendlyByteBuf buf) {
        return new ClientboundBetterCombatAnimation(
                buf.readVarInt(),
                buf.readEnum(AnimatedHand.class),
                buf.readUtf(),
                buf.readFloat(),
                buf.readFloat()
        );
    }

    public static void handle(ClientboundBetterCombatAnimation msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> {
            if (ModList.get().isLoaded(VanillaWeaponAbilityUtil.BETTER_COMBAT_MOD_ID)) {
                BetterCombatClientCompat.playAnimation(msg);
            }
            if (ModList.get().isLoaded("punchy")) {
                com.pla.annoyinglib.client.compat.PunchyClientCompat.queueAbility(msg);
            }
        });
    }
}
