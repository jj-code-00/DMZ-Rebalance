package com.example.dmzko;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config for the knockout-wake addon.
 *
 * <p>DragonMineZ's knocked-down state is a timer, not a health check: a Senzu bean
 * refills HP but the player stays down until {@code KnockdownDuration} runs out.
 * This addon clears the knockdown through DragonMineZ's own release path once HP is
 * full, so the rule is "full health = back on your feet".
 */
public final class Config {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.BooleanValue INCLUDE_WORLD_BOSSES;
    private static final ForgeConfigSpec.BooleanValue INCLUDE_CAPTURES;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Knocked-down recovery for DragonMineZ.").push("knockout");

        ENABLED = builder
                .comment(
                        "Wake a knocked-down player when their health reaches full.",
                        "A Senzu bean (or any other full heal) ends the knockout instead of leaving the player down",
                        "until the KnockdownDuration timer runs out."
                )
                .define("enabled", true);

        INCLUDE_WORLD_BOSSES = builder
                .comment(
                        "Also clear a world-boss knockout when health reaches full.",
                        "Leave false: a world-boss knockout uses the raid lives/revive flow and is re-applied every tick.",
                        "Turning this on would let a Senzu bean bypass the raid revive rules.",
                        "Normal knockdowns (Zenkai, sparring, Baba, ...) still wake inside a boss fight."
                )
                .define("includeWorldBosses", false);

        INCLUDE_CAPTURES = builder
                .comment(
                        "Also free capture knockdowns when health reaches full.",
                        "Capture knockdowns (Majin absorption, Namek assimilation) are marked by the absence of the",
                        "KnockdownInvulnerability cooldown. Leave false so a Senzu cannot escape an active capture."
                )
                .define("includeCaptures", false);

        builder.pop();
        SPEC = builder.build();
    }

    public static boolean enabled() {
        try {
            return ENABLED.get();
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    public static boolean includeWorldBosses() {
        try {
            return INCLUDE_WORLD_BOSSES.get();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    public static boolean includeCaptures() {
        try {
            return INCLUDE_CAPTURES.get();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private Config() {
    }
}
