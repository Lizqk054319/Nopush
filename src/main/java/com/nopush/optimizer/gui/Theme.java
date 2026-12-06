package com.nopush.optimizer.gui;

/** Colors (ARGB) and tiny drawing math shared by the screen, widgets and HUD. */
public final class Theme {

    public static final int PANEL = 0xF2111319;
    public static final int PANEL_ROW = 0xFF161922;
    public static final int PANEL_ROW_ALT = 0xFF13161E;
    public static final int ROW_HOVER = 0xFF1D2130;
    public static final int BORDER = 0xFF2A2F3D;
    public static final int SHADOW = 0x66000000;

    /** Ender pearl purple → teal gradient. */
    public static final int ACCENT_A = 0xFF8B5CF6;
    public static final int ACCENT_B = 0xFF14B8A6;
    public static final int ACCENT = 0xFFA78BFA;

    public static final int ON = 0xFF22C55E;
    public static final int OFF = 0xFF3A3F4E;
    public static final int DANGER = 0xFFEF4444;

    public static final int TEXT = 0xFFF5F7FA;
    public static final int TEXT_DIM = 0xFF8A93A6;
    public static final int KNOB = 0xFFFFFFFF;

    private Theme() {
    }

    public static int lerpColor(float t, int from, int to) {
        t = Math.clamp(t, 0f, 1f);
        int a = lerp(t, from >>> 24, to >>> 24);
        int r = lerp(t, (from >> 16) & 0xFF, (to >> 16) & 0xFF);
        int g = lerp(t, (from >> 8) & 0xFF, (to >> 8) & 0xFF);
        int b = lerp(t, from & 0xFF, to & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, float alpha) {
        int a = Math.round(Math.clamp(alpha, 0f, 1f) * (color >>> 24));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    /** Frame-rate independent exponential approach. */
    public static float approach(float current, float target, float speed, float deltaSeconds) {
        return current + (target - current) * (1f - (float) Math.exp(-speed * deltaSeconds));
    }

    private static int lerp(float t, int a, int b) {
        return Math.round(a + (b - a) * t);
    }
}
