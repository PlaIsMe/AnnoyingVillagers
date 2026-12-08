package com.pla.annoyinglib.client.gui.journal;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

class JournalIconButton extends Button {
    private static final ResourceLocation EMBLEM = JournalFragment.texture("emblem");
    private static final ResourceLocation HELP = JournalFragment.texture("help");
    private final String symbol;
    private final boolean selected;

    JournalIconButton(int x, int y, int width, int height, Component title, String symbol, boolean selected, OnPress action) {
        super(x, y, width, height, title, action, DEFAULT_NARRATION);
        this.selected = selected;
        this.symbol = symbol;
        setTooltip(Tooltip.create(title));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY();
        boolean lit = selected || isHoveredOrFocused();
        g.fill(x, y, x + width, y + height, lit ? 0xff453b4c : 0xe51b1e29);
        g.renderOutline(x, y, width, height, lit ? 0xffe7c78b : 0xff626071);
        if (symbol.isEmpty()) {
            renderEmblem(g, x, y, width, height);
        } else if ("<".equals(symbol) || ">".equals(symbol)) {
            int direction = "<".equals(symbol) ? -1 : 1;
            int cx = x + width / 2, cy = y + height / 2;
            for (int row = -3; row <= 3; row++) {
                int tip = cx + direction * (2 - Math.abs(row));
                g.fill(tip - 1, cy + row, tip + 2, cy + row + 1, 0xfff8db9a);
            }
        } else if ("?".equals(symbol)) {
            int size = height - 4;
            RenderSystem.enableBlend();
            g.blit(HELP, x + (width - size) / 2, y + 2, size, size, 0, 0, 513, 513, 513, 513);
        } else {
            g.drawCenteredString(Minecraft.getInstance().font, symbol, x + width / 2, y + (height - 8) / 2, 0xfff8db9a);
        }
    }

    static void renderEmblem(GuiGraphics graphics, int x, int y, int width, int height) {
        int emblemWidth = Math.round(Math.min(width - 4, (height - 3) * 42 / 27) * 0.68f);
        int emblemHeight = emblemWidth * 27 / 42;
        RenderSystem.enableBlend();
        graphics.blit(EMBLEM, x + (width - emblemWidth) / 2, y + (height - emblemHeight) / 2,
                emblemWidth, emblemHeight, 3, 21, 42, 27, 48, 48);
    }
}
