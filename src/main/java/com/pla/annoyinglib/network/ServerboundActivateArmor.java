package com.pla.annoyinglib.network;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public final class ServerboundActivateArmor implements CustomPacketPayload {

    public static final Type<ServerboundActivateArmor> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "serverbound_activate_armor"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundActivateArmor> STREAM_CODEC = StreamCodec.ofMember(ServerboundActivateArmor::encode, ServerboundActivateArmor::decode);

    @Override
    public Type<ServerboundActivateArmor> type() {
        return TYPE;
    }

    public static void encode(ServerboundActivateArmor msg, FriendlyByteBuf buf) {}

    public static ServerboundActivateArmor decode(FriendlyByteBuf buf) {
        return new ServerboundActivateArmor();
    }

    public static void handle(ServerboundActivateArmor msg, IPayloadContext ctx) {
        IPayloadContext context = ctx;
        context.enqueueWork(() -> {
            ServerPlayer player = ((ServerPlayer) context.player());
            if (player != null && player.isAlive() && !player.isRemoved() && !player.isSpectator()) {
                ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
                if ((ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonChestplateItem_isBlueDemonChestplate(chest) : false)
                        && (ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonChestplateItem_isFullyCharged(chest) : false)) {
                    if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.blueDemonChestplateItem_activateBuff(chest);
                }
                if (ModList.get().isLoaded("herobrine_vessels")) {
                    HerobrineVessels.activateArmor(player);
                }
            }
        });
    }
}
