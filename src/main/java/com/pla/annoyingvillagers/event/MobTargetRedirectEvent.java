package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.clazz.AVNpc;
import com.pla.annoyingvillagers.compat.SmartNpc;
import com.pla.annoyingvillagers.entity.*;
import com.pla.annoyingvillagers.potion.ObedienceMobEffect;
import com.pla.annoyinglib.util.CommonUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = AnnoyingVillagers.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MobTargetRedirectEvent {
    public static boolean shouldPreserveRedirectTarget(Mob mob) {
        LivingEntity currentTarget = mob.getTarget();
        return currentTarget != null
                && (getRedirectTarget(mob, currentTarget) != null || isActiveRedirectObjective(currentTarget));
    }

    @Nullable
    public static LivingEntity getRedirectTarget(Mob mob, @Nullable LivingEntity currentTarget) {
        if (currentTarget == null || mob instanceof BlueDemonEntity || mob instanceof BbqEntity) {
            return null;
        }

        return HerobrineVessels.redirectTarget(currentTarget);
    }

    private static boolean shouldBlockVillagerKnightJevTarget(Mob mob, @Nullable LivingEntity target) {
        return target instanceof JevEntity && isVillagerKnight(mob);
    }

    @Nullable
    private static LivingEntity getVillagerKnightJevReplacementTarget(Mob mob, @Nullable LivingEntity target) {
        if (!(target instanceof JevEntity jev)) {
            return null;
        }

        AlexEntity alex = jev.getFollowTarget();
        if (alex != null && alex.isAlive() && !alex.isSpectator() && !mob.isAlliedTo(alex)) {
            return alex;
        }

        return null;
    }

    private static boolean isVillagerKnight(Mob mob) {
        return mob instanceof RedVillagerKnightEntity
                || mob instanceof BlueVillagerKnightEntity
                || mob instanceof GreenVillagerKnightEntity
                || mob instanceof PurpleVillagerKnightEntity;
    }

    private static LivingEntity normalizeRedirectTarget(LivingEntity redirectTarget) {
        return HerobrineVessels.normalizeRedirectTarget(redirectTarget);
    }

    private static boolean isActiveRedirectObjective(LivingEntity currentTarget) {
        return HerobrineVessels.isActiveRedirectObjective(currentTarget);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (livingEntity instanceof Mob mob) {
            if (mob instanceof BlueDemonEntity || mob instanceof BbqEntity) return;

            LivingEntity currentTarget = mob.getTarget();
            if (shouldBlockVillagerKnightJevTarget(mob, currentTarget)) {
                mob.setTarget(getVillagerKnightJevReplacementTarget(mob, currentTarget));
                return;
            }

            LivingEntity redirectTarget = getRedirectTarget(mob, currentTarget);
            if (redirectTarget != null) {
                mob.setTarget(redirectTarget);
                if (HerobrineVessels.isReaperDragonRedirect(currentTarget, redirectTarget)
                        && (mob instanceof AVNpc || (ModList.get().isLoaded("smart_npc") && SmartNpc.isSmartNpc(mob)))) {
                    CommonUtil.swapToBow(mob);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }

        if (!ObedienceMobEffect.isObedientMob(mob)) {
            return;
        }

        LivingEntity newTarget = event.getNewTarget();
        if (shouldBlockVillagerKnightJevTarget(mob, newTarget)) {
            event.setNewTarget(getVillagerKnightJevReplacementTarget(mob, newTarget));
            return;
        }

        if (newTarget != null && ObedienceMobEffect.shouldBlockTarget(mob, newTarget)) {
            event.setNewTarget(null);
        }
    }
}
