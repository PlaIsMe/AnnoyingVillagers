package com.pla.annoyingvillagers.event;

import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyingvillagers.AnnoyingVillagers;
import com.pla.annoyingvillagers.clazz.PersistentPlayerNpc;
import com.pla.annoyingvillagers.clazz.VillagerArmyEntity;
import com.pla.annoyingvillagers.entity.BlueDemonEntity;
import com.pla.annoyingvillagers.entity.JevEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnnoyingVillagers.MODID)
public final class VesselFactionTargets {
    private VesselFactionTargets() {}

    @SubscribeEvent
    public static void addTargets(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Mob mob)) return;
        if (!HerobrineVessels.isHerobrineMob(mob) && !HerobrineVessels.isHerobrineClone(mob)) return;
        if (mob.targetSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof FactionTargetGoal)) return;
        mob.targetSelector.addGoal(1, new FactionTargetGoal(mob));
    }

    private static final class FactionTargetGoal extends NearestAttackableTargetGoal<LivingEntity> {
        private FactionTargetGoal(Mob mob) {
            super(mob, LivingEntity.class, true, target -> target instanceof PersistentPlayerNpc
                    || target instanceof JevEntity || target instanceof BlueDemonEntity || target instanceof VillagerArmyEntity);
        }
    }
}
