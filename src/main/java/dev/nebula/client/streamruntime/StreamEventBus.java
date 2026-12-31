package dev.nebula.client.streamruntime;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Nebula-owned event buffer. Producers may run off the render thread.
 * No dependency on the legacy stream bridge or the AI component.
 */
public final class StreamEventBus {
    public enum Platform { YOUTUBE, TIKTOK, SAWERIA, SOCIABUZZ, SYSTEM }
    public enum Kind { CHAT, FOLLOW, DONATION, LIKE, STATUS }

    /** What a donation alert shows: the amount as paid, and the gift if there is one. */
    public record Detail(String amountText, double amount, String currency, String item, int count) {}

    public record Event(Platform platform, Kind kind, String id, String user,
                        String message, String amount, long timestampMs, PlatformRoleKind role,
                        String displayName, String avatarUrl, Detail detail) {
        public Event(Platform platform, Kind kind, String id, String user,
                     String message, String amount, long timestampMs, PlatformRoleKind role,
                     String displayName, String avatarUrl) {
            this(platform, kind, id, user, message, amount, timestampMs, role, displayName, avatarUrl, null);
        }
        public Event(Platform platform, Kind kind, String id, String user,
                     String message, String amount, long timestampMs) {
            this(platform, kind, id, user, message, amount, timestampMs,
                    PlatformRoleKind.VIEWER, user, "");
        }
        public Event {
            platform = Objects.requireNonNull(platform);
            kind = Objects.requireNonNull(kind);
            id = id == null ? "" : id;
            user = user == null ? "" : user;
            message = message == null ? "" : message;
            amount = amount == null ? "" : amount;
            role = role == null ? PlatformRoleKind.VIEWER : role;
            displayName = displayName == null || displayName.isBlank() ? user : displayName;
            avatarUrl = avatarUrl == null ? "" : avatarUrl;
            if (timestampMs <= 0) timestampMs = System.currentTimeMillis();
        }
    }

    private final ArrayDeque<Event> queue = new ArrayDeque<>();
    private final int capacity;
    private long dropped;

    public StreamEventBus(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
    }

    /** Drops the oldest pending event on overflow. */
    public synchronized void publish(Event event) {
        Objects.requireNonNull(event);
        // A status update supersedes any pending status for the same platform.
        // Keep the newest state without allowing reconnect loops to fill the bus.
        if (event.kind() == Kind.STATUS) {
            var iterator = queue.iterator();
            while (iterator.hasNext()) {
                Event pending = iterator.next();
                if (pending.kind() == Kind.STATUS && pending.platform() == event.platform()) {
                    iterator.remove();
                    break;
                }
            }
        }
        if (queue.size() == capacity) {
            // Prefer dropping ordinary chat/status over donation and follow alerts.
            // If the buffer contains only alerts, retain the newest bounded batch.
            boolean important = event.kind() == Kind.DONATION
                    || event.kind() == Kind.FOLLOW || event.kind() == Kind.LIKE;
            if (!important) {
                dropped++;
                return;
            }
            boolean evicted = false;
            var iterator = queue.iterator();
            while (iterator.hasNext()) {
                Event pending = iterator.next();
                if (pending.kind() == Kind.CHAT || pending.kind() == Kind.STATUS) {
                    iterator.remove();
                    evicted = true;
                    break;
                }
            }
            if (!evicted) queue.removeFirst();
            dropped++;
        }
        queue.addLast(event);
    }

    /** Returns a detached batch; call from the client tick, not a network thread. */
    public synchronized List<Event> drain(int limit) {
        if (limit < 0) throw new IllegalArgumentException("limit");
        List<Event> batch = new ArrayList<>(Math.min(limit, queue.size()));
        while (batch.size() < limit && !queue.isEmpty()) batch.add(queue.removeFirst());
        return batch;
    }

    public synchronized int pending() { return queue.size(); }
    public synchronized long dropped() { return dropped; }
    public synchronized void clear() { queue.clear(); dropped = 0; }
}
