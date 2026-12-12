package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.event.RigMobClashBladeEvent;
import com.pla.annoyinglib.rig.RigOrientedBox;
import com.pla.annoyinglib.specialanimation.SpecialAnimationController;
import com.pla.annoyingvillagers.entity.GolemArms;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = RigMobClashBladeEvent.class, remap = false)
public abstract class LibraryArmsClashMixin {
    @Inject(method = "findClashingArms", at = @At("HEAD"), cancellable = true)
    private static void annoyingVillagers$checkLocalArmsClash(LivingEntity defender, Entity attacker, ServerLevel level, CallbackInfoReturnable<Mob> callback) {
        List<GolemArms> arms = annoyingVillagers$armsOf(defender, level);
        if (arms.isEmpty()) return;
        List<RigOrientedBox> attack = RigMobClashBladeEvent.activeAttackBoxes(attacker, level);
        if (attack.isEmpty()) return;
        for (GolemArms candidate : arms) {
            for (RigOrientedBox guard : SpecialAnimationController.activeAttackCollisionBoxes(candidate)) {
                if (attack.stream().anyMatch(guard::intersects)) {
                    callback.setReturnValue(candidate);
                    return;
                }
            }
        }
    }

    @Inject(method = "activeAttackBoxes", at = @At("RETURN"), cancellable = true)
    private static void annoyingVillagers$appendLocalArmsBoxes(Entity attacker, ServerLevel level, CallbackInfoReturnable<List<RigOrientedBox>> callback) {
        if (!(attacker instanceof LivingEntity owner)) return;
        List<GolemArms> arms = annoyingVillagers$armsOf(owner, level);
        if (arms.isEmpty()) return;
        List<RigOrientedBox> boxes = new ArrayList<>(callback.getReturnValue());
        for (GolemArms candidate : arms) boxes.addAll(SpecialAnimationController.activeAttackCollisionBoxes(candidate));
        callback.setReturnValue(List.copyOf(boxes));
    }

    private static List<GolemArms> annoyingVillagers$armsOf(LivingEntity owner, ServerLevel level) {
        return level.getEntitiesOfClass(GolemArms.class, owner.getBoundingBox().inflate(3.0D),
                arms -> arms.isAlive() && !arms.isRemoved() && arms.getOwnerLiving() == owner);
    }
}
