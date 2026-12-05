package com.example.dmzmutantrules;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DmzMutantRules.MODID)
public final class DmzMutantRules {
    public static final String MODID = "dmzmutantrules";

    public DmzMutantRules() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "dmzmutantrules-common.toml");
    }
}
