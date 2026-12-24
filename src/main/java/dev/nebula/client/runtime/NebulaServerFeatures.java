package dev.nebula.client.runtime;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Features requiring logical-server authority. These handlers intentionally run only
 * in integrated single-player; a client mod cannot grant these abilities on a remote
 * multiplayer server.
 */
public final class NebulaServerFeatures {
    private static final Identifier RUN_FAST_ID = Identifier.fromNamespaceAndPath("nebulaclient", "run_fast");
    private static final Map<UUID, FlightState> ORIGINAL_FLIGHT = new HashMap<>();
    private static final Map<UUID, Boolean> SPEED_GRANTED = new HashMap<>();
    private static final Map<Path, Long> LAST_STARTER_ATTEMPT = new HashMap<>();
    private static final Set<Path> STARTER_COMPLETED = new HashSet<>();
    private static volatile ServerOptions options = new ServerOptions(true, false, false, false, false, false);

    private record FlightState(boolean mayfly, boolean flying) {}
    private record ServerOptions(boolean starterKitEnabled, boolean starterKitPremiumLocal,
                                 boolean survivalFlight, boolean runFast,
                                 boolean godMode, boolean noFallDamage) {}

    private NebulaServerFeatures() {}

    public static void initialize() {
        // Policy gate first, so its per-tick status is ready before the automation modules read it.
        NebulaPolicyGate.initialize();
        NebulaAutomation.initialize();
        NebulaPvp.initialize();
        refreshOptions();
        ClientTickEvents.END_CLIENT_TICK.register(client -> refreshOptions());
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (server.isDedicatedServer()) return;
            ServerPlayer player = handler.player;
            if (player != null) server.execute(() -> tryCreateStarterChest(server, player));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.player;
            if (player == null) return;
            if (player.gameMode.getGameModeForPlayer() == GameType.SURVIVAL) {
                revokeFlight(player);
                revokeSpeed(player);
            } else {
                ORIGINAL_FLIGHT.remove(player.getUUID());
                revokeSpeed(player);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(NebulaServerFeatures::tick);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (!(entity instanceof ServerPlayer player)) return true;
            MinecraftServer server = player.level().getServer();
            if (server == null || server.isDedicatedServer()
                    || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) return true;

            ServerOptions current = options;
            if (current.godMode()) return false;
            return !current.noFallDamage() || !source.is(DamageTypeTags.IS_FALL);
        });
        NebulaClient.LOGGER.info("Nebula single-player server features registered");
    }

    private static void refreshOptions() {
        NebulaConfig cfg = NebulaConfig.get();
        Map<String, Boolean> modules = cfg.moduleStates;
        options = new ServerOptions(
                cfg.starterKitEnabled,
                cfg.starterKitPremiumLocal,
                cfg.survivalFlight || modules.getOrDefault("survival_flight", false),
                cfg.runFast || modules.getOrDefault("run_fast", false),
                PremiumLicense.isActive() && modules.getOrDefault("god_mode", false),
                modules.getOrDefault("anti_fall", false) || modules.getOrDefault("no_fall_damage", false));
    }

    private static void tick(MinecraftServer server) {
        if (server.isDedicatedServer()) return;
        ServerOptions current = options;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) {
                // Preserve the original survival permission while creative/spectator abilities
                // are being managed by vanilla. It will be restored when the player returns.
                revokeSpeed(player);
                continue;
            }

            tryCreateStarterChest(server, player);

            if (current.survivalFlight()) {
                grantFlight(player);
            } else {
                revokeFlight(player);
            }

            if (current.runFast()) {
                grantSpeed(player);
            } else {
                revokeSpeed(player);
            }
        }
    }

    private static void grantFlight(ServerPlayer player) {
        ORIGINAL_FLIGHT.putIfAbsent(player.getUUID(),
                new FlightState(player.getAbilities().mayfly, player.getAbilities().flying));
        if (!player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            player.onUpdateAbilities();
        }
    }

    private static void revokeFlight(ServerPlayer player) {
        FlightState original = ORIGINAL_FLIGHT.remove(player.getUUID());
        if (original == null) return;
        boolean changed = player.getAbilities().mayfly != original.mayfly()
                || player.getAbilities().flying != original.flying();
        player.getAbilities().mayfly = original.mayfly();
        player.getAbilities().flying = original.flying() && original.mayfly();
        if (changed) player.onUpdateAbilities();
    }

    private static void grantSpeed(ServerPlayer player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (!speed.hasModifier(RUN_FAST_ID)) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(
                    RUN_FAST_ID, 0.20, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            SPEED_GRANTED.put(player.getUUID(), Boolean.TRUE);
        }
    }

    private static void revokeSpeed(ServerPlayer player) {
        if (SPEED_GRANTED.remove(player.getUUID()) == null) return;
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(RUN_FAST_ID);
    }

    private static void tryCreateStarterChest(MinecraftServer server, ServerPlayer player) {
        ServerOptions current = options;
        if (!current.starterKitEnabled() || server.isDedicatedServer()
                || player.gameMode.getGameModeForPlayer() != GameType.SURVIVAL) return;

        Path marker = markerPath(server, player.getUUID());
        if (marker == null) return;
        Path claimKey = marker.toAbsolutePath().normalize();
        if (STARTER_COMPLETED.contains(claimKey)) return;
        long now = System.currentTimeMillis();
        long lastAttempt = LAST_STARTER_ATTEMPT.getOrDefault(claimKey, 0L);
        if (now - lastAttempt < 3000L) return;
        LAST_STARTER_ATTEMPT.put(claimKey, now);
        if (Files.exists(marker) || wasClaimedByLegacyMarker(server, player.getUUID())) {
            STARTER_COMPLETED.add(claimKey);
            LAST_STARTER_ATTEMPT.remove(claimKey);
            return;
        }

        Level level = player.level();
        BlockPos chestPos = findChestPosition(level, player.blockPosition());
        if (chestPos == null) {
            NebulaClient.LOGGER.warn("Nebula starter kit chest skipped: no safe nearby location");
            return;
        }

        if (!level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState())) return;
        if (!(level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest)) {
            level.removeBlock(chestPos, false);
            return;
        }
        // Claim this location in memory immediately so a filesystem error cannot create
        // duplicate chests every few seconds during the same client session.
        STARTER_COMPLETED.add(claimKey);
        LAST_STARTER_ATTEMPT.remove(claimKey);

        // Starter supplies intentionally contain food, light and building blocks only.
        chest.setItem(0, new ItemStack(Items.BREAD, 16));
        chest.setItem(1, new ItemStack(Items.TORCH, 24));
        chest.setItem(2, new ItemStack(Items.OAK_PLANKS, 32));
        if (current.starterKitPremiumLocal()) {
            chest.setItem(3, new ItemStack(Items.APPLE, 12));
            chest.setItem(4, new ItemStack(Items.WHITE_BED, 1));
        }
        chest.setChanged();
        level.sendBlockUpdated(chestPos, level.getBlockState(chestPos), level.getBlockState(chestPos), 3);

        try {
            Files.createDirectories(marker.getParent());
            Files.writeString(marker, "{\n  \"claimedBy\": \"" + player.getUUID()
                    + "\",\n  \"role\": \""
                    + (current.starterKitPremiumLocal() ? "premium-local" : "basic")
                    + "\",\n  \"x\": " + chestPos.getX() + ",\n  \"y\": " + chestPos.getY()
                    + ",\n  \"z\": " + chestPos.getZ() + "\n}\n", StandardCharsets.UTF_8);
            NebulaClient.LOGGER.info("Nebula starter kit chest created for {} at {}", player.getUUID(), chestPos);
            player.displayClientMessage(Component.literal("Nebula: "
                    + (current.starterKitPremiumLocal() ? "Premium" : "Basic")
                    + " starter chest created nearby."), false);
        } catch (IOException ex) {
            NebulaClient.LOGGER.warn("Could not persist Nebula starter kit claim", ex);
        }
    }

    private static BlockPos findChestPosition(Level level, BlockPos origin) {
        for (int radius = 2; radius <= 5; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.abs(dx) != radius && Math.abs(dz) != radius) continue;
                    BlockPos pos = origin.offset(dx, 0, dz);
                    if (level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above())
                            && level.getBlockState(pos.below()).isSolidRender()) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    private static boolean wasClaimedByLegacyMarker(MinecraftServer server, UUID playerId) {
        try {
            Path legacy = server.getWorldPath(LevelResource.ROOT)
                    .resolve("data")
                    .resolve("nebulaclient-starter-kit.json");
            if (!Files.isRegularFile(legacy)) return false;
            String contents = Files.readString(legacy, StandardCharsets.UTF_8);
            return contents.contains(playerId.toString());
        } catch (Exception ex) {
            NebulaClient.LOGGER.warn("Could not read legacy starter-kit claim", ex);
            return false;
        }
    }

    private static Path markerPath(MinecraftServer server, UUID playerId) {
        try {
            return server.getWorldPath(LevelResource.ROOT)
                    .resolve("data")
                    .resolve("nebulaclient-starter-kit")
                    .resolve(playerId + ".json");
        } catch (Exception ex) {
            NebulaClient.LOGGER.warn("Could not resolve world path for starter kit", ex);
            return null;
        }
    }
}
