package com.example.dmzfleshborn;

import com.example.dmzfleshborn.network.BiomassStateS2C;
import com.dmzrevamp.racial.CustomRacialSkill;
import com.dmzrevamp.racial.PermanentRacialBonusHelper;
import com.dmzrevamp.racial.PersistentRacialCooldown;
import com.dmzrevamp.revamp.battlepower.AccurateMobBattlePowerCalculator;
import com.dmzrevamp.revamp.battlepower.CustomBattlePowerCalculator;
import com.dragonminez.common.combat.logic.player.TargetHelper;
import com.dragonminez.common.config.ConfigManager;
import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.init.entities.IBattlePower;
import com.dragonminez.common.init.entities.MastersEntity;
import com.dragonminez.common.init.entities.PunchMachineEntity;
import com.dragonminez.common.init.entities.worldboss.WorldBossEntity;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.Character;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Comparator;
import java.util.List;

public class BiomassRacialSkill implements CustomRacialSkill {
    private static final String COOLDOWN = "FleshbornBiomass";
    private static final String LAST_USE_TAG = "dmzfleshborn_biomass_last_use";
    private static final String TARGET_COOLDOWN_PREFIX = "FleshbornTarget_";
    private static final double REACH = 3.0D;

    @Override
    public String id() {
        return "biomass";
    }

    @Override
    public String cooldownKey() {
        return COOLDOWN;
    }

    @Override
    public boolean showsRacialActionButton(StatsData data) {
        if (!BiomassConfig.get().enabled) {
            return false;
        }
        return ConfigManager.getServerConfig() != null
                && ConfigManager.getServerConfig().getRacialSkills() != null
                && Boolean.TRUE.equals(ConfigManager.getServerConfig().getRacialSkills().getEnableRacialSkills());
    }

    @Override
    public Integer getActionCharge(ServerPlayer player, StatsData data) {
        return BiomassConfig.get().chargeTicks;
    }

    @Override
    public Boolean performAction(ServerPlayer player, StatsData data) {
        assimilate(player, data);
        return true;
    }

