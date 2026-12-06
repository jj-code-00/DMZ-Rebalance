package com.example.dmzfleshborn;

import com.example.dmzfleshborn.network.BiomassStateS2C;
import com.dragonminez.common.init.MainEntities;
import com.dragonminez.common.init.entities.bioandroid.CellJrEntity;
import com.dragonminez.common.stats.StatsData;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class Fleshbeats {
    private static final String COOLDOWN = "FleshbornFleshbeats";
    private static final Map<UUID, Long> EXPIRY = new ConcurrentHashMap<>();

    private Fleshbeats() {
    }

    public static boolean summon(ServerPlayer player, StatsData data) {
        BiomassConfig cfg = BiomassConfig.get();
        if (!cfg.enabled || !cfg.fleshbeats.enabled) {
            return true;
        }

        int biomass = BiomassData.getBiomass(player);
        if (biomass < cfg.fleshbeats.biomassCost) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.beats_biomass"), true);
            return true;
        }

        List<UUID> beats = BiomassData.getBeats(player);
        if (beats.size() >= cfg.fleshbeats.max) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.beats_limit"), true);
            return true;
        }

        if (data.getCooldowns().getCooldown(COOLDOWN) > 0) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.beats_cooldown"), true);
            return true;
        }

        if (CellJrEntity.globalLiveCount() >= 30) {
            player.displayClientMessage(Component.translatable("message.dmzfleshborn.beats_limit"), true);
            return true;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return true;
        }

        int remaining = biomass - cfg.fleshbeats.biomassCost;
        double ratio = cfg.fleshbeats.baseStatRatio + cfg.fleshbeats.statRatioPerBiomass * remaining;

        CellJrEntity beat = new CellJrEntity((EntityType<? extends Monster>) MainEntities.BIO_CELL_JR.get(), level);
        beat.setOwnerUUID(player.getUUID());
        beat.applyOwnerScaling(player, data, ratio);
        Vec3 spawn = player.position().add(player.getLookAngle().scale(1.5));
        beat.moveTo(spawn.x, player.getY(), spawn.z, player.getYRot(), 0.0F);
        beat.setCustomName(Component.literal("Fleshbeat"));
        beat.setCustomNameVisible(false);
        beat.setPersistenceRequired();
        level.addFreshEntity(beat);
        beat.markSpawned();

        beats.add(beat.getUUID());
        BiomassData.setBeats(player, beats);
        EXPIRY.put(beat.getUUID(), System.currentTimeMillis() + cfg.fleshbeats.lifetimeSeconds * 1000L);
        BiomassData.setBiomass(player, remaining);
        data.getCooldowns().setCooldown(COOLDOWN, cfg.fleshbeats.cooldownSeconds * 20);

        BiomassEvents.updateBiomassBonus(player);
        BiomassStateS2C.send(player);
        player.displayClientMessage(
                Component.translatable("message.dmzfleshborn.beats_spawned", remaining, cfg.biomass.max),
                true
        );
        return true;
    }

    public static void tick(ServerPlayer player) {
        List<UUID> beats = BiomassData.getBeats(player);
        if (beats.isEmpty()) {
            return;
        }

        long now = System.currentTimeMillis();
        boolean changed = false;
        Iterator<UUID> iterator = beats.iterator();
        while (iterator.hasNext()) {
            UUID id = iterator.next();
            Entity entity = player.serverLevel().getEntity(id);
            Long expiry = EXPIRY.get(id);
            if (entity == null || !entity.isAlive() || (expiry != null && now > expiry)) {
                if (entity != null) {
                    entity.discard();
                }
                EXPIRY.remove(id);
                iterator.remove();
                changed = true;
            }
        }

        if (changed) {
            BiomassData.setBeats(player, beats);
            BiomassEvents.updateBiomassBonus(player);
            BiomassStateS2C.send(player);
        }
    }

    public static void despawnAll(ServerPlayer player) {
        List<UUID> beats = BiomassData.getBeats(player);
        if (beats.isEmpty()) {
            return;
        }

        if (player.getServer() != null) {
            for (ServerLevel level : player.getServer().getAllLevels()) {
                for (UUID id : beats) {
                    Entity entity = level.getEntity(id);
                    if (entity != null) {
                        entity.discard();
                    }
                }
            }
        }
        for (UUID id : beats) {
            EXPIRY.remove(id);
        }

        BiomassData.setBeats(player, new ArrayList<>());
        BiomassEvents.updateBiomassBonus(player);
        BiomassStateS2C.send(player);
    }

    public static int activeCount(ServerPlayer player) {
        return BiomassData.getBeats(player).size();
    }
}
