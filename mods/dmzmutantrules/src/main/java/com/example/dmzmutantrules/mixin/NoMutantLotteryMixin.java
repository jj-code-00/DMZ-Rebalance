package com.example.dmzmutantrules.mixin;

import com.dragonminez.server.util.MutantManager;
import com.example.dmzmutantrules.Config;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DragonMineZ runs {@code MutantManager.runLottery} every
 * {@code mutant.rollIntervalMinutes}. With {@code rollOnlyOnCreation} on, the
 * creation roll in {@code rollForPlayer} is the only way to become a mutant.
 */
@Mixin(value = MutantManager.class, remap = false, priority = 2000)
public abstract class NoMutantLotteryMixin {

    @Inject(method = "runLottery", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzmutantrules$noPeriodicLottery(MinecraftServer server, CallbackInfo ci) {
        if (Config.rollOnlyOnCreation()) {
            ci.cancel();
        }
    }
}
