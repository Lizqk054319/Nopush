package com.nopush.optimizer.gui;

import com.nopush.optimizer.NoPushOptimizer;
import com.nopush.optimizer.config.ConfigManager;
import com.nopush.optimizer.config.NoPushConfig;
import com.nopush.optimizer.feature.PhaseController;
import com.nopush.optimizer.gui.widget.CycleWidget;
import com.nopush.optimizer.gui.widget.FlatButtonWidget;
import com.nopush.optimizer.gui.widget.NeonSliderWidget;
import com.nopush.optimizer.gui.widget.ToggleSwitchWidget;
import com.nopush.optimizer.input.KeyBindings;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The NoPush Optimizer settings panel (default key: Right Shift, rebindable in Controls). */
public final class NoPushScreen extends Screen {

    private static final int PANEL_W = 340;
    private static final int HEADER_H = 40;
    private static final int ROW_H = 25;
    private static final int FOOTER_H = 34;
    private static final int PAD = 12;
    private static final int CONTROL_W = 118;
    private static final long OPEN_ANIM_MS = 350L;

    @Nullable
    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();

    private int panelX;
    private int panelY;
    private int panelH;
    private long openedAt;

    public NoPushScreen(@Nullable Screen parent) {
        super(Text.translatable("gui.nopush.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rows.clear();
        openedAt = Util.getMeasuringTimeMs();

        NoPushConfig cfg = ConfigManager.get();
        panelH = HEADER_H + ROW_H * 7 + FOOTER_H;
        panelX = (width - PANEL_W) / 2;
        panelY = Math.max(4, (height - panelH) / 2);

        addToggle("enabled", () -> cfg.enabled, v -> cfg.enabled = v);
        addRow("mode", new CycleWidget(0, 0, CONTROL_W, Text.translatable("gui.nopush.mode"),
                () -> cfg.blockMode.displayName(), () -> cfg.blockMode = cfg.blockMode.next()));
        addRow("phase_time", new NeonSliderWidget(0, 0, CONTROL_W, Text.translatable("gui.nopush.phase_time"),
                0, NoPushConfig.MAX_PHASE_SECONDS, () -> cfg.phaseSeconds, v -> cfg.phaseSeconds = v,
                v -> v == 0 ? Text.literal("∞") : Text.literal(v + "s")));
        addToggle("entity_push", () -> cfg.noEntityPush, v -> cfg.noEntityPush = v);
        addToggle("fluid_push", () -> cfg.noFluidPush, v -> cfg.noFluidPush = v);
        addToggle("hud", () -> cfg.hudEnabled, v -> cfg.hudEnabled = v);
        addToggle("notifications", () -> cfg.notifications, v -> cfg.notifications = v);

        int footerY = panelY + panelH - FOOTER_H + 8;
        int buttonW = (PANEL_W - PAD * 2 - 8) / 2;
        addDrawableChild(new FlatButtonWidget(panelX + PAD, footerY, buttonW, 18,
                Text.translatable("gui.nopush.keybinds"), false,
                () -> client.setScreen(new KeybindsScreen(this, client.options))));
        addDrawableChild(new FlatButtonWidget(panelX + PAD + buttonW + 8, footerY, buttonW, 18,
                Text.translatable("gui.done"), true, this::close));
    }

    private void addToggle(String key, java.util.function.BooleanSupplier getter, it.unimi.dsi.fastutil.booleans.BooleanConsumer setter) {
        addRow(key, new ToggleSwitchWidget(0, 0, Text.translatable("gui.nopush." + key), getter, setter));
    }

    private void addRow(String key, ClickableWidget control) {
        int rowY = panelY + HEADER_H + rows.size() * ROW_H;
        control.setPosition(panelX + PANEL_W - PAD - control.getWidth(), rowY + (ROW_H - control.getHeight()) / 2);
        rows.add(new Row(Text.translatable("gui.nopush." + key), Text.translatable("gui.nopush." + key + ".desc"), rowY));
        addDrawableChild(control);
    }

    // ------------------------------------------------------------------ rendering

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.renderBackground(ctx, mouseX, mouseY, delta);
        drawPanel(ctx, mouseX, mouseY);
    }

    private void drawPanel(DrawContext ctx, int mouseX, int mouseY) {
        long now = Util.getMeasuringTimeMs();
        float open = easeOutCubic(Math.min(1f, (now - openedAt) / (float) OPEN_ANIM_MS));

        // shadow + body
        RenderUtil.roundRect(ctx, panelX + 3, panelY + 4, PANEL_W, panelH, 6, Theme.SHADOW);
        RenderUtil.roundRect(ctx, panelX, panelY, PANEL_W, panelH, 6, Theme.PANEL);
        RenderUtil.roundOutline(ctx, panelX, panelY, PANEL_W, panelH, 6, Theme.BORDER);

        // accent line grows from the center on open, with a light sweeping over it
        int lineW = Math.round((PANEL_W - 12) * open);
        int lineX = panelX + (PANEL_W - lineW) / 2;
        RenderUtil.horizontalGradient(ctx, lineX, panelY + 1, lineW, 2, Theme.ACCENT_A, Theme.ACCENT_B);
        float sweep = (now % 2400L) / 2400f;
        int sweepX = panelX + 6 + Math.round(sweep * (PANEL_W - 40));
        ctx.fill(sweepX, panelY + 1, sweepX + 28, panelY + 3, 0x55FFFFFF);

        drawHeader(ctx, now);

        // rows
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int x0 = panelX + 6;
            int x1 = panelX + PANEL_W - 6;
            boolean hovered = mouseX >= x0 && mouseX < x1 && mouseY >= row.y && mouseY < row.y + ROW_H;
            int bg = hovered ? Theme.ROW_HOVER : (i % 2 == 0 ? Theme.PANEL_ROW : Theme.PANEL_ROW_ALT);
            ctx.fill(x0, row.y, x1, row.y + ROW_H - 1, bg);
            if (hovered) {
                RenderUtil.horizontalGradient(ctx, x0, row.y, 2, ROW_H - 1, Theme.ACCENT_A, Theme.ACCENT_B);
            }
            ctx.drawText(textRenderer, row.label, panelX + PAD, row.y + 4, Theme.TEXT, false);
            ctx.drawText(textRenderer, row.description, panelX + PAD, row.y + 14, Theme.TEXT_DIM, false);
        }

        // footer separator
        int sepY = panelY + panelH - FOOTER_H + 2;
        ctx.fill(panelX + 6, sepY, panelX + PANEL_W - 6, sepY + 1, Theme.BORDER);
    }

