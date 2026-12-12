package com.pla.annoyingvillagers.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pla.annoyinglib.util.CommonUtil;
import com.pla.annoyingvillagers.config.AnnoyingVillagersConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CommonUtil.class, remap = false)
public abstract class LibraryDisarmPolicyMixin {
    @WrapOperation(method = "isBlacklistedWeapon", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/ForgeConfigSpec$ConfigValue;get()Ljava/lang/Object;"))
    private static Object annoyingVillagers$legacyWeaponSettings(ForgeConfigSpec.ConfigValue<?> config, Operation<Object> original) {
        return preferConfiguredList(config, original.call(config), AnnoyingVillagersConfig.WEAPON_DISARMS_BLACKLIST);
    }

    @WrapOperation(method = "entityCanBeDisarmed", at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/ForgeConfigSpec$ConfigValue;get()Ljava/lang/Object;"))
    private static Object annoyingVillagers$legacyEntitySettings(ForgeConfigSpec.ConfigValue<?> config, Operation<Object> original) {
        return preferConfiguredList(config, original.call(config), AnnoyingVillagersConfig.WEAPON_DISARMS_AFFECTED_ENTITY_TYPES);
    }

    private static Object preferConfiguredList(ForgeConfigSpec.ConfigValue<?> config, Object configured, ForgeConfigSpec.ConfigValue<?> legacy) {
        if (!configured.equals(config.getDefault()) || !AnnoyingVillagersConfig.SPEC.isLoaded()) return configured;
        Object legacyList = legacy.get();
        return legacyList.equals(legacy.getDefault()) ? configured : legacyList;
    }

    @WrapOperation(method = "entityCanBeDisarmed", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/util/CommonUtil;matchesEntityEntry(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/String;)Z"))
    private static boolean annoyingVillagers$matchVillagerFaction(LivingEntity entity, String entry, Operation<Boolean> original) {
        if (original.call(entity, entry)) return true;
        ResourceLocation id = ResourceLocation.tryParse(entry);
        return id != null && id.getNamespace().equals("villager_kingdom") && original.call(entity, "annoyingvillagers:" + id.getPath());
    }

    @WrapOperation(method = "isBlacklistedWeapon", at = @At(value = "INVOKE", target = "Lcom/pla/annoyinglib/util/CommonUtil;matchesItemEntry(Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;)Z"))
    private static boolean annoyingVillagers$matchWeaponNamespace(ItemStack stack, String entry, Operation<Boolean> original) {
        if (original.call(stack, entry)) return true;
        ResourceLocation id = ResourceLocation.tryParse(entry);
        if (id == null) return false;
        return switch (id.getNamespace()) {
            case "player_npc_factions", "creature_evolution", "the_creators", "villager_kingdom" -> original.call(stack, "annoyingvillagers:" + id.getPath());
            case "annoyingvillagers" -> original.call(stack, "annoyinglib:" + id.getPath());
            default -> false;
        };
    }
}
