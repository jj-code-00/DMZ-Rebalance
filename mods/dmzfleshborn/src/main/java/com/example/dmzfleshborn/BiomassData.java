package com.example.dmzfleshborn;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class BiomassData {
    public static final String TAG_USES = "dmzfleshborn_uses";
    public static final String TAG_BIOMASS = "dmzfleshborn_biomass";
    public static final String TAG_LAST_CONSUME = "dmzfleshborn_last_consume";
    public static final String TAG_ADAPT_UNTIL = "dmzfleshborn_adapt_until";
    public static final String TAG_BEATS = "dmzfleshborn_beats";

    private BiomassData() {
    }

    public static int getUses(ServerPlayer player) {
        return Math.max(0, player.getPersistentData().getInt(TAG_USES));
    }

    public static void setUses(ServerPlayer player, int value) {
        player.getPersistentData().putInt(TAG_USES, Math.max(0, value));
    }

    public static int getBiomass(ServerPlayer player) {
        return Math.max(0, player.getPersistentData().getInt(TAG_BIOMASS));
    }

    public static void setBiomass(ServerPlayer player, int value) {
        int max = BiomassConfig.get().biomass.max;
        player.getPersistentData().putInt(TAG_BIOMASS, Math.max(0, Math.min(max, value)));
    }

    public static void addBiomass(ServerPlayer player, int delta) {
        setBiomass(player, getBiomass(player) + delta);
    }

    public static long getLastConsume(ServerPlayer player) {
        return player.getPersistentData().getLong(TAG_LAST_CONSUME);
    }

    public static void setLastConsume(ServerPlayer player, long epochMillis) {
        player.getPersistentData().putLong(TAG_LAST_CONSUME, epochMillis);
    }

    public static long getAdaptUntil(ServerPlayer player) {
        return player.getPersistentData().getLong(TAG_ADAPT_UNTIL);
    }

    public static void setAdaptUntil(ServerPlayer player, long epochMillis) {
        player.getPersistentData().putLong(TAG_ADAPT_UNTIL, epochMillis);
    }

    public static boolean isAlphaUnlocked(ServerPlayer player) {
        return getUses(player) >= BiomassConfig.get().alphaRequiredUses;
    }

    public static List<UUID> getBeats(ServerPlayer player) {
        List<UUID> out = new ArrayList<>();
        ListTag list = player.getPersistentData().getList(TAG_BEATS, 8);
        for (int i = 0; i < list.size(); i++) {
            try {
                out.add(UUID.fromString(list.getString(i)));
            } catch (IllegalArgumentException ignored) {
                // A corrupt entry should not take the whole list down.
            }
        }
        return out;
    }

    public static void setBeats(ServerPlayer player, List<UUID> ids) {
        ListTag list = new ListTag();
        for (UUID id : ids) {
            list.add(list.size(), StringTag.valueOf(id.toString()));
        }
        player.getPersistentData().put(TAG_BEATS, list);
    }

    public static void copy(ServerPlayer from, ServerPlayer to) {
        CompoundTag source = from.getPersistentData();
        CompoundTag target = to.getPersistentData();
        target.putInt(TAG_USES, source.getInt(TAG_USES));
        target.putInt(TAG_BIOMASS, source.getInt(TAG_BIOMASS));
        target.putLong(TAG_LAST_CONSUME, source.getLong(TAG_LAST_CONSUME));
        target.putLong(TAG_ADAPT_UNTIL, source.getLong(TAG_ADAPT_UNTIL));
        target.put(TAG_BEATS, new ListTag());
    }
}
