package com.nopush.optimizer.mixin;

import com.nopush.optimizer.feature.PhaseController;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entity cramming: {@code pushAwayFrom} adds velocity to both entities. Skip it when we're involved. */
@Mixin(Entity.class)
abstract class EntityMixin {

    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    private void nopush$cancelEntityPush(Entity other, CallbackInfo ci) {
        if (((Object) this instanceof ClientPlayerEntity || other instanceof ClientPlayerEntity)
                && PhaseController.get().shouldCancelEntityPush()) {
            ci.cancel();
        }
    }
}
