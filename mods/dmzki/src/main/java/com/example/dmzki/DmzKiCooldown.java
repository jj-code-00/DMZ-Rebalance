package com.example.dmzki;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DmzKiCooldown.MODID)
public final class DmzKiCooldown {
    public static final String MODID = "dmzki";

    public DmzKiCooldown() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, "dmzki-common.toml");
    }
}
