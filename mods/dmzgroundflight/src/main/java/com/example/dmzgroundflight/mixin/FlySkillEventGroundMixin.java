package com.example.dmzgroundflight.mixin;

import com.dragonminez.client.events.FlySkillEvent;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * DragonMineZ's Fly skill refuses to start while the player is standing on the
 * ground. Pressing Fly on the ground sets pendingGroundActivation, waits 250 ms,
 * forces a jump, and only sends the activation packet once the player is falling
 * (FlySkillEvent.onKeyPress / onClientTick). The movement handler also cancels
 * flight the moment {@code onGround()} is true, so even an instant activation
 * would be switched off on the next tick.
 *
 * This mixin makes every ground check inside the flight handler see "airborne".
 * The effect is:
 *   - Fly activates immediately on the ground, with no 250 ms wait and no jump;
 *   - Search flight hovers at ground level and can move along it;
 *   - landing no longer cancels flight; press Fly again to stop (by design, so
 *     ground-started hover stays on).
 *
 * SRG name is used because this project ships no mixin refmap:
 * LocalPlayer.m_20096_() == LocalPlayer.onGround() in 1.20.1.
 * Targets verified against dragonminez-2.2.1.jar (FlySkillEvent bytecode).
 */
@Mixin(value = FlySkillEvent.class, remap = false, priority = 2000)
public abstract class FlySkillEventGroundMixin {

    @Redirect(
        method = {
            "lambda$onKeyPress$2",      // keybind activation (onKeyPress body is a lambda)
            "performStandardToggle",    // radial menu / Fly node activation
            "onClientTick",             // pending ground/flight activation checks
            "handleFlightMovement"      // ground auto-cancel of search flight
        },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;m_20096_()Z"
        ),
        remap = false
    )
    private static boolean dmzgroundflight$treatGroundAsAirborne(LocalPlayer player) {
        return false;
    }
}
