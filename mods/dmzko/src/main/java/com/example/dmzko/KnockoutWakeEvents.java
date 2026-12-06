package com.example.dmzko;

import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.Cooldowns;
import com.dragonminez.server.events.players.combat.CombatEvent;
import com.dragonminez.server.world.worldboss.WorldBossManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Ends a DragonMineZ knocked-down state when the player's health reaches full.
 *
 * <p>DragonMineZ only clears the knockdown when {@code KnockdownDuration} expires
 * ({@code TickHandler.clearExpiredKnockdown}), or through an explicit
 * {@code CombatEvent.releaseKnockdown} call (revives, Sparking party rescue, ...).
 * A Senzu bean just heals to max, so the player lies there at 100% HP until the
 * timer ends. This handler calls the same release path as soon as a heal (or a
 * periodic safety scan) finds the player at full health.
 */
@Mod.EventBusSubscriber(modid = DmzKnockoutWake.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class KnockoutWakeEvents {
    private static final float FULL_HEALTH_EPSILON = 1.0E-4F;

    private KnockoutWakeEvents() {
    }

    /**
     * Immediate path: Senzu beans, food regen and other heal() calls fire this.
     * LOWEST priority so cancellations from other handlers (for example Sparking's
     * party-down heal block) are already visible.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0.0F) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.getHealth() + event.getAmount() < player.getMaxHealth() - FULL_HEALTH_EPSILON) {
            return;
        }
        tryWake(player);
    }

    /**
     * Safety net for heals applied through setHealth() rather than heal(), which do
     * not fire LivingHealEvent. Once every 10 ticks is enough for a 10-30 second
     * knockdown.
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.player instanceof ServerPlayer player) || player.level().isClientSide) {
            return;
        }
        if (player.tickCount % 10 != 0 || !isFullHealth(player)) {
            return;
        }
        tryWake(player);
    }

    private static boolean isFullHealth(ServerPlayer player) {
        return player.getHealth() >= player.getMaxHealth() - FULL_HEALTH_EPSILON;
    }

    private static void tryWake(ServerPlayer player) {
        if (!Config.enabled() || !isFullHealth(player)) {
            return;
        }
        StatsProvider.get(StatsCapability.INSTANCE, player).ifPresent(data -> tryWake(player, data));
    }

    private static void tryWake(ServerPlayer player, StatsData data) {
        if (!data.getStatus().isKnockedDown()) {
            return;
        }
        if (!Config.includeWorldBosses() && WorldBossManager.isKnockedOut(player)) {
            return;
        }
        if (!Config.includeCaptures() && !data.getCooldowns().hasCooldown(Cooldowns.KNOCKDOWN_INVULN)) {
            return;
        }
        CombatEvent.releaseKnockdown(player, data);
    }
}
