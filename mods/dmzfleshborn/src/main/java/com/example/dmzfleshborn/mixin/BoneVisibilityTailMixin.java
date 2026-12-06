package com.example.dmzfleshborn.mixin;

import com.dragonminez.client.util.BoneVisibilityHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * DMZ only marks human/namekian/majin models as tailless. A custom race that
 * reuses a bio-android or janemba model therefore renders a Saiyan tail even
 * with hasSaiyanTail=false. Those model families have no tail bone in play.
 */
@Mixin(value = BoneVisibilityHandler.class, remap = false)
public abstract class BoneVisibilityTailMixin {
    @Inject(method = "isTaillessModel", at = @At("HEAD"), cancellable = true, remap = false)
    private static void fleshborn$bioandroidTailless(String key, CallbackInfoReturnable<Boolean> callback) {
        if (key == null) {
            return;
        }
        String normalized = key.toLowerCase();
        if (normalized.startsWith("bioandroid") || normalized.startsWith("janemba")) {
            callback.setReturnValue(true);
        }
    }
}
