package com.pla.annoyinglib.client.cape;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import java.util.function.Function;

/** Opaque cloth with separate, correctly lit front and lining geometry. */
public final class CapeRenderType extends RenderType {
    private static final Function<ResourceLocation, RenderType> CLOTH = Util.memoize(texture ->
            create("annoyinglib_physics_cape", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS,
                    32768, true, false, CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_CUTOUT_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                            .setCullState(CULL).createCompositeState(true)));

    private CapeRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int size,
                           boolean crumbling, boolean sorted, Runnable setup, Runnable clear) {
        super(name,format,mode,size,crumbling,sorted,setup,clear);
    }
    public static RenderType cloth(ResourceLocation texture) { return CLOTH.apply(texture); }
}
