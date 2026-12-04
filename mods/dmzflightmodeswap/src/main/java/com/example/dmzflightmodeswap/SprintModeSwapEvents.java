package com.example.dmzflightmodeswap;

import com.dragonminez.common.network.C2S.FlightModeC2S;
import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.skills.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Flight mode policy for the pack:
 *
 *   - Flight always starts in Combat mode.
 *   - Double-tap Sprint and keep holding it to enter Search flight.
 *   - Release Sprint (or open a menu) to return to Combat.
 *   - Combat is re-asserted every tick while Search is not held, so no other
 *     source (Alt+F, radial menu, another mod) can leave you in Search.
 *
 * The foreign FlightModeC2S packets are cancelled in NetworkHandlerModePacketMixin;
 * the mode-change action bar message is suppressed in FlySkillEventModeMessageMixin.
 */
@Mod.EventBusSubscriber(modid = DmzFlightModeSwap.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SprintModeSwapEvents {
    /** Same window DragonMineZ uses for its own double-taps (250 ms), slightly forgiving. */
    private static final long DOUBLE_TAP_MS = 275L;
    /** The second tap must be held this long before Search engages, so a quick double-tap does nothing. */
    private static final long SEARCH_HOLD_DELAY_MS = 100L;
    /** Re-send guard while waiting for the server sync, or if a request was rejected. */
    private static final long REQUEST_RETRY_MS = 500L;

    private static boolean wasSprintDown;
    private static long lastTapMs;
    private static boolean pendingSearch;
    private static long pendingSinceMs;
    private static boolean searchHold;
    private static int lastRequestedMode = -1;
    private static long lastRequestMs;
    private static boolean sendingModePacket;

    private SprintModeSwapEvents() {
    }

    /** Read by NetworkHandlerModePacketMixin: our own mode packets must pass. */
    public static boolean isSendingModePacket() {
        return sendingModePacket;
    }

    /**
     * Sends the activation packet for the anti-fall handler. FlightModeC2S with
     * the default -1 target activates flight when the fly skill is inactive.
     * Uses the same gate as the mode packets so NetworkHandlerModePacketMixin
     * lets it through.
     */
    public static boolean requestActivation() {
        if (sendingModePacket) {
            return false;
        }

        sendingModePacket = true;
        try {
            NetworkHandler.sendToServer(new FlightModeC2S());
        } finally {
            sendingModePacket = false;
        }
        return true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            resetState();
            return;
        }

        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).resolve().orElse(null);
        if (data == null || !data.getStatus().isHasCreatedCharacter()) {
            resetState();
            return;
        }

        Skill fly = data.getSkills().getSkill("fly");
        Skill kiControl = data.getSkills().getSkill("kicontrol");
        if (fly == null || fly.getLevel() <= 0 || kiControl == null || kiControl.getLevel() <= 0) {
            resetState();
            return;
        }

        boolean down = minecraft.options.keySprint.isDown();
        boolean rising = down && !wasSprintDown;
        boolean screenOpen = minecraft.screen != null;
        boolean flying = fly.isActive();
        long now = System.currentTimeMillis();

        // Release, menu, or leaving flight ends the Search hold.
        if (searchHold && (!down || screenOpen || !flying)) {
            searchHold = false;
            if (requestMode(data, 1, now) && flying) {
                player.displayClientMessage(Component.literal("Combat"), true);
            }
        }

        if (rising && !screenOpen && flying) {
            if (now - lastTapMs <= DOUBLE_TAP_MS) {
                pendingSearch = true;
                pendingSinceMs = now;
            }
            lastTapMs = now;
        }

        if (pendingSearch) {
            if (!down || screenOpen || !flying) {
                pendingSearch = false;
            } else if (now - pendingSinceMs >= SEARCH_HOLD_DELAY_MS) {
                pendingSearch = false;
                searchHold = true;
                if (requestMode(data, 0, now)) {
                    player.displayClientMessage(Component.literal("Search (hold Sprint)"), true);
                }
            }
        }

        // Combat is the default. This also reverts any other Search source.
        if (!searchHold && data.getStatus().getFlightMode() != 1) {
            if (requestMode(data, 1, now) && flying) {
                player.displayClientMessage(Component.literal("Combat"), true);
            }
        }

        wasSprintDown = down;
    }

    private static boolean requestMode(StatsData data, int target, long now) {
        if (data.getStatus().getFlightMode() == target) {
            return false;
        }
        if (target == lastRequestedMode && now - lastRequestMs < REQUEST_RETRY_MS) {
            return false;
        }

        lastRequestedMode = target;
        lastRequestMs = now;
        sendingModePacket = true;
        try {
            NetworkHandler.sendToServer(new FlightModeC2S(target));
        } finally {
            sendingModePacket = false;
        }
        return true;
    }

    private static void resetState() {
        wasSprintDown = false;
        lastTapMs = 0L;
        pendingSearch = false;
        pendingSinceMs = 0L;
        searchHold = false;
        lastRequestedMode = -1;
        lastRequestMs = 0L;
        sendingModePacket = false;
    }
}
