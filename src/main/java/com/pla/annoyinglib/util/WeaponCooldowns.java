package com.pla.annoyinglib.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.HashSet;
import java.util.Set;

/** Server-only reset shared by the series and future opt-in weapons. Does not refill charge or repair items. */
public final class WeaponCooldowns {
    private static final Set<String> SERIES=Set.of("annoyinglib","herobrine_vessels","creature_evolution",
            "player_npc_factions","villager_kingdom","the_creators");
    private WeaponCooldowns() {}

    public static int reset(ServerPlayer player, ItemStack held, boolean all) {
        if(!all&&held.isEmpty())return 0;
        Set<Item> items=new HashSet<>();
        if(all)for(var entry:BuiltInRegistries.ITEM.entrySet()) {
            if(SERIES.contains(entry.getKey().location().getNamespace()))items.add(entry.getValue());
        }
        else items.add(held.getItem());
        Set<Item> handled=new HashSet<>();
        for(int slot=0;slot<player.getInventory().getContainerSize();slot++) {
            ItemStack stack=player.getInventory().getItem(slot);
            if(!stack.isEmpty()&&items.contains(stack.getItem())) {
                if(stack.getItem() instanceof ResettableWeaponCooldown reset)reset.resetWeaponCooldown(player,stack);
                handled.add(stack.getItem());
            }
        }
        for(Item item:items) {
            // Player-level timers can remain even after the corresponding item left the inventory.
            if(!handled.contains(item)&&item instanceof ResettableWeaponCooldown reset)
                reset.resetWeaponCooldown(player,new ItemStack(item));
            player.getCooldowns().removeCooldown(item);
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        return items.size();
    }
}
