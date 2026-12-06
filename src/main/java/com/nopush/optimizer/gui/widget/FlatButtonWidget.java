package com.nopush.optimizer.gui.widget;

import com.nopush.optimizer.gui.RenderUtil;
import com.nopush.optimizer.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Flat button; {@code primary} ones get the accent gradient. */
public final class FlatButtonWidget extends NeonWidget {

    private final Runnable action;
    private final boolean primary;

    public FlatButtonWidget(int x, int y, int width, int height, Text label, boolean primary, Runnable action) {
        super(x, y, width, height, label);
        this.action = action;
        this.primary = primary;
    }

    @Override
    protected void draw(DrawContext ctx, int mouseX, int mouseY, float dt) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int x = getX();
        int y = getY();

        if (primary) {
            RenderUtil.horizontalGradient(ctx, x, y, width, height,
                    Theme.lerpColor(hoverAnim * 0.35f, Theme.ACCENT_A, Theme.KNOB),
                    Theme.lerpColor(hoverAnim * 0.35f, Theme.ACCENT_B, Theme.KNOB));
        } else {
            RenderUtil.roundRect(ctx, x, y, width, height, 4, Theme.lerpColor(hoverAnim, Theme.BORDER, Theme.ACCENT));
            RenderUtil.roundRect(ctx, x + 1, y + 1, width - 2, height - 2, 3, Theme.lerpColor(hoverAnim * 0.25f, Theme.PANEL_ROW, Theme.ACCENT_A));
        }

        Text label = getMessage();
        ctx.drawText(font, label, x + (width - font.getWidth(label)) / 2, y + (height - 8) / 2, Theme.TEXT, primary);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        action.run();
    }
}
