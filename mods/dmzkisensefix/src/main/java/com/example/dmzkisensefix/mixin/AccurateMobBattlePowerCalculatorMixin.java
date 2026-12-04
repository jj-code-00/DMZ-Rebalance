package com.example.dmzkisensefix.mixin;

import com.dmzrevamp.revamp.battlepower.AccurateMobBattlePowerCalculator;
import com.dragonminez.common.init.entities.IBattlePower;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Overhaul's client Ki Sense renderer and scan both call this calculator to
 * rebuild a mob's BP from the client entity's attributes. For quest-spawned
 * saga enemies those client-side attributes can lag behind the server, so the
 * HUD disagrees with the scouter.
 *
 * The server already publishes the authoritative value in the entity's
 * BATTLE_POWER data field (the value ScouterHUD reads). On the client, return
 * that field instead of recomputing. The server keeps the original calculation,
 * so cache generation and persistence are untouched.
 */
@Mixin(value = AccurateMobBattlePowerCalculator.class, remap = false, priority = 2000)
public abstract class AccurateMobBattlePowerCalculatorMixin {
    @Inject(method = "calculateCurvedBattlePowerExact", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzkisensefix$useSyncedClientBattlePower(
            LivingEntity entity, CallbackInfoReturnable<Double> cir) {
        if (!entity.level().isClientSide() || entity instanceof Player) {
            return;
        }
        if (entity instanceof IBattlePower battlePower) {
            int value = battlePower.getBattlePower();
            if (value > 0) {
                cir.setReturnValue(value == Integer.MAX_VALUE ? Double.POSITIVE_INFINITY : (double) value);
            }
        }
    }
}
