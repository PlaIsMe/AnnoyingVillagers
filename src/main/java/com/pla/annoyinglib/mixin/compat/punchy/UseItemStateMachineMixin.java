package com.pla.annoyinglib.mixin.compat.punchy;
import net.minecraftforge.fml.ModList;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = punchy.client.state.UseItemStateMachine.class, remap = false)
public abstract class UseItemStateMachineMixin {
    @Inject(method = "isChargeItem", at = @At("HEAD"), cancellable = true, require = 1)
    private void av$reserveTridentCharge(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        // Generic right-click poses must not replace the trident aiming pose.
        if (stack != null && (ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonTridentItem_isBlueDemonTrident(stack) : false)) cir.setReturnValue(true);
    }
}
