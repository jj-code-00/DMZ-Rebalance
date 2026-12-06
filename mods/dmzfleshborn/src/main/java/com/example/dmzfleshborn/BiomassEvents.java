package com.example.dmzfleshborn;

import com.dragonminez.common.network.NetworkHandler;
import com.dragonminez.common.network.S2C.ProgressionSyncS2C;
import com.dragonminez.common.network.S2C.StatsSyncS2C;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsProvider;
import com.dragonminez.common.stats.character.BonusStats;
import com.example.dmzfleshborn.network.BiomassStateS2C;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DmzFleshborn.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BiomassEvents {
    private static final String BIOMASS_BONUS = "BiomassDensity";
    private static final String FLESHBEAT_BONUS = "Fleshbeats";
    private static final String[] PENALTY_STATS = {"STR", "SKP", "PWR", "VIT", "ENE", "DEF", "STM"};

    private BiomassEvents() {
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        BiomassConfig.reload();
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        FleshbornCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            BiomassData.setLastConsume(player, System.currentTimeMillis());
            updateBiomassBonus(player);
            removeLegacyStrike(player);
            BiomassStateS2C.send(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Fleshbeats.despawnAll(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer oldPlayer
                && event.getEntity() instanceof ServerPlayer newPlayer) {
            Fleshbeats.despawnAll(oldPlayer);
            BiomassData.copy(oldPlayer, newPlayer);
            BiomassData.setLastConsume(newPlayer, System.currentTimeMillis());
            updateBiomassBonus(newPlayer);
            removeLegacyStrike(newPlayer);
            BiomassStateS2C.send(newPlayer);
        }
    }

    @SubscribeEvent
    public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Fleshbeats.despawnAll(player);
            BiomassStateS2C.send(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer() == null) {
            return;
        }
        if (event.getServer().getTickCount() % 20 != 0) {
            return;
        }
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            tickPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        StatsData data = stats(player);
        if (data == null || data.getCharacter() == null
                || !"fleshborn".equalsIgnoreCase(data.getCharacter().getRaceName())) {
            return;
        }
        BiomassConfig cfg = BiomassConfig.get();
        if (!cfg.enabled) {
            return;
        }
        int biomass = BiomassData.getBiomass(player);
        double reduction = 0.0;
        if (biomass > 0) {
            reduction += biomass * cfg.biomass.damageReductionPerPoint;
        }
        if (cfg.resilience.enabled && System.currentTimeMillis() < BiomassData.getAdaptUntil(player)) {
            reduction += cfg.resilience.damageReduction;
        }
        reduction = Math.max(0.0, Math.min(0.5, reduction));
        if (reduction > 0.0) {
            event.setAmount(event.getAmount() * (float) (1.0 - reduction));
        }
    }

    private static void tickPlayer(ServerPlayer player) {
        StatsData data = stats(player);
        if (data == null || data.getCharacter() == null) {
            return;
        }
        if (!"fleshborn".equalsIgnoreCase(data.getCharacter().getRaceName())) {
            if (!BiomassData.getBeats(player).isEmpty()) {
                Fleshbeats.despawnAll(player);
            }
            return;
        }

        BiomassConfig cfg = BiomassConfig.get();
        if (!cfg.enabled) {
            return;
        }
        long now = System.currentTimeMillis();

        long last = BiomassData.getLastConsume(player);
        if (last <= 0L) {
            BiomassData.setLastConsume(player, now);
            last = now;
        }

        int biomass = BiomassData.getBiomass(player);
        if (biomass > 0 && now - last > cfg.biomass.hungerSeconds * 1000L) {
            BiomassData.addBiomass(player, -1);
            BiomassData.setLastConsume(player, now);
            player.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    cfg.biomass.starvePenaltySeconds * 20,
                    cfg.biomass.weaknessAmplifier
            ));
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.hungry"), true);
            updateBiomassBonus(player);
            BiomassStateS2C.send(player);
            biomass = BiomassData.getBiomass(player);
        }

        if (biomass > 0 && cfg.biomass.regenPerPointPerSecond > 0.0
                && player.getHealth() < player.getMaxHealth()) {
            float heal = (float) (player.getMaxHealth() * cfg.biomass.regenPerPointPerSecond * biomass);
            if (heal > 0.0F) {
                player.heal(heal);
            }
        }

        Fleshbeats.tick(player);
    }

    public static void updateBiomassBonus(ServerPlayer player) {
        StatsData data = stats(player);
        if (data == null) {
            return;
        }

        BiomassConfig cfg = BiomassConfig.get();
        BonusStats bonuses = data.getBonusStats();
        boolean fleshborn = cfg.enabled && data.getCharacter() != null
                && "fleshborn".equalsIgnoreCase(data.getCharacter().getRaceName());
        int biomass = fleshborn ? BiomassData.getBiomass(player) : 0;
        int beats = fleshborn ? BiomassData.getBeats(player).size() : 0;

        bonuses.removeBonus("STR", BIOMASS_BONUS);
        if (biomass > 0) {
            double multiplier = 1.0 + cfg.biomass.meleePerPoint * biomass;
            bonuses.addBonus("STR", BIOMASS_BONUS, "*", multiplier, true);
        }

        double penalty = Math.min(0.5, cfg.fleshbeats.ownerPenalty * beats);
        for (String stat : PENALTY_STATS) {
            bonuses.removeBonus(stat, FLESHBEAT_BONUS);
            if (beats > 0) {
                bonuses.addBonus(stat, FLESHBEAT_BONUS, "*", Math.max(0.1, 1.0 - penalty), true);
            }
        }

        NetworkHandler.sendToTrackingEntityAndSelf(new StatsSyncS2C(player), player);
    }

    private static void removeLegacyStrike(ServerPlayer player) {
        StatsData data = stats(player);
        if (data != null && data.getTechniques().getUnlockedTechniques().containsKey("fleshborn_assimilation")) {
            data.getTechniques().removeTechnique("fleshborn_assimilation");
            NetworkHandler.sendToTrackingEntityAndSelf(new ProgressionSyncS2C(player), player);
        }
    }

    public static StatsData stats(ServerPlayer player) {
        return StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
    }
}
