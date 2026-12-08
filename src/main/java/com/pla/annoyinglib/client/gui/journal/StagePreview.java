package com.pla.annoyinglib.client.gui.journal;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pla.annoyinglib.clazz.Difficulty;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EndPortalFrameBlock;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

enum StagePreview {
    EASY(Difficulty.EASY, 0xff55ff55, 29, -39, 2.35f, 1.9f, 0),
    MEDIUM(Difficulty.MEDIUM, 0xffffff55, 17, -31, 4.7f, 6.1f, 26),
    HARD(Difficulty.HARD, 0xffff5555, 30, -42, 6.2f, 4.2f, 12);

    final Difficulty difficulty;
    final int accent;
    private final Quaternionf rotation, billboard;
    private final float viewWidth, viewHeight;
    private final Mote[] motes;
    private static final ResourceLocation[] PARTICLE_SPRITES = new ResourceLocation[8];
    static {
        for (int i = 0; i < PARTICLE_SPRITES.length; i++) {
            PARTICLE_SPRITES[i] = ResourceLocation.fromNamespaceAndPath("minecraft", "generic_" + i);
        }
    }

    StagePreview(Difficulty difficulty, int accent, int pitch, int yaw, float viewWidth, float viewHeight, int particleCount) {
        this.difficulty = difficulty;
        this.accent = accent;
        this.viewWidth = viewWidth;
        this.viewHeight = viewHeight;
        rotation = new Quaternionf().rotateX((float) Math.toRadians(pitch)).rotateY((float) Math.toRadians(yaw));
        billboard = rotation.conjugate(new Quaternionf());
        RandomSource random = RandomSource.create(754 + difficulty.ordinal());
        motes = new Mote[particleCount];
        for (int i = 0; i < motes.length; i++) {
            motes[i] = new Mote(random.nextFloat(), random.nextFloat(), random.nextFloat(),
                    random.nextFloat(), 24 + random.nextInt(28), random.nextInt(8));
        }
    }

    void render(GuiGraphics gui, int x, int y, int width, int height) {
        if (width < 2 || height < 2) return;
        long millis = Util.getMillis();
        long ticks = millis / 50;
        float partialTick = (millis % 50) / 50f;
        float scale = Math.min(width / viewWidth, height / viewHeight) * .92f;
        PoseStack pose = gui.pose();
        gui.enableScissor(x, y, x + width, y + height);
        pose.pushPose();
        try {
            pose.translate(x + width * .5f, y + height * .5f, 150);
            pose.scale(scale, -scale, Math.min(40, scale));
            pose.mulPose(rotation);
            Lighting.setupFor3DItems();
            switch (this) {
                case EASY -> chest(gui);
                case MEDIUM -> netherGate(gui);
                case HARD -> {
                    // Keep the starfield moving while the singleplayer world is paused.
                    float worldShaderTime = RenderSystem.getShaderGameTime();
                    RenderSystem.setShaderGameTime(ticks, partialTick);
                    try {
                        endGate(gui);
                        gui.flush();
                    } finally {
                        RenderSystem.setShaderGameTime(0, worldShaderTime * 24000f);
                    }
                }
            }
            gui.flush();
            if (motes.length > 0) {
                drawParticles(gui, ticks, partialTick);
                gui.flush();
            }
        } finally {
            pose.popPose();
            gui.disableScissor();
        }
    }

    private static void block(GuiGraphics gui, BlockState state, float x, float y, float z) {
        PoseStack pose = gui.pose();
        pose.pushPose();
        pose.translate(x, y, z);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, gui.bufferSource(),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static void chest(GuiGraphics gui) {
        block(gui, Blocks.CHEST.defaultBlockState(), -.5f, -.38f, -.5f);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            block(gui, Blocks.TORCH.defaultBlockState(), -.5f + side.getStepX(), -.38f, -.5f + side.getStepZ());
        }
    }