    private static void assimilate(ServerPlayer player, StatsData data) {
        LivingEntity target = findTarget(player);
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.no_target"), true);
            return;
        }
        tryAssimilate(player, data, target);
    }

    public static void tryAssimilate(ServerPlayer player, StatsData data, LivingEntity target) {
        if (target == null) {
            return;
        }
        BiomassConfig cfg = BiomassConfig.get();
        if (!cfg.enabled) {
            return;
        }
        if (ConfigManager.getServerConfig() == null
                || ConfigManager.getServerConfig().getRacialSkills() == null
                || !Boolean.TRUE.equals(ConfigManager.getServerConfig().getRacialSkills().getEnableRacialSkills())) {
            return;
        }

        if (PersistentRacialCooldown.isActive(player, data, COOLDOWN, LAST_USE_TAG, cfg.cooldownSeconds)) {
            reject(player, target, "cooldown");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.cooldown"), true);
            return;
        }

        if (target == player || target instanceof MastersEntity || target instanceof PunchMachineEntity
                || target instanceof WorldBossEntity) {
            reject(player, target, "invalid_target");
            return;
        }
        if (TargetHelper.getRelation(player, target) == TargetHelper.Relation.FRIENDLY) {
            reject(player, target, "friendly");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.friendly"), true);
            return;
        }
        if (!(target instanceof ServerPlayer) && isProtectedTarget(target, cfg)) {
            reject(player, target, "protected");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.protected_target"), true);
            return;
        }

        double health = target.getHealth();
        boolean percent = health <= target.getMaxHealth() * cfg.targetHpThreshold;
        double punchDamage = data.getMeleeDamage();
        boolean twoPunch = cfg.punchKillCount > 0.0D && punchDamage > 0.0D
                && health <= punchDamage * cfg.punchKillCount;
        if (!percent && !twoPunch) {
            reject(player, target, "too_healthy");
            player.displayClientMessage(
                    Component.translatable(
                            "message.dmzfleshborn.too_healthy",
                            Math.round(cfg.targetHpThreshold * 100.0D),
                            String.format("%.1f", cfg.punchKillCount)
                    ),
                    true
            );
            return;
        }

        int uses = BiomassData.getUses(player);
        if (uses >= cfg.maxUses) {
            reject(player, target, "limit");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.limit"), true);
            return;
        }
        double efficiency = Math.max(0.0D, 1.0D - uses * cfg.decayPerUse);
        if (efficiency <= 0.0D) {
            reject(player, target, "limit");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.limit"), true);
            return;
        }

        int biomassGain = 1;
        double copyRatio = cfg.statCopyRatio;
        double healRatio = cfg.healRatio;
        String targetCooldownKey = null;

        if (target instanceof ServerPlayer targetPlayer) {
            BiomassConfig.PlayerCfg pcfg = cfg.player;
            if (!pcfg.enabled) {
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.limit"), true);
                return;
            }
            targetCooldownKey = TARGET_COOLDOWN_PREFIX + targetPlayer.getUUID();
            if (data.getCooldowns().getCooldown(targetCooldownKey) > 0) {
                reject(player, target, "player_cooldown");
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.player_cooldown"), true);
                return;
            }
            StatsData targetData = StatsProvider.get(StatsCapability.INSTANCE, targetPlayer).orElse(null);
            double myBp = CustomBattlePowerCalculator.calculateFinitePlayerBattlePower(data);
            double targetBp = targetData == null
                    ? 0.0D
                    : CustomBattlePowerCalculator.calculateFinitePlayerBattlePower(targetData);
            if (myBp > 0.0D && targetBp < myBp * pcfg.minBattlePowerRatio) {
                reject(player, target, "too_weak");
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.too_weak"), true);
                return;
            }
            if (myBp > 0.0D && targetBp > myBp * cfg.maxTargetBpRatio) {
                reject(player, target, "too_strong");
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.too_strong"), true);
                return;
            }
            copyRatio = pcfg.statCopyRatio;
            healRatio = pcfg.healRatio;
            biomassGain = pcfg.biomassGain;
        } else {
            double myBp = CustomBattlePowerCalculator.calculateFinitePlayerBattlePower(data);
            double targetBp = mobBattlePower(target);
            if (myBp > 0.0D && targetBp > myBp * cfg.maxTargetBpRatio) {
                reject(player, target, "too_strong");
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.too_strong"), true);
                return;
            }
        }

        if (!hasRoom(data, cfg)) {
            reject(player, target, "no_room");
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.limit"), true);
            return;
        }

        Component targetName = target.getDisplayName();
        if (target instanceof ServerPlayer targetPlayer) {
            targetPlayer.hurt(player.damageSources().playerAttack(player), targetPlayer.getMaxHealth() * 1000.0F);
            if (targetPlayer.isAlive()) {
                targetPlayer.kill();
            }
            if (targetPlayer.isAlive()) {
                reject(player, target, "kill_failed");
                player.displayClientMessage(Component.translatable("message.dmzfleshborn.failed"), true);
                return;
            }
            if (targetCooldownKey != null) {
                data.getCooldowns().setCooldown(targetCooldownKey, cfg.player.perTargetCooldownSeconds * 20);
            }
        } else {
            target.discard();
        }

        double copy = copyRatio * efficiency;
        for (String stat : cfg.boostedStats) {
            if (stat == null) {
                continue;
            }
            double base = PermanentRacialBonusHelper.getBaseStatValueForRacialBonusCap(data, stat);
            if (base <= 0.0D) {
                continue;
            }
            PermanentRacialBonusHelper.addOrAccumulateBaseCappedStat(
                    data,
                    stat,
                    "Biomass",
                    base * copy,
                    cfg.maxBonusBaseStatRatio,
                    true
            );
        }

        if (healRatio > 0.0D) {
            player.heal((float) (player.getMaxHealth() * healRatio));
        }

        double mastery = grantMastery(data, cfg.masteryPerAssimilation);

        int newUses = uses + 1;
        BiomassData.setUses(player, newUses);
        BiomassData.addBiomass(player, biomassGain);
        BiomassData.setLastConsume(player, System.currentTimeMillis());
        if (cfg.resilience.enabled) {
            BiomassData.setAdaptUntil(
                    player,
                    System.currentTimeMillis() + cfg.resilience.durationSeconds * 1000L
            );
        }
        PersistentRacialCooldown.markUsed(player, data, COOLDOWN, LAST_USE_TAG, cfg.cooldownSeconds);

        BiomassEvents.updateBiomassBonus(player);
        BiomassStateS2C.send(player);

        player.displayClientMessage(
                Component.translatable(
                        "message.dmzfleshborn.success",
                        targetName,
                        BiomassData.getBiomass(player),
                        cfg.biomass.max
                ),
                true
        );
        if (mastery > 0.0D) {
            player.displayClientMessage(
                    Component.translatable("message.dmzfleshborn.mastery", String.format("%.1f", mastery)),
                    true
            );
        }
        if (uses < cfg.alphaRequiredUses && newUses >= cfg.alphaRequiredUses) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.alpha_unlocked"), true);
        }
    }

    private static boolean hasRoom(StatsData data, BiomassConfig cfg) {
        for (String stat : cfg.boostedStats) {
            if (stat == null) {
                continue;
            }
            double base = PermanentRacialBonusHelper.getBaseStatValueForRacialBonusCap(data, stat);
            if (base <= 0.0D) {
                continue;
            }
            double cap = base * cfg.maxBonusBaseStatRatio;
            double existing = data.getBonusStats().getBonuses(stat).stream()
                    .filter(bonus -> "Biomass".equals(bonus.name))
                    .mapToDouble(bonus -> bonus.value)
                    .sum();
            if (existing < cap - 0.5D) {
                return true;
            }
        }
        return false;
    }

    private static void reject(ServerPlayer player, LivingEntity target, String reason) {
        DmzFleshborn.LOGGER.info(
                "[Fleshborn] reject {} player={} target={} hp={}/{}",
                reason,
                player == null ? "-" : player.getName().getString(),
                target == null ? "-" : target.getName().getString(),
                target == null ? 0.0F : target.getHealth(),
                target == null ? 0.0F : target.getMaxHealth()
        );
    }

    private static boolean isProtectedTarget(LivingEntity target, BiomassConfig cfg) {
        BiomassConfig.ProtectedTargetsCfg protectedTargets = cfg.protectedTargets;
        if (protectedTargets == null) {
            return false;
        }
        if (protectedTargets.protectMerchants && target instanceof Merchant) {
            return true;
        }
        if (protectedTargets.protectResidentTag && target.getTags().contains("dmzsparking.resident")) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(target.getType());
        if (id != null && protectedTargets.entityIds != null
                && protectedTargets.entityIds.contains(id.toString())) {
            return true;
        }
        return protectedTargets.protectPassiveMobs && !(target instanceof Enemy);
    }

    private static double mobBattlePower(LivingEntity target) {
        if (target instanceof IBattlePower battlePower) {
            int stored = battlePower.getBattlePower();
            if (stored > 0) {
                return stored;
            }
        }
        try {
            return AccurateMobBattlePowerCalculator.calculateCurvedBattlePowerExact(target);
        } catch (Throwable ignored) {
            return 0.0D;
        }
    }

    private static LivingEntity findTarget(ServerPlayer player) {
        HitResult hit = player.pick(REACH, 0.0F, false);
        if (hit instanceof EntityHitResult entityHit
                && entityHit.getEntity() instanceof LivingEntity living
                && living != player
                && living.isAlive()) {
            return living;
        }

        List<LivingEntity> candidates = player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(REACH),
                entity -> entity != player && entity.isAlive() && player.hasLineOfSight(entity)
        );
        return candidates.stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);
    }

    private static double grantMastery(StatsData data, double amount) {
        Character character = data.getCharacter();
        if (character == null || !character.hasActiveForm()) {
            return 0.0D;
        }
        String group = character.getActiveFormGroup();
        String form = character.getActiveForm();
        FormConfig.FormData formData = ConfigManager.getForm(character.getRaceName(), group, form);
        if (formData == null) {
            return 0.0D;
        }
        double max = formData.getMaxMastery() != null ? formData.getMaxMastery() : 100.0D;
        double before = character.getFormMasteries().getMastery(group, form);
        character.getFormMasteries().addMastery(group, form, amount, max);
        return character.getFormMasteries().getMastery(group, form) - before;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Component getSkillTitle() {
        return Component.translatable("skill.dragonminez.racial_biomass");
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Component getSkillDescription(StatsData data) {
        return Component.translatable("skill.dragonminez.racial_biomass.desc");
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public Component getRaceSelectionDescription() {
        return Component.translatable("skill.dragonminez.racial_biomass.desc");
    }
}
