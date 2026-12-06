package com.nopush.optimizer.gui.widget;

import com.nopush.optimizer.gui.RenderUtil;
import com.nopush.optimizer.gui.Theme;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

/** iOS-style animated switch. */
public final class ToggleSwitchWidget extends NeonWidget {

    public static final int WIDTH = 30;
    public static final int HEIGHT = 14;

    private final BooleanSupplier getter;
    private final BooleanConsumer setter;
    private float knob;

    public ToggleSwitchWidget(int x, int y, Text label, BooleanSupplier getter, BooleanConsumer setter) {
        super(x, y, WIDTH, HEIGHT, label);
        this.getter = getter;
        this.setter = setter;
        this.knob = getter.getAsBoolean() ? 1f : 0f;
    }

    @Override
    protected void draw(DrawContext ctx, int mouseX, int mouseY, float dt) {
        boolean on = getter.getAsBoolean();
        knob = Theme.approach(knob, on ? 1f : 0f, 18f, dt);

        int x = getX();
        int y = getY();
        int track = Theme.lerpColor(knob, Theme.OFF, Theme.ON);

        if (hoverAnim > 0.01f) {
            RenderUtil.roundRect(ctx, x - 1, y - 1, width + 2, height + 2, 7, Theme.withAlpha(Theme.ACCENT, 0.45f * hoverAnim));
        }
        RenderUtil.roundRect(ctx, x, y, width, height, 6, track);

        int knobSize = height - 4;
        int knobX = x + 2 + Math.round(knob * (width - knobSize - 4));
        RenderUtil.roundRect(ctx, knobX, y + 2, knobSize, knobSize, 4, Theme.KNOB);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        setter.accept(!getter.getAsBoolean());
    }

    @Override
    public Text getMessage() {
        return Text.empty().append(super.getMessage()).append(": ")
                .append(getter.getAsBoolean() ? ScreenTexts.ON : ScreenTexts.OFF);
    }
}
