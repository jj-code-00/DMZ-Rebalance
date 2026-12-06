package com.example.dmzfleshborn;

import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.racial.RacialAbility;
import com.dragonminez.common.racial.RacialContext;

/**
 * DMZ-side entry point for the Fleshborn racial secondary action.
 *
 * The primary racial action is handled by Overhaul's CustomRacialSkill
 * (biomass assimilation). DMZ's RacialSecondaryActionC2S packet, however,
 * only calls RacialRegistry abilities, so the Fleshbeat summon has to live
 * here as well. The secondary key is Descend (Alt + Action by default).
 */
public final class BiomassRacialAbility implements RacialAbility {
    @Override
    public String id() {
        return "biomass";
    }

    @Override
    public boolean onSecondaryActivate(RacialContext context) {
        if (context == null || context.player() == null || context.data() == null) {
            return false;
        }
        if (!BiomassConfig.get().enabled) {
            return true;
        }
        var server = ConfigManager.getServerConfig();
        if (server == null
                || server.getRacialSkills() == null
                || !Boolean.TRUE.equals(server.getRacialSkills().getEnableRacialSkills())) {
            return true;
        }
        return Fleshbeats.summon(context.player(), context.data());
    }
}
