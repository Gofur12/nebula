package dev.nebula.server;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-authoritative Nebula abilities for servers that install this mod.
 * Commands require permission level 2 (server operator).
 */
public final class NebulaServerInitializer implements ModInitializer {
    private static final Set<UUID> GOD_MODE = new HashSet<>();
    private static final Map<UUID, AbilitiesState> FLIGHT_ORIGINAL = new HashMap<>();
    private static final Set<UUID> SURVIVAL_FLIGHT = new HashSet<>();

    private record AbilitiesState(boolean mayfly, boolean flying) {}

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("nebula")
                        .requires(source -> source.getEntity() instanceof ServerPlayer player
                                && source.getServer().getPlayerList().getOps().contains(player.getGameProfile()))
                        .then(Commands.literal("godmode")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (enabled) GOD_MODE.add(player.getUUID());
                                                    else GOD_MODE.remove(player.getUUID());
                                                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                                            "Nebula God Mode " + (enabled ? "enabled" : "disabled")
                                                                    + " for " + player.getGameProfile().name()), true);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("flight")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (enabled) {
                                                        SURVIVAL_FLIGHT.add(player.getUUID());
                                                        FLIGHT_ORIGINAL.putIfAbsent(player.getUUID(),
                                                                new AbilitiesState(player.getAbilities().mayfly,
                                                                        player.getAbilities().flying));
                                                        player.getAbilities().mayfly = true;
                                                        player.onUpdateAbilities();
                                                    } else {
                                                        SURVIVAL_FLIGHT.remove(player.getUUID());
                                                        AbilitiesState original = FLIGHT_ORIGINAL.remove(player.getUUID());
                                                        if (original != null) {
                                                            player.getAbilities().mayfly = original.mayfly();
                                                            player.getAbilities().flying =
                                                                    original.flying() && original.mayfly();
                                                            player.onUpdateAbilities();
                                                        }
                                                    }
                                                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                                            "Nebula Survival Flight " + (enabled ? "enabled" : "disabled")
                                                                    + " for " + player.getGameProfile().name()), true);
                                                    return 1;
                                                }))))));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
                !(entity instanceof ServerPlayer player) || !GOD_MODE.contains(player.getUUID()));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (SURVIVAL_FLIGHT.contains(player.getUUID()) && !player.getAbilities().mayfly) {
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                }
            }
        });
    }
}
