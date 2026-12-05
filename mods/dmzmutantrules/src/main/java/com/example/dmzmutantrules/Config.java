package com.example.dmzmutantrules;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Mutant acquisition and legendary-form borrowing.
 *
 * <p>DragonMineZ already rolls a mutant once when the character is created, but
 * it also runs a periodic lottery and caps the creation roll with the global
 * {@code mutant.maxHolders}. It also treats a full/active rage meter as a free
 * legendary skill level, letting a mutant use forms above their real
 * {@code legendaryforms} level. This addon changes only those two behaviours.
 */
public final class Config {
    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue ROLL_ONLY_ON_CREATION;
    private static final ForgeConfigSpec.BooleanValue INDEPENDENT_CREATION_ROLL;
    private static final ForgeConfigSpec.BooleanValue ALLOW_LEGENDARY_BORROW;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Mutant acquisition and legendary-form borrowing.").push("mutant");

        ROLL_ONLY_ON_CREATION = builder
                .comment(
                        "true = a mutant can only be rolled when the character is created; the periodic lottery does nothing.",
                        "false = DragonMineZ's periodic lottery runs as before."
                )
                .define("rollOnlyOnCreation", true);

        INDEPENDENT_CREATION_ROLL = builder
                .comment(
                        "true = every new character rolls the configured chance independently; the global mutant.maxHolders cap is ignored for that creation roll.",
                        "With this on, the periodic lottery (if re-enabled) also stops once the holder count passes mutant.maxHolders.",
                        "false = the creation roll respects mutant.maxHolders from dragonminez/general-server.json."
                )
                .define("independentCreationRoll", true);

        ALLOW_LEGENDARY_BORROW = builder
                .comment(
                        "true = a mutant with a full/active rage meter may use legendary forms one skill level above their actual legendaryforms level.",
                        "false = mutants can only use legendary forms their actual legendaryforms skill unlocks."
                )
                .define("allowLegendaryBorrow", false);

        builder.pop();
        SPEC = builder.build();
    }

    private Config() {
    }

    public static boolean rollOnlyOnCreation() {
        try {
            return ROLL_ONLY_ON_CREATION.get();
        } catch (Exception ignored) {
            return true;
        }
    }

    public static boolean independentCreationRoll() {
        try {
            return INDEPENDENT_CREATION_ROLL.get();
        } catch (Exception ignored) {
            return true;
        }
    }

    public static boolean allowLegendaryBorrow() {
        try {
            return ALLOW_LEGENDARY_BORROW.get();
        } catch (Exception ignored) {
            return false;
        }
    }
}
