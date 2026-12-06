package com.nopush.optimizer.hud;

import com.nopush.optimizer.NoPushOptimizer;
import com.nopush.optimizer.config.ConfigManager;
import com.nopush.optimizer.config.NoPushConfig;
import com.nopush.optimizer.config.PushMode;
import com.nopush.optimizer.feature.PhaseController;
import com.nopush.optimizer.gui.RenderUtil;
import com.nopush.optimizer.gui.Theme;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

/** Compact status card: module state, mode, active pearl phase and pearl cooldown. */
public final class NoPushHud {

    private static final Identifier LAYER_ID = Identifier.of(NoPushOptimizer.MOD_ID, "status");
    private static final ItemStack PEARL = new ItemStack(Items.ENDER_PEARL);
    private static final int X = 4;
    private static final int Y = 4;
    private static final int W = 104;

    private NoPushHud() {
    }

    public static void register() {
        HudLayerRegistrationCallback.EVENT.register(drawer ->
                drawer.addLayer(IdentifiedLayer.of(LAYER_ID, NoPushHud::render)));
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        NoPushConfig cfg = ConfigManager.get();
        if (player == null || !cfg.hudEnabled || client.options.hudHidden
                || client.getDebugHud().shouldShowDebugHud()) {
            return;
        }

        TextRenderer font = client.textRenderer;
        PhaseController phase = PhaseController.get();
        long now = Util.getMeasuringTimeMs();

        float cooldown = player.getItemCooldownManager().getCooldownProgress(PEARL, 0f);
        boolean showPhase = cfg.enabled && phase.isPhasing();
        boolean showCooldown = cooldown > 0f;

        int h = 24 + (showPhase ? 12 : 0) + (showCooldown ? 10 : 0);
        RenderUtil.roundRect(ctx, X, Y, W, h, 4, 0xB0101218);
        RenderUtil.horizontalGradient(ctx, X + 3, Y, W - 6, 1, Theme.ACCENT_A, Theme.ACCENT_B);

        // line 1: name + status dot
        ctx.drawText(font, Text.literal("NoPush"), X + 5, Y + 4, Theme.TEXT, true);
        int dot = cfg.enabled ? Theme.ON : Theme.DANGER;
        ctx.fill(X + W - 9, Y + 6, X + W - 5, Y + 10, dot);

        // line 2: mode
        Text mode = cfg.enabled
                ? cfg.blockMode.displayName()
                : Text.translatable("gui.nopush.status.off");
        ctx.drawText(font, mode, X + 5, Y + 14, cfg.enabled && cfg.blockMode == PushMode.ALWAYS ? Theme.ACCENT : Theme.TEXT_DIM, false);

        int y = Y + 25;
        if (showPhase) {
            float pulse = 0.5f + 0.5f * (float) Math.sin(now / 140.0);
            int color = Theme.lerpColor(pulse, Theme.ACCENT_A, Theme.ACCENT_B);
            ctx.drawText(font, Text.translatable("gui.nopush.status.phase"), X + 5, y, color, true);
            float remaining = phase.phaseRemaining();
            if (remaining >= 0f) {
                int barX = X + 44;
                int barW = W - 49;
                ctx.fill(barX, y + 3, barX + barW, y + 5, Theme.OFF);
                RenderUtil.horizontalGradient(ctx, barX, y + 3, Math.round(barW * remaining), 2, Theme.ACCENT_A, Theme.ACCENT_B);
            }
            y += 12;
        }

        if (showCooldown) {
            int barX = X + 5;
            int barW = W - 10;
            ctx.fill(barX, y + 2, barX + barW, y + 5, Theme.OFF);
            ctx.fill(barX, y + 2, barX + Math.round(barW * (1f - cooldown)), y + 5, Theme.ACCENT_B);
        }
    }
}
