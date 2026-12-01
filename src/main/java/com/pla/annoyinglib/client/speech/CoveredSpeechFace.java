package com.pla.annoyinglib.client.speech;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

/** Closed, continuous skin surface: speech can move exposed cheeks without revealing a mouth. */
public final class CoveredSpeechFace {
    public record Profile(float cheekX, float cheekY, float radiusX, float radiusY, float stretch) {}
    private CoveredSpeechFace() {}

    public static float influence(Profile p, float x, float y) {
        float dx = (Math.abs(x) - p.cheekX()) / p.radiusX();
        float dy = (y - p.cheekY()) / p.radiusY();
        float w = Math.max(0, 1 - dx * dx - dy * dy);
        return w * w;
    }

    public static void skin(PoseStack pose, VertexConsumer vertices, Profile p, ElasticFaceMesh.Shape shape,
                            int light, int overlay, float r, float g, float b, float alpha) {
        // Quarter-pixel cells localize displacement; every original UV and the closed face are retained.
        for (int row = 0; row < 32; row++) for (int col = 0; col < 32; col++) {
            float x = -4 + col * .25F, y = -8 + row * .25F;
            vertex(pose, vertices, p, shape, x, y, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, p, shape, x, y + .25F, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, p, shape, x + .25F, y + .25F, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, p, shape, x + .25F, y, light, overlay, r, g, b, alpha);
        }
    }

    private static void vertex(PoseStack pose, VertexConsumer v, Profile p, ElasticFaceMesh.Shape s,
                               float x, float y, int light, int overlay, float r, float g, float b, float alpha) {
        float motion = influence(p, x, y) * p.stretch() * Mth.clamp(s.opening() * s.weight(), 0, 1);
        ElasticFaceMesh.vertex(pose, v, x + Math.signum(x) * motion, y + motion * .45F,
                -4 - motion * .3F, (x + 12) / 64, (y + 16) / 64, light, overlay, r, g, b, alpha);
    }
}
