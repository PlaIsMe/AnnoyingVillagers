package com.pla.annoyinglib.client.gui.journal;

import com.mojang.blaze3d.platform.NativeImage;
import com.pla.annoyinglib.AnnoyingLib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.io.InputStream;
import java.util.BitSet;

@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public enum JournalFragment {
    // Cropped artwork positions in the original 1536 x 1024 banner.
    VESSELS("herobrine_vessels", 27, 38, 670, 515),
    CREATORS("the_creators", 446, 17, 647, 463),
    PLAYERS("player_npc_factions", 839, 41, 667, 511),
    KINGDOM("villager_kingdom", 85, 514, 669, 496),
    CREATURES("creature_evolution", 779, 514, 619, 496);

    final String modId;
    final int x, y, width, height;
    private final ResourceLocation texture;
    private static final ResourceLocation UNINSTALLED = texture("herobrine_vessels_uninstalled");
    private BitSet silhouette = new BitSet();
    private int maskWidth, maskHeight;

    JournalFragment(String modId, int x, int y, int width, int height) {
        this.modId = modId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.texture = texture(modId);
    }

    static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(AnnoyingLib.MODID, "textures/gui/journal/" + name + ".png");
    }

    boolean installed() {
        return ModList.get().isLoaded(modId);
    }

    static boolean available() {
        for (JournalFragment fragment : values()) {
            if (fragment.installed()) return true;
        }
        return false;
    }

    ResourceLocation artwork() {
        return this == VESSELS && !installed() ? UNINSTALLED : texture;
    }

    boolean contains(double u, double v) {
        if (u < 0 || v < 0 || u >= 1 || v >= 1) return false;
        return silhouette.get((int) (v * maskHeight) * maskWidth + (int) (u * maskWidth));
    }

    @SubscribeEvent
    public static void registerTextures(RegisterClientReloadListenersEvent event) {
        if (available()) {
            event.registerReloadListener((ResourceManagerReloadListener) resources -> {
                for (JournalFragment fragment : values()) fragment.load(resources);
            });
        }
    }

    private void load(ResourceManager resources) {
        try (InputStream stream = resources.open(texture); NativeImage image = NativeImage.read(stream)) {
            maskWidth = image.getWidth();
            maskHeight = image.getHeight();
            silhouette = new BitSet(maskWidth * maskHeight);
            boolean monochrome = this == VESSELS && !installed();
            for (int y = 0; y < maskHeight; y++) {
                for (int x = 0; x < maskWidth; x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    silhouette.set(y * maskWidth + x, (pixel >>> 24) >= 64);
                    if (monochrome) {
                        // NativeImage stores ABGR. Preserve the alpha around the fragment.
                        int gray = ((pixel & 255) * 54 + ((pixel >>> 8) & 255) * 183 + ((pixel >>> 16) & 255) * 19) >> 8;
                        image.setPixelRGBA(x, y, pixel & 0xff000000 | gray * 0x010101);
                    }
                }
            }
            if (monochrome) {
                DynamicTexture gray = new DynamicTexture(maskWidth, maskHeight, false);
                gray.getPixels().copyFrom(image);
                gray.upload();
                Minecraft.getInstance().getTextureManager().register(UNINSTALLED, gray);
            }
        } catch (IOException e) {
            AnnoyingLib.LOGGER.error("Could not read journal fragment {}", texture, e);
        }
    }
}
