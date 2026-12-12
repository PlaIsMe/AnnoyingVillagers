package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.util.HookUtil;
import com.pla.annoyingvillagers.entity.BlueDemonEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = HookUtil.class, remap = false)
public abstract class LibraryHookToolMixin {
    @Inject(method = "isArmorTargetBlacklisted", at = @At("HEAD"), cancellable = true)
    private static void annoyingVillagers$protectBlueDemonArmor(LivingEntity target, CallbackInfoReturnable<Boolean> callback) {
        if (target instanceof BlueDemonEntity) callback.setReturnValue(true);
    }
}
