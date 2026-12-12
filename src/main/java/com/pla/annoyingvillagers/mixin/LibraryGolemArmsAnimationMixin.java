package com.pla.annoyingvillagers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.pla.annoyinglib.specialanimation.SpecialAnimationController;
import com.pla.annoyingvillagers.entity.GolemArms;
import com.pla.annoyingvillagers.item.DestructionEyeItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SpecialAnimationController.class, remap = false)
public abstract class LibraryGolemArmsAnimationMixin {
    @WrapOperation(method = {"play", "scheduleWindow", "hurt", "playSwingSound", "canDamage"}, at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModList;isLoaded(Ljava/lang/String;)Z"))
    private static boolean annoyingVillagers$useArmsCallbacks(ModList mods, String modId, Operation<Boolean> original, @Local(argsOnly = true) Mob mob) {
        return mob instanceof GolemArms || original.call(mods, modId);
    }

    @WrapOperation(method = {"play", "scheduleWindow", "hurt", "playSwingSound"}, at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/VillagerKingdom;isGolemArms(Ljava/lang/Object;)Z"))
    private static boolean annoyingVillagers$isGolemArms(Object entity, Operation<Boolean> original) {
        return entity instanceof GolemArms || original.call(entity);
    }

    @WrapOperation(method = {"hurt", "canDamage"}, at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/VillagerKingdom;armsOwner(Lnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/entity/LivingEntity;"))
    private static LivingEntity annoyingVillagers$getArmsOwner(Mob mob, Operation<LivingEntity> original) {
        return mob instanceof GolemArms arms ? arms.getOwnerLiving() : original.call(mob);
    }

    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/VillagerKingdom;damageArmsItem(Lnet/minecraft/world/entity/Mob;)V"))
    private static void annoyingVillagers$damageArmsItem(Mob mob, Operation<Void> original) {
        if (mob instanceof GolemArms arms) DestructionEyeItem.damageForArmsHit(arms);
        else original.call(mob);
    }
}
