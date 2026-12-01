package com.pla.annoyinglib.client.speech;

import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import java.util.ArrayList;
import java.util.List;

/** Resource-pack replaceable mouth envelope and localized caption timing, in audio seconds. */
public record SpeechTrack(float sampleRate, float[] mouth, List<Caption> captions, List<CameraKey> camera, float[] roundness) {
    public SpeechTrack(float sampleRate, float[] mouth, List<Caption> captions, List<CameraKey> camera) {
        this(sampleRate, mouth, captions, camera, new float[0]);
    }
    public record Caption(float start, float end, String key) {}
    /** Subject-local camera and aim offsets; cut starts a new shot at this key, without a fly-through. */
    public record CameraKey(float time, float distance, float side, float height, float focusHeight,
                            float focusSide, float focusForward, float roll, float fov, boolean cut, boolean linear) {
        public CameraKey(float time, float distance, float side, float height, float focusHeight) {
            this(time, distance, side, height, focusHeight, 0, 0, 0, 0, false, false);
        }
    }

    private static float optional(JsonObject key, String name) {
        return key.has(name) ? key.get(name).getAsFloat() : 0;
    }
    public static SpeechTrack load(ResourceLocation id) {
        try (var reader = Minecraft.getInstance().getResourceManager().openAsReader(
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "speech/" + id.getPath() + ".json"))) {
            var json = JsonParser.parseReader(reader).getAsJsonObject();
            float rate = json.get("sample_rate").getAsFloat();
            var values = json.getAsJsonArray("mouth");
            if (!Float.isFinite(rate) || rate <= 0 || rate > 120 || values.size() > 14400) throw new IllegalArgumentException("Invalid mouth track");
            float[] mouth = new float[values.size()];
            for (int i = 0; i < mouth.length; i++) {
                float value = values.get(i).getAsFloat();
                if (!Float.isFinite(value)) throw new IllegalArgumentException("Invalid mouth amplitude");
                mouth[i] = Mth.clamp(value, 0, 1);
            }
            float[] roundness = new float[0];
            if (json.has("roundness")) {
                var shapes = json.getAsJsonArray("roundness");
                if (shapes.size() != mouth.length) throw new IllegalArgumentException("Mouth shape track length mismatch");
                roundness = new float[shapes.size()];
                for (int i = 0; i < roundness.length; i++) {
                    float value = shapes.get(i).getAsFloat();
                    if (!Float.isFinite(value)) throw new IllegalArgumentException("Invalid mouth shape");
                    roundness[i] = Mth.clamp(value, 0, 1);
                }
            }
            List<Caption> captions = new ArrayList<>();
            for (var element : json.getAsJsonArray("captions")) {
                var cue = element.getAsJsonObject();
                captions.add(new Caption(cue.get("start").getAsFloat(), cue.get("end").getAsFloat(), cue.get("key").getAsString()));
            }
            List<CameraKey> camera = new ArrayList<>();
            if (json.has("camera")) for (var element : json.getAsJsonArray("camera")) {
                var key = element.getAsJsonObject();
                CameraKey frame = new CameraKey(key.get("time").getAsFloat(), key.get("distance").getAsFloat(),
                        key.get("side").getAsFloat(), key.get("height").getAsFloat(), key.get("focus_height").getAsFloat(),
                        optional(key, "focus_side"), optional(key, "focus_forward"), optional(key, "roll"), optional(key, "fov"),
                        key.has("cut") && key.get("cut").getAsBoolean(), key.has("linear") && key.get("linear").getAsBoolean());
                if (!Float.isFinite(frame.time) || !Float.isFinite(frame.distance) || !Float.isFinite(frame.side)
                        || !Float.isFinite(frame.height) || !Float.isFinite(frame.focusHeight) || Math.abs(frame.distance) > 32
                        || Math.abs(frame.side) > 16 || Math.abs(frame.height) > 16 || Math.abs(frame.focusHeight) > 16
                        || !Float.isFinite(frame.focusSide) || Math.abs(frame.focusSide) > 16
                        || !Float.isFinite(frame.focusForward) || Math.abs(frame.focusForward) > 16
                        || !Float.isFinite(frame.roll) || Math.abs(frame.roll) > 180
                        || !Float.isFinite(frame.fov) || frame.fov != 0 && (frame.fov < 15 || frame.fov > 110)
                        || frame.time < 0 || !camera.isEmpty() && frame.time <= camera.get(camera.size() - 1).time)
                    throw new IllegalArgumentException("Invalid speech camera key");
                camera.add(frame);
            }
            return new SpeechTrack(rate, mouth, List.copyOf(captions), List.copyOf(camera), roundness);
        } catch (Exception e) {
            AnnoyingLib.LOGGER.warn("Cannot read speech track {}", id, e);
            return new SpeechTrack(20, new float[0], List.of(), List.of());
        }
    }
    public float openness(float seconds) {
        float frame = seconds * sampleRate;
        int index = (int)frame;
        if (frame < 0 || index >= mouth.length) return 0;
        return Mth.lerp(frame - index, mouth[index], index + 1 < mouth.length ? mouth[index + 1] : 0);
    }
    /** Optional independently authored vowel shape: 0 = wide, 1 = rounded. */
    public float roundness(float seconds) {
        if (roundness.length == 0) return .35F + openness(seconds) * .25F;
        float frame = Math.max(0, seconds * sampleRate);
        int index = Math.min((int)frame, roundness.length - 1);
        return Mth.lerp(frame - (int)frame, roundness[index], roundness[Math.min(index + 1, roundness.length - 1)]);
    }
    public CameraKey framing(float seconds) {
        if (camera.isEmpty()) return null;
        CameraKey previous = camera.get(0);
        for (int i = 1; i < camera.size(); i++) {
            CameraKey next = camera.get(i);
            if (seconds < next.time) {
                if (next.cut) return previous;
                float t = Mth.clamp((seconds - previous.time) / (next.time - previous.time), 0, 1);
                if (!previous.linear) t = t * t * (3 - 2 * t);
                return new CameraKey(seconds, Mth.lerp(t, previous.distance, next.distance), Mth.lerp(t, previous.side, next.side),
                        Mth.lerp(t, previous.height, next.height), Mth.lerp(t, previous.focusHeight, next.focusHeight),
                        Mth.lerp(t, previous.focusSide, next.focusSide), Mth.lerp(t, previous.focusForward, next.focusForward),
                        previous.roll + Mth.wrapDegrees(next.roll - previous.roll) * t,
                        previous.fov == 0 || next.fov == 0 ? previous.fov : Mth.lerp(t, previous.fov, next.fov), false, previous.linear);
            }
            previous = next;
        }
        return previous;
    }
}
