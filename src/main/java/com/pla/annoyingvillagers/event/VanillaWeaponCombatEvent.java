package com.pla.annoyingvillagers.event;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.entity.BlueDemonThrownTridentEntity;
import com.pla.annoyingvillagers.entity.TridentLightningBolt;
import com.pla.annoyingvillagers.item.HackerSwordItem;
import com.pla.annoyingvillagers.item.LegendarySwordItem;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = AnnoyingVillagers.MODID)
public final class VanillaWeaponCombatEvent {
    private VanillaWeaponCombatEvent() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCriticalHit(CriticalHitEvent event) {
        if (HackerSwordItem.isComboAttack(event.getEntity())) {
            event.setCriticalHit(true);
            event.setDamageMultiplier(1.5F);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && !LegendarySwordItem.hasActiveVanillaAwakening(player)) {
            LegendarySwordItem.clearVanillaAttackSpeed(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getSource().getDirectEntity() instanceof BlueDemonThrownTridentEntity trident && trident.getOwner() == player) {
            event.setNewDamage(0.0F);
            return;
        }
        if (event.getSource().getDirectEntity() instanceof TridentLightningBolt lightning && lightning.getOwner() == player) event.setNewDamage(0.0F);
    }

}
