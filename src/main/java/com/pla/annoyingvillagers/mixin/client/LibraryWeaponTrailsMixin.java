package com.pla.annoyingvillagers.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.pla.annoyinglib.client.trail.RigSwordTrailManager;
import com.pla.annoyingvillagers.entity.AngrySteveEntity;
import com.pla.annoyingvillagers.entity.AvGolem;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = RigSwordTrailManager.class, remap = false)
public abstract class LibraryWeaponTrailsMixin {
    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/ModList;isLoaded(Ljava/lang/String;)Z"))
    private static boolean annoyingVillagers$enableTrailCallbacks(ModList mods, String modId, Operation<Boolean> original) {
        return modId.equals("player_npc_factions") || modId.equals("villager_kingdom") || original.call(mods, modId);
    }

    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/PlayerNpcFactions;isLegendaryAwakened(Lnet/minecraft/world/entity/Entity;)Z"))
    private static boolean annoyingVillagers$isLegendaryAwakened(Entity entity, Operation<Boolean> original, @Share("localSteve") LocalBooleanRef localSteve) {
        localSteve.set(entity instanceof AngrySteveEntity);
        if (entity instanceof AngrySteveEntity steve) return steve.isLegendaryAwakened();
        return ModList.get().isLoaded("player_npc_factions") && original.call(entity);
    }

    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/PlayerNpcFactions;getItems_LEGENDARY_SWORD()Lnet/minecraft/world/item/Item;"))
    private static Item annoyingVillagers$legendarySword(Operation<Item> original, @Share("localSteve") LocalBooleanRef localSteve) {
        return localSteve.get() ? AnnoyingVillagersModItems.LEGENDARY_SWORD.get() : original.call();
    }

    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/compat/VillagerKingdom;isAvGolem(Ljava/lang/Object;)Z"))
    private static boolean annoyingVillagers$isAvGolem(Object entity, Operation<Boolean> original) {
        return entity instanceof AvGolem || ModList.get().isLoaded("villager_kingdom") && original.call(entity);
    }
}
