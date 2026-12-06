package com.example.dmzsensegate.mixin;

import com.dmzzero.sense.KamiWatch;
import com.example.dmzsensegate.SenseGate;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Kami's Lookout crouch-watch is a separate scan (its own {@code KamiWatchS2C}) and
 * never touches {@code PowerSense.notify}, so it needs its own gate.
 *
 * <p>Cancelling {@code tick} at HEAD for players without Ki Sense stops the watch from
 * ever starting, including the "You open your senses to the whole world" line. A watch
 * that is already running is allowed to finish so the client HUD cannot be left stale.
 */
@Mixin(value = KamiWatch.class, remap = false)
public abstract class KamiWatchTickMixin {
    @Inject(
            method = "tick(Lnet/minecraft/server/level/ServerPlayer;J)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void dmzsensegate$requireKiSense(ServerPlayer player, long now, CallbackInfo ci) {
        if (KamiWatch.watching(player)) {
            return;
        }
        if (!SenseGate.hasKiSense(player)) {
            ci.cancel();
        }
    }
}
