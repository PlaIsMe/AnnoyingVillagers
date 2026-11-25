package com.pla.annoyinglib.init;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.recipe.EnchantedArrowRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class AnnoyingLibModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, AnnoyingLib.MODID);
    public static final RegistryObject<SimpleCraftingRecipeSerializer<EnchantedArrowRecipe>> ENCHANTED_ARROW =
            REGISTRY.register("enchanted_arrow", () -> new SimpleCraftingRecipeSerializer<>(EnchantedArrowRecipe::new));
}
