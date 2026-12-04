package com.example.dmzki.mixin;

import com.dragonminez.common.stats.techniques.KiAttackData;
import com.example.dmzki.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides and rejects the cooldown upgrade for ki techniques.
 *
 * <p>canUpgradeStat is checked by the client upgrade screen (SkillsMenuScreen)
 * and by the server upgrade packet (UpgradeTechniqueC2S), so one hook covers
 * both sides.
 */
@Mixin(value = KiAttackData.class, remap = false)
public abstract class CooldownUpgradeMixin {
    @Inject(method = "canUpgradeStat", at = @At("HEAD"), cancellable = true, remap = false)
    private void dmzki$hideCooldownUpgrade(String statName, CallbackInfoReturnable<Boolean> cir) {
        if (Config.disableCooldownUpgrades() && "cooldown".equals(statName)) {
            cir.setReturnValue(false);
        }
    }
}
