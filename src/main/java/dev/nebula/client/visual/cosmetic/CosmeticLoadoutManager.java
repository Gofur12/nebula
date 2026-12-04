package dev.nebula.client.visual.cosmetic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Persistent per-player cosmetic equipment selections.
 *
 * <p>Selections are stored by player UUID and attachment slot. This deliberately
 * contains no rendering or UI code: callers can query a stable loadout without
 * touching disk during an entity render.</p>
 */
public final class CosmeticLoadoutManager {
    public enum Slot {
        HEAD, BODY, LEFT_HAND, RIGHT_HAND, LEFT_LEG, RIGHT_LEG
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("nebula").resolve("cosmetic-loadouts.json");
    private static final Map<UUID, Map<Slot, String>> LOADOUTS = new HashMap<>();

    private CosmeticLoadoutManager() {}

    public static synchronized void reload() {
        LOADOUTS.clear();
        if (!Files.isRegularFile(FILE)) return;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) return;
            for (Map.Entry<String, JsonElement> playerEntry : parsed.getAsJsonObject().entrySet()) {
                UUID playerId;
                try {
                    playerId = UUID.fromString(playerEntry.getKey());
                } catch (IllegalArgumentException ignored) {
                    continue;
                }
                if (!playerEntry.getValue().isJsonObject()) continue;
                Map<Slot, String> slots = new HashMap<>();
                for (Map.Entry<String, JsonElement> slotEntry
                        : playerEntry.getValue().getAsJsonObject().entrySet()) {
                    try {
                        Slot slot = Slot.valueOf(slotEntry.getKey());
                        if (slotEntry.getValue().isJsonPrimitive()
                                && slotEntry.getValue().getAsJsonPrimitive().isString()) {
                            String assetId = slotEntry.getValue().getAsString();
                            if (!assetId.isBlank() && assetId.length() <= 256) {
                                slots.put(slot, assetId);
                            }
                        }
                    } catch (IllegalArgumentException ignored) {
                        // Ignore unknown slots so future versions remain forward-compatible.
                    }
                }
                if (!slots.isEmpty()) LOADOUTS.put(playerId, slots);
            }
        } catch (Exception exception) {
            System.err.println("[Nebula] Could not read cosmetic loadouts: " + exception.getMessage());
        }
    }

    /** Returns the selected asset id, or null when the slot is empty. */
    public static synchronized String get(UUID playerId, Slot slot) {
        Map<Slot, String> slots = LOADOUTS.get(playerId);
        return slots == null ? null : slots.get(slot);
    }

    /** Immutable snapshot used by the render layer; no disk I/O occurs during rendering. */
    public static synchronized Map<Slot, String> equipped(UUID playerId) {
        Map<Slot, String> slots = LOADOUTS.get(playerId);
        return slots == null ? Map.of() : Map.copyOf(slots);
    }

    /** Selects an installed asset for a player and slot. Pass null to clear the slot. */
    public static synchronized boolean set(UUID playerId, Slot slot, String assetId) {
        if (playerId == null || slot == null) return false;
        if (assetId != null && CosmeticAssetManager.assets().stream()
                .noneMatch(asset -> asset.id().equals(assetId))) return false;

        Map<Slot, String> slots = LOADOUTS.computeIfAbsent(playerId, ignored -> new HashMap<>());
        if (assetId == null || assetId.isBlank()) {
            slots.remove(slot);
            if (slots.isEmpty()) LOADOUTS.remove(playerId);
        } else {
            slots.put(slot, assetId);
        }
        return save();
    }

    public static synchronized void clear(UUID playerId) {
        if (playerId != null && LOADOUTS.remove(playerId) != null) save();
    }

    private static boolean save() {
        JsonObject root = new JsonObject();
        for (Map.Entry<UUID, Map<Slot, String>> playerEntry : LOADOUTS.entrySet()) {
            JsonObject slots = new JsonObject();
            for (Map.Entry<Slot, String> slotEntry : playerEntry.getValue().entrySet()) {
                slots.addProperty(slotEntry.getKey().name(), slotEntry.getValue());
            }
            root.add(playerEntry.getKey().toString(), slots);
        }

        Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(temporary, root.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException ignored) {
                // Preserve the original write failure.
            }
            System.err.println("[Nebula] Could not save cosmetic loadouts: " + exception.getMessage());
            return false;
        }
    }
}
