package com.nopush.optimizer;

import com.nopush.optimizer.config.ConfigManager;
import com.nopush.optimizer.feature.PhaseController;
import com.nopush.optimizer.hud.NoPushHud;
import com.nopush.optimizer.input.KeyBindings;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point of NoPush Optimizer.
 *
 * <p>The mod is purely client-side. The core idea: vanilla's client pushes the local player out of
 * blocks every tick ({@code ClientPlayerEntity#pushOutOfBlocks}). After an ender pearl lands in a
 * corner/edge of blocks you end up partially inside them, and that push is what throws you back.
 * We cancel it — always, or only right after your own pearl teleport.</p>
 */
public final class NoPushOptimizer implements ClientModInitializer {

    public static final String MOD_ID = "nopush";
    public static final String MOD_NAME = "NoPush Optimizer";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    private static String version = "dev";

    @Override
    public void onInitializeClient() {
        version = FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("dev");

        ConfigManager.load();
        KeyBindings.register();
        NoPushHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeyBindings.tick(client);
            PhaseController.get().tick(client);
        });

        // Fires on the client inside ClientPlayerInteractionManager#interactItem, before the packet is sent.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClient()) {
                ItemStack stack = player.getStackInHand(hand);
                if (stack.isOf(Items.ENDER_PEARL) && !player.getItemCooldownManager().isCoolingDown(stack)) {
                    PhaseController.get().onPearlThrown();
                }
            }
            return ActionResult.PASS;
        });

        LOGGER.info("{} {} loaded", MOD_NAME, version);
    }

    public static String version() {
        return version;
    }
}
