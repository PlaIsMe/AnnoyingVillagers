package com.pla.annoyingvillagers.network;

import com.pla.herobrine_vessels.network.ClientboundHerobrinePortalFx;
import com.pla.annoyinglib.network.ClientboundMuteExplosionAtPos;
import com.pla.herobrine_vessels.network.ClientboundEnderAegisSparkFx;
import com.pla.herobrine_vessels.network.ClientboundObsidianArmorAnimation;
import com.pla.annoyinglib.network.VanillaAttackKeyMessage;
import com.pla.annoyinglib.network.ClientboundGroundFracture;
import com.pla.annoyinglib.network.ClientboundSpecialAnimation;
import com.pla.annoyinglib.network.CPApplyShake;
import com.pla.annoyinglib.network.ClientboundPlayerGroundTransitionPosition;
import com.pla.herobrine_vessels.network.ClientboundEliteHerobrineFx;
import com.pla.annoyinglib.network.ClientboundBetterCombatAnimation;
import com.pla.annoyinglib.network.ServerboundActivateArmor;
import com.pla.annoyinglib.network.ClientboundRigAnimation;
import com.pla.annoyinglib.network.SpecialAttackMessage;
import com.pla.annoyinglib.network.ClientboundDiamondAttractorFx;
import com.pla.herobrine_vessels.network.ClientboundHerobrineAssistanceFx;
import com.pla.herobrine_vessels.network.ClientboundGroundStuckKnockoutFx;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Registers the mod's 1.21.1 custom payloads without changing their wire data. */
public final class NetworkRegister {
    private static final String PROTOCOL_VERSION = "2";

    private NetworkRegister() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        client(registrar, ClientboundWoopieSwordWindFx.class, ClientboundWoopieSwordWindFx::encode, ClientboundWoopieSwordWindFx::decode, ClientboundWoopieSwordWindFx::handle);
        client(registrar, ClientboundBlackFireFx.class, ClientboundBlackFireFx::encode, ClientboundBlackFireFx::decode, ClientboundBlackFireFx::handle);
        client(registrar, ClientboundBlueDemonEffectFx.class, ClientboundBlueDemonEffectFx::encode, ClientboundBlueDemonEffectFx::decode, ClientboundBlueDemonEffectFx::handle);

        server(registrar, ServerboundDestructionEyeAttack.class, ServerboundDestructionEyeAttack::encode, ServerboundDestructionEyeAttack::decode, ServerboundDestructionEyeAttack::handle);
        server(registrar, ThrowingEnderPearlMessage.class, ThrowingEnderPearlMessage::buffer, ThrowingEnderPearlMessage::new, ThrowingEnderPearlMessage::handler);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(Class<?> payloadClass) {
        String path = payloadClass.getSimpleName().replaceAll("([a-z0-9])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
        return new CustomPacketPayload.Type(ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, path));
    }

    private static <T extends AnnoyingVillagersPayload> void client(
            PayloadRegistrar registrar,
            Class<T> payloadClass,
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, IPayloadContext> handler
    ) {
        registrar.playToClient(type(payloadClass), codec(encoder, decoder), handler::accept);
    }

    private static <T extends AnnoyingVillagersPayload> void server(
            PayloadRegistrar registrar,
            Class<T> payloadClass,
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder,
            BiConsumer<T, IPayloadContext> handler
    ) {
        registrar.playToServer(type(payloadClass), codec(encoder, decoder), handler::accept);
    }

    private static <T extends AnnoyingVillagersPayload> StreamCodec<RegistryFriendlyByteBuf, T> codec(
            BiConsumer<T, FriendlyByteBuf> encoder,
            Function<FriendlyByteBuf, T> decoder
    ) {
        return StreamCodec.of((buffer, message) -> encoder.accept(message, buffer), decoder::apply);
    }
}
