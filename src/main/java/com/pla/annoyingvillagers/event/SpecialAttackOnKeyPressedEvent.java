package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import com.pla.annoyingvillagers.item.BlueDemonTridentItem;
import com.pla.annoyingvillagers.item.EarthAxeItem;
import com.pla.annoyingvillagers.item.HookGunItem;
import com.pla.annoyingvillagers.item.LegendarySwordItem;
import com.pla.annoyingvillagers.item.WoopieTheSwordItem;
import net.minecraft.world.entity.player.Player;

public class SpecialAttackOnKeyPressedEvent {
    public static void execute(Player player) {
        if (HookGunItem.tryBindFromSpecialAttack(player) || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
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
