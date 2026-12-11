package com.pla.annoyinglib.client.animation;

import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.fml.ModList;
import com.pla.annoyinglib.compat.HerobrineVessels;
import com.pla.annoyinglib.AnnoyingLib;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.bus.api.SubscribeEvent;

/** Prevents entity-id reuse from inheriting one-shot state after leaving a world. */
@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class RigClientAnimationEvents {
    private RigClientAnimationEvents() {}

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            RigClientAnimationState.clear();
            SpecialClientAnimationState.clear();
            if (ModList.get().isLoaded("herobrine_vessels")) {
                HerobrineVessels.Client.clearArmorAnimations();
            }
        }
    }
}
