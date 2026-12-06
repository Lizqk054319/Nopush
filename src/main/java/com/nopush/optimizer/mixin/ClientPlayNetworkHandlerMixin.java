package com.nopush.optimizer.mixin;

import com.nopush.optimizer.feature.PhaseController;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The server sends {@link PlayerPositionLookS2CPacket} when an ender pearl teleports us.
 * The handler first re-schedules itself onto the render thread, so TAIL only runs there.
 */
@Mixin(ClientPlayNetworkHandler.class)
abstract class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onPlayerPositionLook", at = @At("TAIL"))
    private void nopush$onTeleport(PlayerPositionLookS2CPacket packet, CallbackInfo ci) {
        PhaseController.get().onServerTeleport();
    }
}
