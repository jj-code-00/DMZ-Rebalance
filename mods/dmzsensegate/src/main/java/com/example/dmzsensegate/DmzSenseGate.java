package com.example.dmzsensegate;

import net.minecraftforge.fml.common.Mod;

/**
 * Gates DMZ Zero's power-sense layer behind DragonMineZ's Ki Sense skill.
 *
 * <p>DMZ Zero only reads {@code kisense} to double the sense range, so an untrained
 * player still receives chat lines, screen-edge arrows and heartbeat sounds when a
 * much stronger player transforms or a saga fighter spawns nearby. DragonMineZ's own
 * Ki Sense HUD already requires the skill; this addon makes Zero's layer agree with it.
 *
 * <p>No config keys: the gate is a flat "kisense level &gt; 0". Delete the jar to revert.
 */
@Mod(DmzSenseGate.MODID)
public final class DmzSenseGate {
    public static final String MODID = "dmzsensegate";

    public DmzSenseGate() {
    }
}
