package com.pla.annoyingvillagers.clazz;

import com.pla.annoyingvillagers.util.EnchantmentUtil;
import com.pla.annoyinglib.clazz.RollItemUser;
import com.pla.annoyinglib.clazz.FishingRodUser;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyingvillagers.entity.*;
import com.pla.annoyingvillagers.entity.goal.*;
import com.pla.annoyinglib.entity.goal.PlayIdleAnimationGoal;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModItems;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigAnimationSpecs;
import com.pla.annoyinglib.rig.RigBowAnimationSelector;
import com.pla.annoyingvillagers.util.*;
import com.pla.annoyinglib.util.InventoryUtils;
import com.pla.annoyinglib.util.BowFunction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import java.util.Random;

public class AVNpc extends com.pla.annoyinglib.clazz.AVNpc implements CombatVoiceLineEntity {
    protected AVNpc(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    public ItemStack getBowItem() {
        ItemStack bow = new ItemStack(Items.BOW);

        if (this instanceof VillagerScoutCaptainEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 1);
            EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 1);
        }
        if (this instanceof RedVillagerKnightEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.FLAME, 2);
        }
        if (this instanceof BlueVillagerKnightEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 2);
        }
        if (this instanceof GreenVillagerKnightEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 1);
            EnchantmentUtil.enchant(bow, Enchantments.FLAME, 1);
        }
        if (this instanceof PurpleVillagerKnightEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 2);
        }
        if ((this instanceof SteveEntity steveEntity && steveEntity.getState() == 1)
                || this instanceof AngrySteveEntity) {
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 2);
            EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 2);
            if (this instanceof AngrySteveEntity) {
                EnchantmentUtil.enchant(bow, Enchantments.FLAME, 2);
            }
        }
        if (this instanceof AlexEntity alexEntity && alexEntity.getState() == 1) {
            EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 2);
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 2);
            EnchantmentUtil.enchant(bow, Enchantments.FLAME, 1);
        }
        if (this instanceof ChrisEntity chrisEntity && chrisEntity.getState() == 1) {
            EnchantmentUtil.enchant(bow, Enchantments.POWER, 2);
            EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 2);
        }

        return bow;
    }

    @Override
    protected boolean isVillagerKnight() {
        return this instanceof BlueVillagerKnightEntity
                || this instanceof GreenVillagerKnightEntity
                || this instanceof RedVillagerKnightEntity
                || this instanceof PurpleVillagerKnightEntity;
    }

    public static ItemStack convertVillagerHelmetFixItem(ItemStack equipped) {
        Item replacement = null;

        if (equipped.is(AnnoyingVillagersModItems.VILLAGER_SCOUT_HELMET_FIX.get())) {
            replacement = AnnoyingVillagersModItems.VILLAGER_SCOUT_HELMET.get();
        } else if (equipped.is(AnnoyingVillagersModItems.BLUE_VILLAGER_KNIGHT_HELMET_FIX.get())) {
            replacement = AnnoyingVillagersModItems.BLUE_VILLAGER_KNIGHT_HELMET.get();
        } else if (equipped.is(AnnoyingVillagersModItems.RED_VILLAGER_KNIGHT_HELMET_FIX.get())) {
            replacement = AnnoyingVillagersModItems.RED_VILLAGER_KNIGHT_HELMET.get();
        } else if (equipped.is(AnnoyingVillagersModItems.GREEN_VILLAGER_KNIGHT_HELMET_FIX.get())) {
            replacement = AnnoyingVillagersModItems.GREEN_VILLAGER_KNIGHT_HELMET.get();
        } else if (equipped.is(AnnoyingVillagersModItems.PURPLE_VILLAGER_KNIGHT_HELMET_FIX.get())) {
            replacement = AnnoyingVillagersModItems.PURPLE_VILLAGER_KNIGHT_HELMET.get();
        }

        if (replacement == null) {
            return equipped.copy();
        }

        return equipped.transmuteCopy(replacement);
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(0, new RetargetCloserThreatGoal(this));
        this.goalSelector.addGoal(-6, new WaterFallGoal(this));
        this.goalSelector.addGoal(-5, new ProjectileBlockGoal(this));
        this.goalSelector.addGoal(-4, new EscapeWallGoal(this));
        this.goalSelector.addGoal(-4, new EscapeHoleWithBlockGoal(this));
        this.goalSelector.addGoal(-4, new BreakTargetObstructionGoal(this));
        this.goalSelector.addGoal(-4, new UseLiquidBucketGoal(this));
        this.goalSelector.addGoal(-3, new WaterEnderPearlEscapeGoal(this));
        this.goalSelector.addGoal(-3, new ThrowEnderPearlToTargetGoal(this));
        this.goalSelector.addGoal(-3, new RandomEnderPearlEscapeGoal(this));
        this.goalSelector.addGoal(-2, new RecoverWeaponInCombatGoal(this, 1.2D, 10.0D));
        this.goalSelector.addGoal(-1, new EatHealingFoodGoal(this));
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (this instanceof RollItemUser) {
            this.goalSelector.addGoal(1, new RollItemGoal(this));
        }
        if (this instanceof FishingRodUser) {
            this.goalSelector.addGoal(1, new CombatFishingRodGoal(this));
        }
        this.goalSelector.addGoal(1, new AVNpcRangedBowAttackGoal(this, 1.15D, 20, 14.0F));
        this.goalSelector.addGoal(2, new RandomCombatJumpGoal(this));
        this.goalSelector.addGoal(4, new BowLineOfSightGoal(this, 1.15D, 7.0D, 14.0D));
        this.goalSelector.addGoal(5, new BurnNearbyItemGoal(this, 1.0D, 10.0D));
        this.goalSelector.addGoal(6, new PlayIdleAnimationGoal(this, new Random().nextInt(120, 240)));
        this.goalSelector.addGoal(7, new LockedRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new FillWaterBucketGoal(this, 1.0D));
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity pTarget, float pVelocity) {
        if (!BowFunction.hasClearShot(this, pTarget)) {
            return;
        }

        boolean shouldUseEnchantedArrow = HerobrineVessels.isHerobrineMob(this.getTarget());
        ItemStack itemstack = InventoryUtils.consumeArrowAmmo(this, shouldUseEnchantedArrow).orElse(ItemStack.EMPTY);
        if (itemstack.isEmpty()) {
            return;
        }

        AbstractArrow mobArrow = ProjectileUtil.getMobArrow(this, itemstack, pVelocity, this.getMainHandItem());
        if (this.getMainHandItem().getItem() instanceof BowItem) {
            mobArrow = ((BowItem)this.getMainHandItem().getItem()).customArrow(mobArrow, itemstack, this.getMainHandItem());
        }

        double x = pTarget.getX() - this.getX();
        double y = pTarget.getY(0.3333333333333333) - mobArrow.getY();
        double z = pTarget.getZ() - this.getZ();
        double d3 = Math.sqrt(x * x + z * z);
        mobArrow.setOwner(this);
        mobArrow.shoot(x, y + d3 * (double)0.2F, z, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));
        RigAnimationController.play(this, RigAnimationSpecs.get(RigBowAnimationSelector.shotForTarget(this, pTarget)), pTarget);
        this.playSound(SoundEvents.ARROW_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
        this.level().addFreshEntity(mobArrow);
    }

    protected boolean seedInventory() {
        if (!InventoryUtils.isEmpty(this.inventory)) {
            return false;
        }
        InventoryUtils.addItem(this.inventory, this.getBowItem());
        boolean diamondTools = this instanceof SteveEntity || this instanceof AngrySteveEntity
                || this instanceof AlexEntity || this instanceof ChrisEntity;
        InventoryUtils.addItem(this.inventory, new ItemStack(diamondTools ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE));
        InventoryUtils.addItem(this.inventory, new ItemStack(diamondTools ? Items.DIAMOND_AXE : Items.IRON_AXE));
        return true;
    }

}
