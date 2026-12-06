package com.nopush.optimizer.gui.widget;

import com.nopush.optimizer.gui.RenderUtil;
import com.nopush.optimizer.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntSupplier;

/** Integer slider with a value bubble. Drag, click, or use ←/→ when focused. */
public final class NeonSliderWidget extends NeonWidget {

    private static final int VALUE_W = 34;

    private final int min;
    private final int max;
    private final IntSupplier getter;
    private final IntConsumer setter;
    private final IntFunction<Text> formatter;
    private float shown;

    public NeonSliderWidget(int x, int y, int width, Text label, int min, int max,
                            IntSupplier getter, IntConsumer setter, IntFunction<Text> formatter) {
        super(x, y, width, 14, label);
        this.min = min;
        this.max = max;
        this.getter = getter;
        this.setter = setter;
        this.formatter = formatter;
        this.shown = progressOf(getter.getAsInt());
    }

    @Override
    protected void draw(DrawContext ctx, int mouseX, int mouseY, float dt) {
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        shown = Theme.approach(shown, progressOf(getter.getAsInt()), 20f, dt);

        int trackX = getX();
        int trackW = width - VALUE_W - 4;
        int trackY = getY() + height / 2 - 2;

        RenderUtil.roundRect(ctx, trackX, trackY, trackW, 4, 2, Theme.OFF);
        int filled = Math.round(shown * trackW);
        if (filled > 0) {
            RenderUtil.horizontalGradient(ctx, trackX, trackY, filled, 4, Theme.ACCENT_A, Theme.ACCENT_B);
        }

        int knobX = trackX + filled - 4;
        if (hoverAnim > 0.01f) {
            RenderUtil.roundRect(ctx, knobX - 2, getY() - 1, 12, 16, 4, Theme.withAlpha(Theme.ACCENT, 0.4f * hoverAnim));
        }
        RenderUtil.roundRect(ctx, knobX, getY() + 1, 8, 12, 3, Theme.KNOB);

        int boxX = getX() + width - VALUE_W;
        RenderUtil.roundRect(ctx, boxX, getY(), VALUE_W, height, 4, Theme.BORDER);
        RenderUtil.roundRect(ctx, boxX + 1, getY() + 1, VALUE_W - 2, height - 2, 3, Theme.PANEL_ROW);
        Text value = formatter.apply(getter.getAsInt());
        ctx.drawText(font, value, boxX + (VALUE_W - font.getWidth(value)) / 2, getY() + 3, Theme.TEXT, false);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        setFromMouse(mouseX);
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        setFromMouse(mouseX);
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        // only play on release, like vanilla sliders
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        super.playDownSound(MinecraftClient.getInstance().getSoundManager());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_RIGHT) {
            int step = keyCode == GLFW.GLFW_KEY_LEFT ? -1 : 1;
            setter.accept(MathHelper.clamp(getter.getAsInt() + step, min, max));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public Text getMessage() {
        return Text.empty().append(super.getMessage()).append(": ").append(formatter.apply(getter.getAsInt()));
    }

    private void setFromMouse(double mouseX) {
        int trackW = width - VALUE_W - 4;
        double t = MathHelper.clamp((mouseX - getX()) / trackW, 0.0, 1.0);
        setter.accept(min + (int) Math.round(t * (max - min)));
    }

    private float progressOf(int value) {
        return max == min ? 0f : (float) (value - min) / (max - min);
    }
}
