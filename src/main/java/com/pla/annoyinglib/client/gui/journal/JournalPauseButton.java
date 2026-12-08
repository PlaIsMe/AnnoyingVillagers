package com.pla.annoyinglib.client.gui.journal;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.config.JournalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class JournalPauseButton extends Button {
    private static final int SIZE = 20;
    private static final int GAP = 4;

    private JournalPauseButton(PauseScreen parent, int x, int y) {
        super(x, y, SIZE, SIZE, FactionJournalScreen.label("title"),
                button -> Minecraft.getInstance().setScreen(new FactionJournalScreen(parent)), DEFAULT_NARRATION);
        setTooltip(Tooltip.create(getMessage()));
    }

    @Override
    public void renderString(GuiGraphics graphics, Font font, int color) {
        JournalIconButton.renderEmblem(graphics, getX(), getY(), getWidth(), getHeight());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void add(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof PauseScreen screen)
                || !JournalFragment.available() || !JournalConfig.SHOW_BUTTON.get()) return;

        Button reportBugs = null;
        Button returnToGame = null;
        for (var child : screen.children()) {
            if (child instanceof Button button && button.visible
                    && button.getMessage().getContents() instanceof TranslatableContents label) {
                switch (label.getKey()) {
                    case "menu.reportBugs" -> reportBugs = button;
                    case "menu.returnToGame" -> returnToGame = button;
                }
            }
        }

        // The unfocused-game overlay uses PauseScreen too, but has no menu buttons.
        Button anchor = reportBugs != null ? reportBugs : returnToGame;
        if (anchor == null) return;

        int y = anchor.getY() + (anchor.getHeight() - SIZE) / 2;
        int right = anchor.getX() + anchor.getWidth() + GAP;
        if (fits(screen, right, y)) {
            event.addListener(new JournalPauseButton(screen, right, y));
        } else {
            int corner = screen.width - SIZE - GAP;
            if (fits(screen, corner, GAP)) {
                event.addListener(new JournalPauseButton(screen, corner, GAP));
            }
        }
    }

    private static boolean fits(PauseScreen screen, int x, int y) {
        if (x < 0 || y < 0 || x + SIZE > screen.width || y + SIZE > screen.height) return false;
        for (var child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.visible
                    && x < widget.getX() + widget.getWidth() && x + SIZE > widget.getX()
                    && y < widget.getY() + widget.getHeight() && y + SIZE > widget.getY()) {
                return false;
            }
        }
        return true;
    }
}
