package com.example.dmzko;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DmzKnockoutWake.MODID)
public final class DmzKnockoutWake {
    public static final String MODID = "dmzko";

    public DmzKnockoutWake() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "dmzko-common.toml");
    }
}
