package com.nopush.optimizer.mixin;

import com.nopush.optimizer.feature.PhaseController;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Water / lava currents. Only the local player is affected. */
@Mixin(PlayerEntity.class)
abstract class PlayerEntityMixin {

    @Inject(method = "isPushedByFluids", at = @At("HEAD"), cancellable = true)
    private void nopush$cancelFluidPush(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ClientPlayerEntity && PhaseController.get().shouldCancelFluidPush()) {
            cir.setReturnValue(false);
        }
    }
}
