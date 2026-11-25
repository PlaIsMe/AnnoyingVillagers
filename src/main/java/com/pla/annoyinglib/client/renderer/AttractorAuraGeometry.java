package com.pla.annoyinglib.client.renderer;

/** Local-space circular energy crescents. Shared with the standalone shader preview. */
public final class AttractorAuraGeometry {
    @FunctionalInterface
    public interface VertexSink {
        void vertex(float x, float y, float z, float u, float v, float red, float green, float blue, float alpha);
    }

    private AttractorAuraGeometry() {}

    public static void emit(VertexSink sink, float radius, float age, float alpha, int seed) {
        // Separate sweeping crescents leave open space between the bright patches in the reference.
        // Paths stay circular, with shallow depth variation rather than a helix up the body.
        for (int arc = 0; arc < 5; arc++) {
            float phase = seed * .73F + arc * 1.256637F;
            float start = phase + age * (.11F + .008F * arc);
            float span = .65F + .32F * (float) Math.sin(phase + age * .09F);
            if (arc < 2) span += .55F;
            float orbit = radius * (1 + .085F * (float) Math.sin(phase * 2 + age * .16F));
            float width = radius * (arc < 2 ? .145F : .09F);
            crescent(sink, orbit, start, span, width, age, phase, alpha, 24);
        }
        // Small pointed fragments follow the same orbit and briefly flicker beyond the larger arcs.
        for (int mote = 0; mote < 4; mote++) {
            float phase = seed + mote * 1.91F;
            float pulse = .5F + .5F * (float) Math.sin(age * .35F + phase * 3);
            crescent(sink, radius * (1.15F + .12F * pulse), phase + age * .15F,
                    .13F + .12F * pulse, radius * .04F, age, phase, alpha * pulse * .8F, 8);
        }
    }

    private static void crescent(VertexSink sink, float radius, float start, float span, float width,
                                 float age, float phase, float alpha, int segments) {
        for (int layer = 0; layer < 2; layer++) {
            float spread = layer == 0 ? 3.2F : 1;
            float opacity = alpha * (layer == 0 ? .17F : .95F);
            for (int i = 0; i < segments; i++) {
                float a = i / (float) segments, b = (i + 1F) / segments;
                edge(sink, radius, start, span, width * spread, age, phase, a, -1, opacity, layer);
                edge(sink, radius, start, span, width * spread, age, phase, b, -1, opacity, layer);
                edge(sink, radius, start, span, width * spread, age, phase, b, 1, opacity, layer);
                edge(sink, radius, start, span, width * spread, age, phase, a, 1, opacity, layer);
            }
        }
    }

    private static void edge(VertexSink sink, float radius, float start, float span, float width, float age,
                             float phase, float t, int side, float alpha, int layer) {
        float angle = start + t * span;
        float taper = (float) Math.pow(Math.max(0, Math.sin(Math.PI * t)), .7);
        float ripple = (float) (Math.sin(angle * 7 - age * .19 + phase) * .032
                + Math.sin(angle * 13 + age * .24 + phase) * .016);
        float edgeRadius = radius * (1 + ripple) + side * width * taper;
        float x = (float) Math.cos(angle) * edgeRadius;
        float y = (float) Math.sin(angle) * edgeRadius;
        float z = radius * .22F * (float) Math.sin(angle * 2 + phase + age * .045F);
        float flicker = .82F + .18F * (float) Math.sin(phase * 3 + age * .29F);
        sink.vertex(x, y, z, side < 0 ? 0 : 1, t * .8F - age * .025F + phase,
                layer == 0 ? .72F : .9F, 1, layer == 0 ? .015F : .025F, alpha * taper * flicker);
    }
}
