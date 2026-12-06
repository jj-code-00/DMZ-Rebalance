package com.example.dmzfleshborn.client;

/**
 * Client-side mirror of the player's biomass state. Populated by
 * {@link com.example.dmzfleshborn.network.BiomassStateS2C}; used by the Alpha
 * gate mixin so the locked form does not appear in the client's form cycle.
 */
public final class ClientBiomassState {
    private static volatile int uses;
    private static volatile int biomass;
    private static volatile boolean alphaUnlocked;

    private ClientBiomassState() {
    }

    public static void set(int newUses, int newBiomass, boolean unlocked) {
        uses = Math.max(0, newUses);
        biomass = Math.max(0, newBiomass);
        alphaUnlocked = unlocked;
    }

    public static int getUses() {
        return uses;
    }

    public static int getBiomass() {
        return biomass;
    }

    public static boolean isAlphaUnlocked() {
        return alphaUnlocked;
    }
}
