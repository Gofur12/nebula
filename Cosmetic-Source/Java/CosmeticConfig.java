package dev.nebula.client.cosmetic;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Everything a saved cosmetic configuration contains: which model is selected in the editor and,
 * per cosmetic, whether it is enabled and its own transform. Kept completely separate from
 * {@code NebulaConfig}. Plain public fields so Gson can read and write it.
 */
public final class CosmeticConfig {
    public static final int VERSION = 1;
    public static final int MAX_ENTRIES = 512;

    public static final class Entry {
        public boolean enabled;
        public CosmeticTransform transform = new CosmeticTransform();

        public Entry copy() {
            Entry e = new Entry();
            e.enabled = enabled;
            e.transform = transform == null ? new CosmeticTransform() : transform.copy();
            return e;
        }
    }

    public int version = VERSION;
    /** Model id selected in the editor (not necessarily enabled). */
    public String selected = "";
    public Map<String, Entry> models = new LinkedHashMap<>();

    public CosmeticConfig copy() {
        CosmeticConfig c = new CosmeticConfig();
        c.version = version;
        c.selected = selected == null ? "" : selected;
        for (Map.Entry<String, Entry> e : models.entrySet()) c.models.put(e.getKey(), e.getValue().copy());
        return c;
    }

    public boolean sameAs(CosmeticConfig o) {
        if (o == null || !Objects.equals(selected, o.selected) || models.size() != o.models.size()) return false;
        for (Map.Entry<String, Entry> e : models.entrySet()) {
            Entry b = o.models.get(e.getKey());
            Entry a = e.getValue();
            if (b == null || a.enabled != b.enabled || !a.transform.sameAs(b.transform)) return false;
        }
        return true;
    }
}
