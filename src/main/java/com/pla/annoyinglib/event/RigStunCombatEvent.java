package com.pla.annoyinglib.event;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigCriticalUtil;
import com.pla.annoyinglib.rig.RigDamageContext;
import com.pla.annoyinglib.rig.RigStunController;
import com.pla.annoyinglib.util.CommonUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = AnnoyingLib.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class RigStunCombatEvent {
    private static final float PLAYER_CRITICAL_STUN_CHANCE = 0.30F;

    private RigStunCombatEvent() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCriticalHit(CriticalHitEvent event) {
        if (event.getEntity().level().isClientSide || !event.isVanillaCritical() || !event.isCriticalHit() || !(event.getTarget() instanceof LivingEntity target)) return;
        RigCriticalUtil.markVanillaPlayerCritical(event.getEntity(), target);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (event.isCanceled()) return;

        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        if (source.is(DamageTypes.GENERIC_KILL) || !(victim.level() instanceof ServerLevel)) return;
        if (blocksAnimationDamage(victim, source)) {
            event.setCanceled(true);
            return;
        }
        if (RigStunController.isKnockdown(victim) && blocksAttackDuringKnockdown(source)) {
            event.setCanceled(true);
            return;
        }

        Entity attacker = source.getEntity();
        if (attacker instanceof Mob mobAttacker && source.getDirectEntity() == attacker && RigStunController.isStunned(mobAttacker)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncomingHurt(LivingDamageEvent.Pre event) {
        // Protect modded damage paths that enter actuallyHurt without LivingIncomingDamageEvent.
        if (blocksAnimationDamage(event.getEntity(), event.getSource())) event.setNewDamage(0);
    }

    private static boolean blocksAnimationDamage(LivingEntity victim, DamageSource source) {
        if (source.is(DamageTypes.GENERIC_KILL) || !(victim.level() instanceof ServerLevel serverLevel) || !(victim instanceof Mob mobVictim) || !RigAnimationController.isInvulnerable(mobVictim)) return false;
        CommonUtil.damageBlocked(source, victim, serverLevel);
        return true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        float multiplier = RigDamageContext.finalIncomingMultiplier(event.getEntity(), event.getSource());
        if (multiplier != 1.0F) event.setNewDamage(event.getNewDamage() * multiplier);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (event.getNewDamage() <= 0.0F || !(victim instanceof Mob mobVictim) || !RigStunController.supports(mobVictim)) return;

        if (ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.isGroundStuck(victim)) return;

        if (source.is(DamageTypes.FALL) && event.getNewDamage() > 1.0F) {
            RigAnimationController.stop(mobVictim, RigAnimationId.FALL);
            RigStunController.applyLanding(mobVictim);
            return;
        }

        if (RigStunController.isStunned(mobVictim)) {
            RigStunController.applyStun(mobVictim);
            return;
        }

        if (RigDamageContext.isCritical(victim, source)) {
            RigStunController.applyStun(mobVictim);
            return;
        }

        if (RigCriticalUtil.isVanillaPlayerCritical(victim, source) && mobVictim.getRandom().nextFloat() < PLAYER_CRITICAL_STUN_CHANCE) RigStunController.applyStun(mobVictim);
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof Mob mob) RigStunController.restoreStaleState(mob);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        RigStunController.clearAll();
        RigCriticalUtil.clearAll();
    }

    private static boolean blocksAttackDuringKnockdown(DamageSource source) {
        return source.getEntity() != null && !source.is(DamageTypeTags.IS_EXPLOSION) && !source.is(DamageTypes.MAGIC) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }
}
