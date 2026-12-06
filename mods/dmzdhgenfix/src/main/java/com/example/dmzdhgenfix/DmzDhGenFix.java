package com.example.dmzdhgenfix;

import net.minecraftforge.fml.common.Mod;

/**
 * Client-side compatibility fix for the DMZ Sparking / Distant Horizons
 * interaction.
 *
 * <p>DMZ Sparking's {@code com.yami.dmzsparking.client.DistantHorizonsView}
 * turns Distant Horizons' rendering and distant generation off while the
 * player is in {@code dmzsparking:space} or {@code dmzsparking:ship_interiors},
 * then calls {@code clearValue()} when the player leaves. That restores the
 * config value without producing the change event DH needs, so the distant
 * generator stays stopped for the rest of the session on every planet.
 *
 * <p>This mod waits until the player has left one of those dimensions and then
 * performs the same off -> on transition the DH config screen performs by
 * hand, using the player's own configured generator plan.
 */
@Mod(DmzDhGenFix.MODID)
public final class DmzDhGenFix {

    public static final String MODID = "dmzdhgenfix";

    public DmzDhGenFix() {
    }
}
