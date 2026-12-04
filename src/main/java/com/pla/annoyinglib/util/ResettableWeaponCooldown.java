package com.pla.annoyinglib.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Optional item hook for the operator cooldown command. Clear internal gates and cancel pending recovery. */
public interface ResettableWeaponCooldown {
    void resetWeaponCooldown(ServerPlayer player, ItemStack stack);
}
