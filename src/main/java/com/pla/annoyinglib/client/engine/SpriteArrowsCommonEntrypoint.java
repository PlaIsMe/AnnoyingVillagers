package com.pla.annoyinglib.client.engine;
import com.pla.annoyinglib.client.renderer.SpriteArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.world.entity.EntityType;
public final class SpriteArrowsCommonEntrypoint {
    public static void replace() {
        EntityRenderers.register(EntityType.ARROW, SpriteArrowRenderer::new);
        EntityRenderers.register(EntityType.SPECTRAL_ARROW, SpriteArrowRenderer::new);
    }
}
