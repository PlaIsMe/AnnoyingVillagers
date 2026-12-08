package com.pla.annoyinglib.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class JournalConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue SHOW_BUTTON;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        SHOW_BUTTON = builder.comment("Show the Annoying Villagers journal in the pause menu. This retains the old setting name.")
                .define("showInventoryButton", true);
        SPEC = builder.build();
    }

    private JournalConfig() {}
}
