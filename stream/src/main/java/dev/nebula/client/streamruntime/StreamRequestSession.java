package dev.nebula.client.streamruntime;

import java.util.Objects;
import java.util.function.ToLongFunction;

/**
 * Staged client-thread composition of the native request pipeline.
 * The live bridge must not drain commands concurrently with this session.
 * Transport, settings and audio are supplied by the future integration.
 */
public final class StreamRequestSession<T> {
    private final StreamRuntime runtime;
    private final StreamRequestCoordinator requests;
    private final StreamPlaybackCoordinator playback;
    private final StreamCommandRouter router;
    private final StreamPlaybackDriver<T> driver;
    private final ToLongFunction<StreamEventBus.Event> donationLookup;

    public StreamRequestSession(StreamRuntime runtime, StreamPlaybackDriver.Adapter<T> adapter,
            ToLongFunction<StreamEventBus.Event> donationLookup) {
        this.runtime = Objects.requireNonNull(runtime);
        this.donationLookup = Objects.requireNonNull(donationLookup);
        requests = new StreamRequestCoordinator(runtime.requests(), runtime.knownUsers(), runtime.feedback());
        playback = new StreamPlaybackCoordinator(runtime.requests(), runtime.feedback());
        router = new StreamCommandRouter(requests, new StreamRequestControls(requests, playback));
        playback.onLoadingFailed(requests::releaseUserCooldown);
        requests.trackActive(() -> java.util.stream.Stream.of(playback.loading(), playback.playing())
                .filter(Objects::nonNull).map(StreamPlaybackCoordinator.Ticket::entry).toList());
        driver = new StreamPlaybackDriver<>(playback, adapter);
    }

    /** Invoke only from the client thread after runtime.tick(). */
    public void tick(StreamSettingsSnapshot settings) {
        if (settings == null || !runtime.isRunning()) return;
        for (var input : runtime.drainCommandEvents()) {
            long amount = Math.max(0L, donationLookup.applyAsLong(input.event()));
            var result = router.route(input, settings, amount, System.currentTimeMillis());
            if (result.control() != null) {
                var control = result.control();
                if (control.action() == StreamRequestControls.Action.SKIP) driver.skip();
                if (control.action() == StreamRequestControls.Action.CANCELLED && control.entry() != null) {
                    QueueEntry entry = control.entry();
                    runtime.feedback().offer(new StreamFeedbackQueue.Feedback(
                            StreamFeedbackQueue.Kind.INFO, entry.platform(), entry.requesterUsername(),
                            entry.query(), "Request cancelled", System.currentTimeMillis()));
                }
            }
        }
        driver.tick(settings);
    }

    /** Feedback is consumed by the future client UI, never by a transport thread. */
    public java.util.List<StreamFeedbackQueue.Feedback> drainFeedback(int limit) {
        return runtime.feedback().drain(limit);
    }

    /** Caller must authorize moderator actions before invoking these methods. */
    public boolean approve(StreamSettingsSnapshot settings, StreamEventBus.Platform platform, String id) {
        return settings != null && router.approve(settings, platform, id, System.currentTimeMillis());
    }
    public QueueEntry reject(StreamEventBus.Platform platform, String id) {
        QueueEntry entry = router.reject(platform, id);
        if (entry != null) runtime.feedback().offer(new StreamFeedbackQueue.Feedback(
                StreamFeedbackQueue.Kind.INFO, entry.platform(), entry.requesterUsername(),
                entry.query(), "Request rejected", System.currentTimeMillis()));
        return entry;
    }
    /** Queue controls below are for the streamer's UI, on the client thread. */
    public void resetCooldowns() { requests.resetCooldowns(); }
    public int approveAll(StreamSettingsSnapshot settings) {
        int approved = 0;
        for (QueueEntry entry : requests.pending()) {
            if (approve(settings, entry.platform(), entry.requestId())) approved++;
        }
        return approved;
    }
    public boolean remove(StreamEventBus.Platform platform, String id) {
        return runtime.requests().removeById(platform, id) != null;
    }
    public boolean moveToFront(StreamEventBus.Platform platform, String id) {
        return runtime.requests().moveToFront(platform, id);
    }
    /** Drops waiting requests; the current song keeps playing. */
    public void clearQueue() {
        runtime.requests().clear();
        requests.clearPending();
    }
    public java.util.List<QueueEntry> history() { return playback.history(); }
    public void clearHistory() { playback.clearHistory(); }
    public boolean replay(String requestId) {
        QueueEntry old = playback.findPlayed(requestId);
        return old != null && runtime.requests().offerFirst(new QueueEntry(
                "replay-" + java.util.UUID.randomUUID(), old.query(), old.requesterUsername(),
                old.requesterDisplayName(), old.platform(), old.role(), old.donationAmount(),
                System.currentTimeMillis(), old.requesterAvatarUrl()));
    }
    /** Skips the current song and returns the text the caller should add to the saved blacklist. */
    public String skipForBlacklist() {
        var current = playback.playing();
        if (current == null) return "";
        String title = playback.playingTitle();
        String keyword = title.isBlank() ? current.entry().query() : title;
        driver.skip();
        return keyword;
    }
    /** Skips the request that is playing; false if there is none. */
    public boolean skip() { return driver.skip(); }
    public boolean finished(long token) { return driver.finished(token); }
    public StreamPlaybackCoordinator.Ticket playing() { return playback.playing(); }
    /** Read-only snapshot for a future native queue panel. */
    public java.util.List<QueueEntry> queued() { return runtime.requests().snapshot(); }
    public StreamPlaybackCoordinator.Ticket loading() { return playback.loading(); }
    /** Includes requests waiting for approval, queued, resolving or playing. */
    public boolean busy() {
        return !requests.pending().isEmpty() || runtime.requests().size() > 0
                || playback.loading() != null || playback.playing() != null;
    }
    public java.util.List<QueueEntry> pending() { return requests.pending(); }

    /** Stop audio and clear session-owned state before stopping the runtime. */
    public void stop() {
        driver.stop();
        router.reset();
        runtime.requests().clear();
    }
}
