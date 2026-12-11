package com.pla.annoyinglib.client.camera;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;
import java.util.LinkedHashMap;
import java.util.Map;
import com.pla.annoyinglib.init.AnnoyingLibModKeyMappings;
import com.pla.annoyinglib.client.speech.MobSpeechClient;
import com.pla.annoyinglib.client.speech.SpeechTrack;

/** Short, cancellable local shot; camera options and player position/rotation are never changed. */
@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class CinematicCameraController {
    private static CinematicScreen current;
    private static final Map<UUID, CinematicScreen> dismissed = new LinkedHashMap<>();

    /** A user skip releases input, but keeps the original scene clock until it expires. */
    private static void dismiss() {
        if (current != null && current.path != null) current.path.dismissed();
        if (current != null && current.request.refocusable() && !current.selfTeleport
                && !current.request.subjectUuid().equals(current.player.getUUID())) {
            remember(current);
        }
        cancel();
    }

    private static void remember(CinematicScreen scene) {
        dismissed.put(scene.request.subjectUuid(), scene);
        while (dismissed.size() > 16) dismissed.remove(dismissed.keySet().iterator().next());
    }

    private static boolean validResume(CinematicScreen scene) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != scene.level || mc.player != scene.player || !scene.player.isAlive()
                || scene.elapsed() >= scene.duration || scene.player.distanceToSqr(scene.request.focus()) > 72 * 72
                || !scene.level.hasChunkAt(BlockPos.containing(scene.request.focus()))) return false;
        Entity subject = scene.resolveSubject();
        return subject == null ? !scene.sawSubject && scene.request.subjectId() < 0
                : scene.validSubject(subject);
    }

    private static CinematicScreen aimedScene() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null
                || !mc.player.isAlive() || mc.player.hurtTime > 0) return null;
        CinematicScreen best = null;
        double bestDot = -1;
        for (CinematicScreen scene : dismissed.values()) {
            if (mc.player.isSpectator() && !scene.allowSpectator) continue;
            if (!validResume(scene)) continue;
            Entity entity = scene.resolveSubject();
            Vec3 target = entity == null ? scene.request.focus() : entity.getEyePosition();
            target = new Vec3(target.x, Math.max(target.y, scene.request.focus().y), target.z);
            if (scene.path != null) target = scene.path.refocusTarget(scene.request, target);
            Vec3 eye = mc.player.getEyePosition(), delta = target.subtract(eye);
            if (delta.lengthSqr() > 64 * 64 || delta.lengthSqr() < .01) continue;
            double dot = mc.player.getViewVector(1).dot(delta.normalize());
            if (dot <= bestDot || dot < (scene.path == null ? .985 : scene.path.refocusMinimumDot())) continue;
            var hit = mc.level.clip(new ClipContext(eye, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() != HitResult.Type.MISS && hit.getLocation().distanceToSqr(target) > 2.25) continue;
            best = scene; bestDot = dot;
        }
        return best;
    }

    @SubscribeEvent public static void refocusTick(ClientTickEvent.Post event) {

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
        CinematicScreen scene = aimedScene();
        if (mc.options.hideGui || scene == null) return;
        Component hint = Component.translatable("gui.annoyinglib.refocus_cinematic",
                AnnoyingLibModKeyMappings.REFOCUS_CINEMATIC.getTranslatedKeyMessage());
        int center = mc.getWindow().getGuiScaledWidth() / 2;
        int y = mc.getWindow().getGuiScaledHeight() - 55;
        event.getGuiGraphics().drawCenteredString(mc.font, hint, center, y, 0xD6CEE5);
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

        /** A local 3D presentation can share lifecycle/refocus without moving the live world camera. */
        default boolean localScene() { return false; }
        /** Hybrid presentations may composite a local stage over an authored live-world camera. */
        default boolean controlsWorldCamera() { return !localScene(); }
        default boolean hidesViewer() { return false; }
        default int returnTicks() { return 24; }
        default double cameraFov(long elapsedMillis) { return 0; }
        /** NaN retains the existing camera roll; authored paths may supply an absolute angle. */
        default double cameraRoll(long elapsedMillis) { return Double.NaN; }
        default double refocusMinimumDot() { return .985; }
        default void dismissed() {}
        default int elapsedTicksOnEntry(ClientboundCinematicCamera request) { return 0; }
        default float letterboxFraction() { return .085F; }
        default void renderScene(GuiGraphics graphics, long elapsedMillis, float partialTick, float weight) {}

        default boolean acceptsDyingSubject(Entity subject) { return false; }
        default Vec3 refocusTarget(ClientboundCinematicCamera request, Vec3 fallback) { return fallback; }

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

    /** Offers an event on its original clock. With autoStart=false, only eligible external scenes
     * are retained for refocus; no screen, camera, voice or gameplay state is changed. */
    public static boolean offer(ClientboundCinematicCamera message, boolean allowSpectator,
                                @Nullable ShotPath path, boolean autoStart) {
        if (autoStart) {
            start(message, false, Vec3.ZERO, allowSpectator, path);
            return active() && current.request == message;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || client.player == null
                || !client.level.dimension().location().equals(message.dimension())
                || !Double.isFinite(message.focus().x) || !Double.isFinite(message.focus().y)
                || !Double.isFinite(message.focus().z) || !Float.isFinite(message.facingYaw())
                || client.player.distanceToSqr(message.focus()) > 64 * 64
                || !client.level.hasChunkAt(BlockPos.containing(message.focus()))
                || !client.player.isAlive() || !allowSpectator && client.player.isSpectator()) return false;
        if (!message.refocusable() || message.subjectUuid().equals(client.player.getUUID())) return true;
        CinematicScreen scene = new CinematicScreen(message, false, Vec3.ZERO, allowSpectator, path);
        Entity subject = scene.resolveSubject();
        if (subject != null) {
            if (!scene.validSubject(subject)) return false;
            scene.sawSubject = true;
            scene.trackedSubject = subject;
            if (path != null) {
                int remaining = path.durationFromSubjectTicks(message);
                if (remaining > 0) scene.duration = Math.min(scene.duration, scene.elapsed() + remaining * 50L);
            }
        }
        remember(scene);
        return true;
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
        return active() && current.controlsWorldCamera() ? current.cameraPose(vanillaPosition, vanillaYaw, vanillaPitch) : null;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) { cancel(); dismissed.clear(); }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Pre event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void hand(RenderHandEvent event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void viewer(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre event) {
        if (active() && current.path != null && current.path.hidesViewer()
                && event.getEntity() == Minecraft.getInstance().player) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void outline(RenderHighlightEvent.Block event) { if (active()) event.setCanceled(true); }

    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        if (active() && current.controlsWorldCamera() && event.usedConfiguredFov()) {
            var framing = current.framing();
            double custom = current.path == null ? 0 : current.path.cameraFov(current.elapsed());
            double target = custom > 0 ? custom : framing != null && framing.fov() > 0 ? framing.fov() : event.getFOV() * .78D;
            event.setFOV(Mth.lerp(current.weight(), event.getFOV(), target));
        }
    }

    @SubscribeEvent
    public static void cameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (active() && current.controlsWorldCamera()) {
            var framing = current.framing();
            double custom = current.path == null ? Double.NaN : current.path.cameraRoll(current.elapsed());
            if (Double.isFinite(custom)) event.setRoll(Mth.lerp(current.weight(), event.getRoll(), (float)custom));
            else if (framing != null) event.setRoll(Mth.lerp(current.weight(), event.getRoll(), framing.roll()));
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
            startedTick = level.getGameTime() - (path == null ? 0 : Math.max(0, path.elapsedTicksOnEntry(request)));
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
                    + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) * 50.0D));
        }

        private float entering() { return localScene() || approach == 0 ? 1.0F : smooth((Util.getMillis() - entered) / (double) approach); }

        private float returning() {
            double span = Math.min(path == null ? 1200 : Math.max(0, path.returnTicks()) * 50D, duration * .24D);
            return span == 0 ? 0 : smooth((elapsed() - duration + span) / span);
        }

        private float weight() { return entering() * (1.0F - returning()); }
        private boolean localScene() { return path != null && path.localScene(); }
        private boolean controlsWorldCamera() { return path == null || path.controlsWorldCamera(); }

        @Override
        public void tick() {
            if (player.hurtTime > 0 && request.refocusable()) {
                dismiss();
                return;
            }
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
                if (!validSubject(subject)) { cancel(); return; }
                if (!sawSubject && path != null) {
                    int remaining = path.durationFromSubjectTicks(request);
                    if (remaining > 0) duration = Math.min(duration, elapsed() + remaining * 50L);
                }
                sawSubject = true;
            } else if (sawSubject || request.subjectId() >= 0 && elapsed() > Math.max(1500L, approach + 1500L)) cancel();
        }

        private boolean validSubject(Entity subject) {
            return subject.getUUID().equals(request.subjectUuid()) && !subject.isRemoved()
                    && (subject.isAlive() || path != null && path.acceptsDyingSubject(subject));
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
                Vec3 subject = trackedSubject.getPosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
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
                position = clip(selfTeleport ? request.focus() : player.getEyePosition(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)), position);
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

        @Override public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            // The world and cinematic overlays provide the full screen.
        }

        @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            if (path != null) path.renderScene(graphics, elapsed(), partialTick, weight());
            int bar = Math.round(height * (path == null ? .085F : path.letterboxFraction()) * weight());
            graphics.fill(0, 0, width, bar, 0xFF08070D);
            graphics.fill(0, height - bar, width, height, 0xFF08070D);
            graphics.drawCenteredString(font, Component.translatable("screen.annoyinglib.cinematic.controls"),
                    width / 2, height - 41, 0xD6CEE5);
            MobSpeechClient.renderCaptions(graphics);
            super.render(graphics, mouseX, mouseY, partialTick);
        }
    }
}
