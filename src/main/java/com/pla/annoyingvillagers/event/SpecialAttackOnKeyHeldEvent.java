package com.pla.annoyingvillagers.event;

import com.pla.annoyingvillagers.item.BlueDemonTridentItem;
import net.minecraft.world.entity.player.Player;

public class SpecialAttackOnKeyHeldEvent {
    public static void execute(Player player) {
        BlueDemonTridentItem.activateVanillaFestival(player);
    }
}
