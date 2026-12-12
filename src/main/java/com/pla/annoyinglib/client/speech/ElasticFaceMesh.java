package com.pla.annoyinglib.client.speech;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** A local mouth patch within an otherwise rigid, UV-preserving face. Coordinates are model pixels. */
public final class ElasticFaceMesh {
    public static final int SEGMENTS = 64;
    private static final int RINGS = 10;
    private static final Map<RigTalkingMouthLayer.Profile, Ray[]> RAYS = new HashMap<>();
    private ElasticFaceMesh() {}
    public record Shape(float opening, float roundness, float weight) {}
    private record Ray(float angle, float cos, float sin, float sourceX, float sourceY, float edgeX, float edgeY) {}

    public static ModelPart headShell() {
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-4, -8, -4, 8, 8, 8, Set.of(Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST, Direction.SOUTH))
                .texOffs(32, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(.5F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("shell");
    }
    public static float halfWidth(RigTalkingMouthLayer.Profile p, Shape s) {
        return Mth.lerp(s.weight, p.width() * .42F, p.width() * (.64F - .30F * s.roundness - .10F * s.opening));
    }
    public static float halfHeight(RigTalkingMouthLayer.Profile p, Shape s) {
        return .025F + s.weight * (.035F + p.maxOpening() * .5F * s.opening);
    }
    public static float centerY(RigTalkingMouthLayer.Profile p, Shape s) {
        return p.centerY() + .1F * s.opening * s.weight;
    }
    private static float left(RigTalkingMouthLayer.Profile p) { return Math.max(-4, p.centerX() - p.width() * .82F); }
    private static float right(RigTalkingMouthLayer.Profile p) { return Math.min(4, p.centerX() + p.width() * .82F); }
    private static float top(RigTalkingMouthLayer.Profile p) { return Math.max(-8, p.centerY() - 1.0625F); }
    private static float bottom(RigTalkingMouthLayer.Profile p) { return Math.min(0, p.centerY() + 1.4375F); }

    /** The upper face and outer cheeks remain original flat quads in both skin and emissive passes. */
    public static void skin(PoseStack pose, VertexConsumer vertices, RigTalkingMouthLayer.Profile profile, Shape shape,
                            int light, int overlay, float red, float green, float blue, float alpha) {
        float left = left(profile), right = right(profile), top = top(profile), bottom = bottom(profile);
        fixedQuad(pose, vertices, -4, -8, 4, top, light, overlay, red, green, blue, alpha);
        fixedQuad(pose, vertices, -4, top, left, bottom, light, overlay, red, green, blue, alpha);
        fixedQuad(pose, vertices, right, top, 4, bottom, light, overlay, red, green, blue, alpha);
        fixedQuad(pose, vertices, -4, bottom, 4, 0, light, overlay, red, green, blue, alpha);
        Ray[] rays = RAYS.computeIfAbsent(profile, ElasticFaceMesh::rays);
        float width = halfWidth(profile, shape), height = halfHeight(profile, shape), center = centerY(profile, shape);
        for (int ring = 0; ring < RINGS; ring++) {
            float inner = ring / (float)RINGS, outer = (ring + 1) / (float)RINGS;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                Ray a = rays[segment], b = rays[(segment + 1) % SEGMENTS];
                skinVertex(pose, vertices, profile, a, inner, width, height, center, light, overlay, red, green, blue, alpha);
                skinVertex(pose, vertices, profile, b, inner, width, height, center, light, overlay, red, green, blue, alpha);
                skinVertex(pose, vertices, profile, b, outer, width, height, center, light, overlay, red, green, blue, alpha);
                skinVertex(pose, vertices, profile, a, outer, width, height, center, light, overlay, red, green, blue, alpha);
            }
        }
    }
    public static float angle(RigTalkingMouthLayer.Profile p, int segment) {
        return RAYS.computeIfAbsent(p, ElasticFaceMesh::rays)[Math.floorMod(segment, SEGMENTS)].angle();
    }

