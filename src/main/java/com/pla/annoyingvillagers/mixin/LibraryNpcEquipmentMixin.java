package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.clazz.AVNpc;
import com.pla.annoyingvillagers.entity.VillagerScoutCaptainEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AVNpc.class, remap = false)
public abstract class LibraryNpcEquipmentMixin {
    @Inject(method = "shouldDropVillagerCombatEquipment", at = @At("HEAD"), cancellable = true)
    private void annoyingVillagers$includeScoutCaptainDrops(CallbackInfoReturnable<Boolean> callback) {
        if ((AVNpc) (Object) this instanceof VillagerScoutCaptainEntity) callback.setReturnValue(true);
    }

    @Inject(method = "convertVillagerHelmetFixItem", at = @At("HEAD"), cancellable = true)
    private void annoyingVillagers$convertLocalHelmet(ItemStack equipped, CallbackInfoReturnable<ItemStack> callback) {
        if ((AVNpc) (Object) this instanceof com.pla.annoyingvillagers.clazz.AVNpc) {
            callback.setReturnValue(com.pla.annoyingvillagers.clazz.AVNpc.convertVillagerHelmetFixItem(equipped));
        }
    }
}
