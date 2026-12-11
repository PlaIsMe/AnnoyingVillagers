package com.pla.annoyinglib.client.renderer;

import net.neoforged.fml.common.EventBusSubscriber;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Native full-bright flame and aura render types. */
@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class AnimatedVfxRenderTypes extends RenderType {
    private static final TransparencyStateShard ADDITIVE_WITH_COVERAGE = new TransparencyStateShard(
            "animated_vfx_additive", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE,
                        GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });

    private static ShaderInstance blackFire;
    private static ShaderInstance blackFireGlow;
    private static ShaderInstance aura;
    private static final Map<ResourceLocation, RenderType> FIRE = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> GLOW = new HashMap<>();
    private static final Map<ResourceLocation, RenderType> AURA = new HashMap<>();

    private AnimatedVfxRenderTypes(String name, VertexFormat format, VertexFormat.Mode mode, int size,
                                  boolean crumbling, boolean sorted, Runnable setup, Runnable clear) {
        super(name, format, mode, size, crumbling, sorted, setup, clear);
    }

    @SubscribeEvent public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "black_fire"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> blackFire = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "black_fire_glow"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> blackFireGlow = shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "golden_aura"), DefaultVertexFormat.POSITION_TEX_COLOR),
                shader -> aura = shader);
    }

    public static RenderType fire(ResourceLocation texture, boolean glow) {
        return (glow ? GLOW : FIRE).computeIfAbsent(texture, tex -> create("native_black_fire" + (glow ? "_glow" : ""),
                DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 4096, false, true,
                CompositeState.builder().setShaderState(new ShaderStateShard(() -> glow ? blackFireGlow : blackFire))
                        .setTextureState(new TextureStateShard(tex, true, false)).setCullState(NO_CULL)
                        .setTransparencyState(glow ? ADDITIVE_WITH_COVERAGE : TRANSLUCENT_TRANSPARENCY)
                        .setWriteMaskState(COLOR_WRITE).setDepthTestState(LEQUAL_DEPTH_TEST)
                        .setOutputState(PARTICLES_TARGET).createCompositeState(false)));
    }

    public static RenderType aura(ResourceLocation texture) {
        return AURA.computeIfAbsent(texture, tex -> create("native_golden_aura", DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS, 4096, false, true,
                CompositeState.builder().setShaderState(new ShaderStateShard(() -> aura))
                        .setTextureState(new TextureStateShard(tex, true, false)).setCullState(NO_CULL)
                        .setTransparencyState(ADDITIVE_WITH_COVERAGE).setWriteMaskState(COLOR_WRITE)
                        .setDepthTestState(LEQUAL_DEPTH_TEST).setOutputState(PARTICLES_TARGET).createCompositeState(false)));
    }
}
