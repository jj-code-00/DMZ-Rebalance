package com.example.dmzabsorbcap;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DmzAbsorbCap.MODID)
public final class DmzAbsorbCap {
    public static final String MODID = "dmzabsorbcap";

    public DmzAbsorbCap() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "dmzabsorbcap-common.toml");
    }
}
