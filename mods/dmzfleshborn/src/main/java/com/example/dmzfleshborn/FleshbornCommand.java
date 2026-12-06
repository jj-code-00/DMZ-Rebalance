package com.example.dmzfleshborn;

import com.example.dmzfleshborn.network.BiomassStateS2C;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class FleshbornCommand {
    private FleshbornCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("fleshborn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload")
                        .executes(context -> {
                            BiomassConfig.reload();
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("command.dmzfleshborn.reload"),
                                    true
                            );
                            return 1;
                        }))
                .then(Commands.literal("info")
                        .executes(context -> info(
                                context.getSource(),
                                context.getSource().getPlayerOrException()
                        ))
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(context -> info(
                                        context.getSource(),
                                        EntityArgument.getPlayer(context, "player")
                                ))))
                .then(Commands.literal("biomass")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            int value = IntegerArgumentType.getInteger(context, "value");
                                            BiomassData.setBiomass(target, value);
                                            BiomassEvents.updateBiomassBonus(target);
                                            BiomassStateS2C.send(target);
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable(
                                                            "command.dmzfleshborn.biomass",
                                                            target.getDisplayName(),
                                                            BiomassData.getBiomass(target)
                                                    ),
                                                    true
                                            );
                                            return 1;
                                        }))))
                .then(Commands.literal("uses")
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.argument("value", IntegerArgumentType.integer(0))
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            int value = IntegerArgumentType.getInteger(context, "value");
                                            BiomassData.setUses(target, value);
                                            BiomassStateS2C.send(target);
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable(
                                                            "command.dmzfleshborn.uses",
                                                            target.getDisplayName(),
                                                            BiomassData.getUses(target)
                                                    ),
                                                    true
                                            );
                                            return 1;
                                        }))))
                .then(Commands.literal("beats")
                        .then(Commands.literal("clear")
                                .executes(context -> {
                                    ServerPlayer target = context.getSource().getPlayerOrException();
                                    Fleshbeats.despawnAll(target);
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("message.dmzfleshborn.beats_cleared"),
                                            true
                                    );
                                    return 1;
                                })
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> {
                                            ServerPlayer target = EntityArgument.getPlayer(context, "player");
                                            Fleshbeats.despawnAll(target);
                                            context.getSource().sendSuccess(
                                                    () -> Component.translatable("message.dmzfleshborn.beats_cleared"),
                                                    true
                                            );
                                            return 1;
                                        })))));
    }

    private static int info(CommandSourceStack source, ServerPlayer target) {
        int uses = BiomassData.getUses(target);
        int biomass = BiomassData.getBiomass(target);
        boolean alpha = BiomassData.isAlphaUnlocked(target);
        int beats = Fleshbeats.activeCount(target);
        source.sendSuccess(
                () -> Component.translatable(
                        "command.dmzfleshborn.info",
                        target.getDisplayName(),
                        uses,
                        biomass,
                        BiomassConfig.get().biomass.max,
                        alpha ? "yes" : "no",
                        beats
                ),
                false
        );
        return 1;
    }
}
