package com.nopush.optimizer.gui;

import net.minecraft.client.gui.DrawContext;

/** Pixel-art friendly helpers: rounded rects, horizontal gradients, pills. */
public final class RenderUtil {

    private RenderUtil() {
    }

    /** Filled rectangle with cut corners (radius 0-4 px looks right at GUI scale). */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        radius = Math.min(radius, Math.min(w, h) / 2);
        if (radius <= 0) {
            ctx.fill(x, y, x + w, y + h, color);
            return;
        }
        ctx.fill(x, y + radius, x + w, y + h - radius, color);
        for (int i = 0; i < radius; i++) {
            int inset = cornerInset(radius, i);
            ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
    }

    /** 1px outline following the same rounded shape. */
    public static void roundOutline(DrawContext ctx, int x, int y, int w, int h, int radius, int color) {
        radius = Math.min(radius, Math.min(w, h) / 2);
        ctx.fill(x + radius, y, x + w - radius, y + 1, color);
        ctx.fill(x + radius, y + h - 1, x + w - radius, y + h, color);
        ctx.fill(x, y + radius, x + 1, y + h - radius, color);
        ctx.fill(x + w - 1, y + radius, x + w, y + h - radius, color);
        for (int i = 0; i < radius; i++) {
            int inset = cornerInset(radius, i);
            ctx.fill(x + inset, y + i, x + inset + 1, y + i + 1, color);
            ctx.fill(x + w - inset - 1, y + i, x + w - inset, y + i + 1, color);
            ctx.fill(x + inset, y + h - 1 - i, x + inset + 1, y + h - i, color);
            ctx.fill(x + w - inset - 1, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
    }

    /** Left-to-right gradient, drawn in 2px strips (cheap and smooth enough). */
    public static void horizontalGradient(DrawContext ctx, int x, int y, int w, int h, int left, int right) {
        for (int i = 0; i < w; i += 2) {
            int color = Theme.lerpColor(w <= 1 ? 0f : (float) i / (w - 1), left, right);
            ctx.fill(x + i, y, Math.min(x + i + 2, x + w), y + h, color);
        }
    }

    private static int cornerInset(int radius, int row) {
        double dy = radius - row - 0.5;
        return (int) Math.round(radius - Math.sqrt(Math.max(0, radius * radius - dy * dy)));
    }
}
