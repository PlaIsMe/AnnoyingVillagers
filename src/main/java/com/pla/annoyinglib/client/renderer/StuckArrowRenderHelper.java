package com.pla.annoyinglib.client.renderer;

import net.minecraft.world.item.Items;

import net.minecraft.world.item.ItemStack;

import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.entity.EnchantedArrowEntity;
import com.pla.annoyinglib.init.AnnoyingLibModEntities;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import net.neoforged.fml.ModList;

/** Shared by vanilla player-shaped and Blockbench rig arrow layers. */
public final class StuckArrowRenderHelper {
    public static boolean usesEnchantedArrows(Entity entity) {
        return ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.usesEnchantedStuckArrows(entity);
    }

    public static Arrow create(Entity entity, float x, float y, float z) {
        if (!usesEnchantedArrows(entity)) return new Arrow(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(Items.ARROW), null);
        EnchantedArrowEntity arrow = new EnchantedArrowEntity(AnnoyingLibModEntities.ENCHANTED_ARROW.get(), entity.level());
        int seed = entity.getId();
        seed = 31 * seed + Float.floatToIntBits(x);
        seed = 31 * seed + Float.floatToIntBits(y);
        seed = 31 * seed + Float.floatToIntBits(z);
        // Glint modes 1..11; stable colors prevent flickering as the rig animates.
        arrow.setColorGlint(1 + Math.floorMod(seed, 11));
        arrow.setPos(entity.getX(), entity.getY(), entity.getZ());
        return arrow;
    }
}
