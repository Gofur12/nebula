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

    /** Put a replayed request at the head; false if the queue is full. */
    public synchronized boolean offerFirst(QueueEntry entry) {
        if (entry == null || entries.size() >= capacity) return false;
        entries.add(0, entry);
        return true;
    }

    public synchronized boolean moveToFront(StreamEventBus.Platform platform, String requestId) {
        QueueEntry entry = removeById(platform, requestId);
        if (entry == null) return false;
        entries.add(0, entry);
        return true;
    }

    public synchronized QueueEntry poll() {
        return entries.isEmpty() ? null : entries.remove(0);
    }

    /** Cancel the most recently queued request belonging to this platform user. */
    public synchronized boolean cancelOwn(StreamEventBus.Platform platform, String username) {
        return removeLatestOwn(platform, username) != null;
    }

    /** Returns the removed entry for feedback; never removes another platform's request. */
    public synchronized QueueEntry removeLatestOwn(StreamEventBus.Platform platform, String username) {
        QueueEntry latest = latestOwn(platform, username);
        if (latest == null) return null;
        entries.remove(latest);
        return latest;
    }

    /** Latest by request time, independent of donor-priority ordering. */
    public synchronized QueueEntry latestOwn(StreamEventBus.Platform platform, String username) {
        if (platform == null || username == null || username.isBlank()) return null;
        String user = username.trim();
        int latest = -1;
        for (int i = 0; i < entries.size(); i++) {
            QueueEntry entry = entries.get(i);
            if (entry.platform() == platform && entry.requesterUsername().equalsIgnoreCase(user)
                    && (latest < 0 || entry.requestedAtMs() >= entries.get(latest).requestedAtMs())) {
                latest = i;
            }
        }
        return latest < 0 ? null : entries.get(latest);
    }

    /** Count queued requests for the same platform identity. */
    public synchronized int countOwn(StreamEventBus.Platform platform, String username) {
        if (platform == null || username == null || username.isBlank()) return 0;
        String user = username.trim();
        int count = 0;
        for (QueueEntry entry : entries) {
            if (entry.platform() == platform && entry.requesterUsername().equalsIgnoreCase(user)) count++;
        }
        return count;
    }

    /** Remove a specific request after approval or rejection, without affecting other users. */
    public synchronized QueueEntry removeById(StreamEventBus.Platform platform, String requestId) {
        if (platform == null || requestId == null || requestId.isBlank()) return null;
        for (int i = 0; i < entries.size(); i++) {
            QueueEntry entry = entries.get(i);
            if (entry.platform() == platform && entry.requestId().equals(requestId)) return entries.remove(i);
        }
        return null;
    }

    public synchronized int size() { return entries.size(); }

    public synchronized List<QueueEntry> snapshot() { return List.copyOf(entries); }
    public synchronized void clear() { entries.clear(); }
}
