package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.entity.goal.RigAnimatedMeleeAttackGoal;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.annoyingvillagers.entity.BlueDemonEntity;
import net.minecraft.world.entity.PathfinderMob;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RigAnimatedMeleeAttackGoal.class, remap = false)
public abstract class LibraryMeleeGoalMixin {
    @Shadow @Final private PathfinderMob mob;

    @Inject(method = "canYieldProfileAttackToHoleRecovery", at = @At("HEAD"), cancellable = true)
    private void annoyingVillagers$allowBlueDemonRecovery(CallbackInfoReturnable<Boolean> callback) {
        if (mob instanceof BlueDemonEntity demon) callback.setReturnValue(!RigStunController.isStunned(demon) && !demon.isLocked());
    }
}
