package com.nopush.optimizer.gui.widget;

import com.nopush.optimizer.gui.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

/** Base for the custom-drawn widgets: tracks frame time and a smooth hover value. */
public abstract class NeonWidget extends ClickableWidget {

    protected float hoverAnim;
    private long lastFrameNanos = -1L;

    protected NeonWidget(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Override
    protected final void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.nanoTime();
        float dt = lastFrameNanos < 0 ? 0f : Math.min((now - lastFrameNanos) / 1.0E9f, 0.1f);
        lastFrameNanos = now;

        hoverAnim = Theme.approach(hoverAnim, isSelected() ? 1f : 0f, 14f, dt);
        draw(ctx, mouseX, mouseY, dt);
    }

    protected abstract void draw(DrawContext ctx, int mouseX, int mouseY, float dt);

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
