package com.example.dmzflightmodeswap;

import com.dragonminez.common.network.C2S.FlightModeC2S;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.skills.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Double-tap Sprint while flying to swap Search <-> Combat flight mode.
 *
 * Sprint is only read as an input here; DMZ already uses it as a held key, but
 * nothing double-taps it. The mode packet is DragonMineZ's own FlightModeC2S,
 * so the server keeps authority and the normal action-bar mode message fires.
 *
 * Gated to an active Fly skill: double-tapping Sprint on the ground does nothing
 * and never starts flight or charges ki. The existing Alt+F binding still works.
 */
@Mod.EventBusSubscriber(modid = DmzFlightModeSwap.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SprintModeSwapEvents {
    /** Same window DragonMineZ uses for its own double-taps (250 ms), slightly forgiving. */
    private static final long DOUBLE_TAP_MS = 275L;

    private static boolean wasSprintDown;
    private static long lastSprintTapMs;

    private SprintModeSwapEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            wasSprintDown = false;
            lastSprintTapMs = 0L;
            return;
        }

        boolean sprintDown = minecraft.options.keySprint.isDown();
        if (sprintDown && !wasSprintDown && minecraft.screen == null) {
            long now = System.currentTimeMillis();
            if (now - lastSprintTapMs <= DOUBLE_TAP_MS) {
                lastSprintTapMs = 0L;
                swapFlightMode(player);
            } else {
                lastSprintTapMs = now;
            }
        }
        wasSprintDown = sprintDown;
    }

    private static void swapFlightMode(LocalPlayer player) {
        StatsProvider.get(StatsCapability.INSTANCE, player).ifPresent(data -> {
            if (!data.getStatus().isHasCreatedCharacter() || data.getStatus().isStunned()) {
                return;
            }

            Skill fly = data.getSkills().getSkill("fly");
            Skill kiControl = data.getSkills().getSkill("kicontrol");
            if (fly == null || fly.getLevel() <= 0 || kiControl == null || kiControl.getLevel() <= 0) {
                return;
            }
            if (!fly.isActive()) {
                return;
            }

            int target = data.getStatus().getFlightMode() == 1 ? 0 : 1;
            NetworkHandler.sendToServer(new FlightModeC2S(target));
        });
    }
}
