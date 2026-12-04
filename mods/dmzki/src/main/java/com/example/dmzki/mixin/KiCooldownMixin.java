package com.example.dmzki.mixin;

import com.dragonminez.common.stats.techniques.KiAttackData;
import com.example.dmzki.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces the per-technique cooldown with the configured near-zero value.
 *
 * <p>This is the method DragonMineZ uses when it sets the technique cooldown key
 * (TickHandler.resolveKiAttackOnRelease), so it covers predefined and custom
 * techniques and applies to existing custom techniques without touching NBT.
 */
@Mixin(value = KiAttackData.class, remap = false)
public abstract class KiCooldownMixin {
    @Inject(method = "getActualCooldown", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzki$nearZeroCooldown(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(Config.cooldownTicks());
    }
}
