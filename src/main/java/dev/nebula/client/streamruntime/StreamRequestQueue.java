package dev.nebula.client.streamruntime;

import java.util.ArrayList;
import java.util.List;

/** Bounded, client-owned request queue. Playback is handled by the music adapter. */
public final class StreamRequestQueue {
    private final ArrayList<QueueEntry> entries = new ArrayList<>();
    private final int capacity;

    public StreamRequestQueue(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
    }

    public synchronized boolean offer(QueueEntry entry, boolean donorPriority, long minDonation) {
        if (entry == null || entries.size() >= capacity) return false;
        if (!entry.requestId().isBlank() && entries.stream().anyMatch(e ->
                e.platform() == entry.platform() && e.requestId().equals(entry.requestId()))) return false;
        int index = StreamRequestRules.computeQueueInsertionIndex(entries, entry, donorPriority, minDonation);
        entries.add(index, entry);
        return true;
    }

    public synchronized QueueEntry poll() {
        return entries.isEmpty() ? null : entries.remove(0);
    }

    public synchronized boolean cancelOwn(StreamEventBus.Platform platform, String username) {
        if (username == null || username.isBlank()) return false;
        for (int i = 0; i < entries.size(); i++) {
            QueueEntry entry = entries.get(i);
            if (entry.platform() == platform && entry.requesterUsername().equalsIgnoreCase(username.trim())) {
                entries.remove(i);
                return true;
            }
        }
        return false;
    }

    public synchronized List<QueueEntry> snapshot() { return List.copyOf(entries); }
    public synchronized void clear() { entries.clear(); }
}
