package com.pla.annoyinglib.network;

import com.pla.annoyinglib.client.engine.CameraEngine;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public class CPApplyShake implements CustomPacketPayload {

    public static final Type<CPApplyShake> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("annoyinglib", "cp_apply_shake"));
    public static final StreamCodec<FriendlyByteBuf, CPApplyShake> STREAM_CODEC = StreamCodec.ofMember(CPApplyShake::encode, CPApplyShake::new);

    @Override
    public Type<CPApplyShake> type() {
        return TYPE;
    }

    private final int time;
    private final float strength;
    private final float frequency;
    private final int decay_time;

    public CPApplyShake(int time, float strength, float frequency, int decay_time){
        this.time = time;
        this.strength = strength;
        this.frequency = frequency;
        this.decay_time = decay_time;
    }
    public CPApplyShake(FriendlyByteBuf buf){
        this.time = buf.readInt();
        this.strength = buf.readFloat();
        this.frequency = buf.readFloat();
        this.decay_time = buf.readInt();
    }
    public void encode(FriendlyByteBuf buf){
        buf.writeInt(time);
        buf.writeFloat(strength);
        buf.writeFloat(frequency);
        buf.writeInt(decay_time);
    }

    public void handle(IPayloadContext context) {
        IPayloadContext ctx = context;
        ctx.enqueueWork(() -> {
            CameraEngine engine = CameraEngine.getInstance();
            if (engine != null) {
                engine.shakeCamera(strength, time, frequency, decay_time);
            }
        });
    }
}
