package com.pla.annoyinglib.client.gui.journal;

import com.pla.annoyinglib.AnnoyingLib;
import com.pla.annoyinglib.config.JournalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnnoyingLib.MODID, value = Dist.CLIENT)
public final class JournalInventoryButton extends JournalIconButton {
    private static final int SIZE = 22;
    private boolean pressed, moved;
    private double grabX, grabY, pressX, pressY;

    private JournalInventoryButton(Screen parent) {
        super(0, 0, SIZE, SIZE, FactionJournalScreen.label("title"), "", false,
                button -> Minecraft.getInstance().setScreen(new FactionJournalScreen(parent)));
        setTooltip(Tooltip.create(FactionJournalScreen.label("inventory_hint")));
    }

    @SubscribeEvent
    public static void add(ScreenEvent.Init.Post event) {
        if ((event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen)
                && JournalFragment.available() && JournalConfig.SHOW_BUTTON.get()) {
            JournalInventoryButton button = new JournalInventoryButton(event.getScreen());
            button.position((AbstractContainerScreen<?>) event.getScreen());
            event.addListener(button);
        }
    }

    private void position(AbstractContainerScreen<?> screen) {
        setX(coordinate(JournalConfig.X.get(), screen.getGuiLeft() + screen.getXSize() + 3, screen.width));
        setY(coordinate(JournalConfig.Y.get(), screen.getGuiTop() - SIZE - 3, screen.height));
    }

    private static int coordinate(double value, int anchor, int extent) {
        int limit = Math.max(0, extent - SIZE);
        return Mth.clamp(value < 0 ? anchor : (int) Math.round(value * limit), 0, limit);
    }

    private static JournalInventoryButton find(Screen screen) {
        if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
            for (var child : screen.children()) {
                if (child instanceof JournalInventoryButton button) return button;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Pre event) {
        JournalInventoryButton button = find(event.getScreen());
        if (button != null && !button.pressed) button.position((AbstractContainerScreen<?>) event.getScreen());
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // The normal container widget pass runs behind items and status effects.
    }

    @SubscribeEvent
    public static void foreground(ScreenEvent.Render.Post event) {
        JournalInventoryButton button = find(event.getScreen());
        if (button == null) return;
        button.drawAboveInventory(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
    }

    private void drawAboveInventory(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        graphics.pose().popPose();
    }

    // Inventory slots also handle drag/release. Consume the entire gesture when it starts on the button.
    @SubscribeEvent
    public static void press(ScreenEvent.MouseButtonPressed.Pre event) {
        JournalInventoryButton button = find(event.getScreen());
        if (button == null || event.getButton() != 0 || !button.isMouseOver(event.getMouseX(), event.getMouseY())) return;
        button.pressed = true;
        button.moved = false;
        button.pressX = event.getMouseX();
        button.pressY = event.getMouseY();
        button.grabX = button.pressX - button.getX();
        button.grabY = button.pressY - button.getY();
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void drag(ScreenEvent.MouseDragged.Pre event) {
        JournalInventoryButton button = find(event.getScreen());
        if (button == null || !button.pressed || event.getMouseButton() != 0) return;
        button.move(event.getScreen(), event.getMouseX(), event.getMouseY());
        event.setCanceled(true);
    }

    private void move(Screen screen, double x, double y) {
        moved |= Math.hypot(x - pressX, y - pressY) >= 3;
        if (moved) {
            setX(Mth.clamp((int) Math.round(x - grabX), 0, Math.max(0, screen.width - SIZE)));
            setY(Mth.clamp((int) Math.round(y - grabY), 0, Math.max(0, screen.height - SIZE)));
        }
    }

    @SubscribeEvent
    public static void release(ScreenEvent.MouseButtonReleased.Pre event) {
        JournalInventoryButton button = find(event.getScreen());
        if (button == null || !button.pressed || event.getButton() != 0) return;
        Screen screen = event.getScreen();
        button.move(screen, event.getMouseX(), event.getMouseY());
        button.pressed = false;
        event.setCanceled(true);
        if (button.moved) {
            JournalConfig.X.set((double) button.getX() / Math.max(1, screen.width - SIZE));
            JournalConfig.Y.set((double) button.getY() / Math.max(1, screen.height - SIZE));
            JournalConfig.SPEC.save();
        } else {
            button.playDownSound(Minecraft.getInstance().getSoundManager());
            button.onPress();
        }
    }
}
