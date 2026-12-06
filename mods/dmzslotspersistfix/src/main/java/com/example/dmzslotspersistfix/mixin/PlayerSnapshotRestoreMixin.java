package com.example.dmzslotspersistfix.mixin;

import java.util.ArrayList;
import com.inmopx.dmzcharacterslots.snapshot.PlayerSnapshotService;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * DMZ Character Slots captures the whole player with ServerPlayer#saveWithoutId
 * and restores it with ServerPlayer#load. Forge only replaces a player's
 * persistent data when the saved tag contains "ForgeData". A brand-new
 * character's blank snapshot has no ForgeData at all, so load() leaves the
 * previous character's persistent data in place. Gravity mastery, meditation,
 * absorption, Zero forms and addon counters therefore leak into the new
 * character and are then saved as if they belonged to it.
 *
 * Clearing the live persistent data at the head of restore() makes the target
 * snapshot authoritative: load() installs the snapshot's ForgeData when it has
 * one, and a blank character starts with empty persistent data.
 *
 * The target is a third-party class, so it is addressed by name (no compile
 * dependency) and the injection is not remapped.
 */
@Mixin(value = PlayerSnapshotService.class, remap = false)
public abstract class PlayerSnapshotRestoreMixin {

    @Inject(method = "restore", at = @At("HEAD"), remap = false, require = 1)
    private static void dmzslotspersistfix$clearPersistentData(ServerPlayer player, CompoundTag snapshot, CallbackInfo ci) {
        CompoundTag persisted = player.getPersistentData();
        for (String key : new ArrayList<>(persisted.getAllKeys())) {
            persisted.remove(key);
        }
    }
}
