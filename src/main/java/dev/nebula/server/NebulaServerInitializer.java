package dev.nebula.server;

import com.mojang.brigadier.arguments.BoolArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.Identifier;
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
    private static final Set<UUID> RUN_FAST = new HashSet<>();
    private static final Set<UUID> ANTI_FALL = new HashSet<>();
    private static final Identifier RUN_FAST_MODIFIER = Identifier.fromNamespaceAndPath("nebulaclient", "server_run_fast");

    private record AbilitiesState(boolean mayfly, boolean flying) {}

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("nebula")
                        .requires(source -> source.getEntity() instanceof ServerPlayer player
                                && source.getServer().getPlayerList().getOps().get(player.nameAndId()) != null)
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
                                                }))))
                        .then(Commands.literal("runfast")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (enabled) RUN_FAST.add(player.getUUID());
                                                    else RUN_FAST.remove(player.getUUID());
                                                    applyRunFast(player, enabled);
                                                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                                            "Nebula Run Fast " + (enabled ? "enabled" : "disabled")
                                                                    + " for " + player.getGameProfile().name()), true);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("antifall")
                                .then(Commands.argument("player", EntityArgument.player())
                                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                                .executes(ctx -> {
                                                    ServerPlayer player = EntityArgument.getPlayer(ctx, "player");
                                                    boolean enabled = BoolArgumentType.getBool(ctx, "enabled");
                                                    if (enabled) ANTI_FALL.add(player.getUUID());
                                                    else ANTI_FALL.remove(player.getUUID());
                                                    ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(
                                                            "Nebula Anti Fall " + (enabled ? "enabled" : "disabled")
                                                                    + " for " + player.getGameProfile().name()), true);
                                                    return 1;
                                                })))));
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer player)) return true;
            UUID id = player.getUUID();
            return !GOD_MODE.contains(id)
                    && !(ANTI_FALL.contains(id) && source.is(DamageTypeTags.IS_FALL));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID id = handler.player.getUUID();
            GOD_MODE.remove(id);
            ANTI_FALL.remove(id);
            SURVIVAL_FLIGHT.remove(id);
            RUN_FAST.remove(id);
            restoreFlight(handler.player);
            applyRunFast(handler.player, false);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                UUID id = player.getUUID();
                if (SURVIVAL_FLIGHT.contains(id)) {
                    if (!player.getAbilities().mayfly) player.getAbilities().mayfly = true;
                    if (!player.getAbilities().flying) player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                }
                if (RUN_FAST.contains(id)) applyRunFast(player, true);
            }
        });
    }

    private static void applyRunFast(ServerPlayer player, boolean enabled) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (enabled) {
            if (!speed.hasModifier(RUN_FAST_MODIFIER)) {
                speed.addOrUpdateTransientModifier(new AttributeModifier(
                        RUN_FAST_MODIFIER, 0.20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
        } else {
            speed.removeModifier(RUN_FAST_MODIFIER);
        }
    }

    private static void restoreFlight(ServerPlayer player) {
        AbilitiesState original = FLIGHT_ORIGINAL.remove(player.getUUID());
        if (original == null) return;
        player.getAbilities().mayfly = original.mayfly();
        player.getAbilities().flying = original.flying() && original.mayfly();
        player.onUpdateAbilities();
    }
}
