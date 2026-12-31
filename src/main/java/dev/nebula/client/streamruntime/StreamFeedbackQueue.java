package dev.nebula.client.streamruntime;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Native request feedback buffer. Producers never render directly from a worker thread. */
public final class StreamFeedbackQueue {
    public enum Kind {
        NOW_PLAYING, QUEUED, REJECTED_COOLDOWN_USER, REJECTED_COOLDOWN_GLOBAL,
        REJECTED_QUEUE_FULL, REJECTED_DUPLICATE, REJECTED_PERMISSION, REJECTED_BLACKLIST,
        REJECTED_DURATION, REJECTED_MIN_DONATION, PENDING_APPROVAL, NOT_FOUND, INFO
    }

    public record Feedback(Kind kind, StreamEventBus.Platform platform, String requester,
                           String trackTitle, String message, long timestampMs) {
        public Feedback {
            kind = kind == null ? Kind.INFO : kind;
            platform = platform == null ? StreamEventBus.Platform.SYSTEM : platform;
            requester = requester == null ? "" : requester;
            trackTitle = trackTitle == null ? "" : trackTitle;
            message = message == null ? "" : message;
            if (timestampMs <= 0) timestampMs = System.currentTimeMillis();
        }
        public boolean accepted() { return kind == Kind.NOW_PLAYING || kind == Kind.QUEUED; }
        public boolean rejected() { return !accepted() && kind != Kind.INFO && kind != Kind.PENDING_APPROVAL; }
    }

    private final ArrayDeque<Feedback> queue = new ArrayDeque<>();
    private final int capacity;
    private long dropped;

    public StreamFeedbackQueue(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
    }

    public synchronized void offer(Feedback feedback) {
        Objects.requireNonNull(feedback);
        if (queue.size() == capacity) { queue.removeFirst(); dropped++; }
        queue.addLast(feedback);
    }

    public synchronized List<Feedback> drain(int limit) {
        if (limit < 0) throw new IllegalArgumentException("limit");
        var result = new ArrayList<Feedback>(Math.min(limit, queue.size()));
        while (result.size() < limit && !queue.isEmpty()) result.add(queue.removeFirst());
        return result;
    }

    public synchronized long dropped() { return dropped; }
    public synchronized void clear() { queue.clear(); dropped = 0; }
}
