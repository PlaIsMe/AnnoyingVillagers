package com.pla.annoyinglib.event;

import net.neoforged.neoforge.client.event.ClientTickEvent;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.client.compat.PunchyClientCompat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;

@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class PunchyAbilityAnimationEvent {
    private PunchyAbilityAnimationEvent() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(ClientTickEvent.Post event) {
        // Follow Punchy's input processing so generic use/attack poses do not replace the ability.
        if (ModList.get().isLoaded("punchy")) PunchyClientCompat.flushAbility();
    }
}
