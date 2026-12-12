package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.rig.RigCombatProfile;
import com.pla.annoyinglib.rig.RigCombatProfiles;
import com.pla.annoyinglib.rig.RigCombatStyle;
import com.pla.annoyingvillagers.entity.AngrySteveEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = RigCombatProfiles.class, remap = false)
public abstract class LibraryRigCombatProfilesMixin {
    @Inject(method = "getCombatProfile", at = @At("RETURN"), cancellable = true)
    private static void annoyingVillagers$selectAngrySteveProfile(Mob mob, CallbackInfoReturnable<RigCombatProfile> callback) {
        if (mob instanceof AngrySteveEntity && callback.getReturnValue() == RigCombatProfiles.getProfile(RigCombatStyle.LEGENDARY_SWORD)) {
            callback.setReturnValue(RigCombatProfiles.getProfile(RigCombatStyle.LEGENDARY_SWORD_ANGRY_STEVE));
        }
    }
}
