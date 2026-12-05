package com.example.dmzlockonparty.mixin;

import com.dragonminez.common.quest.PlayerQuestData;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.yami.dmzsparking.client.lockon.SparkingLockOn;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * DMZ Sparking owns lock-on (LockOnAcquireMixin cancels dragonminez's
 * LockOnEvent.toggleLock and SparkingLockOn.rank builds the target ring).
 * rank() only filters by ki-sense visibility and canHitEntity, so a party
 * member standing in the cone can outscore the mob you are fighting and steal
 * both the lock and the Alt+Z cycle.
 *
 * This mixin filters the ranked list at RETURN: players in the local player's
 * synced party are dropped while party PvP is off. With party PvP on they stay
 * targetable, so same-party duels keep working.
 *
 * Client-side only. Targets verified against dmzsparking-1.5.1 bytecode.
 */
@Mixin(value = SparkingLockOn.class, remap = false, priority = 2000)
public abstract class SparkingLockOnPartyMixin {

    @Inject(method = "rank", at = @At("RETURN"), require = 1, cancellable = true)
    private static void dmzlockonparty$skipPartyMembers(
            LocalPlayer player, CallbackInfoReturnable<List<LivingEntity>> cir) {
        List<LivingEntity> ranked = cir.getReturnValue();
        if (ranked == null || ranked.isEmpty()) {
            return;
        }

        StatsData data = StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
        if (data == null) {
            return;
        }

        PlayerQuestData quest = data.getPlayerQuestData();
        if (quest == null || quest.isPartyPvpEnabled()) {
            return;
        }

        List<UUID> members = quest.getPartyMemberIds();
        if (members == null || members.isEmpty()) {
            return;
        }

        List<LivingEntity> filtered = new ArrayList<>(ranked.size());
        for (LivingEntity candidate : ranked) {
            if (candidate instanceof Player other
                    && !other.getUUID().equals(player.getUUID())
                    && members.contains(other.getUUID())) {
                continue;
            }
            filtered.add(candidate);
        }

        if (filtered.size() != ranked.size()) {
            cir.setReturnValue(filtered);
        }
    }
}
