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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Persistent per-cosmetic placement overrides (position, rotation, per-axis and uniform
 * scale). Each asset id has its own entry; nothing here is global. Assets without an
 * override use the transform derived from their own definition (identity by default),
 * so the original proportions are always the starting point.
 *
 * <p>The render layer reads this map every frame, so lookups are lock-free. Writes are
 * debounced: slider drags only mark the store dirty and the client tick flushes it once
 * the value has been stable, avoiding a disk write per frame.</p>
 */
public final class CosmeticTransformStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("nebula").resolve("cosmetic-transforms.json");
    private static final int FLUSH_DELAY_TICKS = 20;
    private static final Map<String, CosmeticTransform> OVERRIDES = new ConcurrentHashMap<>();
    private static volatile boolean dirty;
    private static int ticksSinceChange;

    private CosmeticTransformStore() {}

    public static void reload() {
        OVERRIDES.clear();
        dirty = false;
        if (!Files.isRegularFile(FILE)) return;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) return;
            for (Map.Entry<String, JsonElement> entry : parsed.getAsJsonObject().entrySet()) {
                if (entry.getKey().length() <= 256 && entry.getValue().isJsonObject()) {
                    OVERRIDES.put(entry.getKey(), CosmeticTransform.fromJson(entry.getValue().getAsJsonObject()));
                }
            }
        } catch (Exception exception) {
            System.err.println("[Nebula] Could not read cosmetic transforms: " + exception.getMessage());
        }
    }

    /** Effective transform for an asset: the saved override, or the asset's own default. */
    public static CosmeticTransform get(CosmeticAssetManager.CosmeticAsset asset) {
        CosmeticTransform override = OVERRIDES.get(asset.id());
        return override != null ? override : asset.defaultTransform();
    }

    public static boolean hasOverride(String assetId) {
        return OVERRIDES.containsKey(assetId);
    }

    public static void set(String assetId, CosmeticTransform transform) {
        if (assetId == null || assetId.isBlank() || assetId.length() > 256) return;
        if (transform.equals(OVERRIDES.get(assetId))) return;
        OVERRIDES.put(assetId, transform);
        markDirty();
    }

    /** Drops the override so the asset returns to its authored size and position. */
    public static void reset(String assetId) {
        if (OVERRIDES.remove(assetId) != null) markDirty();
    }

    private static void markDirty() {
        dirty = true;
        ticksSinceChange = 0;
    }

    /** Called from the client tick; writes the file once edits have settled. */
    public static void tick() {
        if (!dirty) return;
        if (++ticksSinceChange >= FLUSH_DELAY_TICKS) flush();
    }

    public static synchronized void flush() {
        if (!dirty) return;
        dirty = false;
        JsonObject root = new JsonObject();
        for (Map.Entry<String, CosmeticTransform> entry : OVERRIDES.entrySet()) {
            root.add(entry.getKey(), entry.getValue().toJson());
        }
        Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(temporary, root.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException unsupportedAtomicMove) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            dirty = true;
            System.err.println("[Nebula] Could not save cosmetic transforms: " + exception.getMessage());
            try { Files.deleteIfExists(temporary); } catch (IOException ignored) { /* keep the original error */ }
        }
    }
}
