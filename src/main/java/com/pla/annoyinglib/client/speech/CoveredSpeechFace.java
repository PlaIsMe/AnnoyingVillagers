package com.pla.annoyinglib.client.speech;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Closed, continuous skin surface: speech can move exposed cheeks without revealing a mouth. */
public final class CoveredSpeechFace {
    public record Profile(float cheekX, float cheekY, float radiusX, float radiusY, float stretch) {}
    private record Point(float x, float y, float influence) {}
    private record Quad(Point topLeft, Point bottomLeft, Point bottomRight, Point topRight) {}
    private static final Map<Profile, List<Quad>> MESHES = new HashMap<>();
    private CoveredSpeechFace() {}

    public static float influence(Profile p, float x, float y) {
        float dx = (Math.abs(x) - p.cheekX()) / p.radiusX();
        float dy = (y - p.cheekY()) / p.radiusY();
        float w = Math.max(0, 1 - dx * dx - dy * dy);
        return w * w;
    }

    public static void skin(PoseStack pose, VertexConsumer vertices, Profile p, ElasticFaceMesh.Shape shape,
                            int light, int overlay, float r, float g, float b, float alpha) {
        float speech = Mth.clamp(shape.opening() * shape.weight(), 0, 1);
        for (Quad quad : MESHES.computeIfAbsent(p, CoveredSpeechFace::mesh)) {
            vertex(pose, vertices, quad.topLeft(), speech, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, quad.bottomLeft(), speech, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, quad.bottomRight(), speech, light, overlay, r, g, b, alpha);
            vertex(pose, vertices, quad.topRight(), speech, light, overlay, r, g, b, alpha);
        }
    }

    private static List<Quad> mesh(Profile profile) {
        Point[][] points = new Point[33][33];
        for (int row = 0; row <= 32; row++) for (int col = 0; col <= 32; col++) {
            float x = -4 + col * .25F, y = -8 + row * .25F;
            points[row][col] = new Point(x, y, influence(profile, x, y) * profile.stretch());
        }
        // Keep the original quarter-pixel cells around the moving cheeks. A strip of
        // stationary cells is a single planar quad with the same UV interpolation.
        List<Quad> quads = new ArrayList<>();
        for (int row = 0; row < 32; row++) {
            int start = 0;
            while (start < 32) {
                int end = start + 1;
                if (flat(points, row, start)) {
                    while (end < 32 && flat(points, row, end)) end++;
                }
                quads.add(new Quad(points[row][start], points[row + 1][start], points[row + 1][end], points[row][end]));
                start = end;
            }
        }
        return List.copyOf(quads);
    }

    private static boolean flat(Point[][] points, int row, int col) {
        return points[row][col].influence() == 0 && points[row + 1][col].influence() == 0
                && points[row][col + 1].influence() == 0 && points[row + 1][col + 1].influence() == 0;
    }

    private static void vertex(PoseStack pose, VertexConsumer v, Point point, float speech,
                               int light, int overlay, float r, float g, float b, float alpha) {
        float x = point.x(), y = point.y();
        float motion = point.influence() * speech;
        ElasticFaceMesh.vertex(pose, v, x + Math.signum(x) * motion, y + motion * .45F,
                -4 - motion * .3F, (x + 12) / 64, (y + 16) / 64, light, overlay, r, g, b, alpha);
    }
}
