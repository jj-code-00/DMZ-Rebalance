package com.example.dmzki.mixin;

import com.dragonminez.common.stats.techniques.KiAttackData;
import com.example.dmzki.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops existing cooldown levels from inflating the XP cost of other upgrades.
 *
 * <p>getTotalUpgradeCount() is used by getUpgradeXpCost(). Cooldown levels are
 * now inert, so leaving them in the count is a small, invisible XP tax.
 */
@Mixin(value = KiAttackData.class, remap = false)
public abstract class UpgradeCountMixin {
    @Shadow
    private int cooldownLevel;

    @Inject(method = "getTotalUpgradeCount", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzki$excludeCooldownLevel(CallbackInfoReturnable<Integer> cir) {
        if (Config.excludeCooldownLevelFromUpgradeCount()) {
            cir.setReturnValue(Math.max(0, cir.getReturnValueI() - Math.max(0, this.cooldownLevel)));
        }
    }
}
