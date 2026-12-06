package com.example.dmzfleshborn.network;

import com.example.dmzfleshborn.BiomassConfig;
import com.example.dmzfleshborn.BiomassData;
import com.example.dmzfleshborn.DmzFleshborn;
import com.example.dmzfleshborn.client.ClientBiomassState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

public final class BiomassStateS2C {
    public final int uses;
    public final int biomass;
    public final boolean alphaUnlocked;

    public BiomassStateS2C(int uses, int biomass, boolean alphaUnlocked) {
        this.uses = uses;
        this.biomass = biomass;
        this.alphaUnlocked = alphaUnlocked;
    }

    public static void send(ServerPlayer player) {
        int uses = BiomassData.getUses(player);
        int biomass = BiomassData.getBiomass(player);
        boolean unlocked = uses >= BiomassConfig.get().alphaRequiredUses;
        DmzFleshborn.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new BiomassStateS2C(uses, biomass, unlocked)
        );
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeVarInt(uses);
        buffer.writeVarInt(biomass);
        buffer.writeBoolean(alphaUnlocked);
    }

    public static BiomassStateS2C decode(FriendlyByteBuf buffer) {
        return new BiomassStateS2C(buffer.readVarInt(), buffer.readVarInt(), buffer.readBoolean());
    }

    public static void handle(BiomassStateS2C message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> ClientBiomassState.set(message.uses, message.biomass, message.alphaUnlocked));
        context.setPacketHandled(true);
    }
}