    private static void netherGate(GuiGraphics gui) {
        BlockState obsidian = Blocks.OBSIDIAN.defaultBlockState();
        BlockState portal = Blocks.NETHER_PORTAL.defaultBlockState().setValue(NetherPortalBlock.AXIS, Direction.Axis.X);
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 4; x++) {
                boolean frame = x == 0 || x == 3 || y == 0 || y == 4;
                block(gui, frame ? obsidian : portal, x - 2, y - 2.5f, -.5f);
            }
        }
    }

    private static void endGate(GuiGraphics gui) {
        BlockState frame = Blocks.END_PORTAL_FRAME.defaultBlockState().setValue(EndPortalFrameBlock.HAS_EYE, true);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockState facingIn = frame.setValue(EndPortalFrameBlock.FACING, side.getOpposite());
            Direction along = side.getClockWise();
            for (int i = -1; i <= 1; i++) {
                block(gui, facingIn, 2 * side.getStepX() + i * along.getStepX() - .5f, -.5f,
                        2 * side.getStepZ() + i * along.getStepZ() - .5f);
            }
        }
        // One continuous 3 x 3 surface at vanilla's portal height, using its animated starfield shader.
        Matrix4f matrix = gui.pose().last().pose();
        VertexConsumer surface = gui.bufferSource().getBuffer(RenderType.endPortal());
        surface.vertex(matrix, -1.5f, .25f, 1.5f).endVertex();
        surface.vertex(matrix, 1.5f, .25f, 1.5f).endVertex();
        surface.vertex(matrix, 1.5f, .25f, -1.5f).endVertex();
        surface.vertex(matrix, -1.5f, .25f, -1.5f).endVertex();
    }

    // These sprites live in preview coordinates. Opening the journal never emits particles into the level.
    private record Mote(float u, float v, float drift, float phase, int lifetime, int sprite) {}

    private void drawParticles(GuiGraphics gui, long ticks, float partialTick) {
        TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        VertexConsumer buffer = gui.bufferSource().getBuffer(RenderType.text(TextureAtlas.LOCATION_PARTICLES));
        PoseStack pose = gui.pose();
        for (Mote mote : motes) {
            float age = ((ticks % mote.lifetime + partialTick) / mote.lifetime + mote.phase) % 1f;
            float fade = Mth.sin(age * Mth.PI);
            float x, y, z, size;
            int red, green, blue, sprite;
            if (this == MEDIUM) {
                // Purple motes arc back toward the vertical plane, as they do at a Nether portal.
                float travel = 1 + age - 2 * age * age;
                x = (mote.u - .5f) * 2 + (mote.drift - .5f) * travel;
                y = (mote.v - .5f) * 3 + .75f * (1 - age);
                z = (mote.sprite % 2 == 0 ? 1 : -1) * (.14f + 1.15f * travel);
                size = .065f + .04f * mote.phase;
                red = 197; green = 69; blue = 255;
                sprite = mote.sprite;
            } else {
                // End portal blocks emit smoke from just above the horizontal surface.
                x = (mote.u - .5f) * 2.9f + (mote.drift - .5f) * .35f * age;
                y = .3f + age * (1 + .4f * mote.drift);
                z = (mote.v - .5f) * 2.9f;
                size = .075f + age * .085f;
                red = 153; green = 157; blue = 162;
                sprite = 7 - Math.min(7, (int) (age * 8));
            }
            TextureAtlasSprite texture = atlas.getSprite(PARTICLE_SPRITES[sprite]);
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(billboard);
            Matrix4f matrix = pose.last().pose();
            int alpha = (int) (fade * (this == MEDIUM ? 240 : 155));
            vertex(buffer, matrix, -size, -size, texture.getU0(), texture.getV1(), red, green, blue, alpha);
            vertex(buffer, matrix, size, -size, texture.getU1(), texture.getV1(), red, green, blue, alpha);
            vertex(buffer, matrix, size, size, texture.getU1(), texture.getV0(), red, green, blue, alpha);
            vertex(buffer, matrix, -size, size, texture.getU0(), texture.getV0(), red, green, blue, alpha);
            pose.popPose();
        }
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v,
                               int r, int g, int b, int a) {
        buffer.vertex(matrix, x, y, 0).color(r, g, b, a).uv(u, v).uv2(LightTexture.FULL_BRIGHT).endVertex();
    }
}
