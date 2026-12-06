package com.nopush.optimizer.mixin;

import com.nopush.optimizer.feature.PhaseController;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla calls {@code pushOutOfBlocks} four times per tick (one per hitbox corner) from
 * {@code tickMovement}. That is the "push back" you feel after pearling into a wall.
 */
@Mixin(ClientPlayerEntity.class)
abstract class ClientPlayerEntityMixin {

    @Inject(method = "pushOutOfBlocks", at = @At("HEAD"), cancellable = true)
    private void nopush$cancelPushOutOfBlocks(double x, double z, CallbackInfo ci) {
        if (PhaseController.get().shouldCancelBlockPush()) {
            ci.cancel();
        }
    }
}
