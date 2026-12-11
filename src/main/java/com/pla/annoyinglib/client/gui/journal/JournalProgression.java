package com.pla.annoyinglib.client.gui.journal;

import net.neoforged.fml.common.EventBusSubscriber;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.clazz.Difficulty;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.bus.api.SubscribeEvent;

@EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class JournalProgression {
    private static Difficulty current;

    private JournalProgression() {}

    public static void update(Difficulty difficulty) {
        current = difficulty;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        current = null;
    }

    static boolean isCurrent(Difficulty difficulty) {
        return current == difficulty;
    }

    static Component label(Difficulty difficulty) {
        ChatFormatting color = switch (difficulty) {
            case EASY -> ChatFormatting.GREEN;
            case MEDIUM -> ChatFormatting.YELLOW;
            case HARD -> ChatFormatting.RED;
        };
        return FactionJournalScreen.label(difficulty.id()).copy().withStyle(color);
    }
}
