package com.pla.annoyingvillagers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pla.annoyinglib.item.FishingRodGrappleUtil;
import com.pla.annoyingvillagers.item.AdvancedFishingRod;
import com.pla.annoyingvillagers.item.TonyTheFishingRod;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FishingRodGrappleUtil.class, remap = false)
public abstract class LibraryFishingRodMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModList;isLoaded(Ljava/lang/String;)Z"))
    private static boolean annoyingVillagers$enableRodChecks(ModList mods, String modId, Operation<Boolean> original) {
        return modId.equals("player_npc_factions") || modId.equals("villager_kingdom") || original.call(mods, modId);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/PlayerNpcFactions;isTonyTheFishingRod(Ljava/lang/Object;)Z"))
    private static boolean annoyingVillagers$isTonyRod(Object item, Operation<Boolean> original) {
        return item instanceof TonyTheFishingRod || ModList.get().isLoaded("player_npc_factions") && original.call(item);
    }

    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/VillagerKingdom;isAdvancedFishingRod(Ljava/lang/Object;)Z"))
    private static boolean annoyingVillagers$isAdvancedRod(Object item, Operation<Boolean> original) {
        return item instanceof AdvancedFishingRod || ModList.get().isLoaded("villager_kingdom") && original.call(item);
    }
}
