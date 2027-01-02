package dev.nebula.client.streamruntime;

import java.util.ArrayDeque;
import java.util.List;
import java.util.function.Function;

/** Bounded newest-first playback history. Entries retain their playback payload. */
public final class StreamPlaybackHistory<T> {
    private final ArrayDeque<T> entries = new ArrayDeque<>();
    private final int capacity;
    private final Function<T, String> id;

    public StreamPlaybackHistory(int capacity, Function<T, String> id) {
        if (capacity < 1) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
        this.id = java.util.Objects.requireNonNull(id);
    }

    public synchronized void record(T entry) {
        if (entry == null) return;
        T latest = entries.peekFirst();
        String key = id.apply(entry);
        if (latest != null && key != null && !key.isBlank() && key.equals(id.apply(latest))) return;
        entries.addFirst(entry);
        while (entries.size() > capacity) entries.removeLast();
    }

    public synchronized List<T> snapshot() { return List.copyOf(entries); }

    public synchronized T find(String requestId) {
        if (requestId == null || requestId.isBlank()) return null;
        for (T entry : entries) if (requestId.equals(id.apply(entry))) return entry;
        return null;
    }

    public synchronized void clear() { entries.clear(); }
}
