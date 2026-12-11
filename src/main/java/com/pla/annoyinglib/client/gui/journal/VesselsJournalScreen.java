package com.pla.annoyinglib.client.gui.journal;

import com.pla.annoyinglib.clazz.Difficulty;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.glfw.GLFW;

import java.util.List;

final class VesselsJournalScreen extends Screen {
    private record Slide(ResourceLocation image, Component caption) {
        Slide(String key, Object... args) {
            this(JournalFragment.texture("vessels/" + key), FactionJournalScreen.label("vessels." + key, args));
        }
    }

    private static final List<Slide> SLIDES = List.of(new Slide("watcher"),
            new Slide("clone", JournalProgression.label(Difficulty.MEDIUM)), new Slide("ritual"),
            new Slide("invasion", JournalProgression.label(Difficulty.HARD)), new Slide("challenge"), new Slide("realm"));
    private static final int GOLD = 0xffedce96;
    private final Screen journal;
    private int current, left, top, imageWidth, imageHeight, captionHeight;

    VesselsJournalScreen(Screen journal) {
        super(FactionJournalScreen.label("vessels"));
        this.journal = journal;
    }

    @Override
    protected void init() {
        // Reserve the longest translated caption so the arrows stay put as pages turn.
        int maxWidth = Math.max(32, width - 72);
        int maxHeight = Math.max(20, height - 62);
        imageHeight = Math.min(maxWidth * 9 / 16, maxHeight);
        do {
            imageWidth = imageHeight * 16 / 9;
            int lines = 1;
            for (Slide slide : SLIDES) {
                lines = Math.max(lines, font.split(slide.caption(), Math.max(1, imageWidth - 12)).size());
            }
            captionHeight = 10 + lines * (font.lineHeight + 1);
            if (imageHeight + captionHeight <= maxHeight || imageHeight <= 1) break;
            imageHeight = Math.max(1, maxHeight - captionHeight);
        } while (true);
        left = (width - imageWidth) / 2;
        top = Math.max(30, (height - imageHeight - captionHeight - 16) / 2);
        addRenderableWidget(new JournalIconButton(8, 6, 22, 20, Component.translatable("gui.back"), "‹", false, b -> onClose()));
        int arrowY = top + (imageHeight - 22) / 2;
        addRenderableWidget(new JournalIconButton(left - 28, arrowY, 22, 22,
                FactionJournalScreen.label("vessels.previous"), "<", false, b -> select(current - 1)));
        addRenderableWidget(new JournalIconButton(left + imageWidth + 6, arrowY, 22, 22,
                FactionJournalScreen.label("vessels.next"), ">", false, b -> select(current + 1)));
        int markersY = top + imageHeight + captionHeight + 2;
        for (int i = 0; i < SLIDES.size(); i++) {
            int index = i;
            int x = (width - SLIDES.size() * 14) / 2 + i * 14;
            addRenderableWidget(new Button(x, markersY, 14, 14, position(index), b -> select(index), narration -> narration.get()) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                    int cx = getX() + 7, cy = getY() + 7;
                    g.fill(cx - 4, cy - 4, cx + 4, cy + 4, 0xe51b1e29);
                    g.renderOutline(cx - 4, cy - 4, 8, 8, isHoveredOrFocused() || index == current ? GOLD : 0xff85818b);
                    if (index == current) g.fill(cx - 2, cy - 2, cx + 2, cy + 2, GOLD);
                }
            });
        }
    }

    private static Component position(int index) {
        return FactionJournalScreen.label("vessels.position", index + 1, SLIDES.size());
    }

    private void select(int index) {
        current = Math.floorMod(index, SLIDES.size());
        minecraft.getNarrator().sayNow(getNarrationMessage());
    }

    @Override
    public Component getNarrationMessage() {
        return Component.empty().append(title).append(". ").append(position(current)).append(". ").append(SLIDES.get(current).caption());
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_RIGHT) {
            select(current + (key == GLFW.GLFW_KEY_LEFT ? -1 : 1));
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        // render() draws the backdrop before the slide and caption.
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float tick) {
        renderTransparentBackground(g);
        g.drawCenteredString(font, title, width / 2, 12, 0xffedce96);
        Slide slide = SLIDES.get(current);
        g.blit(slide.image(), left, top, imageWidth, imageHeight, 0, 0, 1280, 720, 1280, 720);
        int captionY = top + imageHeight;
        g.fill(left, captionY, left + imageWidth, captionY + captionHeight, 0xd819161e);
        g.renderOutline(left - 1, top - 1, imageWidth + 2, imageHeight + captionHeight + 2, 0xff726454);
        List<FormattedCharSequence> lines = font.split(slide.caption(), Math.max(1, imageWidth - 12));
        int y = captionY + (captionHeight - lines.size() * (font.lineHeight + 1)) / 2 + 1;
        for (FormattedCharSequence line : lines) {
            g.drawString(font, line, (width - font.width(line)) / 2, y, 0xfff0e5d0);
            y += font.lineHeight + 1;
        }
        super.render(g, mx, my, tick);
    }

    @Override public void onClose() { minecraft.setScreen(journal); }
    @Override public boolean isPauseScreen() { return journal.isPauseScreen(); }
}
