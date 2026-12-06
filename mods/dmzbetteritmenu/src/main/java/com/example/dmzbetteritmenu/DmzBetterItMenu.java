package com.example.dmzbetteritmenu;

import net.minecraftforge.fml.common.Mod;

/**
 * Client-side bridge: DMZ Sparking replaces DragonMineZ' Instant Transmission screen with its own
 * transmission page, which drops the Waypoints and Friends buttons DMZ BetterIT adds to the original
 * screen. This addon puts those two buttons back on Sparking's page.
 */
@Mod(DmzBetterItMenu.MODID)
public final class DmzBetterItMenu {
    public static final String MODID = "dmzbetteritmenu";

    public DmzBetterItMenu() {
    }
}
