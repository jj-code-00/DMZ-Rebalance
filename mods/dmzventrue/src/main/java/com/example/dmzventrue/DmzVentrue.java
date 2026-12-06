package com.example.dmzventrue;

import com.dmzrevamp.racial.CustomRacialSkillRegistry;
import com.dragonminez.common.racial.RacialRegistry;
import net.minecraftforge.fml.common.Mod;

@Mod(DmzVentrue.MODID)
public final class DmzVentrue {
    public static final String MODID = "dmzventrue";

    public DmzVentrue() {
        RacialRegistry.register(new VentrueRacialAbility());
        CustomRacialSkillRegistry.register(new VentrueDominate());
    }
}
