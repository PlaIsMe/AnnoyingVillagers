package com.pla.annoyingvillagers.event;

import com.pla.annoyingvillagers.item.*;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;


public class SpecialAttackOnKeyPressedEvent {
    private static void playHookGunAnimation(Player player) {
//        Add this in AV_EFM
//        LivingEntityPatch<?> freshPatch = EpicFightCapabilities.getEntityPatch(player, LivingEntityPatch.class);
//                if (freshPatch != null) {
//                    freshPatch.playAnimationSynchronized(AVAnimations.HOOK_GUN, 0.0F);
//                }
//        create VANILLA_ANIMATION
    }

    public static void playHookGunBindAnimationAfterHandRefresh(Player player) {
        new DelayedTask(2) {
            @Override
            public void run() {
                if (player.isRemoved() || player.level().isClientSide()) {
                    return;
                }

                playHookGunAnimation(player);
            }
        };
    }


    private static boolean efmConditionToExecute(Entity entity) {
//        Add this in AV_EFM
//        PlayerPatch<?> playerpatch = EpicFightCapabilities.getEntityPatch(entity, PlayerPatch.class);
//        LivingEntityPatch<?> livingEntityPatch = EpicFightCapabilities.getEntityPatch(entity, LivingEntityPatch.class);
//        if (livingEntityPatch == null) return false;
//        AssetAccessor<? extends StaticAnimation> dynamicAnimation = Objects.requireNonNull(livingEntityPatch.getAnimator().getPlayerFor(null)).getRealAnimation();
//        if (EpicfightUtil.isLongHitAnimation(dynamicAnimation, livingEntityPatch)) {
//            return false;
//        }
//        if (entity.level() instanceof ServerLevel) {
//            if (dynamicAnimation != Animations.EMPTY_ANIMATION) {
//                return;
//            }
//        }
        return true;
    }

    public static void execute(LevelAccessor world, Entity entity, Vec3 crosshairTarget) {
        if (entity == null) return;

        if (!efmConditionToExecute(entity)) {
            return;
        }

        if (entity instanceof Player player
                && !player.level().isClientSide()
                && HookGunItem.tryBindFromSpecialAttack(player)) {
            playHookGunBindAnimationAfterHandRefresh(player);
            return;
        }


        addVanillaSpecialAttack(entity);
    }

    private static void addVanillaSpecialAttack(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        if (player.getMainHandItem().getItem() instanceof BlueDemonTridentItem) {
            if (player.isShiftKeyDown()) BlueDemonTridentItem.activateVanillaThunderAttack(player);
            else BlueDemonTridentItem.activateVanillaElectricField(player);
            return;
        }
        if (EarthAxeItem.activateVanillaSpecial(player)) return;
        if (WoopieTheSwordItem.activateVanillaSpecial(player)) return;
        LegendarySwordItem.activateVanillaSpecial(player);
    }

}
