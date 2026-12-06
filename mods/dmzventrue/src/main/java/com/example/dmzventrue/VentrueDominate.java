package com.example.dmzventrue;

import com.dmzrevamp.racial.CustomRacialSkill;
import com.dmzrevamp.racial.PersistentRacialCooldown;
import com.dragonminez.common.combat.logic.player.TargetHelper;
import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.init.MainEffects;
import com.dragonminez.common.init.entities.MastersEntity;
import com.dragonminez.common.init.entities.PunchMachineEntity;
import com.dragonminez.common.stats.StatsData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ventrue active racial: Dominate.
 *
 * A short telegraphed command that roots and weakens a single target, then heals
 * the Ventrue for a small share of maximum health. It is control and sustain,
 * not a damage nuke.
 */
public final class VentrueDominate implements CustomRacialSkill {
    private static final String COOLDOWN_KEY = "VentrueDominate";
    private static final String LAST_USE_TAG = "dmzventrue_dominate_last_use";
    private static final int COOLDOWN_SECONDS = 60;
    private static final int CHARGE_TICKS = 20;
    private static final double RANGE = 8.0D;
    private static final int STUN_TICKS = 25;
    private static final int WEAKNESS_TICKS = 100;
    private static final float HEAL_FRACTION = 0.06F;

    @Override
    public String id() {
        return "ventrue";
    }

    @Override
    public String cooldownKey() {
        return COOLDOWN_KEY;
    }

    @Override
    public boolean showsRacialActionButton(StatsData data) {
        var server = ConfigManager.getServerConfig();
        return server != null
                && server.getRacialSkills() != null
                && Boolean.TRUE.equals(server.getRacialSkills().getEnableRacialSkills());
    }

    @Override
    public Integer getActionCharge(ServerPlayer player, StatsData data) {
        return CHARGE_TICKS;
    }

    @Override
    public Boolean performAction(ServerPlayer player, StatsData data) {
        if (PersistentRacialCooldown.isActive(player, data, COOLDOWN_KEY, LAST_USE_TAG, COOLDOWN_SECONDS)) {
            player.displayClientMessage(Component.translatable("message.dmzventrue.cooldown"), true);
            return true;
        }

        LivingEntity target = findTarget(player);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.dmzventrue.no_target"), true);
            return true;
        }

        target.addEffect(new MobEffectInstance(MainEffects.STUN.get(), STUN_TICKS, 0, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WEAKNESS_TICKS, 1, false, true, true));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, WEAKNESS_TICKS, 0, false, false, true));

        player.heal(player.getMaxHealth() * HEAL_FRACTION);
        PersistentRacialCooldown.markUsed(player, data, COOLDOWN_KEY, LAST_USE_TAG, COOLDOWN_SECONDS);
        player.displayClientMessage(Component.translatable("message.dmzventrue.success"), true);
        return true;
    }

    private static LivingEntity findTarget(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(RANGE));
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.0D);

        List<Entity> candidates = player.level().getEntities(
                player,
                searchBox,
                entity -> entity instanceof LivingEntity && !entity.isSpectator() && entity.isAlive()
        );

        for (Entity entity : candidates) {
            if (!(entity instanceof LivingEntity living) || living == player) {
                continue;
            }
            if (living instanceof MastersEntity || living instanceof PunchMachineEntity) {
                continue;
            }
            if (TargetHelper.getRelation(player, living) == TargetHelper.Relation.FRIENDLY) {
                continue;
            }
            if (!player.hasLineOfSight(living)) {
                continue;
            }

            AABB targetBox = living.getBoundingBox().inflate(living.getPickRadius());
            if (targetBox.contains(start) || targetBox.clip(start, end).isPresent()) {
                return living;
            }
        }

        return null;
    }
}
