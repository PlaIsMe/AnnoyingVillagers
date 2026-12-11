package com.pla.annoyinglib.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class JournalConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_BUTTON;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        SHOW_BUTTON = builder.comment("Show the Annoying Villagers journal in the pause menu. This retains the old setting name.")
                .define("showInventoryButton", true);
        SPEC = builder.build();
    }

    private JournalConfig() {}
}
