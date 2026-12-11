package com.pla.annoyinglib.compat;

import com.pla.annoyinglib.util.EnchantmentUtil;
// import com.pla.villager_kingdom.item.AdvancedFishingRod;
// import com.pla.villager_kingdom.network.ServerboundDestructionEyeAttack;
import net.minecraft.world.item.Item;
// import com.pla.villager_kingdom.init.VillagerKingdomModItems;
import com.pla.annoyinglib.clazz.AVNpc;
import com.pla.annoyinglib.event.RigMobClashBladeEvent;
import com.pla.annoyinglib.rig.RigOrientedBox;
import com.pla.annoyinglib.specialanimation.SpecialAnimationController;
// import com.pla.villager_kingdom.clazz.VillagerArmyEntity;
// import com.pla.villager_kingdom.entity.AvGolem;
// import com.pla.villager_kingdom.entity.BlueVillagerKnightEntity;
// import com.pla.villager_kingdom.entity.GolemArms;
// import com.pla.villager_kingdom.entity.GreenVillagerKnightEntity;
// import com.pla.villager_kingdom.entity.PurpleVillagerKnightEntity;
// import com.pla.villager_kingdom.entity.RedVillagerKnightEntity;
// import com.pla.villager_kingdom.entity.VillagerScoutCaptainEntity;
// import com.pla.villager_kingdom.entity.VillagerScoutEntity;
// import com.pla.villager_kingdom.item.DestructionEyeItem;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;

/** Optional content bridge. Call only when its mod is loaded. */
// The Forge implementation is disabled until this sibling ships for NeoForge.
public final class VillagerKingdom {
    private VillagerKingdom() {}

    // public static boolean isVillagerScoutCaptainEntity(Object value) {
    //         return value instanceof VillagerScoutCaptainEntity;
    //     }
    public static boolean isVillagerScoutCaptainEntity(Object value) { return false; }

    // public static boolean isRedVillagerKnightEntity(Object value) {
    //         return value instanceof RedVillagerKnightEntity;
    //     }
    public static boolean isRedVillagerKnightEntity(Object value) { return false; }

    // public static boolean isBlueVillagerKnightEntity(Object value) {
    //         return value instanceof BlueVillagerKnightEntity;
    //     }
    public static boolean isBlueVillagerKnightEntity(Object value) { return false; }

    // public static boolean isGreenVillagerKnightEntity(Object value) {
    //         return value instanceof GreenVillagerKnightEntity;
    //     }
    public static boolean isGreenVillagerKnightEntity(Object value) { return false; }

    // public static boolean isPurpleVillagerKnightEntity(Object value) {
    //         return value instanceof PurpleVillagerKnightEntity;
    //     }
    public static boolean isPurpleVillagerKnightEntity(Object value) { return false; }


    // public static boolean isGolemArms(Object value) {
    //         return value instanceof GolemArms;
    //     }
    public static boolean isGolemArms(Object value) { return false; }

    // public static boolean isVillagerArmyEntity(Object value) {
    //         return value instanceof VillagerArmyEntity;
    //     }
    public static boolean isVillagerArmyEntity(Object value) { return false; }

    // public static boolean isVillagerScoutEntity(Object value) {
    //         return value instanceof VillagerScoutEntity;
    //     }
    public static boolean isVillagerScoutEntity(Object value) { return false; }

    // public static boolean isDestructionEyeItem(Object value) {
    //         return value instanceof DestructionEyeItem;
    //     }
    public static boolean isDestructionEyeItem(Object value) { return false; }

    // public static void enchantNpcBow(AVNpc npc, ItemStack bow) {
    //         if (npc instanceof VillagerScoutCaptainEntity) {
    //             EnchantmentUtil.enchant(bow, Enchantments.POWER, 1);
    //             EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 1);
    //         }
    //         if (npc instanceof RedVillagerKnightEntity) {
    //             EnchantmentUtil.enchant(bow, Enchantments.FLAME, 2);
    //         }
    //         if (npc instanceof BlueVillagerKnightEntity) {
    //             EnchantmentUtil.enchant(bow, Enchantments.POWER, 2);
    //         }
    //         if (npc instanceof GreenVillagerKnightEntity) {
    //             EnchantmentUtil.enchant(bow, Enchantments.POWER, 1);
    //             EnchantmentUtil.enchant(bow, Enchantments.FLAME, 1);
    //         }
    //         if (npc instanceof PurpleVillagerKnightEntity) {
    //             EnchantmentUtil.enchant(bow, Enchantments.PUNCH, 2);
    //         }
    //     }
    public static void enchantNpcBow(AVNpc npc, ItemStack bow) {}

