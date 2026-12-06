package com.nopush.optimizer.gui.widget;

import com.nopush.optimizer.gui.RenderUtil;
import com.nopush.optimizer.gui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.function.Supplier;

/** Pill that shows the current value and cycles on click: ‹ Value ›. */
public final class CycleWidget extends NeonWidget {

    private final Supplier<Text> valueText;
    private final Runnable onCycle;
    private float flash;

    public CycleWidget(int x, int y, int width, Text label, Supplier<Text> valueText, Runnable onCycle) {
        super(x, y, width, 14, label);
        this.valueText = valueText;
        this.onCycle = onCycle;
    }

    @Override
    protected void draw(DrawContext ctx, int mouseX, int mouseY, float dt) {
        flash = Theme.approach(flash, 0f, 8f, dt);
        TextRenderer font = MinecraftClient.getInstance().textRenderer;
        int x = getX();
        int y = getY();

        int border = Theme.lerpColor(Math.max(hoverAnim, flash), Theme.BORDER, Theme.ACCENT);
        RenderUtil.roundRect(ctx, x, y, width, height, 4, border);
        RenderUtil.roundRect(ctx, x + 1, y + 1, width - 2, height - 2, 3, Theme.lerpColor(flash * 0.6f, Theme.PANEL_ROW, Theme.ACCENT_A));

        int arrowColor = Theme.lerpColor(hoverAnim, Theme.TEXT_DIM, Theme.TEXT);
        ctx.drawText(font, "‹", x + 4, y + 3, arrowColor, false);
        ctx.drawText(font, "›", x + width - 4 - font.getWidth("›"), y + 3, arrowColor, false);

        Text value = valueText.get();
        ctx.drawText(font, value, x + (width - font.getWidth(value)) / 2, y + 3, Theme.TEXT, false);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onCycle.run();
        flash = 1f;
    }

    @Override
    public Text getMessage() {
        return Text.empty().append(super.getMessage()).append(": ").append(valueText.get());
    }
}
