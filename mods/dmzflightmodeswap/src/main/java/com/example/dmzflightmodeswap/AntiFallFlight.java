package com.example.dmzflightmodeswap;

import com.dragonminez.client.clash.ClientBeamClashState;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.skills.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * While in a ki clash, activate combat flight once if the player starts falling.
 * This is deliberately scoped to ki clashes only: lock-on and strike clashes no
 * longer trigger it, and walking off a ledge outside a clash does nothing.
 *
 * <p>One activation per clash. Once flight has been activated (or was already
 * active when the clash started), the handler stops for the rest of the clash,
 * so manually turning flight off is respected. The latch resets when the clash
 * ends.
 *
 * <p>Only activates when the player has the fly and kicontrol skills; the
 * server-side FlightModeC2S handler validates the same and rejects it
 * otherwise. If the player does not have flight, nothing happens.
 */
@Mod.EventBusSubscriber(modid = DmzFlightModeSwap.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AntiFallFlight {
    private static final float FALL_THRESHOLD = 0.5F;

    private static boolean activatedThisClash;

    private AntiFallFlight() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        if (!ClientBeamClashState.isActive()) {
            activatedThisClash = false;
            return;
        }

        if (activatedThisClash) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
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
            // Already flying when the clash started. Latch it so turning flight
            // off later in the same clash is not undone.
            activatedThisClash = true;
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

        activatedThisClash = true;
        SprintModeSwapEvents.requestActivation();
    }
}
