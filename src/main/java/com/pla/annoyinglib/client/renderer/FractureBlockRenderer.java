package com.pla.annoyinglib.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.annoyinglib.blockentity.FractureBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.nio.ByteOrder;
import java.util.Map;
import java.util.WeakHashMap;

public class FractureBlockRenderer implements BlockEntityRenderer<FractureBlockEntity> {
    private final BlockRenderDispatcher blockRenderDispatcher;
    private final Map<FractureBlockEntity, Mesh> meshes = new WeakHashMap<>();
    private final PoseStack localPose = new PoseStack();

    private record Vertex(float x, float y, float z, int color, float u, float v, int light, int normal) {
        void emit(PoseStack.Pose pose, VertexConsumer out) {
            out.addVertex(pose.pose(), x, y, z)
                    .setColor(color & 255, color >>> 8 & 255, color >>> 16 & 255, color >>> 24)
                    .setUv(u, v).setLight(light)
                    .setNormal(pose, (byte) normal / 127.0F, (byte) (normal >>> 8) / 127.0F, (byte) (normal >>> 16) / 127.0F);
        }
    }

    private record Mesh(BlockState state, BakedModel model, int light, Vertex[] vertices) {}

    public FractureBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderDispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public boolean shouldRender(FractureBlockEntity blockEntity, Vec3 cameraPos) {
        return Vec3.atCenterOf(blockEntity.getBlockPos()).closerThan(cameraPos, this.getViewDistance());
    }

    @Override
    public void render(FractureBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int lightColor, int overlayColor) {
        if (blockEntity.getOriginalBlockState() == null || blockEntity.getLevel() == null) return;

        float turnBackTime = 5.0F;
        float lerpAmount = Mth.clamp(partialTicks / turnBackTime + (turnBackTime - (blockEntity.getMaxLifeTime() - blockEntity.getLifeTime())) / turnBackTime, 0.0F, 1.0F);
        Vector3f translate = blockEntity.getMaxLifeTime() > blockEntity.getLifeTime() + turnBackTime ? blockEntity.getTranslate() : lerpVector(blockEntity.getTranslate(), new Vector3f(), lerpAmount);
        Quaternionf rotation = blockEntity.getMaxLifeTime() > blockEntity.getLifeTime() + turnBackTime ? blockEntity.getRotation() : lerpQuaternion(blockEntity.getRotation(), new Quaternionf(), lerpAmount);

        double bounceMaxHeight = blockEntity.getBouncing();
        double time = Math.max(bounceMaxHeight * 8.0D, 8.0D);
        double extender = 1.0D / Math.pow(time * 0.5D, 2.0D);
        double moveGraph = Math.sqrt(bounceMaxHeight / extender);
        double bouncingAnimation = Math.max(-extender * Math.pow(blockEntity.getLifeTime() + partialTicks - moveGraph, 2.0D) + bounceMaxHeight, 0.0D);

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(rotation);
        poseStack.translate(translate.x(), translate.y() + bouncingAnimation, translate.z());
        poseStack.translate(-0.5D, -0.5D, -0.5D);
        Mesh mesh = mesh(blockEntity, lightColor);
        VertexConsumer out = bufferSource.getBuffer(RenderType.cutout());
        PoseStack.Pose pose = poseStack.last();
        for (Vertex vertex : mesh.vertices()) vertex.emit(pose, out);
        poseStack.popPose();
    }

    private Mesh mesh(FractureBlockEntity entity, int light) {
        BlockState state = entity.getOriginalBlockState();
        BakedModel model = blockRenderDispatcher.getBlockModel(state);
        Mesh cached = meshes.get(entity);
        if (cached != null && cached.state() == state && cached.model() == model && cached.light() == light) return cached;

        // Bake the original model with its world tint, face culling and ambient light.
        // The animation only transforms the resulting vertices on subsequent frames.
        localPose.setIdentity();
        BufferBuilder capture = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        blockRenderDispatcher.renderBreakingTexture(state, entity.getBlockPos().above(), entity.getLevel(),
                localPose, capture, ModelData.EMPTY);
        Vertex[] vertices = readMesh(capture.build());
        Mesh mesh = new Mesh(state, model, light, vertices);
        meshes.put(entity, mesh);
        return mesh;
    }

    private static Vertex[] readMesh(MeshData rendered) {
        if (rendered == null) return new Vertex[0];
        try {
            // Shader mods can extend the terrain layout. Read the actual builder
            // format and submit through the world buffer so it gets its own extras.
            VertexFormat format = rendered.drawState().format();
            int position = format.getOffset(VertexFormatElement.POSITION), color = format.getOffset(VertexFormatElement.COLOR);
            int uv = format.getOffset(VertexFormatElement.UV0), light = format.getOffset(VertexFormatElement.UV2);
            int normal = format.getOffset(VertexFormatElement.NORMAL);
            var bytes = rendered.vertexBuffer().order(ByteOrder.LITTLE_ENDIAN);
            Vertex[] vertices = new Vertex[rendered.drawState().vertexCount()];
            for (int i = 0; i < vertices.length; i++) {
                int base = i * format.getVertexSize();
                vertices[i] = new Vertex(bytes.getFloat(base + position), bytes.getFloat(base + position + 4),
                        bytes.getFloat(base + position + 8), bytes.getInt(base + color),
                        bytes.getFloat(base + uv), bytes.getFloat(base + uv + 4), bytes.getInt(base + light),
                        bytes.getInt(base + normal));
            }
            return vertices;
        } finally {
            rendered.close();
        }
    }

    private static Vector3f lerpVector(Vector3f from, Vector3f to, float delta) {
        return new Vector3f(from.x() + (to.x() - from.x()) * delta, from.y() + (to.y() - from.y()) * delta, from.z() + (to.z() - from.z()) * delta);
    }

    private static Quaternionf lerpQuaternion(Quaternionf from, Quaternionf to, float delta) {
        float dot = from.w() * to.w() + from.x() * to.x() + from.y() * to.y() + from.z() * to.z();
        float inverse = 1.0F - delta;
        float x = inverse * from.x() + delta * (dot < 0.0F ? -to.x() : to.x());
        float y = inverse * from.y() + delta * (dot < 0.0F ? -to.y() : to.y());
        float z = inverse * from.z() + delta * (dot < 0.0F ? -to.z() : to.z());
        float w = inverse * from.w() + delta * (dot < 0.0F ? -to.w() : to.w());
        return new Quaternionf(x, y, z, w).normalize();
    }
}
