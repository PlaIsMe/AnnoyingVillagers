package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyinglib.clazz.TridentMode;
import com.pla.annoyingvillagers.entity.*;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModEntities;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModItems;
import com.pla.annoyingvillagers.init.AnnoyingVillagersModSounds;
import com.pla.annoyingvillagers.item.*;
import com.pla.annoyinglib.network.ClientboundMuteExplosionAtPos;
import com.pla.annoyingvillagers.network.ClientboundWoopieSwordWindFx;
import com.pla.annoyingvillagers.potion.ObedienceMobEffect;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyingvillagers.util.BlueDemonUtil;
import com.pla.annoyinglib.util.RigPoseUtil;
import com.pla.annoyinglib.util.ScreenShakeUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import java.util.List;
import java.util.ArrayList;
import com.pla.annoyinglib.rig.RigAnimationSpec;
import com.pla.annoyinglib.rig.RigAnimationSpec.RigTimedAnimationHook;
import com.pla.annoyinglib.rig.RigAnimationSpec.RigHitHook;
import com.pla.annoyinglib.rig.RigAnimationId;
import com.pla.annoyinglib.rig.RigAnimationController;
import com.pla.annoyinglib.rig.RigPart;
import net.minecraft.world.entity.EntityType;

/** Supplies gameplay actions for Annoying Villagers equipment and mobs during library animations. */
public final class CombatAnimationActions {
    private CombatAnimationActions() {}

    public static RigAnimationSpec forActor(Mob mob, RigAnimationSpec spec) {
        if (!EntityType.getKey(mob.getType()).getNamespace().equals(AnnoyingVillagers.MODID)) return spec;
        List<RigTimedAnimationHook> extra = timedActions(spec.animationId());
        RigHitHook hit = hitAction(spec.animationId());
        if (extra.isEmpty() && hit == null) return spec;

        List<RigTimedAnimationHook> timed = new ArrayList<>(spec.timedHooks());
        timed.addAll(extra);
        RigHitHook originalHit = spec.hitHook();
        RigHitHook combinedHit = hit == null ? originalHit : (attacker, target, critical) -> {
            originalHit.onHit(attacker, target, critical);
            hit.onHit(attacker, target, critical);
        };
        return new RigAnimationSpec(spec.animationId(), spec.durationTicks(), spec.attackWindows(), spec.playbackType(),
                spec.damagesTarget(), spec.jumpOnStart(), spec.moveVertical(), spec.invulnerableDuringAnimation(),
                spec.dangerousDuringAnimation(), List.copyOf(timed), spec.damageMultiplier(), spec.criticalChance(), combinedHit);
    }

