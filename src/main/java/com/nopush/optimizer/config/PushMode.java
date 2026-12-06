package com.nopush.optimizer.config;

import net.minecraft.text.Text;

/** When the "push out of blocks" logic should be suppressed. */
public enum PushMode {
    /** Only right after your own ender pearl teleported you — until you leave the blocks. */
    PEARL_ONLY("pearl_only"),
    /** Never get pushed out of blocks. */
    ALWAYS("always");

    private final String key;

    PushMode(String key) {
        this.key = key;
    }

    public Text displayName() {
        return Text.translatable("gui.nopush.mode." + key);
    }

    public PushMode next() {
        PushMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }
}
