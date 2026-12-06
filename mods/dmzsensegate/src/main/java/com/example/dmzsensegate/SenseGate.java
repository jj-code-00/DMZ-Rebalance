package com.example.dmzsensegate;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import net.minecraft.server.level.ServerPlayer;

/** Shared "does this player actually have Ki Sense" check. */
public final class SenseGate {
    private static final String KI_SENSE = "kisense";

    private SenseGate() {
    }

    public static boolean hasKiSense(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
        return data != null && data.getSkills().getSkillLevel(KI_SENSE) > 0;
    }
}
