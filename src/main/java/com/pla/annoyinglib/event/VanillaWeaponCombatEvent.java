package com.pla.annoyinglib.event;

import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;
import com.pla.annoyinglib.compat.CreatureEvolution;
import com.pla.annoyinglib.compat.PlayerNpcFactions;
import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = AnnoyingLib.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class VanillaWeaponCombatEvent {
    private VanillaWeaponCombatEvent() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCriticalHit(CriticalHitEvent event) {
        Player player = event.getEntity();
        if ((ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.hackerSwordItem_isComboAttack(player) : false)) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(1.5F);
        }
        if (!event.isVanillaCritical() || player.level().isClientSide() || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        ItemStack stack = player.getMainHandItem();
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.onCriticalHit(stack, player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.tickSavedTeleport(player);
        }
        if (!(ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.legendarySwordItem_hasActiveVanillaAwakening(player) : false)) if (ModList.get().isLoaded("player_npc_factions")) PlayerNpcFactions.legendarySwordItem_clearVanillaAttackSpeed(player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide() || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        ItemStack stack = player.getUseItem();
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.onShieldBlock(event, player, stack);
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.onLivingHurt(event);
        }
        if (!(event.getEntity() instanceof Player player)) return;
        if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.cancelOwnedTridentDamage(event, player);
    }

}