    private static List<RigTimedAnimationHook> timedActions(RigAnimationId animation) {
        return switch (animation) {
            case BASIC_ULT -> List.of(
                    RigTimedAnimationHook.at(2, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;

                        if (mob.getMainHandItem().getItem() instanceof ThunderDiamondBladeItem) {
                            ElectricPhaseEntity.spawnOnOwnerSword(serverLevel, mob, false);
                        }
                    })
            );
            case DUAL_BASIC_ULT -> List.of(
                    RigTimedAnimationHook.at(2, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;

                        if (mob.getMainHandItem().getItem() instanceof ThunderDiamondBladeItem) {
                            ElectricPhaseEntity.spawnOnOwnerSword(serverLevel, mob, false);
                        }

                        if (mob.getOffhandItem().getItem() instanceof ThunderDiamondBladeItem) {
                            ElectricPhaseEntity.spawnOnOwnerSword(serverLevel, mob, true);
                        }
                    })
            );
            case EARTH_AXE_ULT -> List.of(
                    RigTimedAnimationHook.at(4, mob -> {
                        if (mob.level() instanceof ServerLevel serverLevel) {
                            EarthAxeItem.summonEarthWall(serverLevel, mob);
                        }
                    })
            );
            case EARTH_AXE_EXTRA_ATTACK -> List.of(
                    RigTimedAnimationHook.at(20, mob -> {
                        if (mob.level() instanceof ServerLevel serverLevel) {
                            Vec3 bladePos = RigPoseUtil.getPartPosition(mob, RigAnimationId.EARTH_AXE_EXTRA_ATTACK, 20.0F, RigPart.RIGHT_WEAPON, Vec3.ZERO, 0.5D, 0.0D);
                            BlockPos liftPos = EarthAxeItem.findLiftableBlockUnderPoint(serverLevel, bladePos, 6, 1);
                            if (liftPos != null) {
                                EarthAxeItem.liftBlockAt(serverLevel, liftPos, mob);
                            }
                        }
                    })
            );
            case WOOPIE_THE_SWORD_EXTRA_ULT -> List.of(woopieRushStart(RigAnimationId.WOOPIE_THE_SWORD_EXTRA_ULT));
            case WOOPIE_THE_SWORD_EXTRA_ULT_LEGENDARY -> List.of(woopieRushStart(RigAnimationId.WOOPIE_THE_SWORD_EXTRA_ULT_LEGENDARY));
            case WOOPIE_THE_SWORD_FLY -> List.of(
                    RigTimedAnimationHook.at(0, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        mob.setDeltaMovement(Vec3.ZERO);
                        mob.hasImpulse = true;
                        mob.hurtMarked = true;

                        Vec3 offHandPos = RigPoseUtil.getLeftWeaponPosition(mob, RigAnimationId.WOOPIE_THE_SWORD_FLY, 0.0F);
                        Vec3 windPos = new Vec3(offHandPos.x, mob.getY() + 0.05D, offHandPos.z);
                        AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob), new ClientboundMuteExplosionAtPos(BlockPos.containing(windPos), 4));
                        serverLevel.explode(mob, windPos.x, windPos.y, windPos.z, 2.0F, false, Level.ExplosionInteraction.NONE);
                        AnnoyingVillagers.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob), new ClientboundWoopieSwordWindFx(windPos));
                    })
            );
            case WOOPIE_THE_SWORD_ULT -> List.of(
                    RigTimedAnimationHook.at(15, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        Vec3 windPos = RigPoseUtil.getPartPosition(mob, RigAnimationId.WOOPIE_THE_SWORD_ULT,
                                4.0F, RigPart.RIGHT_WEAPON, Vec3.ZERO, 4.3D, 0.5D);
                        AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob),
                                new ClientboundMuteExplosionAtPos(BlockPos.containing(windPos), 4));
                        serverLevel.explode(mob, windPos.x, windPos.y, windPos.z, 2.0F, false, Level.ExplosionInteraction.NONE);
                        AnnoyingVillagers.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob),
                                new ClientboundWoopieSwordWindFx(windPos));
                    })
            );
            case BLUE_DEMON_TRIDENT_FESTIVAL -> List.of(
                    RigTimedAnimationHook.at(RigTimedAnimationHook.START, mob -> {
                        if (!(mob.level() instanceof ServerLevel)) return;
                        if (!(mob instanceof BlueDemonEntity blueDemonEntity)) return;
                        blueDemonEntity.setState(1);
                    }),
                    RigTimedAnimationHook.at(2, mob -> {
                        if (!(mob.level() instanceof ServerLevel)) return;
                        if (!(mob instanceof BlueDemonEntity blueDemonEntity)) return;
                        blueDemonEntity.playSound(AnnoyingVillagersModSounds.BLUE_DEMON_SAY_TRIDENT_FESTIVAL.get(), 1.0F, 1.0F);
                    }),
                    blueDemonBothHandEffectHook(4, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    RigTimedAnimationHook.at(6, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        if (mob instanceof BlueDemonEntity) BlueDemonTridentItem.summonMissingTridentAndAnimate(serverLevel, mob);
                        ScreenShakeUtil.applyScreenShake(serverLevel, mob.blockPosition().getCenter(), 12.0D, 80, 8);
                    }),
                    RigTimedAnimationHook.at(10, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        BlueDemonTridentItem.spawnDamageZones(serverLevel, mob);
                        BlueDemonTridentItem.relaunchGroundedTridents(serverLevel, mob, true);
                    }),
                    blueDemonBothHandEffectHook(16, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    RigTimedAnimationHook.at(24, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        BlueDemonTridentItem.relaunchGroundedTridents(serverLevel, mob, true);
                        playBlueDemonTridentEffect(mob, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL, 24, RigPart.RIGHT_HAND);
                        playBlueDemonTridentEffect(mob, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL, 24, RigPart.LEFT_HAND);
                    }),
                    blueDemonBothHandEffectHook(36, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    blueDemonBothHandEffectHook(44, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    blueDemonBothHandEffectHook(56, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    blueDemonBothHandEffectHook(64, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL),
                    RigTimedAnimationHook.at(70, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        BlueDemonTridentItem.summonSuperLightningAtGroundedTridents(serverLevel, mob);
                        BlueDemonTridentItem.setStormEnergy(mob.getMainHandItem(), 0);
                        BlueDemonTridentItem.setStormEnergy(mob.getOffhandItem(), 0);
                        if (mob instanceof BlueDemonEntity blueDemonEntity) {
                            blueDemonEntity.beginStateTwoTransform();
                            RigAnimationController.play(blueDemonEntity, RigAnimationId.BLUE_DEMON_STATE_TRANSFORM);
                        }
                    }),
                    blueDemonBothHandEffectHook(76, RigAnimationId.BLUE_DEMON_TRIDENT_FESTIVAL)
            );
            case BLUE_DEMON_EXTRA_ATTACK -> List.of(
                    blueDemonBothHandEffectHook(4, RigAnimationId.BLUE_DEMON_EXTRA_ATTACK),
                    blueDemonBothHandEffectHook(7, RigAnimationId.BLUE_DEMON_EXTRA_ATTACK)
            );
            case BLUE_DEMON_EXTRA_ATTACK_LEGENDARY -> List.of(
                    blueDemonHandEffectHook(2, RigAnimationId.BLUE_DEMON_EXTRA_ATTACK_LEGENDARY, RigPart.LEFT_HAND),
                    blueDemonThrowTridentHook(8, RigAnimationId.BLUE_DEMON_EXTRA_ATTACK_LEGENDARY, InteractionHand.OFF_HAND, TridentMode.DEFAULT)
            );
            case BLUE_DEMON_ATTACK3 -> List.of(
                    blueDemonHandEffectHook(2, RigAnimationId.BLUE_DEMON_ATTACK3, RigPart.RIGHT_HAND),
                    blueDemonHandEffectHook(6, RigAnimationId.BLUE_DEMON_ATTACK3, RigPart.RIGHT_HAND),
                    blueDemonHandEffectHook(10, RigAnimationId.BLUE_DEMON_ATTACK3, RigPart.RIGHT_HAND)
            );
            case BLUE_DEMON_ATTACK5 -> List.of(
                    blueDemonHandEffectHook(4, RigAnimationId.BLUE_DEMON_ATTACK5, RigPart.RIGHT_HAND),
                    blueDemonHandEffectHook(7, RigAnimationId.BLUE_DEMON_ATTACK5, RigPart.RIGHT_HAND)
            );
            case BLUE_DEMON_ATTACK6 -> List.of(
                    blueDemonBothHandEffectHook(8, RigAnimationId.BLUE_DEMON_ATTACK6),
                    blueDemonBothHandEffectHook(14, RigAnimationId.BLUE_DEMON_ATTACK6),
                    blueDemonBothHandEffectHook(20, RigAnimationId.BLUE_DEMON_ATTACK6)
            );
            case BLUE_DEMON_ULT -> List.of(
                    blueDemonBothHandEffectHook(4, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(16, RigAnimationId.BLUE_DEMON_ULT),
                    RigTimedAnimationHook.at(20, mob -> {
                        if (mob.level() instanceof ServerLevel serverLevel) BlueDemonTridentItem.spawnDamageZones(serverLevel, mob);
                    }),
                    blueDemonBothHandEffectHook(24, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(36, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(44, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(56, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(64, RigAnimationId.BLUE_DEMON_ULT),
                    blueDemonBothHandEffectHook(76, RigAnimationId.BLUE_DEMON_ULT)
            );
            case BLUE_DEMON_THROW_ATTACK1 -> List.of(
                    blueDemonHandEffectHook(0, RigAnimationId.BLUE_DEMON_THROW_ATTACK1, RigPart.RIGHT_HAND),
                    blueDemonThrowTridentHook(1, RigAnimationId.BLUE_DEMON_THROW_ATTACK1, InteractionHand.MAIN_HAND, TridentMode.DEFAULT)
            );
            case BLUE_DEMON_THROW_ATTACK2 -> List.of(
                    blueDemonHandEffectHook(2, RigAnimationId.BLUE_DEMON_THROW_ATTACK2, RigPart.LEFT_HAND),
                    blueDemonThrowTridentHook(12, RigAnimationId.BLUE_DEMON_THROW_ATTACK2, InteractionHand.OFF_HAND, TridentMode.DEFAULT)
            );
            case BLUE_DEMON_THROW_ATTACK3 -> List.of(
                    blueDemonHandEffectHook(2, RigAnimationId.BLUE_DEMON_THROW_ATTACK3, RigPart.RIGHT_WEAPON),
                    RigTimedAnimationHook.at(6, mob -> {
                        playBlueDemonTridentEffect(mob, RigAnimationId.BLUE_DEMON_THROW_ATTACK3, 6, RigPart.RIGHT_WEAPON);
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
                        BlueDemonThunderBeamEntity beam = new BlueDemonThunderBeamEntity(AnnoyingVillagersModEntities.BLUE_DEMON_THUNDER_BEAM.get(), serverLevel, mob, 10, 6, 7.5F);
                        beam.initSpawnState();
                        serverLevel.addFreshEntity(beam);
                    }),
                    blueDemonHandEffectHook(10, RigAnimationId.BLUE_DEMON_THROW_ATTACK3, RigPart.RIGHT_WEAPON)
            );
            case BLUE_DEMON_THROW_ATTACK4 -> List.of(
                    blueDemonBothHandEffectHook(9, RigAnimationId.BLUE_DEMON_THROW_ATTACK4),
                    blueDemonThrowTridentHook(9, RigAnimationId.BLUE_DEMON_THROW_ATTACK4, InteractionHand.OFF_HAND, TridentMode.LIGHTNING),
                    blueDemonThrowTridentHook(9, RigAnimationId.BLUE_DEMON_THROW_ATTACK4, InteractionHand.MAIN_HAND, TridentMode.LIGHTNING)
            );
            case BLUE_DEMON_THROW_ATTACK5 -> List.of(
                    blueDemonHandEffectHook(4, RigAnimationId.BLUE_DEMON_THROW_ATTACK5, RigPart.RIGHT_HAND),
                    blueDemonHandEffectHook(7, RigAnimationId.BLUE_DEMON_THROW_ATTACK5, RigPart.RIGHT_HAND),
                    blueDemonHandEffectHook(6, RigAnimationId.BLUE_DEMON_THROW_ATTACK5, RigPart.RIGHT_HAND),
                    blueDemonThrowTridentHook(14, RigAnimationId.BLUE_DEMON_THROW_ATTACK5, InteractionHand.MAIN_HAND, TridentMode.EXPLOSION)
            );
            case BLUE_DEMON_THROW_DASH_ATTACK -> List.of(
                    blueDemonHandEffectHook(3, RigAnimationId.BLUE_DEMON_THROW_DASH_ATTACK, RigPart.LEFT_HAND),
                    blueDemonThrowTridentHook(3, RigAnimationId.BLUE_DEMON_THROW_DASH_ATTACK, InteractionHand.OFF_HAND, TridentMode.DEFAULT),
                    blueDemonHandEffectHook(5, RigAnimationId.BLUE_DEMON_THROW_DASH_ATTACK, RigPart.RIGHT_HAND),
                    blueDemonThrowTridentHook(5, RigAnimationId.BLUE_DEMON_THROW_DASH_ATTACK, InteractionHand.MAIN_HAND, TridentMode.DEFAULT)
            );
            case BLUE_DEMON_THROW_JUMP_ATTACK -> List.of(
                    blueDemonBothHandEffectHook(4, RigAnimationId.BLUE_DEMON_THROW_JUMP_ATTACK),
                    blueDemonThrowTridentHook(4, RigAnimationId.BLUE_DEMON_THROW_JUMP_ATTACK, InteractionHand.OFF_HAND, TridentMode.DEFAULT),
                    blueDemonThrowTridentHook(4, RigAnimationId.BLUE_DEMON_THROW_JUMP_ATTACK, InteractionHand.MAIN_HAND, TridentMode.DEFAULT)
            );
            case BLUE_DEMON_THROW_ULT -> List.of(
                    blueDemonBothHandEffectHook(4, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(16, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    RigTimedAnimationHook.at(20, mob -> {
                        if (mob.level() instanceof ServerLevel serverLevel) BlueDemonTridentItem.relaunchGroundedTridents(serverLevel, mob);
                    }),
                    blueDemonBothHandEffectHook(24, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(36, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(44, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(56, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(64, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    blueDemonBothHandEffectHook(76, RigAnimationId.BLUE_DEMON_THROW_ULT),
                    RigTimedAnimationHook.at(80, mob -> {
                        if (mob.level() instanceof ServerLevel serverLevel) BlueDemonTridentItem.summonLightningAtGroundedTridents(serverLevel, mob);
                    })
            );
            case LEGENDARY_SWORD_ULT -> List.of(
                    RigTimedAnimationHook.at(10, mob -> {
                        if (!(mob.level() instanceof ServerLevel serverLevel)) return;

                        Vec3 legendarySwordPos = RigPoseUtil.getRightWeaponPosition(mob, RigAnimationId.LEGENDARY_SWORD_ULT, 10, 1.5D);

                        BlockPos centerPos = BlockPos.containing(legendarySwordPos);
                        for (int radius = 1; radius <= 6; radius++) {
                            int delayTicks = (radius - 1) * 2;
                            int ringRadius = radius;
                            new DelayedTask(delayTicks) {
                                @Override
                                public void run() {
                                    if (mob.isRemoved()) return;
                                    LegendarySwordItem.spawnCircleRing(serverLevel, centerPos, ringRadius, mob);
                                }
                            };
                        }
                    })
            );
            default -> List.of();
        };
    }

    private static RigHitHook hitAction(RigAnimationId animation) {
        return switch (animation) {
            case BASIC_ULT -> (attacker, target, critical) -> {
                    if (!(attacker.getMainHandItem().getItem() instanceof DNAxHookedSwordItem)) return;
                    if (!(target instanceof Mob targetMob)) return;
                    ObedienceMobEffect.applyObedience(targetMob, attacker, 20 * 5);
                };
            case DUAL_BASIC_ULT -> (attacker, target, critical) -> {
                    if (!(attacker.getMainHandItem().getItem() instanceof DNAxHookedSwordItem)) return;
                    if (!(target instanceof Mob targetMob)) return;
                
                    int durationTicks = attacker.getOffhandItem().getItem() instanceof DNAxHookedSwordItem ? 20 * 10 : 20 * 5;
                    ObedienceMobEffect.applyObedience(targetMob, attacker, durationTicks);
                };
            default -> null;
        };
    }

    private static RigTimedAnimationHook woopieRushStart(RigAnimationId animationId) {
        return RigTimedAnimationHook.at(RigTimedAnimationHook.START, mob -> {
            if (!(mob.level() instanceof ServerLevel serverLevel)) return;

            boolean mainHandWoopie = mob.getMainHandItem().is(AnnoyingVillagersModItems.WOOPIE_THE_SWORD.get());
            boolean offHandWoopie = mob.getOffhandItem().is(AnnoyingVillagersModItems.WOOPIE_THE_SWORD.get());
            if (!mainHandWoopie && !offHandWoopie) return;

            Vec3 windPos = offHandWoopie ? RigPoseUtil.getLeftWeaponPosition(mob, animationId, 0.0F) : RigPoseUtil.getRightWeaponPosition(mob, animationId, 0.0F);
            if (windPos == null) return;

            AnnoyingLib.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob), new ClientboundMuteExplosionAtPos(BlockPos.containing(windPos), 4));
            serverLevel.explode(mob, windPos.x, windPos.y, windPos.z, 2.0F, false, Level.ExplosionInteraction.NONE);
            AnnoyingVillagers.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> mob), new ClientboundWoopieSwordWindFx(windPos));

            Vec3 dashDir = mob.getLookAngle();
            LivingEntity target = mob.getTarget();

            if (target != null && target.isAlive()) {
                Vec3 toTarget = target.position().subtract(mob.position());
                dashDir = new Vec3(toTarget.x, 0.0D, toTarget.z);
            }

            dashDir = new Vec3(dashDir.x, 0.0D, dashDir.z);
            if (dashDir.lengthSqr() < 1.0E-6D) dashDir = Vec3.directionFromRotation(0.0F, mob.getYRot());

            Vec3 dash = dashDir.normalize().scale(2.2D);

            for (int tick = 1; tick <= 3; tick++) {
                new DelayedTask(tick) {
                    @Override
                    public void run() {
                        if (!mob.isAlive() || mob.isRemoved() || mob.isDeadOrDying()) return;
                        if (RigAnimationController.getActiveAnimationId(mob) != animationId) return;

                        Vec3 currentMotion = mob.getDeltaMovement();
                        mob.setDeltaMovement(dash.x, currentMotion.y, dash.z);
                        mob.hasImpulse = true;
                        mob.hurtMarked = true;
                    }
                };
            }
        });
    }

    private static RigTimedAnimationHook blueDemonHandEffectHook(int tick, RigAnimationId animationId, RigPart part) {
        return RigTimedAnimationHook.at(tick, mob -> playBlueDemonTridentEffect(mob, animationId, tick, part));
    }

    private static RigTimedAnimationHook blueDemonBothHandEffectHook(int tick, RigAnimationId animationId) {
        return RigTimedAnimationHook.at(tick, mob -> {
            playBlueDemonTridentEffect(mob, animationId, tick, RigPart.RIGHT_HAND);
            playBlueDemonTridentEffect(mob, animationId, tick, RigPart.LEFT_HAND);
        });
    }

    private static void playBlueDemonTridentEffect(Mob mob, RigAnimationId animationId, int tick, RigPart part) {
        if (!(mob.level() instanceof ServerLevel serverLevel)) return;
        if (!(mob.getMainHandItem().getItem() instanceof BlueDemonTridentItem)) return;

        double forwardOffset = serverLevel.random.nextFloat() * 2.0F - 1.0F;
        Vec3 effectPos = RigPoseUtil.getPartPosition(mob, animationId, tick, part, Vec3.ZERO, forwardOffset, 0.0D);
        if (effectPos == null) return;

        BlueDemonUtil.spawnBlueDemonEffect(serverLevel, mob, effectPos, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        float volume = (float)Mth.nextDouble(serverLevel.random, 0.05D, 0.5D);
        float pitch = (float)Mth.nextDouble(serverLevel.random, 0.8D, 1.1D);
        serverLevel.playSound(null, BlockPos.containing(effectPos), AnnoyingVillagersModSounds.ELECTRIFY.get(), SoundSource.NEUTRAL, volume, pitch);
    }

    private static RigTimedAnimationHook blueDemonThrowTridentHook(int tick, RigAnimationId animationId, InteractionHand hand, TridentMode mode) {
        return RigTimedAnimationHook.at(tick, mob -> {
            if (!(mob.level() instanceof ServerLevel serverLevel)) return;

            ItemStack stack = mob.getItemInHand(hand);
            if (!(stack.getItem() instanceof BlueDemonTridentItem)) return;

            Vec3 spawnPos = hand == InteractionHand.MAIN_HAND
                    ? RigPoseUtil.getRightHandPosition(mob, animationId, tick)
                    : RigPoseUtil.getLeftHandPosition(mob, animationId, tick);
            if (spawnPos == null) return;

            Vec3 direction = BlueDemonTridentItem.getTridentThrowDirection(mob, spawnPos);
            if (direction == null || direction.lengthSqr() < 1.0E-7D) return;

            BlueDemonThrownTridentEntity trident = new BlueDemonThrownTridentEntity(serverLevel, mob, stack.copy());
            trident.assignSpawnSequence(mob);
            trident.trimOldGroundedTridentsAroundOwnerOnSpawn();
            trident.setMode(mode);
            trident.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            trident.setYRot((float)(Mth.atan2(direction.x, direction.z) * (180.0D / Math.PI)));
            trident.setXRot((float)(Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * (180.0D / Math.PI)));
            trident.pickup = AbstractArrow.Pickup.DISALLOWED;
            trident.shoot(direction.x, direction.y, direction.z, 2.5F, 1.0F);
            serverLevel.addFreshEntity(trident);
        });
    }

}
