package com.pla.annoyinglib.client.camera;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.network.ClientboundCinematicCamera;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;
import com.pla.annoyinglib.init.AnnoyingLibModKeyMappings;
import net.minecraftforge.event.TickEvent;
import com.pla.annoyinglib.client.speech.MobSpeechClient;
import com.pla.annoyinglib.client.speech.SpeechTrack;

/** Short, cancellable local shot; camera options and player position/rotation are never changed. */
@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class CinematicCameraController {
    private static CinematicScreen current;
    private static final Map<UUID, CinematicScreen> dismissed = new LinkedHashMap<>();

    /** A user skip releases input, but keeps the original scene clock until it expires. */
    private static void dismiss() {
        if (current != null && current.request.refocusable() && !current.selfTeleport
                && !current.request.subjectUuid().equals(current.player.getUUID())) {
            dismissed.put(current.request.subjectUuid(), current);
            while (dismissed.size() > 16) dismissed.remove(dismissed.keySet().iterator().next());
        }
        cancel();
    }

    private static boolean validResume(CinematicScreen scene) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != scene.level || mc.player != scene.player || !scene.player.isAlive()
                || scene.elapsed() >= scene.duration || scene.player.distanceToSqr(scene.request.focus()) > 72 * 72
                || !scene.level.hasChunkAt(BlockPos.containing(scene.request.focus()))) return false;
        Entity subject = scene.resolveSubject();
        return subject == null ? !scene.sawSubject && scene.request.subjectId() < 0
                : subject.isAlive() && subject.getUUID().equals(scene.request.subjectUuid());
    }

    private static CinematicScreen aimedScene() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.player.isSpectator()
                || !mc.player.isAlive() || mc.player.hurtTime > 0) return null;
        CinematicScreen best = null;
        double bestDot = .985;
        for (CinematicScreen scene : dismissed.values()) {
            if (!validResume(scene)) continue;
            Entity entity = scene.resolveSubject();
            Vec3 target = entity == null ? scene.request.focus() : entity.getEyePosition();
            target = new Vec3(target.x, Math.max(target.y, scene.request.focus().y), target.z);
            Vec3 eye = mc.player.getEyePosition(), delta = target.subtract(eye);
            if (delta.lengthSqr() > 64 * 64 || delta.lengthSqr() < .01) continue;
            double dot = mc.player.getViewVector(1).dot(delta.normalize());
            if (dot <= bestDot) continue;
            var hit = mc.level.clip(new ClipContext(eye, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(target) > 2.25) continue;
            best = scene; bestDot = dot;
        }
        return best;
    }

    @SubscribeEvent public static void refocusTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        dismissed.values().removeIf(scene -> !validResume(scene));
        while (AnnoyingLibModKeyMappings.REFOCUS_CINEMATIC.consumeClick()) {
            CinematicScreen scene = aimedScene();
            if (scene == null) continue;
            dismissed.remove(scene.request.subjectUuid());
            CinematicScreen resumed = new CinematicScreen(scene.request, false, Vec3.ZERO, scene.allowSpectator, scene.path);
            resumed.startedTick = scene.startedTick;
            resumed.duration = scene.duration;
            resumed.sawSubject = scene.sawSubject;
            resumed.trackedSubject = scene.resolveSubject();
            resumed.lastSpeechFraming = scene.lastSpeechFraming;
            current = resumed;
            Minecraft.getInstance().setScreen(resumed);
        }
    }

    @SubscribeEvent public static void refocusHint(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || aimedScene() == null) return;
        event.getGuiGraphics().drawCenteredString(mc.font, Component.translatable("gui.annoyinglib.refocus_cinematic",
                AnnoyingLibModKeyMappings.REFOCUS_CINEMATIC.getTranslatedKeyMessage()),
                mc.getWindow().getGuiScaledWidth() / 2, mc.getWindow().getGuiScaledHeight() - 55, 0xD6CEE5);
    }

    public static boolean hasScene(UUID subject) {
        return current != null && current.request.subjectUuid().equals(subject) || dismissed.containsKey(subject);
    }

    public static boolean isViewing(UUID subject, ShotPath path) {
        return active() && current.path == path && current.request.subjectUuid().equals(subject);
    }

    private CinematicCameraController() {}

    public record CameraPose(Vec3 position, float yaw, float pitch) {}

    public record ShotFrame(Vec3 focus, Vec3 position) {}

    @FunctionalInterface
    public interface ShotPath {
        ShotFrame frame(ClientboundCinematicCamera request, long elapsedMillis);

        /** Optional remaining scene length, including the return, when the subject first appears. */
        default int durationFromSubjectTicks(ClientboundCinematicCamera request) { return 0; }
    }

    public static void start(ClientboundCinematicCamera message) {
        start(message, false, Vec3.ZERO, false, null);
    }

    /** Opt-in for scripted transformations that place the viewer in spectator mode. */
    public static void startIncludingSpectators(ClientboundCinematicCamera message) {
        startIncludingSpectators(message, null);
    }

    public static void startIncludingSpectators(ClientboundCinematicCamera message, @Nullable ShotPath path) {
        start(message, false, Vec3.ZERO, true, path);
    }

    /** Two local shots across a player teleport. A skipped departure also skips the arrival. */
    public static void startTeleport(ClientboundCinematicCamera message, boolean arrival) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || !client.player.getUUID().equals(message.subjectUuid())) return;
        Vec3 offset = Vec3.ZERO;
        if (arrival) {
            if (!active() || !current.selfTeleport || !current.request.subjectUuid().equals(message.subjectUuid())) return;
            offset = message.focus().subtract(current.request.focus());
            cancel();
        }
        start(message, true, offset, false, null);
    }

    private static void start(ClientboundCinematicCamera message, boolean selfTeleport, Vec3 cameraOffset, boolean allowSpectator,
                              @Nullable ShotPath path) {
        Minecraft client = Minecraft.getInstance();
        if (active() && current.request.subjectUuid().equals(message.subjectUuid())) cancelForSubject(message.subjectUuid());
        if (client.level == null || client.player == null || client.screen != null
                || !client.level.dimension().location().equals(message.dimension())
                || !Double.isFinite(message.focus().x) || !Double.isFinite(message.focus().y)
                || !Double.isFinite(message.focus().z) || !Float.isFinite(message.facingYaw())
                || client.player.distanceToSqr(message.focus()) > 64 * 64
                || (!selfTeleport && !client.level.hasChunkAt(BlockPos.containing(message.focus())))
                || !client.player.isAlive() || !allowSpectator && client.player.isSpectator() || client.player.hurtTime > 0) return;
        CinematicScreen screen = new CinematicScreen(message, selfTeleport, cameraOffset, allowSpectator, path);
        dismissed.remove(message.subjectUuid());
        current = screen;
        client.setScreen(screen);
    }

    public static float entryWeight() { return active() ? current.entering() : 0; }

    public static boolean active() {
        Minecraft client = Minecraft.getInstance();
        return current != null && client.screen == current && client.level == current.level && client.player == current.player;
    }

    public static void cancel() {
        CinematicScreen screen = current;
        current = null;
        Minecraft client = Minecraft.getInstance();
        if (screen != null && client.screen == screen) client.setScreen(null);
    }

    public static void cancelForSubject(UUID subject) {
        dismissed.remove(subject);
        if (current != null && current.request.subjectUuid().equals(subject)) cancel();
    }

    @Nullable
    public static CameraPose camera(Vec3 vanillaPosition, float vanillaYaw, float vanillaPitch) {
        return active() ? current.cameraPose(vanillaPosition, vanillaYaw, vanillaPitch) : null;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { cancel(); dismissed.clear(); }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Pre event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void outline(RenderHighlightEvent.Block event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (active() && event.usedConfiguredFov()) {
            var framing = current.framing();
            double target = framing != null && framing.fov() > 0 ? framing.fov() : event.getFOV() * .78D;
            event.setFOV(Mth.lerp(current.weight(), event.getFOV(), target));
        }
    }

    @SubscribeEvent
    public static void cameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (active()) {
            var framing = current.framing();
            if (framing != null) event.setRoll(Mth.lerp(current.weight(), event.getRoll(), framing.roll()));
        }
    }

    private static float smooth(double value) {
        float t = (float) Mth.clamp(value, 0.0D, 1.0D);
        return t * t * (3.0F - 2.0F * t);
    }

    private static final class CinematicScreen extends Screen {
        private final ClientboundCinematicCamera request;
        private final ClientLevel level;
        private final LocalPlayer player;
        private final Vec3 initialPosition;
        private final float initialYaw;
        private final float initialPitch;
        private long startedTick;
        private final long entered = Util.getMillis();
        private long duration;
        private final long approach;
        private final boolean selfTeleport;
        private final boolean allowSpectator;
        @Nullable private final ShotPath path;
        private boolean sawSubject;

        private CinematicScreen(ClientboundCinematicCamera request, boolean selfTeleport, Vec3 cameraOffset, boolean allowSpectator,
                               @Nullable ShotPath path) {
            super(Component.translatable("screen.annoyinglib.cinematic"));
            this.request = request;
            this.selfTeleport = selfTeleport;
            this.allowSpectator = allowSpectator;
            this.path = path;
            Minecraft client = Minecraft.getInstance();
            level = client.level;
            startedTick = level.getGameTime();
            player = client.player;
            var camera = client.gameRenderer.getMainCamera();
            Vec3 start = camera.getPosition().add(cameraOffset);
            initialPosition = selfTeleport ? new Vec3(start.x, Math.max(start.y, request.focus().y), start.z) : start;
            initialYaw = camera.getYRot();
            initialPitch = camera.getXRot();
            duration = Mth.clamp(request.durationTicks(), 30, 1200) * 50L;
            approach = request.approachTicks() == 0 ? 0L : Math.max(50L, Math.min(request.approachTicks() * 50L, duration / 2));
        }

        // Keep the long-millisecond hook used by possession holds, but advance between game ticks.
        // A tick-only clock makes position, rotation and FOV visibly step during the return.
        private long elapsed() {
            return Math.max(0, Math.round((level.getGameTime() - startedTick
                    + Minecraft.getInstance().getFrameTime()) * 50.0D));
        }

        private float entering() { return approach == 0 ? 1.0F : smooth((Util.getMillis() - entered) / (double) approach); }

        private float returning() { return smooth((elapsed() - duration + Math.min(1200, duration * 0.24D)) / Math.min(1200, duration * 0.24D)); }

        private float weight() { return entering() * (1.0F - returning()); }

        @Override
        public void tick() {
            if (Minecraft.getInstance().level != level || Minecraft.getInstance().player != player
                    || !player.isAlive() || !allowSpectator && player.isSpectator() || player.hurtTime > 0
                    || player.distanceToSqr(request.focus()) > 72 * 72
                    || (!level.hasChunkAt(BlockPos.containing(request.focus())) && (!selfTeleport || elapsed() > 1500L))
                    || elapsed() >= duration) {
                cancel();
                return;
            }
            // The focus packet may precede entity tracking by a tick. Never follow a reused entity ID.
            Entity subject = resolveSubject();
            trackedSubject = subject;
            if (subject != null) {
                if (!request.subjectUuid().equals(subject.getUUID()) || !subject.isAlive()) { cancel(); return; }
                if (!sawSubject && path != null) {
                    int remaining = path.durationFromSubjectTicks(request);
                    if (remaining > 0) duration = Math.min(duration, elapsed() + remaining * 50L);
                }
                sawSubject = true;
            } else if (sawSubject || request.subjectId() >= 0 && elapsed() > Math.max(1500L, approach + 1500L)) cancel();
        }

        private Entity trackedSubject;
        private SpeechTrack.CameraKey lastSpeechFraming;
        private CameraPose returnStart;
        private SpeechTrack.CameraKey returnFraming;

        private SpeechTrack.CameraKey framing() {
            if (returnStart != null) return returnFraming;
            if (path != null || !request.refocusable()) return null;
            var frame = MobSpeechClient.framing(trackedSubject);
            if (frame != null) lastSpeechFraming = frame;
            // Keep the final shot through the animation recovery and the camera's own exit blend.
            return lastSpeechFraming;
        }

        private Entity resolveSubject() {
            if (request.subjectId() >= 0) return level.getEntity(request.subjectId());
            if (trackedSubject != null && !trackedSubject.isRemoved()) return trackedSubject;
            for (Entity candidate : level.entitiesForRendering()) {
                if (candidate.getUUID().equals(request.subjectUuid())) return candidate;
            }
            return null;
        }

        private CameraPose cameraPose(Vec3 vanillaPosition, float vanillaYaw, float vanillaPitch) {
            double yaw = Math.toRadians(request.facingYaw());
            Vec3 forward = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw));
            Vec3 side = new Vec3(forward.z, 0, -forward.x);
            float drift = smooth((elapsed() - approach) / (duration * 0.76D - approach));
            Vec3 focus = request.focus();
            Vec3 shot = focus.add(forward.scale(Mth.lerp(drift, 8.5D, 6.0D)))
                    .add(side.scale(Mth.lerp(drift, -0.8D, 0.8D))).add(0, 0.9D, 0);
            var framing = framing();
            if (framing != null && trackedSubject != null) {
                Vec3 subject = trackedSubject.getPosition(Minecraft.getInstance().getFrameTime());
                focus = subject.add(0, framing.focusHeight(), 0).add(side.scale(framing.focusSide())).add(forward.scale(framing.focusForward()));
                shot = subject.add(forward.scale(framing.distance())).add(side.scale(framing.side()))
                        .add(0, framing.focusHeight() + framing.height(), 0);
            }
            if (path != null) {
                ShotFrame frame = path.frame(request, elapsed());
                focus = frame.focus();
                shot = frame.position();
            }
            shot = clip(focus, shot);
            Vec3 look = focus.subtract(shot);
            float targetYaw = (float) (Math.toDegrees(Math.atan2(look.z, look.x)) - 90.0D);
            float targetPitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
            float entry = entering(), exit = returning();
            if (exit > 0 && returnStart == null) {
                // The subject can resume moving/turning before the camera finishes returning.
                // Latch the shot once; do not orbit it or re-aim from the moving return position.
                returnStart = new CameraPose(shot, targetYaw, targetPitch);
                returnFraming = framing;
            }
            if (returnStart != null) {
                shot = returnStart.position();
                targetYaw = returnStart.yaw();
                targetPitch = returnStart.pitch();
            }
            Vec3 position = initialPosition.lerp(shot, entry).lerp(vanillaPosition, exit);
            // A portal transition puts the player's eyes below solid ground. Keep the shot
            // anchored above its portal instead of clipping the camera into that ground.
            // A cut uses the shrine-side shot clipping until the camera starts returning.
            if (approach != 0 || exit > 0) {
                position = clip(selfTeleport ? request.focus() : player.getEyePosition(Minecraft.getInstance().getFrameTime()), position);
            }
            float shotYaw = initialYaw + Mth.wrapDegrees(targetYaw - initialYaw) * entry;
            float shotPitch = Mth.lerp(entry, initialPitch, targetPitch);
            return new CameraPose(position, shotYaw + Mth.wrapDegrees(vanillaYaw - shotYaw) * exit,
                    Mth.lerp(exit, shotPitch, vanillaPitch));
        }

        /** Eight rays preserve a small near-plane volume instead of letting the camera enter a wall. */
        private Vec3 clip(Vec3 anchor, Vec3 desired) {
            Vec3 ray = desired.subtract(anchor);
            double length = ray.length();
            if (length < 0.001D) return anchor;
            double allowed = length;
            for (int corner = 0; corner < 8; corner++) {
                Vec3 offset = new Vec3((corner & 1) == 0 ? -0.15D : 0.15D,
                        (corner & 2) == 0 ? -0.15D : 0.15D, (corner & 4) == 0 ? -0.15D : 0.15D);
                var hit = level.clip(new ClipContext(anchor.add(offset), desired.add(offset),
                        ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
                if (hit.getType() != HitResult.Type.MISS)
                    allowed = Math.min(allowed, Math.max(0.0D, hit.getLocation().distanceTo(anchor.add(offset)) - 0.2D));
            }
            return anchor.add(ray.scale(allowed / length));
        }

        @Override public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER) {
                dismiss();
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override public void onClose() { dismiss(); }
        @Override public void removed() { if (current == this) current = null; }
        @Override public boolean isPauseScreen() { return false; }

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int bar = Math.round(height * 0.085F * weight());
            graphics.fill(0, 0, width, bar, 0xFF08070D);
            graphics.fill(0, height - bar, width, height, 0xFF08070D);
            graphics.drawCenteredString(font, Component.translatable("screen.annoyinglib.cinematic.controls"),
                    width / 2, height - 41, 0xD6CEE5);
            MobSpeechClient.renderCaptions(graphics);
            super.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}
