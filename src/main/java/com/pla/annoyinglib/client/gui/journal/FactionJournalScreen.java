package com.pla.annoyinglib.client.gui.journal;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public final class FactionJournalScreen extends Screen {
    private static final String DOWNLOAD = "https://www.curseforge.com/minecraft/mc-mods/herobrine-vessels";
    private static final String SUPPORT = "https://ko-fi.com/pla_is_me";
    private static final int GOLD = 0xffedce96;
    private static final int TEXT = 0xffe1dce2;
    private final Screen parent;
    private final List<Entry> entries = new ArrayList<>();
    private boolean guide;
    private int left, right, bodyTop, footerTop;
    private long copiedUntil;
    private Entry pointed;

    public FactionJournalScreen(Screen parent) {
        super(label("title"));
        this.parent = parent;
    }

    static Component label(String key, Object... args) {
        return Component.translatable("gui.annoyinglib.journal." + key, args);
    }

    @Override
    protected void init() {
        entries.clear();
        pointed = null;
        left = Math.max(8, width / 32);
        right = width - left;
        bodyTop = 39;
        int footerBottom = height - 10;
        int textWidth = right - left - 24;
        int lines = 1;
        for (String key : List.of("vessels.info", "factions.hint", "guide.hint")) {
            lines = Math.max(lines, font.split(label(key), textWidth).size());
        }
        for (StagePreview stage : StagePreview.values()) {
            lines = Math.max(lines, font.split(stageDescription(stage), textWidth).size());
        }
        lines = Math.max(lines, font.split(label("download", DOWNLOAD), textWidth).size());
        lines = Math.max(lines, font.split(label("support", SUPPORT), textWidth).size());
        footerTop = footerBottom - (lines + 1) * (font.lineHeight + 1) - 8;

        addRenderableWidget(new JournalIconButton(width / 2 - 39, 5, 36, 23, label("factions"), "", !guide, b -> page(false)));
        addRenderableWidget(new JournalIconButton(width / 2 + 3, 5, 36, 23, label("guide"), "?", guide, b -> page(true)));
        addRenderableWidget(new JournalIconButton(right - 18, 7, 18, 18, Component.translatable("gui.done"), "×", false, b -> onClose()));
        if (guide) addStages();
        else addFragments();
    }

    private void page(boolean showGuide) {
        if (guide == showGuide) return;
        guide = showGuide;
        copiedUntil = 0;
        rebuildWidgets();
    }

    private void addFragments() {
        double scale = Math.min((right - left - 12) / 1536.0, (footerTop - bodyTop - 6) / 1024.0);
        int originX = (int) Math.round((width - 1536 * scale) / 2);
        int originY = (int) Math.round((bodyTop + footerTop - 1024 * scale) / 2);
        for (JournalFragment f : JournalFragment.values()) {
            int x = originX + (int) Math.round(f.x * scale);
            int y = originY + (int) Math.round(f.y * scale);
            int w = Math.max(1, (int) Math.round(f.width * scale));
            int h = Math.max(1, (int) Math.round(f.height * scale));
            boolean vessels = f == JournalFragment.VESSELS;
            Component name = vessels ? label("vessels") : Component.literal("???");
            Component info = vessels ? (f.installed() ? label("vessels.info") : label("download", DOWNLOAD)) : label("support", SUPPORT);
            Entry entry = new Entry(x, y, w, h, name, info, GOLD, b -> activate(f)) {
                @Override public boolean isMouseOver(double mx, double my) {
                    return f.contains((mx - getX()) / getWidth(), (my - getY()) / getHeight());
                }

                @Override protected boolean clicked(double mx, double my) {
                    return isMouseOver(mx, my);
                }

                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                    boolean lit = pointed == this;
                    int spread = lit ? Math.max(1, getHeight() / 35) : 0;
                    int lift = lit ? Math.max(1, getHeight() / 32) : 0;
                    if (pointed != null && !lit) g.setColor(.75f, .72f, .77f, 1);
                    image(g, f.artwork(), getX() - spread, getY() - spread - lift,
                            getWidth() + 2 * spread, getHeight() + 2 * spread);
                    g.setColor(1, 1, 1, 1);
                }
            };
            entries.add(addRenderableWidget(entry));
        }
    }

    private void activate(JournalFragment f) {
        if (f == JournalFragment.VESSELS && f.installed()) {
            minecraft.setScreen(new VesselsJournalScreen(this));
        } else {
            minecraft.keyboardHandler.setClipboard(f == JournalFragment.VESSELS ? DOWNLOAD : SUPPORT);
            copiedUntil = Util.getMillis() + 1800;
        }
    }

    private void addStages() {
        int gap = Math.max(4, (right - left) / 90);
        StagePreview[] stages = StagePreview.values();
        int areaWidth = right - left - 2 * gap;
        int availableHeight = Math.max(1, footerTop - bodyTop - 8);
        int h = Math.min(availableHeight, areaWidth / 3 + 18);
        int cardY = bodyTop + (availableHeight - h) / 2;
        footerTop = cardY + h + 8;
        for (int i = 0; i < stages.length; i++) {
            int x = left + i * gap + areaWidth * i / 3;
            int w = areaWidth * (i + 1) / 3 - areaWidth * i / 3;
            StagePreview stage = stages[i];
            Entry entry = new Entry(x, cardY, w, h, JournalProgression.label(stage.difficulty),
                    stageDescription(stage), stage.accent, b -> {}) {
                @Override protected void renderWidget(GuiGraphics g, int mx, int my, float tick) {
                    boolean lit = pointed == this;
                    int y = getY(), bottom = y + getHeight();
                    g.renderOutline(x, y, w, getHeight(), lit ? accent : 0x7853505c);
                    stage.render(g, x + 3, y + 18, w - 6, getHeight() - 39);
                    if (JournalProgression.isCurrent(stage.difficulty)) {
                        Component current = label("current");
                        int center = x + w / 2;
                        int halfWidth = Math.min((w - 2) / 2, (font.width(current) + 10) / 2);
                        g.fill(center - halfWidth, y + 3, center + halfWidth, y + 15, 0xff237746);
                        g.drawCenteredString(font, current, center, y + 5, 0xffffffff);
                    }
                    g.fill(x + 1, bottom - 18, x + w - 1, bottom - 17, accent);
                    g.drawCenteredString(font, getMessage(), x + w / 2, bottom - 13, lit ? accent : TEXT);
                }
            };
            entries.add(addRenderableWidget(entry));
        }
    }

    private static Component stageDescription(StagePreview stage) {
        return label(stage.difficulty.id() + ".info", JournalProgression.label(stage.difficulty));
    }

    private static void image(GuiGraphics g, ResourceLocation texture, int x, int y, int width, int height) {
        // Full normalized UVs also fit replacement screenshots at other resolutions.
        g.blit(texture, x, y, width, height, 0, 0, 1, 1, 1, 1);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        // render() draws the backdrop before the journal content.
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float tick) {
        renderTransparentBackground(g);
        pointed = null;
        for (Entry entry : entries) {
            if (entry.isMouseOver(mx, my)) {
                pointed = entry;
                break;
            }
        }
        if (pointed == null && minecraft.getLastInputType().isKeyboard() && getFocused() instanceof Entry entry) pointed = entry;
        RenderSystem.enableBlend();
        super.render(g, mx, my, tick);
        Component title = pointed == null ? label(guide ? "guide" : "factions") : pointed.getMessage();
        Component body = pointed == null ? label(guide ? "guide.hint" : "factions.hint") : pointed.description;
        if (Util.getMillis() < copiedUntil) title = label("copied");
        List<FormattedCharSequence> lines = font.split(body, right - left - 24);
        int textWidth = font.width(title);
        for (FormattedCharSequence line : lines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        int panelBottom = footerTop + (lines.size() + 1) * (font.lineHeight + 1) + 8;
        g.fill(left, footerTop, Math.min(right, left + textWidth + 18), panelBottom, 0xc016141e);
        g.fill(left, footerTop, left + 2, panelBottom, pointed == null ? GOLD : pointed.accent);
        int tx = left + 9, ty = footerTop + 4;
        g.drawString(font, title, tx, ty, GOLD);
        for (FormattedCharSequence line : lines) {
            ty += font.lineHeight + 1;
            g.drawString(font, line, tx, ty, TEXT, false);
        }
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return parent.isPauseScreen(); }

    private abstract static class Entry extends Button {
        final Component description;
        final int accent;

        Entry(int x, int y, int w, int h, Component name, Component description, int accent, OnPress press) {
            super(x, y, w, h, name, press, narration -> Component.empty().append(narration.get()).append(". ").append(description));
            this.description = description;
            this.accent = accent;
        }
    }
}
