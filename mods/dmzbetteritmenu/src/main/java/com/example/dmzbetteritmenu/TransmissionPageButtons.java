package com.example.dmzbetteritmenu;

import com.mojang.logging.LogUtils;
import com.yami.dmzsparking.client.menu.frame.PlateKit;
import com.yami.dmzsparking.client.menu.SlantButton;
import com.yami.dmzsparking.menu.FrameRules;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Adds the DMZ BetterIT "Waypoints" and "Friends" buttons to Sparking's transmission page.
 *
 * <p>DMZ BetterIT hooks {@code ScreenEvent.Init.Post} for
 * {@code com.dragonminez.client.gui.InstantTransmissionScreen}, but DMZ Sparking cancels the
 * {@code ScreenEvent.Opening} of that screen and swaps in
 * {@code com.yami.dmzsparking.client.menu.frame.TransmissionPage} before it ever initialises.
 * The BetterIT screens are still reachable - only their entry points were lost - so this handler
 * re-adds two small page-style buttons in the free strip between the side plates and the page row.
 */
@Mod.EventBusSubscriber(modid = DmzBetterItMenu.MODID, value = Dist.CLIENT)
public final class TransmissionPageButtons {
    private static final Logger LOG = LogUtils.getLogger();

    /** Sparking's replacement for the DragonMineZ Instant Transmission screen. */
    private static final String SPARKING_TRANSMISSION_PAGE = "com.yami.dmzsparking.client.menu.frame.TransmissionPage";
    /** DMZ BetterIT screens (dmzbetterit), opened reflectively so this addon loads without it. */
    private static final String BETTER_IT_SCREENS = "com.dmzwaypoints.client.gui.";

    private static final int BUTTON_HEIGHT = 11;
    private static final int BUTTON_GAP = 6;
    private static final float BUTTON_SCALE = 0.7F;

    private TransmissionPageButtons() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (!screen.getClass().getName().equals(SPARKING_TRANSMISSION_PAGE)) {
            return;
        }

        if (!ModList.get().isLoaded("dmzbetterit")) {
            return;
        }

        int uiWidth = uiDimension(screen, "getUiWidth");
        int uiHeight = uiDimension(screen, "getUiHeight");
        if (uiWidth <= 0 || uiHeight <= 0) {
            return;
        }

        // Same boxes the page itself lays out; the strip just under the side plates is free
        // (the page tabs sit above it, the area/page bars start at uiHeight - 50).
        int y = FrameRules.plates(uiWidth, uiHeight).left().bottom();

        Component waypoints = Component.literal("Waypoints");
        Component friends = Component.literal("Friends");
        int waypointsWidth = PlateKit.widthFor(waypoints, BUTTON_SCALE);
        int friendsWidth = PlateKit.widthFor(friends, BUTTON_SCALE);
        int x = (uiWidth - (waypointsWidth + BUTTON_GAP + friendsWidth)) / 2;

        event.addListener(
                PlateKit.button(
                        x, y, waypointsWidth, BUTTON_HEIGHT, waypoints, SlantButton.Look.PAGE,
                        () -> open(BETTER_IT_SCREENS + "WaypointScreen"), BUTTON_SCALE));
        event.addListener(
                PlateKit.button(
                        x + waypointsWidth + BUTTON_GAP, y, friendsWidth, BUTTON_HEIGHT, friends, SlantButton.Look.PAGE,
                        () -> open(BETTER_IT_SCREENS + "FriendScreen"), BUTTON_SCALE));
    }

    private static void open(String className) {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            Screen screen = (Screen) Class.forName(className).getDeclaredConstructor().newInstance();
            minecraft.setScreen(screen);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOG.warn("[BetterIT Menu] could not open {}: {}", className, e.toString());
        }
    }

    /**
     * The UI dimensions live on DragonMineZ' ScaledScreen, where they are protected, so read them
     * reflectively instead of depending on that class directly.
     */
    private static int uiDimension(Screen screen, String name) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Method method = type.getDeclaredMethod(name);
                method.setAccessible(true);
                return ((Number) method.invoke(screen)).intValue();
            } catch (NoSuchMethodException ignored) {
                // keep walking up the hierarchy
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOG.warn("[BetterIT Menu] {} unavailable: {}", name, e.toString());
                return -1;
            }
        }
        return -1;
    }
}
