package com.pla.annoyinglib.event;
import com.pla.annoyinglib.compat.PlayerNpcFactions;
import com.pla.annoyinglib.compat.CreatureEvolution;
import net.minecraftforge.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.task.DelayedTask;
import com.pla.annoyinglib.util.VanillaWeaponAbilityUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;

public class SpecialAttackOnKeyPressedEvent {
    private static void playHookGunAnimation(Player player) {

    }

    private static void playPortalSummonAnimation(Player player) {

    }

    private static void playSinglePortalSummonAnimation(Player player) {

    }

    public static void playHookGunBindAnimationAfterHandRefresh(Player player) {
        new DelayedTask(2) {
            @Override
            public void run() {
                if (player.isRemoved() || player.level().isClientSide()) {
                    return;
                }

                playHookGunAnimation(player);
            }
        };
    }

    public static void playTransporterFragmentAnimation(Player player, Enum<?> useMode) {
        if (ModList.get().isLoaded("herobrine_vessels")) HerobrineVessels.playTransporterFragmentAnimation(player, useMode, SpecialAttackOnKeyPressedEvent::playPortalSummonAnimation, SpecialAttackOnKeyPressedEvent::playSinglePortalSummonAnimation);
    }

    private static boolean efmConditionToExecute(Entity entity) {

        return true;
    }

    public static void execute(LevelAccessor world, Entity entity, Vec3 crosshairTarget) {
        if (entity == null) return;

        if (!efmConditionToExecute(entity)) {
            return;
        }

        if (entity instanceof Player player
                && !player.level().isClientSide()
                && (ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.hookGunItem_tryBindFromSpecialAttack(player) : false)) {
            playHookGunBindAnimationAfterHandRefresh(player);
            return;
        }


        addEfmSpecialAttackCompat(entity);
        addVanillaSpecialAttack(entity);
    }

    private static void addVanillaSpecialAttack(Entity entity) {
        if (!(entity instanceof Player player) || player.level().isClientSide() || !VanillaWeaponAbilityUtil.abilitiesEnabled()) return;
        if ((ModList.get().isLoaded("creature_evolution") && CreatureEvolution.isBlueDemonTridentItem(player.getMainHandItem().getItem()))) {
            if (player.isShiftKeyDown()) if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.blueDemonTridentItem_activateVanillaThunderAttack(player);
            else if (ModList.get().isLoaded("creature_evolution")) CreatureEvolution.blueDemonTridentItem_activateVanillaElectricField(player);
            return;
        }
        if ((ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.earthAxeItem_activateVanillaSpecial(player) : false)) return;
        if ((ModList.get().isLoaded("player_npc_factions") ? PlayerNpcFactions.woopieTheSwordItem_activateVanillaSpecial(player) : false)) return;
        if (ModList.get().isLoaded("herobrine_vessels") && HerobrineVessels.activateSpecial(player)) return;
        if (ModList.get().isLoaded("player_npc_factions")) PlayerNpcFactions.legendarySwordItem_activateVanillaSpecial(player);
    }

    private static void addEfmSpecialAttackCompat(Entity entity) {
    }
}
