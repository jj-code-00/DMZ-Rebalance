package com.example.dmzflightmodeswap.mixin;

import com.dragonminez.common.network.C2S.FlightModeC2S;
import com.dragonminez.common.network.NetworkHandler;
import com.example.dmzflightmodeswap.SprintModeSwapEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DragonMineZ sends FlightModeC2S from two places: the Second Function + Fly
 * combo and the radial Flight Mode node. Both are cancelled here so Search can
 * only be entered through SprintModeSwapEvents' double-tap-and-hold gesture.
 *
 * Our own packet is allowed via the static flag. This is a client-side invariant;
 * a dedicated server would need the same gate server-side for hard enforcement.
 */
@Mixin(value = NetworkHandler.class, remap = false)
public abstract class NetworkHandlerModePacketMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzflightmodeswap$blockForeignModeSwitch(Object message, CallbackInfo ci) {
        if (message instanceof FlightModeC2S && !SprintModeSwapEvents.isSendingModePacket()) {
            ci.cancel();
        }
    }
}
