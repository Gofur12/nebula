package dev.nebula.client.streamruntime;

import java.util.Locale;
import java.util.Objects;

/** Staged native admission boundary. Search and playback remain outside its lock. */
public final class StreamRequestCoordinator {
    private final StreamRequestQueue queue;
    private final StreamKnownUsers users;
    private final StreamRequestCooldowns cooldowns = new StreamRequestCooldowns();
    private final StreamPendingApprovals<QueueEntry> pending =
            new StreamPendingApprovals<>(QueueEntry::requestId);
    private final StreamFeedbackQueue feedback;
    private java.util.function.Supplier<java.util.List<QueueEntry>> active = java.util.List::of;

    /** Requests currently resolving or playing, so they are not queued twice. */
    public synchronized void trackActive(java.util.function.Supplier<java.util.List<QueueEntry>> source) {
        active = Objects.requireNonNull(source);
    }

    public StreamRequestCoordinator(StreamRequestQueue queue, StreamKnownUsers users,
                                    StreamFeedbackQueue feedback) {
        this.queue = Objects.requireNonNull(queue);
        this.users = Objects.requireNonNull(users);
        this.feedback = Objects.requireNonNull(feedback);
    }

    /** Submit a resolved entry with its originating chat event. Not yet wired to live UI. */
    public synchronized StreamFeedbackQueue.Kind submit(StreamSettingsSnapshot settings,
            StreamEventBus.Event event, QueueEntry entry, long donationIdr, long now) {
        Objects.requireNonNull(entry);
        Objects.requireNonNull(event);
        if (event.kind() != StreamEventBus.Kind.CHAT || entry.platform() != event.platform()
                || !entry.requesterUsername().equalsIgnoreCase(event.user())
                || entry.requestId().isBlank() || entry.query().isBlank())
            return report(StreamFeedbackQueue.Kind.REJECTED_PERMISSION, entry, "invalid request");
        String key = userKey(event.platform(), event.user());
        int own = queue.countOwn(event.platform(), event.user());
        int total = queue.size() + pending.size();
        for (QueueEntry e : pending.snapshot()) {
            if (e.platform() == event.platform()
                    && e.requesterUsername().equalsIgnoreCase(event.user())) own++;
        }
        var decision = StreamRequestPreflight.check(settings, event, entry.query(), users,
                donationIdr, cooldowns, key, now, own, total);
        if (!decision.allowed()) return report(decision.rejection(), entry, decision.detail());
        if (queue.snapshot().stream().anyMatch(e -> e.platform() == entry.platform()
                && e.requestId().equals(entry.requestId()))
                || pending.snapshot().stream().anyMatch(e -> e.platform() == entry.platform()
                && e.requestId().equals(entry.requestId())))
            return report(StreamFeedbackQueue.Kind.REJECTED_DUPLICATE, entry, "");
        if (sameSongPresent(entry.query()))
            return report(StreamFeedbackQueue.Kind.REJECTED_DUPLICATE, entry, "");
        if (settings.requireApproval()) {
            pending.insert(pending.size(), entry);
            return report(StreamFeedbackQueue.Kind.PENDING_APPROVAL, entry, "");
        }
        if (!queue.offer(entry, settings.donorPriority(), settings.minimumDonationIdr()))
            return report(StreamFeedbackQueue.Kind.REJECTED_QUEUE_FULL, entry, "");
        applyCooldown(settings, key, now);
        return report(StreamFeedbackQueue.Kind.QUEUED, entry, "");
    }

    /** Caller must authorize the moderator before invoking this method. */
    public synchronized boolean approve(StreamSettingsSnapshot settings,
            StreamEventBus.Platform platform, String requestId, long now) {
        QueueEntry entry = takePending(platform, requestId);
        if (entry == null) return false;
        if (!queue.offer(entry, settings.donorPriority(), settings.minimumDonationIdr())) {
            pending.insert(pending.size(), entry);
            report(StreamFeedbackQueue.Kind.REJECTED_QUEUE_FULL, entry, "");
            return false;
        }
        applyCooldown(settings, userKey(entry.platform(), entry.requesterUsername()), now);
        report(StreamFeedbackQueue.Kind.QUEUED, entry, "");
        return true;
    }

    public synchronized QueueEntry reject(StreamEventBus.Platform platform, String requestId) {
        return takePending(platform, requestId);
    }

    /** Cancel the newest own request across both approval and playback queues. */
    public synchronized QueueEntry cancelOwn(StreamEventBus.Platform platform, String user) {
        if (platform == null || user == null || user.isBlank()) return null;
        QueueEntry latest = null;
        for (QueueEntry entry : pending.snapshot()) {
            if (entry.platform() == platform && entry.requesterUsername().equalsIgnoreCase(user.trim())
                    && (latest == null || entry.requestedAtMs() >= latest.requestedAtMs())) latest = entry;
        }
        QueueEntry queued = queue.latestOwn(platform, user);
        if (latest != null && (queued == null || latest.requestedAtMs() > queued.requestedAtMs())) {
            QueueEntry target = latest;
            pending.removeIf(e -> e == target);
            return latest;
        }
        return queue.removeLatestOwn(platform, user);
    }

    private boolean sameSongPresent(String query) {
        String key = songKey(query);
        return java.util.stream.Stream.of(queue.snapshot(), pending.snapshot(), active.get())
                .flatMap(java.util.List::stream).anyMatch(e -> songKey(e.query()).equals(key));
    }

    /** Case and spacing are ignored; links keep case because video IDs are case sensitive. */
    private static String songKey(String query) {
        String text = query.trim().replaceAll("\\s+", " ");
        return text.contains("://") ? text : text.toLowerCase(Locale.ROOT);
    }

    public synchronized void resetCooldowns() { cooldowns.clear(); }

    public synchronized void clearPending() { pending.clear(); }

    /** Lift the per-user cooldown of a request that could not be played. */
    public synchronized void releaseUserCooldown(QueueEntry entry) {
        if (entry != null) cooldowns.removeUser(userKey(entry.platform(), entry.requesterUsername()));
    }

    private QueueEntry takePending(StreamEventBus.Platform platform, String id) {
        if (platform == null || id == null) return null;
        for (QueueEntry entry : pending.snapshot()) {
            if (entry.platform() == platform && entry.requestId().equals(id)) {
                pending.removeIf(e -> e == entry);
                return entry;
            }
        }
        return null;
    }

    private void applyCooldown(StreamSettingsSnapshot settings, String key, long now) {
        if (settings.globalCooldownSeconds() > 0)
            cooldowns.setGlobal(now + settings.globalCooldownSeconds() * 1000L);
        if (settings.userCooldownSeconds() > 0)
            cooldowns.putUser(key, now + settings.userCooldownSeconds() * 1000L, now);
    }

    private static String userKey(StreamEventBus.Platform platform, String user) {
        return platform.name() + "|" + user.trim().toLowerCase(Locale.ROOT);
    }

    private StreamFeedbackQueue.Kind report(StreamFeedbackQueue.Kind kind, QueueEntry entry, String detail) {
        feedback.offer(new StreamFeedbackQueue.Feedback(kind, entry.platform(),
                entry.requesterUsername(), entry.query(), detail, System.currentTimeMillis()));
        return kind;
    }

    public synchronized java.util.List<QueueEntry> pending() { return pending.snapshot(); }
    public synchronized void clear() { pending.clear(); cooldowns.clear(); }
}
