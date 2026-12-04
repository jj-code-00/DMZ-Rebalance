package com.example.dmzabsorbcap.mixin;

import com.example.dmzabsorbcap.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Clamps the flat part of an Alternate Passives absorption.
 *
 * <p>{@code LoadoutManager.scaled(double sourceValue, double ratio, int cap)}
 * returns {@code min(sourceValue, cap) * ratio}. The ratio itself is bounded by
 * the live {@code statCopyRatio} config; this hook only stops a high-HP saga
 * snapshot from turning into an unbounded flat bonus.
 */
@Mixin(targets = "com.example.alternatepassives.core.LoadoutManager", remap = false)
public abstract class LoadoutManagerMixin {
    @Inject(method = "scaled", at = @At("RETURN"), cancellable = true, remap = false)
    private static void dmzabsorbcap$capFlat(
            double sourceValue,
            double ratio,
            int cap,
            CallbackInfoReturnable<Integer> cir
    ) {
        if (!Config.enabled()) {
            return;
        }
        int value = cir.getReturnValueI();
        int max = Config.maxFlatBonus();
        if (value > max) {
            cir.setReturnValue(max);
        }
    }
}
