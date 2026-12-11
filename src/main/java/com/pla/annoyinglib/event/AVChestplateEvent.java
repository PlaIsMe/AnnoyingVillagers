package com.pla.annoyinglib.event;

import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

import net.neoforged.neoforge.event.tick.EntityTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.rig.armor.ObsidianArmorController;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = AnnoyingLib.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class AVChestplateEvent {
    private AVChestplateEvent() {}

    @SubscribeEvent
    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        // Forge also reports NBT updates (charge consumption and durability) as
        // equipment changes. Only replacing the armor item should cancel its ability.
        if (event.getFrom().getItem() == event.getTo().getItem()) return;
        if (event.getSlot() == EquipmentSlot.CHEST && (ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonChestplateItem_isBlueDemonChestplate(event.getFrom()) : false)) if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.blueDemonChestplateItem_stopBuff(event.getFrom());
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.onArmorChanged(event);
        }
    }

    @SubscribeEvent
    public static void onLivingTick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity livingEntity)) return;
        ObsidianArmorController.tick(livingEntity);
    }

    @SubscribeEvent
    public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LivingEntity living) ObsidianArmorController.clear(living);
    }

    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        LivingEntity wearer = event.getEntity();
        if (!(wearer instanceof Player) || !wearer.isAlive()) return;
        float finalDamage = event.getNewDamage();
        if (finalDamage <= 0.0F) return;

        ItemStack blueChest = wearer.getItemBySlot(EquipmentSlot.CHEST);
        handleBlueDemonDamage(wearer, blueChest, finalDamage, event.getSource().getEntity());

        if (ObsidianArmorController.isActive(wearer)) return;
        int gainedCharge = Math.max(1, Mth.ceil(finalDamage));
        ItemStack helmet = wearer.getItemBySlot(EquipmentSlot.HEAD);
        ItemStack chest = wearer.getItemBySlot(EquipmentSlot.CHEST);
        if (ModList.get().isLoaded("herobrine_vessels")) {
            HerobrineVessels.chargeArmor(helmet, chest, gainedCharge);
        }
    }

    private static void handleBlueDemonDamage(LivingEntity wearer, ItemStack chest, float finalDamage, Entity sourceEntity) {
        if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.handleBlueDemonDamage(wearer, chest, finalDamage, sourceEntity);
    }
}
