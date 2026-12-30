package dev.nebula.client.streamruntime;

import java.util.LinkedHashMap;
import java.util.Map;

/** Bounded insertion-order cache; missing message IDs are accepted. */
public final class StreamMessageDedup {
    private final int limit;
    private final Map<String, Boolean> ids = new LinkedHashMap<>();

    public StreamMessageDedup(int limit) { this.limit = Math.max(1, limit); }

    public synchronized boolean mark(String id) {
        if (id == null || id.isEmpty()) return true;
        if (ids.containsKey(id)) return false;
        ids.put(id, Boolean.TRUE);
        if (ids.size() > limit) ids.remove(ids.keySet().iterator().next());
        return true;
    }

    public synchronized void clear() { ids.clear(); }
}
