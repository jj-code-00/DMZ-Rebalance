package com.example.dmzfleshborn;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class BiomassConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path PATH = FMLPaths.CONFIGDIR.get().resolve("dmzfleshborn").resolve("biomass.json");
    private static volatile BiomassConfig instance = new BiomassConfig();

    public String configVersion = "1.1.0";
    public boolean enabled = true;
    public int chargeTicks = 20;
    public int cooldownSeconds = 12;
    public double healRatio = 0.15;
    public double statCopyRatio = 0.04;
    public double decayPerUse = 0.02;
    public int maxUses = 60;
    public double maxBonusBaseStatRatio = 1.0;
    public double targetHpThreshold = 0.15;
    public double maxTargetBpRatio = 2.0;
    public double masteryPerAssimilation = 2.0;
    public int alphaRequiredUses = 50;
    public List<String> boostedStats = new ArrayList<>(List.of("STR", "SKP", "PWR", "DEF", "STM"));

    public PlayerCfg player = new PlayerCfg();
    public BiomassCfg biomass = new BiomassCfg();
    public ResilienceCfg resilience = new ResilienceCfg();
    public FleshbeatsCfg fleshbeats = new FleshbeatsCfg();
    public ProtectedTargetsCfg protectedTargets = new ProtectedTargetsCfg();

    public static class PlayerCfg {
        public boolean enabled = true;
        public double healRatio = 0.10;
        public double statCopyRatio = 0.015;
        public double targetHpThreshold = 0.15;
        public double minBattlePowerRatio = 0.50;
        public int perTargetCooldownSeconds = 1800;
        public int biomassGain = 2;
    }

    public static class ProtectedTargetsCfg {
        public boolean protectPassiveMobs = true;
        public boolean protectMerchants = true;
        public boolean protectResidentTag = true;
        public List<String> entityIds = new ArrayList<>(List.of(
                "dmzsparking:saiyan_resident",
                "dmzsparking:namek_resident",
                "dmzsparking:fighter",
                "dmzsparking:companion",
                "dragonminez:quest_npc",
                "dragonminez:namek_trader",
                "dragonminez:namek_warrior",
                "dragonminez:cc_namekian",
                "dragonminez:demon_villager",
                "dragonminez:time_patroller"
        ));
    }

    public static class BiomassCfg {
        public int max = 9;
        public double meleePerPoint = 0.01;
        public double damageReductionPerPoint = 0.005;
        public double regenPerPointPerSecond = 0.0005;
        public int hungerSeconds = 300;
        public int starvePenaltySeconds = 30;
        public int weaknessAmplifier = 0;
    }

    public static class ResilienceCfg {
        public boolean enabled = true;
        public double damageReduction = 0.10;
        public int durationSeconds = 60;
    }

    public static class FleshbeatsCfg {
        public boolean enabled = true;
        public int biomassCost = 3;
        public int max = 2;
        public double baseStatRatio = 0.20;
        public double statRatioPerBiomass = 0.02;
        public double ownerPenalty = 0.10;
        public int cooldownSeconds = 60;
        public int lifetimeSeconds = 120;
    }

    private BiomassConfig() {
    }

    public static BiomassConfig get() {
        return instance;
    }

    public static void reload() {
        if (Files.notExists(PATH)) {
            instance = new BiomassConfig();
            instance.sanitize();
            save(instance);
            return;
        }

        try (Reader reader = Files.newBufferedReader(PATH)) {
            BiomassConfig loaded = GSON.fromJson(reader, BiomassConfig.class);
            if (loaded != null) {
                loaded.sanitize();
                instance = loaded;
            }
        } catch (Exception e) {
            DmzFleshborn.LOGGER.error("Could not read {}; keeping the previous Fleshborn settings.", PATH, e);
        }
    }

    private static void save(BiomassConfig config) {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (Exception e) {
            DmzFleshborn.LOGGER.error("Could not write {}", PATH, e);
        }
    }

    private void sanitize() {
        if (player == null) player = new PlayerCfg();
        if (biomass == null) biomass = new BiomassCfg();
        if (resilience == null) resilience = new ResilienceCfg();
        if (fleshbeats == null) fleshbeats = new FleshbeatsCfg();
        if (protectedTargets == null) protectedTargets = new ProtectedTargetsCfg();
        if (protectedTargets.entityIds == null) {
            protectedTargets.entityIds = new ProtectedTargetsCfg().entityIds;
        }
        if (boostedStats == null || boostedStats.isEmpty()) {
            boostedStats = new ArrayList<>(List.of("STR", "SKP", "PWR", "DEF", "STM"));
        }

        chargeTicks = clamp(chargeTicks, 0, 200);
        cooldownSeconds = clamp(cooldownSeconds, 0, 3600);
        healRatio = clamp01(healRatio);
        statCopyRatio = clamp01(statCopyRatio);
        decayPerUse = clamp01(decayPerUse);
        maxUses = clamp(maxUses, 1, 10_000);
        maxBonusBaseStatRatio = clamp(maxBonusBaseStatRatio, 0.05, 10.0);
        targetHpThreshold = clamp01(targetHpThreshold);
        maxTargetBpRatio = clamp(maxTargetBpRatio, 0.1, 100.0);
        masteryPerAssimilation = clamp(masteryPerAssimilation, 0.0, 100.0);
        alphaRequiredUses = clamp(alphaRequiredUses, 0, 10_000);

        player.healRatio = clamp01(player.healRatio);
        player.statCopyRatio = clamp01(player.statCopyRatio);
        player.targetHpThreshold = clamp01(player.targetHpThreshold);
        player.minBattlePowerRatio = clamp(player.minBattlePowerRatio, 0.0, 100.0);
        player.perTargetCooldownSeconds = clamp(player.perTargetCooldownSeconds, 0, 86_400);
        player.biomassGain = clamp(player.biomassGain, 0, 100);

        biomass.max = clamp(biomass.max, 1, 100);
        biomass.meleePerPoint = clamp(biomass.meleePerPoint, 0.0, 10.0);
        biomass.damageReductionPerPoint = clamp(biomass.damageReductionPerPoint, 0.0, 1.0);
        biomass.regenPerPointPerSecond = clamp(biomass.regenPerPointPerSecond, 0.0, 1.0);
        biomass.hungerSeconds = clamp(biomass.hungerSeconds, 10, 86_400);
        biomass.starvePenaltySeconds = clamp(biomass.starvePenaltySeconds, 1, 3600);
        biomass.weaknessAmplifier = clamp(biomass.weaknessAmplifier, 0, 4);

        resilience.damageReduction = clamp01(resilience.damageReduction);
        resilience.durationSeconds = clamp(resilience.durationSeconds, 0, 3600);

        fleshbeats.biomassCost = clamp(fleshbeats.biomassCost, 0, 100);
        fleshbeats.max = clamp(fleshbeats.max, 0, 32);
        fleshbeats.baseStatRatio = clamp(fleshbeats.baseStatRatio, 0.0, 10.0);
        fleshbeats.statRatioPerBiomass = clamp(fleshbeats.statRatioPerBiomass, 0.0, 1.0);
        fleshbeats.ownerPenalty = clamp(fleshbeats.ownerPenalty, 0.0, 1.0);
        fleshbeats.cooldownSeconds = clamp(fleshbeats.cooldownSeconds, 0, 3600);
        fleshbeats.lifetimeSeconds = clamp(fleshbeats.lifetimeSeconds, 1, 86_400);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp01(double value) {
        return clamp(value, 0.0, 1.0);
    }
}
