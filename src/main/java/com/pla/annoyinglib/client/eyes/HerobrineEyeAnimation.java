package com.pla.annoyinglib.client.eyes;

import java.util.UUID;
import net.minecraft.util.Mth;

/** Occasional, independently phased white-eye focus expressions; not an NPC pupil animation. */
public final class HerobrineEyeAnimation {
    private HerobrineEyeAnimation() {}

    public static RigAnimatedEyesLayer.Expression sample(UUID id, float age, float speech, boolean alive) {
        if (!alive) return new RigAnimatedEyesLayer.Expression(1, 1, 0);
        long seed = id.getMostSignificantBits() ^ id.getLeastSignificantBits();
        double clock = age + Math.floorMod(seed, 240);
        long cycle = (long)Math.floor(clock / 240);
        float t = (float)(clock - cycle * 240);
        long random = mix(seed + cycle * 0x9E3779B97F4A7C15L);
        float start = 25 + Math.floorMod(random, 65);
        float hold = 30 + Math.floorMod(random >>> 12, 55);
        float focus = smooth((t - start) / 14) * (1 - smooth((t - start - 14 - hold) / 24));
        float strength = .24F + Math.floorMod(random >>> 24, 15) / 100F;
        focus = Math.max(focus * strength, Mth.clamp(speech, 0, 1) * .12F);
        float asymmetry = ((random & 1) == 0 ? 1 : -1) * focus * .07F;
        return new RigAnimatedEyesLayer.Expression(1 - focus + asymmetry, 1 - focus - asymmetry, 0);
    }

    private static float smooth(float value) { float t = Mth.clamp(value, 0, 1); return t * t * (3 - 2 * t); }
    private static long mix(long x) { x = (x ^ (x >>> 30)) * 0xBF58476D1CE4E5B9L; x = (x ^ (x >>> 27)) * 0x94D049BB133111EBL; return x ^ (x >>> 31); }
}
