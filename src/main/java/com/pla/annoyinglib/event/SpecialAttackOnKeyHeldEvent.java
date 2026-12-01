package com.pla.annoyinglib.event;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraftforge.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class SpecialAttackOnKeyHeldEvent {
    private static boolean efmConditionToExecute(Entity entity) {
        return true;
    }

    private static void playPortalSummonAnimation() {
    }

    private static void playChestplateActivationAnimation() {
    }

    public static void execute(LevelAccessor world, Entity entity) {
        execute(world, entity, null);
    }

    public static void execute(LevelAccessor world, Entity entity, Vec3 crosshairTarget) {
        if (entity == null) return;
        if (!efmConditionToExecute(entity)) {
            return;
        }

        if (entity instanceof Player player && !player.level().isClientSide()) {
            if (ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.activateHeldSpecial(player, crosshairTarget, SpecialAttackOnKeyHeldEvent::playPortalSummonAnimation)) return;
            if ((ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonTridentItem_activateVanillaFestival(player) : false)) return;
            if (ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.activateNullHeldSpecial(player)) return;
        }

        if (entity instanceof Player player) {
            if ((ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonChestplateItem(player.getItemBySlot(EquipmentSlot.CHEST).getItem())) && (ModList.get().isLoaded("creature_evolution") ? CreatureEvolution.blueDemonChestplateItem_isBlueDemonChestplate(player.getItemBySlot(EquipmentSlot.CHEST)) : false)) {
                if (entity.level() instanceof ServerLevel) {
                playChestplateActivationAnimation();
                }
            }
        }
    }
}
