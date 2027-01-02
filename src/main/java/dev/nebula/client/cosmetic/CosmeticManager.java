package dev.nebula.client.cosmetic;

import dev.nebula.client.NebulaClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runtime state of the cosmetic module. {@code live} is what the world renderer and the editor
 * preview show; {@code snapshot} is the state when the editor was opened (Cancel returns to it);
 * Apply copies live to the snapshot and writes {@code active.json}.
 */
public final class CosmeticManager {
    private static List<CosmeticModel> models = new ArrayList<>();
    private static final Map<String, CosmeticModel> BY_ID = new HashMap<>();
    private static List<String> errors = new ArrayList<>();
    private static CosmeticConfig live = new CosmeticConfig();
    private static CosmeticConfig snapshot = new CosmeticConfig();

    private CosmeticManager() {}

    public static void initialize() {
        reloadModels();
        CosmeticConfigManager.Loaded active = CosmeticConfigManager.loadActive();
        if (active.error() != null) errors.add("active.json: " + active.error());
        live = prepare(active.config());
        snapshot = live.copy();
        NebulaClient.LOGGER.info("Cosmetics: {} models loaded, {} problems", models.size(), errors.size());
    }

    public static void reloadModels() {
        // Reloaded models may reuse an ID with different PNG bytes. Drop the old GPU cache
        // so cape/elytra and the preview do not keep displaying the previous texture.
        CosmeticTextures.releaseAll();
        CosmeticLoader.Result r = CosmeticLoader.loadAll();
        models = new ArrayList<>(r.models());
        errors = new ArrayList<>(r.errors());
        BY_ID.clear();
        for (CosmeticModel m : models) BY_ID.put(m.id(), m);
        live = prepare(live);
        snapshot = prepare(snapshot);
    }

    public static void close() {
        CosmeticPreview.close();
        CosmeticTextures.releaseAll();
    }

    // ------------------------------------------------------------------ queries

    public static List<CosmeticModel> models() { return models; }

    public static List<String> errors() { return errors; }

    public static CosmeticModel find(String id) { return id == null ? null : BY_ID.get(id); }

    public static List<CosmeticModel> modelsOf(CosmeticCategory cat) {
        List<CosmeticModel> out = new ArrayList<>();
        for (CosmeticModel m : models) {
            if (m.category() != cat) continue;
            if (cat.requiresPremium() && out.size() >= 10) break;
            out.add(m);
        }
        return out;
    }

    public static String selectedId() { return live.selected; }

    public static boolean isEnabled(String id) {
        CosmeticConfig.Entry e = live.models.get(id);
        return e != null && e.enabled;
    }

    /** The enabled cosmetic of a category, or null. */
    public static CosmeticModel enabledModel(CosmeticCategory cat) {
        for (CosmeticModel m : models) {
            if (m.category() != cat) continue;
            CosmeticConfig.Entry e = live.models.get(m.id());
            if (e != null && e.enabled) return m;
        }
        return null;
    }

    /** Live transform of a cosmetic (never null for a known id). */
    public static CosmeticTransform transformOf(String id) {
        CosmeticConfig.Entry e = live.models.get(id);
        if (e == null) {
            CosmeticModel m = BY_ID.get(id);
            e = new CosmeticConfig.Entry();
            e.transform = m == null ? new CosmeticTransform() : m.defaultTransform();
            live.models.put(id, e);
        }
        return e.transform;
    }

    public static boolean dirty() { return !live.sameAs(snapshot); }

    // ------------------------------------------------------------------ editing

    public static void select(String id) {
        if (BY_ID.containsKey(id)) live.selected = id;
    }

    /** Enabling a cosmetic disables the other cosmetics of the same category. */
    public static void setEnabled(String id, boolean on) {
        CosmeticModel m = BY_ID.get(id);
        if (m == null) return;
        if (on && m.category().requiresPremium() && (!dev.nebula.client.runtime.PremiumLicense.isActive() || !modelsOf(m.category()).contains(m))) return;
        transformOf(id);
        for (CosmeticModel other : models) {
            if (on && other.category().slot().equals(m.category().slot()) && !other.id().equals(id)) {
                CosmeticConfig.Entry e = live.models.get(other.id());
                if (e != null) e.enabled = false;
            }
        }
        live.models.get(id).enabled = on;
    }

    public static void resetPosition(String id) { transformOf(id).resetPosition(); }

    public static void resetScale(String id) {
        CosmeticModel m = BY_ID.get(id);
        transformOf(id).resetScale(m == null ? 1f : m.defaultScale());
    }

    public static void resetRotation(String id) { transformOf(id).resetRotation(); }

    /** Called when the editor opens: Cancel returns to this state. */
    public static void beginEditing() { snapshot = live.copy(); }

    public static void cancel() { live = snapshot.copy(); }

    /** @return null on success, otherwise an error message. */
    public static String apply() {
        live = prepare(live);
        String err = CosmeticConfigManager.saveActive(live);
        if (err == null) snapshot = live.copy();
        return err;
    }

    public static String saveConfig(String name) {
        live = prepare(live);
        return CosmeticConfigManager.save(name, live);
    }

    /** Loads a saved config into the live state (Cancel can still undo it, Apply makes it permanent). */
    public static String loadConfig(String name) {
        CosmeticConfigManager.Loaded l = CosmeticConfigManager.load(name);
        if (l.error() != null) return l.error();
        live = prepare(l.config());
        return null;
    }

    // ------------------------------------------------------------------ validation

    /** Validates a config against the loaded models and fills in a default entry for every model. */
    static CosmeticConfig prepare(CosmeticConfig in) {
        CosmeticConfig c = in == null ? new CosmeticConfig() : in;
        c.version = CosmeticConfig.VERSION;
        if (c.selected == null || !BY_ID.containsKey(c.selected)) {
            c.selected = models.isEmpty() ? "" : models.get(0).id();
        }
        if (c.models == null) c.models = new java.util.LinkedHashMap<>();
        Map<String, CosmeticConfig.Entry> clean = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, CosmeticConfig.Entry> e : c.models.entrySet()) {
            if (e.getKey() == null || e.getValue() == null || clean.size() >= CosmeticConfig.MAX_ENTRIES) continue;
            CosmeticConfig.Entry en = e.getValue();
            if (en.transform == null) en.transform = new CosmeticTransform();
            CosmeticModel m = BY_ID.get(e.getKey());
            en.transform.sanitize(m == null ? 1f : m.defaultScale());
            if (m == null || (m.category().requiresPremium() && !modelsOf(m.category()).contains(m))) en.enabled = false;
            clean.put(e.getKey(), en);
        }
        c.models = clean;
        for (CosmeticModel m : models) {
            c.models.computeIfAbsent(m.id(), k -> {
                CosmeticConfig.Entry en = new CosmeticConfig.Entry();
                en.transform = m.defaultTransform();
                return en;
            });
        }
        // at most one enabled cosmetic per category (the first one wins)
        java.util.Set<String> used = new java.util.HashSet<>();
        for (CosmeticModel m : models) {
            CosmeticConfig.Entry en = c.models.get(m.id());
            if (en.enabled && !used.add(m.category().slot())) en.enabled = false;
        }
        return c;
    }
}
