package com.pla.annoyinglib.entity.goal;

import com.pla.annoyinglib.clazz.AVNpc;
import com.pla.annoyinglib.clazz.DangerousReaction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import java.util.EnumSet;
import java.util.function.BooleanSupplier;

public class KeepPositionGoal extends Goal {
    private static final double EATING_MOVE_SPEED = 1.0D;

    private final Mob mob;
    private int eatingRepathTicks;
    private BooleanSupplier combatEnabled;
    private double minimumRange, maximumRange, combatSpeed;

    public KeepPositionGoal(Mob mob) {
        this.mob = mob;
    }

    /** Optional ranged-combat mode; the existing dangerous-target/eating behavior is unchanged. */
    public KeepPositionGoal(PathfinderMob mob, BooleanSupplier enabled, double minimumRange,
                            double maximumRange, double speed) {
        this(mob);
        if (minimumRange <= 0 || maximumRange <= minimumRange || speed <= 0)
            throw new IllegalArgumentException("Invalid keep-position range or speed");
        this.combatEnabled = enabled;
        this.minimumRange = minimumRange;
        this.maximumRange = maximumRange;
        this.combatSpeed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean canKeepCombatPosition() {
        LivingEntity target = mob.getTarget();
        return combatEnabled.getAsBoolean() && target != null && target.isAlive() && !target.isRemoved();
    }

    @Override
    public boolean canUse() {
        if (combatEnabled != null) return canKeepCombatPosition();
        return DangerousReaction.hasDangerousTarget(this.mob) || this.isEatingInCombat();
    }

    @Override
    public boolean canContinueToUse() {
        if (combatEnabled != null) return canKeepCombatPosition();
        return DangerousReaction.hasDangerousTarget(this.mob) || this.isEatingInCombat();
    }

    @Override
    public void start() {
        this.eatingRepathTicks = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public void stop() {
        this.eatingRepathTicks = 0;
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target != null) this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (combatEnabled != null) {
            tickCombatPosition(target);
            return;
        }

        if (this.isEatingInCombat()) {
            this.tickEatingKeepPosition(target);
            return;
        }

        this.mob.getNavigation().stop();
    }

    private void tickCombatPosition(LivingEntity target) {
        if (target == null) return;
        double distance = mob.distanceToSqr(target);
        boolean visible = mob.getSensing().hasLineOfSight(target);
        if (distance >= minimumRange * minimumRange && distance <= maximumRange * maximumRange && visible) {
            mob.getNavigation().stop();
            eatingRepathTicks = 0;
            return;
        }
        if (eatingRepathTicks-- > 0) return;
        eatingRepathTicks = 10;
        if (distance < minimumRange * minimumRange) {
            Vec3 away = DefaultRandomPos.getPosAway((PathfinderMob) mob, 6, 3, target.position());
            if (away != null && target.distanceToSqr(away) > distance)
                mob.getNavigation().moveTo(away.x, away.y, away.z, combatSpeed);
        } else {
            // Close only to casting distance, including when the selected target moves away.
            mob.getNavigation().moveTo(target, combatSpeed);
        }
    }

    private boolean isEatingInCombat() {
        LivingEntity target = this.mob.getTarget();
        return this.mob instanceof AVNpc avNpc
                && avNpc.isHealing()
                && target != null
                && target.isAlive()
                && !target.isRemoved();
    }

    private void tickEatingKeepPosition(LivingEntity target) {
        if (!(this.mob instanceof AVNpc avNpc) || target == null) {
            this.mob.getNavigation().stop();
            return;
        }

        if (this.eatingRepathTicks > 0 && !this.mob.getNavigation().isDone()) {
            this.eatingRepathTicks--;
            return;
        }

        this.eatingRepathTicks = 8 + this.mob.getRandom().nextInt(8);
        Vec3 awayPos = DefaultRandomPos.getPosAway(avNpc, 6, 3, target.position());
        if (awayPos != null) this.mob.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, EATING_MOVE_SPEED);
    }
}
