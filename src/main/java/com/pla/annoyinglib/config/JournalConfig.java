package com.pla.annoyinglib.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class JournalConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_BUTTON;
    public static final ForgeConfigSpec.DoubleValue X;
    public static final ForgeConfigSpec.DoubleValue Y;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SHOW_BUTTON = builder.comment("Show the Annoying Villagers journal in the player inventory.")
                .define("showInventoryButton", true);
        X = builder.comment("Horizontal position from 0 (left) to 1 (right). -1 follows the inventory.")
                .defineInRange("inventoryButtonX", -1.0, -1.0, 1.0);
        Y = builder.comment("Vertical position from 0 (top) to 1 (bottom). -1 follows the inventory.")
                .defineInRange("inventoryButtonY", -1.0, -1.0, 1.0);
        SPEC = builder.build();
    }

    private JournalConfig() {}
}
