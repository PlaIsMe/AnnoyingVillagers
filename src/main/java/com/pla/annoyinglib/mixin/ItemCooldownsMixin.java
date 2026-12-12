package com.pla.annoyinglib.mixin;
import com.pla.annoyinglib.compat.ContentMixinHooks;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemCooldowns.class)
public class ItemCooldownsMixin {
    @Inject(method = "isOnCooldown", at = @At("HEAD"), cancellable = true)
    private void ignoreCooldownForVanillaAbilityItems(Item item, CallbackInfoReturnable<Boolean> cir) {
        if (!VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        if (ContentMixinHooks.ignoresItemCooldown(item)) cir.setReturnValue(false);
    }
}
