package com.pla.annoyinglib.network;

import java.util.Objects;

import com.pla.annoyinglib.event.SpecialAttackOnKeyHeldEvent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.pla.annoyinglib.event.SpecialAttackOnKeyPressedEvent;

public class SpecialAttackMessage implements CustomPacketPayload {

    public static final Type<SpecialAttackMessage> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "special_attack_message"));
    public static final StreamCodec<FriendlyByteBuf, SpecialAttackMessage> STREAM_CODEC = StreamCodec.ofMember(SpecialAttackMessage::buffer, SpecialAttackMessage::new);

    @Override
    public Type<SpecialAttackMessage> type() {
        return TYPE;
    }

    int type;
    int presses;
    boolean hasCrosshairTarget;
    double crosshairTargetX;
    double crosshairTargetY;
    double crosshairTargetZ;

    public SpecialAttackMessage(int type, int presses) {
        this(type, presses, null);
    }

    public SpecialAttackMessage(int type, int presses, Vec3 crosshairTarget) {
        this.type = type;
        this.presses = presses;
        this.hasCrosshairTarget = crosshairTarget != null;
        if (crosshairTarget != null) {
            this.crosshairTargetX = crosshairTarget.x;
            this.crosshairTargetY = crosshairTarget.y;
            this.crosshairTargetZ = crosshairTarget.z;
        }
    }

    public SpecialAttackMessage(FriendlyByteBuf friendlybytebuf) {
        this.type = friendlybytebuf.readInt();
        this.presses = friendlybytebuf.readInt();
        this.hasCrosshairTarget = friendlybytebuf.readBoolean();
        if (this.hasCrosshairTarget) {
            this.crosshairTargetX = friendlybytebuf.readDouble();
            this.crosshairTargetY = friendlybytebuf.readDouble();
            this.crosshairTargetZ = friendlybytebuf.readDouble();
        }
    }

    public static void buffer(SpecialAttackMessage specialAttackMessage, FriendlyByteBuf friendlybytebuf) {
        friendlybytebuf.writeInt(specialAttackMessage.type);
        friendlybytebuf.writeInt(specialAttackMessage.presses);
        friendlybytebuf.writeBoolean(specialAttackMessage.hasCrosshairTarget);
        if (specialAttackMessage.hasCrosshairTarget) {
            friendlybytebuf.writeDouble(specialAttackMessage.crosshairTargetX);
            friendlybytebuf.writeDouble(specialAttackMessage.crosshairTargetY);
            friendlybytebuf.writeDouble(specialAttackMessage.crosshairTargetZ);
        }
    }

    public static void handle(SpecialAttackMessage specialAttackMessage, IPayloadContext supplier) {
        IPayloadContext context = supplier;

        context.enqueueWork(() -> {
            pressAction(Objects.requireNonNull(((ServerPlayer) context.player())), specialAttackMessage.type, specialAttackMessage.presses, specialAttackMessage.getCrosshairTarget());
        });
    }

    public static void pressAction(Player player, int type, int presses) {
        pressAction(player, type, presses, null);
    }

    public static void pressAction(Player player, int type, int presses, Vec3 crosshairTarget) {
        Level level = player.level();
        if (type == 0) {
            SpecialAttackOnKeyPressedEvent.execute(level, player, crosshairTarget);
        } else if (type == 1) {
            SpecialAttackOnKeyHeldEvent.execute(level, player, crosshairTarget);
        }
    }

    private Vec3 getCrosshairTarget() {
        return this.hasCrosshairTarget ? new Vec3(this.crosshairTargetX, this.crosshairTargetY, this.crosshairTargetZ) : null;
    }

}
