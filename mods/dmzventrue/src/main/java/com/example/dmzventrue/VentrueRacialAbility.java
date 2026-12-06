package com.example.dmzventrue;

import com.dragonminez.common.racial.RacialAbility;
import com.dragonminez.common.racial.RacialContext;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Ventrue passive: Fortitude. A flat 5% reduction on incoming post-mitigation
 * damage, applied once through the four-argument hook.
 */
public final class VentrueRacialAbility implements RacialAbility {
    private static final double DAMAGE_MULTIPLIER = 0.95D;

    @Override
    public String id() {
        return "ventrue";
    }

    @Override
    public double modifyDamageTaken(RacialContext ctx, double postMitigationDamage, double rawDamage, DamageSource source) {
        return postMitigationDamage * DAMAGE_MULTIPLIER;
    }
}
