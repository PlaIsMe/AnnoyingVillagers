package com.pla.annoyinglib.network;

import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public class VanillaAttackKeyMessage implements CustomPacketPayload {

    public static final Type<VanillaAttackKeyMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "vanilla_attack_key_message"));
    public static final StreamCodec<FriendlyByteBuf, VanillaAttackKeyMessage> STREAM_CODEC = StreamCodec.ofMember(VanillaAttackKeyMessage::buffer, VanillaAttackKeyMessage::new);

    @Override
    public Type<VanillaAttackKeyMessage> type() {
        return TYPE;
    }

    public VanillaAttackKeyMessage() {
    }

    public VanillaAttackKeyMessage(FriendlyByteBuf buffer) {
    }

    public static void buffer(VanillaAttackKeyMessage message, FriendlyByteBuf buffer) {
    }

    public static void handle(VanillaAttackKeyMessage message, IPayloadContext supplier) {
        IPayloadContext context = supplier;
        context.enqueueWork(() -> {
            ServerPlayer player = ((ServerPlayer) context.player());
            if (player == null || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
            if (ModList.get().isLoaded("herobrine_vessels")) {
                HerobrineVessels.onAttackKey(player);
            }
        });
    }

}
