package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Immutable read-side view of the current provider catalog search. */
public final class CatalogSnapshotStore {
    private static final Snapshot EMPTY = new Snapshot("", List.of(), false, false, "");
    private final AtomicReference<Snapshot> current = new AtomicReference<>(EMPTY);

    public Snapshot current() {
        return current.get();
    }

    public void begin(String query) {
        // Results belong to the previous query and must not remain actionable
        // while a new provider request is in flight.
        current.set(new Snapshot(query, List.of(), true, false, "Searching…"));
    }

    public void publish(String query, List<CatalogItem> items, boolean hasMore, String status) {
        current.set(new Snapshot(query, items, false, hasMore, status));
    }

    public void fail(String query, String status) {
        current.set(new Snapshot(query, List.of(), false, false, status));
    }

    public void clear() {
        current.set(EMPTY);
    }

    public record Snapshot(String query, List<CatalogItem> items, boolean loading,
                           boolean hasMore, String status) {
        public Snapshot {
            query = safe(query).trim();
            items = items == null ? List.of() : List.copyOf(items);
            status = safe(status);
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }
}