    // public static void registerGoalForHostileNpcTargets(PathfinderMob monster) {
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, VillagerScoutEntity.class, true, false));
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, VillagerScoutCaptainEntity.class, true, false));
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, RedVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, BlueVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, GreenVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(monster, PurpleVillagerKnightEntity.class, true, false));
    //     }
    public static void registerGoalForHostileNpcTargets(PathfinderMob monster) {}

    // public static void registerGoalForBlueDemonNpcTargets(PathfinderMob monster) {
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, VillagerScoutEntity.class, true, false));
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, VillagerScoutCaptainEntity.class, true, false));
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, RedVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, BlueVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, GreenVillagerKnightEntity.class, true, false));
    //         monster.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(monster, PurpleVillagerKnightEntity.class, true, false));
    //     }
    public static void registerGoalForBlueDemonNpcTargets(PathfinderMob monster) {}

    // public static void registerGoalForNeutralNpcTargets(PathfinderMob mob) {
    //         if (!(mob.getTarget() instanceof VillagerScoutEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, VillagerScoutEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //         if (!(mob.getTarget() instanceof VillagerScoutCaptainEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, VillagerScoutCaptainEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //         if (!(mob.getTarget() instanceof BlueVillagerKnightEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, BlueVillagerKnightEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //         if (!(mob.getTarget() instanceof GreenVillagerKnightEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, GreenVillagerKnightEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //         if (!(mob.getTarget() instanceof RedVillagerKnightEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, RedVillagerKnightEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //         if (!(mob.getTarget() instanceof PurpleVillagerKnightEntity)) {
    //             mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, PurpleVillagerKnightEntity.class, 12.0F, 1.2D, 1.4D));
    //         }
    //     }
    public static void registerGoalForNeutralNpcTargets(PathfinderMob mob) {}

    // public static LivingEntity armsOwner(Mob mob) {
    //         return mob instanceof GolemArms arms ? arms.getOwnerLiving() : mob;
    //     }
    public static LivingEntity armsOwner(Mob mob) { return null; }

    // public static void damageArmsItem(Mob mob) {
    //         if (mob instanceof GolemArms arms) DestructionEyeItem.damageForArmsHit(arms);
    //     }
    public static void damageArmsItem(Mob mob) {}

    // public static Mob findClashingArms(LivingEntity defender, Entity attacker, ServerLevel serverLevel) {
    //         List<RigOrientedBox> attackingBoxes = RigMobClashBladeEvent.activeAttackBoxes(attacker, serverLevel);
    //         if (attackingBoxes.isEmpty()) return null;
    //
    //         for (GolemArms arms : serverLevel.getEntitiesOfClass(
    //                 GolemArms.class,
    //                 defender.getBoundingBox().inflate(3.0D),
    //                 candidate -> candidate.isAlive() && !candidate.isRemoved() && candidate.getOwnerLiving() == defender
    //         )) {
    //             List<RigOrientedBox> armsBoxes = SpecialAnimationController.activeAttackCollisionBoxes(arms);
    //             if (armsBoxes.isEmpty()) continue;
    //             if (RigMobClashBladeEvent.intersectsAny(armsBoxes, attackingBoxes)) return arms;
    //         }
    //         return null;
    //     }
    public static Mob findClashingArms(LivingEntity defender, Entity attacker, ServerLevel serverLevel) { return null; }

    // public static void addArmsAttackBoxes(ServerLevel serverLevel, LivingEntity livingAttacker, List<RigOrientedBox> boxes) {
    //         for (GolemArms arms : serverLevel.getEntitiesOfClass(
    //                             GolemArms.class,
    //                             livingAttacker.getBoundingBox().inflate(3.0D),
    //                             candidate -> candidate.isAlive() && !candidate.isRemoved() && candidate.getOwnerLiving() == livingAttacker
    //                     )) {
    //                         boxes.addAll(SpecialAnimationController.activeAttackCollisionBoxes(arms));
    //                     }
    //     }
    public static void addArmsAttackBoxes(ServerLevel serverLevel, LivingEntity livingAttacker, List<RigOrientedBox> boxes) {}

    // public static boolean isAvGolem(Object value) {
    //         return value instanceof AvGolem;
    //     }
    public static boolean isAvGolem(Object value) { return false; }
    // public static Item getItems_VILLAGER_SCOUT_HELMET_FIX() {
    //         return VillagerKingdomModItems.VILLAGER_SCOUT_HELMET_FIX.get();
    //     }
    public static Item getItems_VILLAGER_SCOUT_HELMET_FIX() { return null; }

    // public static Item getItems_VILLAGER_SCOUT_HELMET() {
    //         return VillagerKingdomModItems.VILLAGER_SCOUT_HELMET.get();
    //     }
    public static Item getItems_VILLAGER_SCOUT_HELMET() { return null; }

    // public static Item getItems_BLUE_VILLAGER_KNIGHT_HELMET_FIX() {
    //         return VillagerKingdomModItems.BLUE_VILLAGER_KNIGHT_HELMET_FIX.get();
    //     }
    public static Item getItems_BLUE_VILLAGER_KNIGHT_HELMET_FIX() { return null; }

    // public static Item getItems_BLUE_VILLAGER_KNIGHT_HELMET() {
    //         return VillagerKingdomModItems.BLUE_VILLAGER_KNIGHT_HELMET.get();
    //     }
    public static Item getItems_BLUE_VILLAGER_KNIGHT_HELMET() { return null; }

    // public static Item getItems_RED_VILLAGER_KNIGHT_HELMET_FIX() {
    //         return VillagerKingdomModItems.RED_VILLAGER_KNIGHT_HELMET_FIX.get();
    //     }
    public static Item getItems_RED_VILLAGER_KNIGHT_HELMET_FIX() { return null; }

    // public static Item getItems_RED_VILLAGER_KNIGHT_HELMET() {
    //         return VillagerKingdomModItems.RED_VILLAGER_KNIGHT_HELMET.get();
    //     }
    public static Item getItems_RED_VILLAGER_KNIGHT_HELMET() { return null; }

    // public static Item getItems_GREEN_VILLAGER_KNIGHT_HELMET_FIX() {
    //         return VillagerKingdomModItems.GREEN_VILLAGER_KNIGHT_HELMET_FIX.get();
    //     }
    public static Item getItems_GREEN_VILLAGER_KNIGHT_HELMET_FIX() { return null; }

    // public static Item getItems_GREEN_VILLAGER_KNIGHT_HELMET() {
    //         return VillagerKingdomModItems.GREEN_VILLAGER_KNIGHT_HELMET.get();
    //     }
    public static Item getItems_GREEN_VILLAGER_KNIGHT_HELMET() { return null; }

    // public static Item getItems_PURPLE_VILLAGER_KNIGHT_HELMET_FIX() {
    //         return VillagerKingdomModItems.PURPLE_VILLAGER_KNIGHT_HELMET_FIX.get();
    //     }
    public static Item getItems_PURPLE_VILLAGER_KNIGHT_HELMET_FIX() { return null; }

    // public static Item getItems_PURPLE_VILLAGER_KNIGHT_HELMET() {
    //         return VillagerKingdomModItems.PURPLE_VILLAGER_KNIGHT_HELMET.get();
    //     }
    public static Item getItems_PURPLE_VILLAGER_KNIGHT_HELMET() { return null; }

    // public static Item getItems_HEATER_SHIELD() {
    //         return VillagerKingdomModItems.HEATER_SHIELD.get();
    //     }
    public static Item getItems_HEATER_SHIELD() { return null; }

    // public static void addCrazyNpcTargets(PathfinderMob mob) {
    //         mob.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(mob, VillagerScoutEntity.class, false, false));
    //         mob.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(mob, VillagerScoutCaptainEntity.class, false, false));
    //         mob.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(mob, RedVillagerKnightEntity.class, false, false));
    //         mob.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(mob, BlueVillagerKnightEntity.class, false, false));
    //         mob.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(mob, GreenVillagerKnightEntity.class, false, false));
    //         mob.targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(mob, PurpleVillagerKnightEntity.class, false, false));
    //     }
    public static void addCrazyNpcTargets(PathfinderMob mob) {}

    // public static void sendDestructionEyeAttack() {
    //         com.pla.villager_kingdom.VillagerKingdom.PACKET_HANDLER.sendToServer(new ServerboundDestructionEyeAttack());
    //     }
    public static void sendDestructionEyeAttack() {}


    // public static void addGregAvoidBlueVillagerKnightEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, BlueVillagerKnightEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidBlueVillagerKnightEntity(PathfinderMob mob) {}


    // public static void addGregAvoidGreenVillagerKnightEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, GreenVillagerKnightEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidGreenVillagerKnightEntity(PathfinderMob mob) {}


    // public static void addGregAvoidPurpleVillagerKnightEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, PurpleVillagerKnightEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidPurpleVillagerKnightEntity(PathfinderMob mob) {}


    // public static void addGregAvoidRedVillagerKnightEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, RedVillagerKnightEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidRedVillagerKnightEntity(PathfinderMob mob) {}


    // public static void addGregAvoidVillagerScoutCaptainEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, VillagerScoutCaptainEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidVillagerScoutCaptainEntity(PathfinderMob mob) {}


    // public static void addGregAvoidVillagerScoutEntity(PathfinderMob mob) { mob.goalSelector.addGoal(2, new AvoidEntityGoal<>(mob, VillagerScoutEntity.class, 12.0F, 1.0D, 1.35D)); }
    public static void addGregAvoidVillagerScoutEntity(PathfinderMob mob) {}


    // public static boolean isAdvancedFishingRod(Object value) { return value instanceof AdvancedFishingRod; }
    public static boolean isAdvancedFishingRod(Object value) { return false; }
}
