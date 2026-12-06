package com.example.dmzhtcfilter;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.logging.LogUtils;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

/**
 * Keeps Sparking open-world foes out of Zero's HTC training-copy menu.
 *
 * <p>Sparking tags every mob it spawns through {@code Foes.add} with the
 * persistent-data key {@code dmzsparking_openworld_foe}. Zero's
 * {@code Training.loggable} already refuses to log any mob that carries
 * {@code dmzzero_rival_shadow}. Setting that key on an open-world mob before
 * Zero's LOWEST-priority death handler runs means random packs, villains,
 * outposts, bounties and rematches never enter the per-player training log.
 *
 * <p>Existing logs are pruned on login by entity id, using the current
 * {@code [zones]} foes/bosses lists from {@code dmzsparking/openworld.toml}.
 * Story bosses are untouched: they come from completed quests, not this log.
 */
@Mod(DmzHtcFilter.MODID)
@Mod.EventBusSubscriber(modid = DmzHtcFilter.MODID)
public final class DmzHtcFilter {
    public static final String MODID = "dmzhtcfilter";

    private static final String OPENWORLD_KEY = "dmzsparking_openworld_foe";
    private static final String RIVAL_KEY = "dmzzero_rival_shadow";
    private static final String PERSISTED_ROOT = "PlayerPersisted";
    private static final String ZERO_ROOT = "dmzzero";
    private static final String TRAINING_LOG = "trainingLog";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> OPENWORLD_IDS = new HashSet<>();
    private static boolean idsLoaded;

    /**
     * Runs at HIGHEST, before Zero's Training.onKill at LOWEST.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (dead.level().isClientSide()) {
            return;
        }
        if (dead.getPersistentData().contains(OPENWORLD_KEY)) {
            dead.getPersistentData().putBoolean(RIVAL_KEY, true);
        }
    }

    /**
     * Drops existing open-world entries from the player's training log.
     * New entries cannot appear because onLivingDeath marks the mob first.
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        Set<String> openworld = openworldIds();
        if (openworld.isEmpty()) {
            return;
        }

        CompoundTag persisted = player.getPersistentData().getCompound(PERSISTED_ROOT);
        CompoundTag zero = persisted.getCompound(ZERO_ROOT);
        ListTag log = zero.getList(TRAINING_LOG, Tag.TAG_COMPOUND);
        if (log.isEmpty()) {
            return;
        }

        ListTag kept = new ListTag();
        int removed = 0;
        for (int i = 0; i < log.size(); i++) {
            CompoundTag entry = log.getCompound(i);
            String id = entry.getString("id");
            if (openworld.contains(id)) {
                removed++;
            } else {
                kept.add(entry);
            }
        }

        if (removed == 0) {
            return;
        }

        zero.put(TRAINING_LOG, kept);
        persisted.put(ZERO_ROOT, zero);
        player.getPersistentData().put(PERSISTED_ROOT, persisted);
        LOGGER.info("[dmzhtcfilter] pruned {} open-world entr{} from {}'s HTC training log",
                removed, removed == 1 ? "y" : "ies", player.getGameProfile().getName());
    }

    private static Set<String> openworldIds() {
        if (idsLoaded) {
            return OPENWORLD_IDS;
        }
        idsLoaded = true;

        Path path = FMLPaths.CONFIGDIR.get().resolve("dmzsparking/openworld.toml");
        if (!Files.isRegularFile(path)) {
            LOGGER.warn("[dmzhtcfilter] {} is missing; existing HTC log entries will not be pruned", path);
            return OPENWORLD_IDS;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            UnmodifiableConfig config = TomlFormat.instance().createParser().parse(reader);
            Object raw = config.get("zones.list");
            if (raw instanceof List<?> lines) {
                for (Object line : lines) {
                    if (line instanceof String text) {
                        addZoneIds(text);
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.warn("[dmzhtcfilter] could not read {}; existing HTC log entries will not be pruned",
                    path, exception);
        }

        if (!OPENWORLD_IDS.isEmpty()) {
            LOGGER.info("[dmzhtcfilter] loaded {} open-world foe/boss ids", OPENWORLD_IDS.size());
        }
        return OPENWORLD_IDS;
    }

    /**
     * Zone line format: id|dimension|biomes|foes|bosses. Only the last two
     * fields are entity ids.
     */
    private static void addZoneIds(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length < 5) {
            return;
        }
        Collections.addAll(OPENWORLD_IDS, splitIds(parts[3]));
        Collections.addAll(OPENWORLD_IDS, splitIds(parts[4]));
    }

    private static String[] splitIds(String field) {
        if (field == null || field.isBlank()) {
            return new String[0];
        }
        String[] raw = field.split(",");
        List<String> out = new ArrayList<>(raw.length);
        for (String id : raw) {
            String trimmed = id.trim();
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out.toArray(new String[0]);
    }
}
