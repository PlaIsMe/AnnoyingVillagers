package com.pla.annoyingvillagers.mixin;

import com.pla.annoyinglib.network.SpecialAttackMessage;
import com.pla.annoyingvillagers.event.SpecialAttackOnKeyHeldEvent;
import com.pla.annoyingvillagers.event.SpecialAttackOnKeyPressedEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SpecialAttackMessage.class, remap = false)
public abstract class LibrarySpecialAttackMixin {
    @Inject(method = "pressAction(Lnet/minecraft/world/entity/player/Player;IILnet/minecraft/world/phys/Vec3;)V", at = @At("TAIL"))
    private static void annoyingVillagers$handleSpecialAttack(Player player, int type, int heldTicks, Vec3 target, CallbackInfo callback) {
        if (player.level().isClientSide()) return;
        if (type == 0) {
            SpecialAttackOnKeyPressedEvent.execute(player.level(), player, target);
        } else if (type == 1) {
            SpecialAttackOnKeyHeldEvent.execute(player.level(), player, target);
        }
    }
}
