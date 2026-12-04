package com.example.dmzabsorbcap;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config for the absorption cap addon.
 *
 * <p>Alternate Passives computes the flat part of an absorption as
 * {@code min(snapshot, maxTotalStats) * ratio}. At the 35k level cap a saga
 * character snapshot reaches the 210k ceiling, so a single absorb could grant
 * far more than the racial budget. This addon clamps only the final flat part;
 * the percentage multiplier is bounded separately by statCopyRatio.
 */
public final class Config {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.IntValue MAX_FLAT_BONUS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Cap the flat stat bonus granted by a single absorption slot.").push("absorption");

        ENABLED = builder
                .comment("When false, the addon does nothing.")
                .define("enabled", true);

        MAX_FLAT_BONUS = builder
                .comment(
                        "Maximum flat STR/SKP/PWR granted by one active absorption slot.",
                        "At the 35k stat cap, 10000 is about +28% flat before the percentage multiplier.",
                        "Lower it if dual-slot absorption feels too strong."
                )
                .defineInRange("maxFlatBonus", 10000, 0, 1000000);

        builder.pop();
        SPEC = builder.build();
    }

    private Config() {
    }

    public static boolean enabled() {
        try {
            return ENABLED.get();
        } catch (Exception ignored) {
            return true;
        }
    }

    public static int maxFlatBonus() {
        try {
            return MAX_FLAT_BONUS.get();
        } catch (Exception ignored) {
            return 10000;
        }
    }
}
