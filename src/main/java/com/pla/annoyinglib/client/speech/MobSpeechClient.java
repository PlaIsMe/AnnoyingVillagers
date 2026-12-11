package com.pla.annoyinglib.client.speech;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.client.camera.CinematicCameraController;
import com.pla.annoyinglib.network.ClientboundMobSpeech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class MobSpeechClient {
    private static final Map<UUID, Playback> PLAYING = new HashMap<>();
    private MobSpeechClient() {}

    public static void receive(ClientboundMobSpeech message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.level.dimension().location().equals(message.dimension())) return;
        Playback old = PLAYING.get(message.uuid());
        // StartTracking can follow the original nearby packet. Do not restart the audio.
        if (old != null && message.durationTicks() > 0 && old.message.line().equals(message.line())
                && Math.abs(old.age - message.elapsedTicks()) < 5) return;
        if (old != null) { old.stop(); PLAYING.remove(message.uuid()); }
        if (message.durationTicks() <= 0 || message.durationTicks() > 2400 || message.elapsedTicks() >= message.durationTicks()
                || message.elapsedTicks() < 0 || !Float.isFinite(message.pitch()) || message.pitch() <= 0 || !Float.isFinite(message.volume())) return;
        PLAYING.put(message.uuid(), new Playback(message, mc.level));
    }

    public static float openness(Entity entity) {
        Playback playback = PLAYING.get(entity.getUUID());
        return playback == null || playback.level != entity.level() ? 0 : playback.track.openness(playback.seconds());
    }

    public static ElasticFaceMesh.Shape faceShape(Entity entity) {
        Playback playback = PLAYING.get(entity.getUUID());
        if (playback == null || playback.level != entity.level() || !entity.isAlive()) return null;
        float seconds = playback.seconds();
        float opening = .25F * playback.track.openness(seconds - .025F)
                + .5F * playback.track.openness(seconds) + .25F * playback.track.openness(seconds + .025F);
        float weight = Math.min(1, Math.min(seconds / .15F,
                (playback.message.durationTicks() * playback.message.pitch() / 20F - seconds) / .2F));
        return new ElasticFaceMesh.Shape(opening, playback.track.roundness(seconds), Math.max(0, weight));
    }

    /** Audio-relative time for custom content presentation; negative when the entity is not speaking. */
    public static float elapsedSeconds(Entity entity) {
        Playback playback = entity == null ? null : PLAYING.get(entity.getUUID());
        return playback == null || playback.level != entity.level() ? -1 : playback.seconds();
    }

    public static SpeechTrack.CameraKey framing(Entity entity) {
        Playback playback = entity == null ? null : PLAYING.get(entity.getUUID());
        return playback == null || playback.level != entity.level() ? null : playback.track.framing(playback.seconds());
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        PLAYING.values().removeIf(playback -> {
            Entity entity = playback.entity();
            if (playback.level != mc.level || mc.player == null || playback.age >= playback.message.durationTicks()
                    || entity != null && (!entity.isAlive() || entity.isRemoved() || entity.distanceToSqr(mc.player) > 72 * 72)
                    || entity == null && (playback.sawEntity || playback.age - playback.message.elapsedTicks() > 30)) {
                playback.stop(); return true;
            }
            if (entity != null && !playback.sawEntity) {
                playback.sawEntity = true;
                // Minecraft cannot seek an OGG stream. Late trackers see current poses/captions without replaying old audio.
                if (playback.message.elapsedTicks() <= 3) {
                    playback.voice = new Voice(playback);
                    mc.getSoundManager().play(playback.voice);
                }
            }
            playback.age++;
            return false;
        });
    }

    @SubscribeEvent public static void hud(RenderGuiEvent.Post event) {
        if (!CinematicCameraController.active() && !Minecraft.getInstance().options.hideGui) renderCaptions(event.getGuiGraphics());
    }

    public static void renderCaptions(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Playback selected = null;
        double distance = 64 * 64;
        for (Playback playback : PLAYING.values()) {
            Entity entity = playback.entity();
            if (entity != null && entity.distanceToSqr(mc.player) < distance) {
                selected = playback; distance = entity.distanceToSqr(mc.player);
            }
        }
        if (selected == null) return;
        float seconds = selected.seconds();
        for (SpeechTrack.Caption caption : selected.track.captions()) {
            if (seconds < caption.start() || seconds >= caption.end()) continue;
            float fade = Math.min(Mth.clamp((seconds - caption.start()) / .12F, 0, 1), Mth.clamp((caption.end() - seconds) / .2F, 0, 1));
            int alpha = (int)(255 * fade);
            if (alpha < 5) continue;
            int width = mc.getWindow().getGuiScaledWidth(), height = mc.getWindow().getGuiScaledHeight();
            float scale = Math.min(1.7F, width / 240F);
            var lines = mc.font.split(Component.translatable(caption.key()), (int)(width * .86F / scale));
            graphics.pose().pushPose();
            graphics.pose().translate(width / 2F, height * .78F - (lines.size() - 1) * 6 * scale, 0);
            graphics.pose().scale(scale, scale, 1);
            for (int i = 0; i < lines.size(); i++) graphics.drawString(mc.font, lines.get(i), -mc.font.width(lines.get(i)) / 2, i * 12, alpha << 24 | 0xFFFFFF, true);
            graphics.pose().popPose();
            break;
        }
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYING.values().forEach(Playback::stop); PLAYING.clear();
    }

    private static final class Playback {
        final ClientboundMobSpeech message;
        final ClientLevel level;
        final SpeechTrack track;
        int age;
        boolean sawEntity;
        Voice voice;
        Playback(ClientboundMobSpeech message, ClientLevel level) {
            this.message = message; this.level = level; age = message.elapsedTicks(); track = SpeechTrack.load(message.line());
        }
        Entity entity() {
            Entity entity = level.getEntity(message.entityId());
            return entity != null && entity.getUUID().equals(message.uuid()) ? entity : null;
        }
        float seconds() { return (age + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) * message.pitch() / 20F; }
        void stop() { if (voice != null) Minecraft.getInstance().getSoundManager().stop(voice); }
    }

    private static final class Voice extends AbstractTickableSoundInstance {
        private final Playback playback;
        Voice(Playback playback) {
            super(SoundEvent.createVariableRangeEvent(playback.message.sound()), SoundSource.VOICE, RandomSource.create());
            this.playback = playback; volume = playback.message.volume(); pitch = playback.message.pitch();
            attenuation = Attenuation.NONE;
            tick();
        }
        @Override public void tick() {
            Entity entity = playback.entity();
            if (entity == null || !entity.isAlive() || playback.age >= playback.message.durationTicks()) { stop(); return; }
            x = entity.getX(); y = entity.getEyeY(); z = entity.getZ();
        }
    }
}
