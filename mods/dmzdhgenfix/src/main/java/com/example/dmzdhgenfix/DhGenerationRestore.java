package com.example.dmzdhgenfix;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Re-enables Distant Horizons' distant generator after DMZ Sparking switched it
 * off in space or in a ship interior.
 *
 * <p>Runs at {@link EventPriority#LOWEST} so the dimension-change tick is
 * processed after Sparking's own {@code DistantHorizonsView} handler.
 *
 * <p>Everything DH-related is reflective: the mod has no compile-time
 * dependency on Distant Horizons and simply disables itself if the API shape
 * ever changes.
 */
@Mod.EventBusSubscriber(modid = DmzDhGenFix.MODID, value = Dist.CLIENT)
public final class DhGenerationRestore {

    private static final Logger LOGGER = LogUtils.getLogger();

    /** Dimensions in which DMZ Sparking intentionally stops Distant Horizons. */
    private static final Set<ResourceLocation> BLACKOUT = Set.of(
            ResourceLocation.fromNamespaceAndPath("dmzsparking", "space"),
            ResourceLocation.fromNamespaceAndPath("dmzsparking", "ship_interiors"));

    /** Fallback if DistantHorizons.toml cannot be read. */
    private static final String DEFAULT_PLAN = "SURFACE_THEN_CHUNKS";

    /** Ticks to wait after the dimension change so Sparking's clear() has settled. */
    private static final int SETTLE_TICKS = 3;

    private static final Pattern PLAN_LINE =
            Pattern.compile("^\\s*generatorPlan\\s*=\\s*\"([A-Za-z_]+)\"");

    private static boolean initialised;
    private static boolean inert;
    private static boolean broken;

    private static ResourceLocation lastDimension;
    private static ResourceLocation lastBlackout;
    private static int settleTicks;
    private static int settleRetries;
    private static boolean enablePending;
    private static String preferredPlan = DEFAULT_PLAN;
    private static boolean warnedDisabled;

    private DhGenerationRestore() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!initialised) {
            init();
        }
        if (inert || broken) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            lastDimension = null;
            settleTicks = 0;
            enablePending = false;
            return;
        }

        ResourceLocation here = mc.level.dimension().location();

        if (!here.equals(lastDimension)) {
            ResourceLocation previous = lastDimension;
            lastDimension = here;
            settleTicks = 0;
            enablePending = false;

            if (previous != null && BLACKOUT.contains(previous) && !BLACKOUT.contains(here)) {
                if (armRestore(previous)) {
                    settleTicks = SETTLE_TICKS;
                    settleRetries = 0;
                }
            }
        }

        // Never re-enable while the player is still in a Sparking blackout dimension.
        if (BLACKOUT.contains(here)) {
            settleTicks = 0;
            enablePending = false;
            return;
        }

        if (enablePending) {
            enablePending = false;
            if (setPlan(preferredPlan)) {
                settleRetries = 0;
                LOGGER.info("[dmzdhgenfix] Restored Distant Horizons generation ({}) after leaving {}.",
                        preferredPlan, lastBlackout);
            }
            return;
        }

        if (settleTicks > 0) {
            settleTicks--;
            if (settleTicks == 0) {
                if (setPlan("DISABLED")) {
                    // The next tick turns it back on; the two-step change is what makes
                    // DH rebuild the world generation queue.
                    enablePending = true;
                } else if (!broken && settleRetries++ < 3) {
                    settleTicks = SETTLE_TICKS;
                } else {
                    settleRetries = 0;
                }
            }
        }
    }

    private static void init() {
        initialised = true;
        if (!ModList.get().isLoaded("distanthorizons")) {
            inert = true;
            return;
        }
        if (!ModList.get().isLoaded("dmzsparking")) {
            inert = true;
            return;
        }
        LOGGER.info("[dmzdhgenfix] Armed: will restore Distant Horizons generation after space/ship interiors.");
    }

    /**
     * Reads the player's real generator preference from the DH config file and
     * decides whether a restore is wanted.
     *
     * @return true if the off -> on transition should be performed
     */
    private static boolean armRestore(ResourceLocation blackoutDimension) {
        String plan = readConfiguredPlan();
        if (plan == null) {
            plan = DEFAULT_PLAN;
        }
        if ("DISABLED".equalsIgnoreCase(plan)) {
            if (!warnedDisabled) {
                warnedDisabled = true;
                LOGGER.info("[dmzdhgenfix] Distant generation is disabled in DistantHorizons.toml; leaving it alone.");
            }
            return false;
        }
        preferredPlan = plan;
        lastBlackout = blackoutDimension;
        return true;
    }

    private static String readConfiguredPlan() {
        try {
            Path config = FMLPaths.CONFIGDIR.get().resolve("DistantHorizons.toml");
            if (!Files.isRegularFile(config)) {
                return null;
            }
            for (String line : Files.readAllLines(config, StandardCharsets.UTF_8)) {
                Matcher matcher = PLAN_LINE.matcher(line);
                if (matcher.find()) {
                    return matcher.group(1);
                }
            }
        } catch (Exception e) {
            LOGGER.warn("[dmzdhgenfix] Could not read DistantHorizons.toml ({}); assuming {}.",
                    e.toString(), DEFAULT_PLAN);
        }
        return null;
    }

    private static boolean setPlan(String planName) {
        Object configValue;
        try {
            configValue = generatorPlanConfig();
        } catch (Throwable t) {
            broken = true;
            LOGGER.warn("[dmzdhgenfix] Distant Horizons API did not answer as expected ({}); leaving DH alone.",
                    t.toString());
            return false;
        }
        if (configValue == null) {
            // DH is still starting up; the caller retries a few ticks later.
            return false;
        }

        try {
            Object planValue = findEnumConstant(
                    "com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan", planName);
            if (planValue == null) {
                throw new IllegalStateException("unknown generator plan " + planName);
            }

            Class<?> valueInterface = Class.forName(
                    "com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue");
            try {
                // Non-deprecated overload: lets DH attribute the change to this mod.
                Method setValue = valueInterface.getMethod("setValue", Object.class, String.class);
                setValue.invoke(configValue, planValue, "dmzdhgenfix");
            } catch (NoSuchMethodException e) {
                Method setValue = valueInterface.getMethod("setValue", Object.class);
                setValue.invoke(configValue, planValue);
            }
            return true;
        } catch (Throwable t) {
            broken = true;
            LOGGER.warn("[dmzdhgenfix] Distant Horizons refused the generation plan change ({}); leaving DH alone.",
                    t.toString());
            return false;
        }
    }

    private static Object generatorPlanConfig() throws Exception {
        Object configs = Class.forName("com.seibel.distanthorizons.api.DhApi$Delayed")
                .getField("configs")
                .get(null);
        if (configs == null) {
            return null;
        }
        Class<?> configInterface = Class.forName(
                "com.seibel.distanthorizons.api.interfaces.config.IDhApiConfig");
        Object generator = configInterface.getMethod("worldGenerator").invoke(configs);
        Class<?> worldGenInterface = Class.forName(
                "com.seibel.distanthorizons.api.interfaces.config.both.IDhApiWorldGenerationConfig");
        return worldGenInterface.getMethod("GeneratorPlan").invoke(generator);
    }

    private static Object findEnumConstant(String className, String constantName) throws Exception {
        Class<?> enumClass = Class.forName(className);
        for (Object constant : enumClass.getEnumConstants()) {
            if (constant instanceof Enum<?> e && e.name().equals(constantName)) {
                return constant;
            }
        }
        return null;
    }
}
