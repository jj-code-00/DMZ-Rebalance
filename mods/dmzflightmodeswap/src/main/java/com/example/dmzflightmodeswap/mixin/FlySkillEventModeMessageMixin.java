package com.example.dmzflightmodeswap.mixin;

import com.dragonminez.client.events.FlySkillEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * DragonMineZ prints "Flight mode: Combat/Search (Second Function + Fly)" to the
 * action bar whenever the synced mode changes. That hint is now wrong and would
 * fire twice per hold/release, so it is dropped here. SprintModeSwapEvents sends
 * its own "Combat" / "Search (hold Sprint)" line instead.
 *
 * The mode-change code still runs; only the message call is skipped.
 */
@Mixin(value = FlySkillEvent.class, remap = false, priority = 2000)
public abstract class FlySkillEventModeMessageMixin {
    @Redirect(
        method = "lambda$onClientTick$4",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;m_5661_(Lnet/minecraft/network/chat/Component;Z)V"
        ),
        remap = false
    )
    private static void dmzflightmodeswap$suppressModeMessage(LocalPlayer player, Component message, boolean actionBar) {
        // Intentionally empty.
    }
}
