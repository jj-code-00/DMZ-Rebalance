package com.example.dmzfleshborn;

import com.dmzrevamp.racial.CustomRacialSkillRegistry;
import com.example.dmzfleshborn.network.BiomassStateS2C;
import com.dragonminez.common.racial.RacialRegistry;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;

@Mod(DmzFleshborn.MODID)
public final class DmzFleshborn {
    public static final String MODID = "dmzfleshborn";
    public static final Logger LOGGER = LogUtils.getLogger();

    @SuppressWarnings("deprecation")
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MODID, "main"),
            () -> "1",
            "1"::equals,
            "1"::equals
    );

    public DmzFleshborn() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        CHANNEL.registerMessage(
                0,
                BiomassStateS2C.class,
                BiomassStateS2C::encode,
                BiomassStateS2C::decode,
                BiomassStateS2C::handle
        );

        event.enqueueWork(() -> {
            BiomassConfig.reload();
            RacialRegistry.register(new BiomassRacialAbility());
            CustomRacialSkillRegistry.register(new BiomassRacialSkill());
            LOGGER.info("Fleshborn biomass skill registered.");
        });
    }
}