    private static Ray[] rays(RigTalkingMouthLayer.Profile profile) {
        Ray[] rays = new Ray[SEGMENTS];
        for (int i = 0; i < rays.length; i++) {
            float angle = patchAngle(profile, i);
            float cos = Mth.cos(angle), sin = Mth.sin(angle);
            float edge = Math.min((cos >= 0 ? right(profile) - profile.centerX() : profile.centerX() - left(profile)) / Math.max(.000001F, Math.abs(cos)),
                    (sin >= 0 ? bottom(profile) - profile.centerY() : profile.centerY() - top(profile)) / Math.max(.000001F, Math.abs(sin)));
            rays[i] = new Ray(angle, cos, sin, cos * profile.width() * .42F, sin * .14F, cos * edge, sin * edge);
        }
        return rays;
    }

    private static float patchAngle(RigTalkingMouthLayer.Profile p, int segment) {
        int side = (segment % SEGMENTS) / (SEGMENTS / 4);
        float t = (segment % (SEGMENTS / 4)) / (float)(SEGMENTS / 4);
        float left = left(p), right = right(p), top = top(p), bottom = bottom(p);
        float x = switch (side) { case 0 -> Mth.lerp(t, left, right); case 1 -> right; case 2 -> Mth.lerp(t, right, left); default -> left; };
        float y = switch (side) { case 0 -> top; case 1 -> Mth.lerp(t, top, bottom); case 2 -> bottom; default -> Mth.lerp(t, bottom, top); };
        return (float)Math.atan2(y - p.centerY(), x - p.centerX());
    }
    private static void skinVertex(PoseStack pose, VertexConsumer v, RigTalkingMouthLayer.Profile p, Ray ray,
                                   float t, float width, float height, float center, int light, int overlay,
                                   float r, float g, float b, float alpha) {
        float u = p.centerX() + Mth.lerp(t, ray.sourceX(), ray.edgeX());
        float w = p.centerY() + Mth.lerp(t, ray.sourceY(), ray.edgeY());
        // Smooth falloff reaches exactly zero at the patch boundary, including its surface slope.
        float influence = 1 - t * t * (3 - 2 * t);
        float x = u + influence * (ray.cos() * width - ray.sourceX());
        float y = w + influence * (ray.sin() * height - ray.sourceY() + center - p.centerY());
        float z = -4 + influence * (p.frontZ() + 4);
        vertex(pose, v, x, y, z, (u + 12) / 64, (w + 16) / 64, light, overlay, r, g, b, alpha);
    }
    private static void fixedQuad(PoseStack pose, VertexConsumer v, float x1, float y1, float x2, float y2,
                                  int light, int overlay, float r, float g, float b, float alpha) {
        if (x2 <= x1 || y2 <= y1) return;
        vertex(pose, v, x1, y1, -4, (x1 + 12) / 64, (y1 + 16) / 64, light, overlay, r, g, b, alpha);
        vertex(pose, v, x1, y2, -4, (x1 + 12) / 64, (y2 + 16) / 64, light, overlay, r, g, b, alpha);
        vertex(pose, v, x2, y2, -4, (x2 + 12) / 64, (y2 + 16) / 64, light, overlay, r, g, b, alpha);
        vertex(pose, v, x2, y1, -4, (x2 + 12) / 64, (y1 + 16) / 64, light, overlay, r, g, b, alpha);
    }
    public static void vertex(PoseStack pose, VertexConsumer v, float x, float y, float z, float u, float w,
                              int light, int overlay, float r, float g, float b, float alpha) {
        v.vertex(pose.last().pose(), x / 16, y / 16, z / 16).color(r, g, b, alpha).uv(u, w)
                .overlayCoords(overlay).uv2(light).normal(pose.last().normal(), 0, 0, -1).endVertex();
    }
}
