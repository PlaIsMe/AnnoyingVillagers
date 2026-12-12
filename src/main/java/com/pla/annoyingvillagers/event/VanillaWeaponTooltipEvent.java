package com.pla.annoyingvillagers.event;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.item.*;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = AnnoyingVillagers.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class VanillaWeaponTooltipEvent {
    private static final int METER_STEPS = 18;

    private VanillaWeaponTooltipEvent() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        ItemStack stack = event.getItemStack();
        Item item = stack.getItem();
        List<Component> tooltip = event.getToolTip();


        if (item instanceof RedAxeItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.red_axe.right_click");
        else if (item instanceof HackerSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.hacker_sword.right_click");
        else if (item instanceof EarthAxeItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.earth_axe.right_click", "tooltip.annoyingvillagers.vanilla_combat.earth_axe.special");
        else if (item instanceof WoopieTheSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.woopie.right_click", "tooltip.annoyingvillagers.vanilla_combat.woopie.special");
        else if (item instanceof ThunderDiamondBladeItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.thunder_diamond_blade.right_click");
        else if (item instanceof LegendarySwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.legendary_sword.right_click", "tooltip.annoyingvillagers.vanilla_combat.legendary_sword.special");
        else if (item instanceof BlueDemonTridentItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.blue_demon_trident.right_click", "tooltip.annoyingvillagers.vanilla_combat.blue_demon_trident.dual_throw", "tooltip.annoyingvillagers.vanilla_combat.blue_demon_trident.special", "tooltip.annoyingvillagers.vanilla_combat.blue_demon_trident.shift_special", "tooltip.annoyingvillagers.vanilla_combat.blue_demon_trident.festival");
        else if (item instanceof BlackFireSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.black_fire_sword.right_click");
        else if (item instanceof BlueFlameSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.blue_flame_sword.melee");
        else if (item instanceof ClowSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.clow_sword.melee");
        else if (item instanceof FlankerHookedSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.hook_sword.right_click");
        else if (item instanceof DNAxHookedSwordItem) addCombatTooltip(tooltip, "tooltip.annoyingvillagers.vanilla_combat.dnax_hooked_sword.right_click");
    }

    private static void addCombatTooltip(List<Component> tooltip, String... translationKeys) {
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("tooltip.annoyingvillagers.vanilla_combat.title").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        for (String key : translationKeys) tooltip.add(Component.literal("  ").append(Component.translatable(key)).withStyle(ChatFormatting.GRAY));
    }

    private static void addChargeTooltip(List<Component> tooltip, String labelKey, int charge, int maxCharge) {
        int clamped = Mth.clamp(charge, 0, maxCharge);
        tooltip.add(Component.translatable(labelKey).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        tooltip.add(Component.translatable("tooltip.annoyingvillagers.vanilla_combat.charge_value", clamped, maxCharge).withStyle(ChatFormatting.WHITE));
        int filled = Mth.clamp(Math.round((clamped / (float)maxCharge) * METER_STEPS), 0, METER_STEPS);
        MutableComponent meter = Component.literal("⚡ ").withStyle(ChatFormatting.AQUA);
        for (int i = 0; i < METER_STEPS; i++) meter.append(Component.literal(i < filled ? "▰" : "▱").withStyle(i < filled ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        tooltip.add(meter);
        if (clamped >= maxCharge) tooltip.add(Component.translatable("tooltip.annoyingvillagers.vanilla_combat.charged").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
    }
}
