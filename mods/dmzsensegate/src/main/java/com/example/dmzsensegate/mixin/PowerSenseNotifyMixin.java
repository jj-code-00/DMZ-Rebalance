package com.example.dmzsensegate.mixin;

import com.dmzzero.sense.PowerSense;
import com.example.dmzsensegate.SenseGate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every DMZ Zero power-sense notification funnels through
 * {@code PowerSense.notify(ServerPlayer, Vec3, int, float, String, boolean)}: the
 * {@code PowerSense.feel} ascent path and the {@code Arrivals.feel} saga/world-boss
 * path both end here, and the 4-arg overload delegates to this one.
 *
 * <p>Cancelling at HEAD suppresses the chat line, the {@code PowerSenseS2C} packet that
 * draws the screen-edge arrow, and the client heartbeat sound, for receivers that have
 * no Ki Sense level.
 */
@Mixin(value = PowerSense.class, remap = false)
public abstract class PowerSenseNotifyMixin {
    @Inject(
            method = "notify(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/phys/Vec3;IFLjava/lang/String;Z)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void dmzsensegate$requireKiSense(
            ServerPlayer receiver, Vec3 at, int color, float strength, String name, boolean rival, CallbackInfo ci
    ) {
        if (!SenseGate.hasKiSense(receiver)) {
            ci.cancel();
        }
    }
}
