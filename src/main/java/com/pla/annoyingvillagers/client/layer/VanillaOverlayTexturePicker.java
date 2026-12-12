package com.pla.annoyingvillagers.client.layer;

import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModMobEffects;
import com.pla.annoyingvillagers.potion.ObedienceMobEffect;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import org.jetbrains.annotations.Nullable;

final class VanillaOverlayTexturePicker {
    private static final ResourceLocation ZOMBIE_VILLAGER_EYES = ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, "textures/entities/obedience/zombie_villager.png");
    private static final ResourceLocation ZOMBIE_EYES = ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, "textures/entities/obedience/zombie.png");
    private static final ResourceLocation SKELETON_EYES = ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, "textures/entities/obedience/skeleton.png");
    private static final ResourceLocation PIGLIN_EYES = ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, "textures/entities/obedience/piglin.png");
    private static final ResourceLocation ILLAGER_EYES = ResourceLocation.fromNamespaceAndPath(AnnoyingVillagers.MODID, "textures/entities/obedience/illager.png");

    private VanillaOverlayTexturePicker() {
    }

    @Nullable
    static ResourceLocation pickHumanoidTexture(LivingEntity entity) {
        if (ObedienceMobEffect.canBeObedientMob(entity) && entity.hasEffect(AnnoyingVillagersModMobEffects.OBEDIENCE.get())) {
            if (entity instanceof ZombieVillager) {
                return ZOMBIE_VILLAGER_EYES;
            }
            if (entity instanceof Zombie) {
                return ZOMBIE_EYES;
            }
            if (entity instanceof AbstractSkeleton) {
                return SKELETON_EYES;
            }
            if (entity instanceof AbstractPiglin) {
                return PIGLIN_EYES;
            }
        }
        return null;
    }

    @Nullable
    static ResourceLocation pickIllagerTexture(AbstractIllager entity) {
        return ObedienceMobEffect.canBeObedientMob(entity) && entity.hasEffect(AnnoyingVillagersModMobEffects.OBEDIENCE.get())
                ? ILLAGER_EYES
                : null;
    }

}