    private void drawHeader(DrawContext ctx, long now) {
        int titleX = panelX + PAD;
        int titleY = panelY + 9;

        ctx.getMatrices().push();
        ctx.getMatrices().translate(titleX, titleY, 0f);
        ctx.getMatrices().scale(1.5f, 1.5f, 1f);
        ctx.drawText(textRenderer, Text.literal("NoPush"), 0, 0, Theme.TEXT, true);
        ctx.drawText(textRenderer, Text.literal(" Optimizer"), textRenderer.getWidth("NoPush"), 0, Theme.ACCENT, true);
        ctx.getMatrices().pop();

        Text sub = Text.translatable("gui.nopush.subtitle", KeyBindings.openGui.getBoundKeyLocalizedText(), NoPushOptimizer.version());
        ctx.drawText(textRenderer, sub, titleX, titleY + 17, Theme.TEXT_DIM, false);

        // status pill
        NoPushConfig cfg = ConfigManager.get();
        PhaseController phase = PhaseController.get();
        Text status;
        int color;
        if (!cfg.enabled) {
            status = Text.translatable("gui.nopush.status.off");
            color = Theme.DANGER;
        } else if (phase.isPhasing()) {
            status = Text.translatable("gui.nopush.status.phase");
            float pulse = 0.5f + 0.5f * (float) Math.sin(now / 160.0);
            color = Theme.lerpColor(pulse, Theme.ACCENT_A, Theme.ACCENT_B);
        } else {
            status = Text.translatable("gui.nopush.status.on");
            color = Theme.ON;
        }
        int pillW = textRenderer.getWidth(status) + 14;
        int pillX = panelX + PANEL_W - PAD - pillW;
        int pillY = panelY + 12;
        RenderUtil.roundRect(ctx, pillX, pillY, pillW, 14, 7, Theme.withAlpha(color, 0.22f));
        RenderUtil.roundOutline(ctx, pillX, pillY, pillW, 14, 7, color);
        ctx.fill(pillX + 5, pillY + 6, pillX + 7, pillY + 8, color);
        ctx.drawText(textRenderer, status, pillX + 10, pillY + 3, Theme.TEXT, false);
    }

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        ConfigManager.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static float easeOutCubic(float t) {
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    private record Row(Text label, Text description, int y) {
    }
}
