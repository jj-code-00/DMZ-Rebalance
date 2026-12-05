package com.example.dmzmutantrules.mixin;

import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.TransformationsHelper;
import com.example.dmzmutantrules.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * DragonMineZ treats a full/active rage meter as a free legendary skill level
 * in {@code hasFormSkillAccess}. Returning false here removes that borrow: a
 * mutant can only use legendary forms their real {@code legendaryforms} skill
 * unlocks. Rage, its damage bonus, and the rest of the mutant kit are untouched.
 */
@Mixin(value = TransformationsHelper.class, remap = false, priority = 2000)
public abstract class NoLegendaryBorrowMixin {

    @Inject(method = "hasMutantLegendaryAccess", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzmutantrules$noLegendaryBorrow(
            StatsData statsData,
            String groupName,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!Config.allowLegendaryBorrow()) {
            cir.setReturnValue(false);
        }
    }
}
