package com.pla.annoyinglib.event;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;
import com.pla.annoyinglib.compat.PlayerNpcFactions;
import com.pla.annoyinglib.compat.CreatureEvolution;
import com.pla.annoyinglib.compat.VillagerKingdom;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.clazz.AVNpc;
import com.pla.annoyinglib.compat.SmartNpc;
import com.pla.annoyinglib.potion.ObedienceMobEffect;
import com.pla.annoyinglib.util.CommonUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = AnnoyingLib.MODID, bus = EventBusSubscriber.Bus.GAME)
public class MobTargetRedirectEvent {
    public static boolean shouldPreserveRedirectTarget(Mob mob) {
        LivingEntity currentTarget = mob.getTarget();
        return currentTarget != null
                && (getRedirectTarget(mob, currentTarget) != null || isActiveRedirectObjective(currentTarget));
    }

    @Nullable
    public static LivingEntity getRedirectTarget(Mob mob, @Nullable LivingEntity currentTarget) {
        if (currentTarget == null || (ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonEntity(mob)) || (ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBbqEntity(mob))) {
            return null;
        }

        if (ModList.get().isLoaded("herobrine_vessels")) return HerobrineVessels.redirectTarget(currentTarget);

        return null;
    }

    private static boolean shouldBlockVillagerKnightJevTarget(Mob mob, @Nullable LivingEntity target) {
        return (ModList.get().isLoaded("player_npc_factions") && PlayerNpcFactions.isJevEntity(target)) && isVillagerKnight(mob);
    }

    @Nullable
    private static LivingEntity getVillagerKnightJevReplacementTarget(Mob mob, @Nullable LivingEntity target) {
        if (ModList.get().isLoaded("player_npc_factions")) return PlayerNpcFactions.getVillagerKnightJevReplacementTarget(mob, target);
        return null;
    }

    private static boolean isVillagerKnight(Mob mob) {
        return (ModList.get().isLoaded("villager_kingdom") && VillagerKingdom.isRedVillagerKnightEntity(mob))
                || (ModList.get().isLoaded("villager_kingdom") && VillagerKingdom.isBlueVillagerKnightEntity(mob))
                || (ModList.get().isLoaded("villager_kingdom") && VillagerKingdom.isGreenVillagerKnightEntity(mob))
                || (ModList.get().isLoaded("villager_kingdom") && VillagerKingdom.isPurpleVillagerKnightEntity(mob));
    }

    private static LivingEntity normalizeRedirectTarget(LivingEntity redirectTarget) {
        if (ModList.get().isLoaded("herobrine_vessels")) return HerobrineVessels.normalizeRedirectTarget(redirectTarget);

        return redirectTarget;
    }

    private static boolean isActiveRedirectObjective(LivingEntity currentTarget) {
        if (ModList.get().isLoaded("herobrine_vessels")) return HerobrineVessels.isActiveRedirectObjective(currentTarget);

        return false;
    }

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) return;
        if (livingEntity instanceof Mob mob) {
            if ((ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonEntity(mob)) || (ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBbqEntity(mob))) return;

            LivingEntity currentTarget = mob.getTarget();
            if (shouldBlockVillagerKnightJevTarget(mob, currentTarget)) {
                mob.setTarget(getVillagerKnightJevReplacementTarget(mob, currentTarget));
                return;
            }

            LivingEntity redirectTarget = getRedirectTarget(mob, currentTarget);
            if (redirectTarget != null) {
                mob.setTarget(redirectTarget);
                if (
                    ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.isReaperDragonRedirect(currentTarget, redirectTarget) &&
                         (mob instanceof AVNpc || (ModList.get().isLoaded("smart_npc") && SmartNpc.isSmartNpc(mob)))) {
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

        LivingEntity newTarget = event.getNewAboutToBeSetTarget();
        if (shouldBlockVillagerKnightJevTarget(mob, newTarget)) {
            event.setNewAboutToBeSetTarget(getVillagerKnightJevReplacementTarget(mob, newTarget));
            return;
        }

        if (newTarget != null && ObedienceMobEffect.shouldBlockTarget(mob, newTarget)) {
            event.setNewAboutToBeSetTarget(null);
        }
    }
}
