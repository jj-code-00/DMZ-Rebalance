package com.example.dmzventrue;

import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.Character;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * One-time appearance migration for Ventrue characters created before the race
 * switched from body type 0 (vanilla player skin) to body type 1 (DragonMineZ
 * human body). It does not re-run after the player has been migrated once, so a
 * later deliberate body-type choice is left alone.
 */
@Mod.EventBusSubscriber(modid = DmzVentrue.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VentrueAppearanceFix {
    private static final String MIGRATION_TAG = "dmzventrue_bodytype_migrated";

    private VentrueAppearanceFix() {
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        if (player.getPersistentData().getBoolean(MIGRATION_TAG)) {
            return;
        }

        StatsProvider.get(StatsCapability.INSTANCE, player).ifPresent(data -> {
            Character character = data.getCharacter();
            if (character == null || !"ventrue".equalsIgnoreCase(character.getRaceName())) {
                return;
            }
            if (character.getBodyType() == 0) {
                character.setBodyType(1);
                NetworkHandler.sendToPlayer(new StatsSyncS2C(player), player);
            }
            player.getPersistentData().putBoolean(MIGRATION_TAG, true);
        });
    }
}
