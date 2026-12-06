package com.nopush.optimizer.input;

import com.nopush.optimizer.config.ConfigManager;
import com.nopush.optimizer.config.NoPushConfig;
import com.nopush.optimizer.gui.NoPushScreen;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

/**
 * Registered through Fabric, so every key shows up (and can be rebound) in
 * Options → Controls → Key Binds → "NoPush Optimizer".
 */
public final class KeyBindings {

    public static final String CATEGORY = "category.nopush";

    public static KeyBinding openGui;
    public static KeyBinding toggleMod;
    public static KeyBinding cycleMode;

    private KeyBindings() {
    }

    public static void register() {
        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nopush.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        toggleMod = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nopush.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
        cycleMode = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.nopush.cycle_mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
    }

    public static void tick(MinecraftClient client) {
        while (openGui.wasPressed()) {
            if (client.currentScreen == null) {
                client.setScreen(new NoPushScreen(null));
            }
        }
        while (toggleMod.wasPressed()) {
            NoPushConfig cfg = ConfigManager.get();
            cfg.enabled = !cfg.enabled;
            ConfigManager.save();
            feedback(client, Text.translatable(cfg.enabled ? "message.nopush.enabled" : "message.nopush.disabled")
                    .formatted(cfg.enabled ? Formatting.GREEN : Formatting.RED), cfg.enabled ? 1.4f : 0.8f);
        }
        while (cycleMode.wasPressed()) {
            NoPushConfig cfg = ConfigManager.get();
            cfg.blockMode = cfg.blockMode.next();
            ConfigManager.save();
            feedback(client, Text.translatable("message.nopush.mode", cfg.blockMode.displayName())
                    .formatted(Formatting.LIGHT_PURPLE), 1.2f);
        }
    }

    private static void feedback(MinecraftClient client, Text message, float pitch) {
        if (!ConfigManager.get().notifications) {
            return;
        }
        if (client.player != null) {
            client.player.sendMessage(message, true);
        }
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, pitch));
    }
}
