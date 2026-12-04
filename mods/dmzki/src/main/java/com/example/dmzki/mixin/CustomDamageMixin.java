package com.example.dmzki.mixin;

import com.dragonminez.common.stats.techniques.KiAttackData;
import com.dragonminez.common.stats.techniques.PredefinedTechniques;
import com.example.dmzki.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies the custom-only damage multiplier to the configured type damage.
 *
 * <p>getConfiguredDamageMultiplier() is used by the ki damage calculation and
 * by the technique panel, but not by getCalculatedCost(). Multiplying it here
 * therefore raises custom damage and the displayed number without raising the
 * ki drain. Predefined techniques are left untouched.
 */
@Mixin(value = KiAttackData.class, remap = false)
public abstract class CustomDamageMixin {
    @Inject(method = "getConfiguredDamageMultiplier", at = @At("RETURN"), cancellable = true, remap = false)
    private void dmzki$customDamage(CallbackInfoReturnable<Float> cir) {
        float multiplier = Config.customDamageMultiplier();
        if (multiplier == 1.0F) {
            return;
        }

        KiAttackData self = (KiAttackData) (Object) this;
        if (!PredefinedTechniques.isPredefinedTechniqueId(self.getId())) {
            cir.setReturnValue(cir.getReturnValueF() * multiplier);
        }
    }
}
