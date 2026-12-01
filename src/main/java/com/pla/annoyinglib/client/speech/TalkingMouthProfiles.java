package com.pla.annoyinglib.client.speech;

/** Reusable client-side mouth presets; content mods supply the voice and speech track. */
public final class TalkingMouthProfiles {
    /**
     * default_mouth: the standard humanoid mouth, shared by compatible Steve-style skins.
     * Uses 64-unit skin UVs and requires a transparent front hat overlay.
     * Attach with {@code new RigTalkingMouthLayer<>(renderer, DEFAULT_MOUTH)}.
     * Only the mouth and immediately surrounding skin deform while speech is active.
     */
    public static final RigTalkingMouthLayer.Profile DEFAULT_MOUTH =
            new RigTalkingMouthLayer.Profile(0, -1.4375F, -4.02F, 3.4F, 1.25F,
                    0x2D202A, 0xC2C4CD, 0x6B5269);

    private TalkingMouthProfiles() {}
}
