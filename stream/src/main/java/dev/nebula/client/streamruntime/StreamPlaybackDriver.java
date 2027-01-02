package dev.nebula.client.streamruntime;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Staged client-thread driver for request playback. The adapter resolves tracks
 * asynchronously; only tick() may start playback. No legacy bridge dependency.
 * Not attached to the live runtime until the full migration is ready.
 */
public final class StreamPlaybackDriver<T> {
    public enum PlaybackState { WAITING, FINISHED, FAILED, INTERRUPTED }
    public interface Adapter<T> {
        CompletableFuture<T> resolve(QueueEntry entry);
        String title(T track);
        /** Artist or channel name, or empty if unknown. */
        default String artist(T track) { return ""; }
        /** Duration in milliseconds, or zero if the catalog does not know it. */
        long durationMs(T track);
        /** Return true only if the audio backend accepted the track. */
        boolean play(T track);
        void stop();
        /** Poll only on the client thread; adapters without monitoring may report completion explicitly. */
        default PlaybackState poll() { return PlaybackState.WAITING; }
    }

    private final StreamPlaybackCoordinator playback;
    private final Adapter<T> adapter;
    private CompletableFuture<T> resolving;
    private long resolvingToken;

    public StreamPlaybackDriver(StreamPlaybackCoordinator playback, Adapter<T> adapter) {
        this.playback = Objects.requireNonNull(playback);
        this.adapter = Objects.requireNonNull(adapter);
    }

    /** Call on the client thread, never on a network callback thread. */
    public void tick(StreamSettingsSnapshot settings) {
        var active = playback.playing();
        if (active != null) {
            PlaybackState state;
            try { state = adapter.poll(); }
            catch (RuntimeException failure) { state = PlaybackState.FAILED; }
            if (state == PlaybackState.FINISHED) playback.finished(active.token());
            else if (state == PlaybackState.FAILED || state == PlaybackState.INTERRUPTED)
                playback.endedEarly(active.token(), state == PlaybackState.FAILED ? "Playback failed" : "Playback interrupted");
            else return;
        }
        boolean autoPlay = settings != null && settings.autoPlay();
        if (resolving != null) {
            var loading = playback.loading();
            if (loading == null || loading.token() != resolvingToken) {
                resolving.cancel(false);
                resolving = null;
                return;
            }
            if (!resolving.isDone()) return;
            var completed = resolving;
            long token = resolvingToken;
            resolving = null;
            T track;
            try {
                track = completed.join();
            } catch (RuntimeException failure) {
                playback.failed(token, "Track resolution failed");
                return;
            }
            if (track == null) {
                playback.failed(token, "Track not found");
                return;
            }
            if (!autoPlay) {
                playback.failed(token, "Playback disabled");
                return;
            }
            try {
                QueueEntry entry = loading.entry();
                boolean donor = entry.role() == PlatformRoleKind.DONOR
                        || (entry.donationAmount() > 0 && entry.donationAmount() >= settings.minimumDonationIdr());
                if (!StreamRequestRules.isDurationAllowed(adapter.durationMs(track), entry.role(), donor,
                        settings.maxDurationSeconds(), settings.donorMaxDurationSeconds())) {
                    playback.failed(token, "Track exceeds duration limit");
                    return;
                }
                // Read metadata before starting audio to avoid untracked playback on failure.
                String title = adapter.title(track);
                // The query may be innocent while the resolved song is blacklisted.
                String banned = settings.blacklist().matchTrack(entry.query(), title, adapter.artist(track));
                if (banned != null) {
                    playback.failed(token, "Blacklisted: " + banned);
                    return;
                }
                if (adapter.play(track)) playback.started(token, title);
                else playback.failed(token, "Playback rejected");
            } catch (RuntimeException failure) {
                playback.failed(token, "Playback failed");
            }
            return;
        }
        if (!autoPlay) return;
        var ticket = playback.beginNext();
        if (ticket == null) return;
        resolvingToken = ticket.token();
        try {
            resolving = adapter.resolve(ticket.entry());
            if (resolving == null) playback.failed(ticket.token(), "No resolver");
        } catch (RuntimeException failure) {
            playback.failed(ticket.token(), "Track resolution failed");
        }
    }

    /** Called by the audio adapter on the client thread for the matching track. */
    public boolean finished(long token) { return playback.finished(token); }

    /** Skip only the active request; preserve the remaining queue. Client thread only. */
    public boolean skip() {
        if (playback.playing() == null) return false;
        playback.reset();
        adapter.stop();
        return true;
    }

    /** Invalidate pending work before stopping the audio backend. */
    public void stop() {
        if (resolving != null) resolving.cancel(false);
        resolving = null;
        playback.reset();
        adapter.stop();
    }
}
