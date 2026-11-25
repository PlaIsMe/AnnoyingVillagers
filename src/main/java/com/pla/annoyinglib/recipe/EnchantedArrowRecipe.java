package com.pla.annoyinglib.recipe;

import com.pla.annoyinglib.init.AnnoyingLibModItems;
import com.pla.annoyinglib.init.AnnoyingLibModRecipes;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** One book in the table's center, and one arrow in each of any two other slots. */
public final class EnchantedArrowRecipe extends CustomRecipe {
    public EnchantedArrowRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth() != 3 || grid.getHeight() != 3 || !grid.getItem(4).is(Items.ENCHANTED_BOOK)) return false;
        int arrows = 0;
        for (int slot = 0; slot < grid.getContainerSize(); slot++) {
            if (slot == 4) continue;
            ItemStack stack = grid.getItem(slot);
            if (stack.isEmpty()) continue;
            if (!stack.is(Items.ARROW)) return false;
            arrows++;
        }
        return arrows == 2;
    }

    @Override
    public ItemStack assemble(CraftingContainer grid, RegistryAccess registries) {
        return new ItemStack(AnnoyingLibModItems.ENCHANTED_ARROW.get());
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registries) {
        return new ItemStack(AnnoyingLibModItems.ENCHANTED_ARROW.get());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width == 3 && height == 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return AnnoyingLibModRecipes.ENCHANTED_ARROW.get();
    }
}
