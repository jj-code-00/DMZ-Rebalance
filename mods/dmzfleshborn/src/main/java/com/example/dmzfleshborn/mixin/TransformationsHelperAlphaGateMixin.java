package com.example.dmzfleshborn.mixin;

import com.dragonminez.common.config.FormConfig;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.util.TransformationsHelper;
import com.example.dmzfleshborn.BiomassConfig;
import com.example.dmzfleshborn.BiomassData;
import com.example.dmzfleshborn.client.ClientBiomassState;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Alpha is gated behind lifetime assimilations rather than TP alone.
 * The form is filtered out of the unlocked list and out of the transform
 * cycle until the player has consumed enough. The server is authoritative;
 * the client uses the synced state.
 */
@Mixin(value = TransformationsHelper.class, remap = false)
public abstract class TransformationsHelperAlphaGateMixin {
    @Inject(method = "getNextAvailableForm", at = @At("RETURN"), cancellable = true, remap = false)
    private static void fleshborn$gateAlpha(
            StatsData data,
            CallbackInfoReturnable<FormConfig.FormData> callback
    ) {
        FormConfig.FormData next = callback.getReturnValue();
        if (next == null || data == null || data.getCharacter() == null) {
            return;
        }
        if (!"fleshborn".equalsIgnoreCase(data.getCharacter().getRaceName())) {
            return;
        }
        if (!"alpha".equalsIgnoreCase(next.getName())) {
            return;
        }
        if (!isAlphaUnlocked(data, true)) {
            callback.setReturnValue(null);
        }
    }

    @Inject(method = "getUnlockedForms", at = @At("RETURN"), cancellable = true, remap = false)
    private static void fleshborn$filterAlpha(
            StatsData data,
            String raceName,
            String groupName,
            CallbackInfoReturnable<List<FormConfig.FormData>> callback
    ) {
        List<FormConfig.FormData> forms = callback.getReturnValue();
        if (forms == null || forms.isEmpty() || data == null) {
            return;
        }
        if (!"fleshborn".equalsIgnoreCase(raceName) || !"biomassforms".equalsIgnoreCase(groupName)) {
            return;
        }
        if (isAlphaUnlocked(data, false)) {
            return;
        }
        List<FormConfig.FormData> filtered = new ArrayList<>(forms);
        filtered.removeIf(form -> form != null && "alpha".equalsIgnoreCase(form.getName()));
        callback.setReturnValue(filtered);
    }

    private static boolean isAlphaUnlocked(StatsData data, boolean showMessage) {
        if (data.getPlayer() instanceof ServerPlayer serverPlayer) {
            boolean unlocked = BiomassData.isAlphaUnlocked(serverPlayer);
            if (!unlocked && showMessage) {
                serverPlayer.displayClientMessage(
                        Component.translatable(
                                "message.dmzfleshborn.alpha_locked",
                                BiomassConfig.get().alphaRequiredUses
                        ),
                        true
                );
            }
            return unlocked;
        }
        return ClientBiomassState.isAlphaUnlocked();
    }
}
