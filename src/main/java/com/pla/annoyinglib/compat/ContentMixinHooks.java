package com.pla.annoyinglib.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Objects;

/** Keeps optional content types out of the class metadata read while applying mixins. */
public final class ContentMixinHooks {
    private ContentMixinHooks() {}

    public static boolean blocksVehicle(Entity passenger) {
        return isLoaded("creature_evolution") && (CreatureEvolution.isBlueDemonEntity(passenger) || CreatureEvolution.isBbqEntity(passenger))
                || isLoaded("herobrine_vessels") && HerobrineVessels.blocksVehicle(passenger);
    }

    public static boolean isTridentLightningBolt(Entity entity) {
        return isLoaded("creature_evolution") && CreatureEvolution.isTridentLightningBolt(entity);
    }

    public static boolean isBlueDemonTrident(ItemStack stack) {
        return isLoaded("creature_evolution") && CreatureEvolution.blueDemonTridentItem_isBlueDemonTrident(stack);
    }

    public static boolean ignoresItemCooldown(Item item) {
        return isLoaded("herobrine_vessels") && HerobrineVessels.ignoresItemCooldown(item)
                || isLoaded("creature_evolution") && item == CreatureEvolution.getItems_BLUE_DEMON_TRIDENT();
    }

    public static Item spearAxeOrAir() {
        return isLoaded("creature_evolution")
                ? Objects.requireNonNullElse(CreatureEvolution.getItems_SPEAR_AXE(), Items.AIR)
                : Items.AIR;
    }

    public static BlockState explosionFire(ItemStack stack, BlockState fallback) {
        return isLoaded("herobrine_vessels") ? HerobrineVessels.explosionFire(stack, fallback) : fallback;
    }

    public static boolean keepAegisUsable(Player player) {
        return isLoaded("herobrine_vessels") && HerobrineVessels.keepAegisUsable(player);
    }

    public static boolean isHackerSwordCombo(Player player) {
        return isLoaded("player_npc_factions") && PlayerNpcFactions.hackerSwordItem_isComboAttack(player);
    }

    private static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public static final class Client {
        private Client() {}

        public static boolean isDestructionEye(Item item) {
            return isLoaded("villager_kingdom") && VillagerKingdom.isDestructionEyeItem(item);
        }

        public static void sendDestructionEyeAttack() {
            if (isLoaded("villager_kingdom")) VillagerKingdom.sendDestructionEyeAttack();
        }

        public static void onAttack(LocalPlayer player, CallbackInfoReturnable<Boolean> callback) {
            if (isLoaded("herobrine_vessels")) HerobrineVessels.Client.onClientAttack(player, callback);
        }

        public static void setSnakeItemOwner(LivingEntity entity) {
            if (isLoaded("herobrine_vessels")) HerobrineVessels.Client.setSnakeItemOwner(entity);
        }

        public static void captureSnakeSocket(ItemStack stack, ItemDisplayContext context, PoseStack pose) {
            if (isLoaded("herobrine_vessels")) HerobrineVessels.Client.captureSnakeSocket(stack, context, pose);
        }
    }
}
