package com.pla.annoyingvillagers.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationSpec;
import com.pla.annoyingvillagers.event.CombatAnimationActions;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = RigAnimationController.class, remap = false)
public abstract class LibraryRigAnimationMixin {
    @ModifyVariable(method = "playNow", at = @At("HEAD"), argsOnly = true)
    private static RigAnimationSpec annoyingVillagers$addContentActions(RigAnimationSpec spec, @Local(argsOnly = true) Mob mob) {
        return CombatAnimationActions.forActor(mob, spec);
    }
}
