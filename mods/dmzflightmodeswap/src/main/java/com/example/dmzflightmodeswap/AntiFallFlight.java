package com.example.dmzflightmodeswap;

import com.dragonminez.client.clash.ClientBeamClashState;
import com.dragonminez.client.events.LockOnEvent;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.skills.Skill;
import com.dmzrevamp.client.ClientStrikeClashState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * While locked on or in a ki/strike clash, activate combat flight if the player
 * starts falling. Lock-on and the clash state are client-side, so this must be
 * a client tick handler.
 *
 * <p>Only activates when the player has the fly and kicontrol skills; the
 * server-side FlightModeC2S handler validates the same and rejects it
 * otherwise. If the player does not have flight, nothing happens.
 *
 * <p>Flight is left on after activation; the player toggles it off normally.
 */
@Mod.EventBusSubscriber(modid = DmzFlightModeSwap.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AntiFallFlight {
    private static final long RETRY_MS = 500L;
    private static final float FALL_THRESHOLD = 0.5F;

    private static long lastAttemptMs;

    private AntiFallFlight() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            return;
        }

        if (player.onGround()
                || player.isInWater()
                || player.isInLava()
                || player.onClimbable()
                || player.isFallFlying()) {
            return;
        }

        if (player.fallDistance < FALL_THRESHOLD) {
            return;
        }

        boolean lockedOn = LockOnEvent.getLockedTarget() != null;
        boolean clashing = ClientBeamClashState.isActive() || ClientStrikeClashState.isActive();
        if (!lockedOn && !clashing) {
            return;
        }

        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).resolve().orElse(null);
        if (data == null || !data.getStatus().isHasCreatedCharacter()) {
            return;
        }

        Skill fly = data.getSkills().getSkill("fly");
        Skill kiControl = data.getSkills().getSkill("kicontrol");
        if (fly == null || fly.getLevel() <= 0 || kiControl == null || kiControl.getLevel() <= 0) {
            return;
        }

        if (fly.isActive()) {
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastAttemptMs < RETRY_MS) {
            return;
        }

        lastAttemptMs = now;
        SprintModeSwapEvents.requestActivation();
    }
}
