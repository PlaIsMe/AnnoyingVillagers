package com.pla.annoyinglib.speech;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.network.ClientboundMobSpeech;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/** Server-owned speech clock. Content supplies a sound and matching assets/<namespace>/speech/<path>.json. */
@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID)
public final class MobSpeech {
    private static final String KEY = "AnnoyingLibSpeech";
    private MobSpeech() {}

    public static void play(LivingEntity speaker, ResourceLocation line, ResourceLocation sound, int ticks, float volume, float pitch) {
        if (!(speaker.level() instanceof ServerLevel level) || !speaker.isAlive()) return;
        if (ticks < 1 || ticks > 2400 || !Float.isFinite(volume) || !Float.isFinite(pitch) || pitch <= 0) throw new IllegalArgumentException("Invalid speech duration/volume/pitch");
        CompoundTag tag = new CompoundTag();
        tag.putString("Line", line.toString()); tag.putString("Sound", sound.toString());
        tag.putLong("Start", level.getGameTime()); tag.putInt("Ticks", ticks);
        tag.putFloat("Volume", Math.max(0, Math.min(4, volume))); tag.putFloat("Pitch", pitch);
        speaker.getPersistentData().put(KEY, tag);
        broadcast(speaker, packet(speaker, tag));
    }

    public static boolean speaking(LivingEntity speaker) {
        CompoundTag tag = speaker.getPersistentData().getCompound(KEY);
        return speaker.getPersistentData().contains(KEY) && speaker.level().getGameTime() < tag.getLong("Start") + tag.getInt("Ticks");
    }

    public static void stop(LivingEntity speaker) {
        if (speaker.level().isClientSide || !speaker.getPersistentData().contains(KEY)) return;
        CompoundTag tag = speaker.getPersistentData().getCompound(KEY);
        speaker.getPersistentData().remove(KEY);
        broadcast(speaker, new ClientboundMobSpeech(speaker.level().dimension().location(), speaker.getId(), speaker.getUUID(),
                ResourceLocation.tryParse(tag.getString("Line")), ResourceLocation.tryParse(tag.getString("Sound")), 0, 0, 0, 1));
    }

    private static ClientboundMobSpeech packet(LivingEntity entity, CompoundTag tag) {
        return new ClientboundMobSpeech(entity.level().dimension().location(), entity.getId(), entity.getUUID(),
                ResourceLocation.tryParse(tag.getString("Line")), ResourceLocation.tryParse(tag.getString("Sound")),
                tag.getInt("Ticks"), (int)Math.max(0, entity.level().getGameTime() - tag.getLong("Start")), tag.getFloat("Volume"), tag.getFloat("Pitch"));
    }

    private static void broadcast(LivingEntity entity, ClientboundMobSpeech message) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        // Include nearby viewers even when their entity-tracking packet is still in flight.
        for (ServerPlayer player : level.players()) if (message.durationTicks() == 0 || player.distanceToSqr(entity) <= 64 * 64)
            AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    @SubscribeEvent public static void tracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof LivingEntity entity && speaking(entity))
            AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> player), packet(entity, entity.getPersistentData().getCompound(KEY)));
    }

    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.level().isClientSide && entity.getPersistentData().contains(KEY) && (!entity.isAlive() || !speaking(entity))) stop(entity);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST) public static void death(LivingDeathEvent event) {
        stop(event.getEntity());
    }

    @SubscribeEvent public static void removed(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity entity) stop(entity);
    }
}
