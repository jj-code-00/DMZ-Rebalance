package com.example.dmzki;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config for the ki pacing addon.
 *
 * <p>Cooldowns are normally hard-coded in DragonMineZ (8-45 s for predefined
 * techniques, 10-600 s for custom techniques). This mod replaces the final
 * cooldown value at runtime, so the config is the only knob.
 */
public final class Config {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.IntValue COOLDOWN_TICKS;
    private static final ForgeConfigSpec.BooleanValue DISABLE_COOLDOWN_UPGRADES;
    private static final ForgeConfigSpec.BooleanValue EXCLUDE_COOLDOWN_LEVEL_FROM_UPGRADE_COUNT;
    private static final ForgeConfigSpec.DoubleValue CUSTOM_DAMAGE_MULTIPLIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Ki attack pacing for DragonMineZ.").push("ki");

        COOLDOWN_TICKS = builder
                .comment(
                        "Ticks of cooldown applied to every ki attack.",
                        "0 = the server-enforced minimum (1 tick). 20 = 1 second.",
                        "The charge multiplier still scales this: a 2-tick value becomes 2-4 ticks depending on charge."
                )
                .defineInRange("cooldownTicks", 2, 0, 200);

        DISABLE_COOLDOWN_UPGRADES = builder
                .comment(
                        "Hide the cooldown upgrade in the technique UI and reject the upgrade packet server-side.",
                        "Cooldown levels already bought become inert; they are not removed from player data."
                )
                .define("disableCooldownUpgrades", true);

        EXCLUDE_COOLDOWN_LEVEL_FROM_UPGRADE_COUNT = builder
                .comment(
                        "Do not count existing cooldown levels toward the XP cost of other technique upgrades.",
                        "Only matters for players who bought cooldown levels before the upgrade was hidden."
                )
                .define("excludeCooldownLevelFromUpgradeCount", true);

        CUSTOM_DAMAGE_MULTIPLIER = builder
                .comment(
                        "Damage multiplier applied only to custom (non-predefined) ki techniques.",
                        "Stacks with the per-type KiAttacks damageMultiplier in techniques.json.",
                        "It does not change ki cost, so it improves damage per point of ki for customs."
                )
                .defineInRange("customDamageMultiplier", 1.5D, 0.1D, 10.0D);

        builder.pop();
        SPEC = builder.build();
    }

    public static int cooldownTicks() {
        try {
            return COOLDOWN_TICKS.get();
        } catch (RuntimeException ignored) {
            return 2;
        }
    }

    public static boolean disableCooldownUpgrades() {
        try {
            return DISABLE_COOLDOWN_UPGRADES.get();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    public static boolean excludeCooldownLevelFromUpgradeCount() {
        try {
            return EXCLUDE_COOLDOWN_LEVEL_FROM_UPGRADE_COUNT.get();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    public static float customDamageMultiplier() {
        try {
            return CUSTOM_DAMAGE_MULTIPLIER.get().floatValue();
        } catch (RuntimeException ignored) {
            return 1.5F;
        }
    }

    private Config() {
    }
}
