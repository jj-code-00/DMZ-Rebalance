package com.example.dmzmutantrules.mixin;

import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.config.GeneralServerConfig;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.server.util.MutantManager;
import com.dragonminez.server.world.data.MutantSavedData;
import com.example.dmzmutantrules.Config;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DragonMineZ's creation roll is gated by the global
 * {@code mutant.maxHolders}. With {@code independentCreationRoll} on, each new
 * character rolls the configured chance independently, so the cap no longer
 * stops later characters from becoming mutants.
 *
 * <p>When the option is off the original method is allowed to run unchanged.
 */
@Mixin(value = MutantManager.class, remap = false, priority = 2000)
public abstract class IndependentCreationRollMixin {

    @Inject(method = "rollForPlayer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void dmzmutantrules$independentCreationRoll(ServerPlayer player, StatsData data, CallbackInfo ci) {
        if (!Config.independentCreationRoll()) {
            return;
        }

        if (player == null || data == null || player.getServer() == null) {
            ci.cancel();
            return;
        }

        GeneralServerConfig serverConfig = ConfigManager.getServerConfig();
        GeneralServerConfig.MutantConfig mutantConfig = serverConfig != null ? serverConfig.getMutant() : null;
        if (mutantConfig == null || !mutantConfig.getEnabled()) {
            ci.cancel();
            return;
        }

        if (!data.getStatus().isHasCreatedCharacter()) {
            ci.cancel();
            return;
        }

        MutantSavedData saved = MutantSavedData.get(player.getServer());
        if (saved.isHolder(player.getUUID()) || MutantManager.isMutant(data)) {
            ci.cancel();
            return;
        }

        // Match DragonMineZ's roll source: the overworld's random, not the
        // player's current dimension.
        if (player.getServer().overworld().getRandom().nextDouble() < mutantConfig.getChance()) {
            MutantManager.grant(player, data);
        }

        ci.cancel();
    }
}
