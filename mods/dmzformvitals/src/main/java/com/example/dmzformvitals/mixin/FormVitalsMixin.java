package com.example.dmzformvitals.mixin;

import com.dragonminez.server.events.players.StatsEvents;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DragonMineZ applies a form's vitMultiplier to max health through the
 * "DMZ Health Bonus" attribute modifier in StatsEvents#applyHealthBonus.
 *
 * Transforming up is handled by StatsData#restoreMultiplierGains, which adds
 * the gained max health to the current health. Descending has no counterpart:
 * the modifier shrinks on the next player tick and the vanilla clamp only
 * trims current health down to the new max. The result is that the health
 * percentage jumps up (often to 100 %) whenever a player descends.
 *
 * This mixin wraps applyHealthBonus. When the max health goes down, current
 * health is rescaled so the percentage is unchanged. Increases (transforming)
 * are left exactly as DragonMineZ does them.
 *
 * Minecraft member calls use official names; the refmap generated at build time
 * remaps them to SRG for the production jar.
 */
@Mixin(value = StatsEvents.class, remap = false, priority = 2000)
public abstract class FormVitalsMixin {

    @Unique
    private static float dmzformvitals$healthBefore;

    @Unique
    private static float dmzformvitals$maxHealthBefore;

    @Inject(method = "applyHealthBonus", at = @At("HEAD"), remap = false)
    private static void dmzformvitals$captureBefore(ServerPlayer player, CallbackInfo ci) {
        dmzformvitals$healthBefore = player.getHealth();
        dmzformvitals$maxHealthBefore = player.getMaxHealth();
    }

    @Inject(method = "applyHealthBonus", at = @At("RETURN"), remap = false)
    private static void dmzformvitals$preserveHealthPercent(ServerPlayer player, CallbackInfo ci) {
        float oldHealth = dmzformvitals$healthBefore;
        float oldMax = dmzformvitals$maxHealthBefore;
        float newMax = player.getMaxHealth();

        // Transform (or no change): leave DragonMineZ's behaviour untouched.
        if (!Float.isFinite(oldMax) || !Float.isFinite(newMax) || oldMax <= 0.0F) {
            return;
        }
        if (newMax >= oldMax - 0.01F) {
            return;
        }

        // A dead player is respawned by vanilla; never resurrect here.
        if (!player.isAlive() || oldHealth <= 0.0F) {
            return;
        }

        float ratio = Math.max(0.0F, Math.min(1.0F, oldHealth / oldMax));
        float scaled = Math.max(1.0F, Math.min(newMax, newMax * ratio));
        player.setHealth(scaled);
    }
}
