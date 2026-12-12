package com.pla.annoyingvillagers.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.item.BlueDemonTridentItem;
import com.pla.annoyingvillagers.item.DestructionEyeItem;
import com.pla.annoyingvillagers.network.ServerboundDestructionEyeAttack;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftAttackMixin {
    private static boolean annoyingVillagers$blueDemonOffhandNext;

    @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
    private void annoyingVillagers$handleVanillaAbilityAttack(CallbackInfoReturnable<Boolean> cir) {
        Minecraft minecraft = (Minecraft)(Object)this;
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        if (player.getMainHandItem().getItem() instanceof DestructionEyeItem) {
            AnnoyingVillagers.PACKET_HANDLER.sendToServer(new ServerboundDestructionEyeAttack());
            player.swing(InteractionHand.MAIN_HAND);
            cir.setReturnValue(false);
        }
    }

    @WrapOperation(method = "startAttack", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;swing(Lnet/minecraft/world/InteractionHand;)V"))
    private void annoyingVillagers$alternateBlueDemonTridentSwing(LocalPlayer player, InteractionHand originalHand, Operation<Void> original) {
        if (VanillaWeaponAbilityUtil.abilitiesEnabled() && BlueDemonTridentItem.isBlueDemonTrident(player.getMainHandItem()) && BlueDemonTridentItem.isBlueDemonTrident(player.getOffhandItem())) {
            InteractionHand hand = annoyingVillagers$blueDemonOffhandNext ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
            annoyingVillagers$blueDemonOffhandNext = !annoyingVillagers$blueDemonOffhandNext;
            original.call(player, hand);
            return;
        }
        annoyingVillagers$blueDemonOffhandNext = false;
        original.call(player, originalHand);
    }
}
