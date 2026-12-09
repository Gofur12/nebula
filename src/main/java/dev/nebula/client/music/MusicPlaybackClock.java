package dev.nebula.client.music;

import java.util.Objects;

/**
 * Provider-neutral playback timeline driven by authoritative provider samples.
 *
 * Position interpolation uses System.nanoTime(), never wall-clock time, so clock changes
 * cannot make lyrics jump. This class does not start audio or infer playback from queue selection.
 */
public final class MusicPlaybackClock {
    private Provider provider = Provider.NONE;
    private String trackKey = "";
    private long durationMs;
    private long anchorPositionMs;
    private long anchorNanos;
    private boolean playing;

    /** Replaces the timeline with a fresh sample received from a media provider. */
    public synchronized void update(
            Provider source, String key, long duration, long position, boolean isPlaying
    ) {
        if (source == null || source == Provider.NONE || key == null || key.isBlank()) {
            clear();
            return;
        }
        provider = source;
        trackKey = key;
        durationMs = Math.max(0L, duration);
        anchorPositionMs = clamp(position, durationMs);
        anchorNanos = System.nanoTime();
        playing = isPlaying && (durationMs == 0L || anchorPositionMs < durationMs);
    }

    /** Freezes the current interpolated position without losing the selected track. */
    public synchronized void pause() {
        if (provider == Provider.NONE || !playing) return;
        anchorPositionMs = positionAt(System.nanoTime());
        anchorNanos = System.nanoTime();
        playing = false;
    }

    /** Resumes interpolation from the frozen position. */
    public synchronized void resume() {
        if (provider == Provider.NONE || playing
                || (durationMs > 0L && anchorPositionMs >= durationMs)) return;
        anchorNanos = System.nanoTime();
        playing = true;
    }

    /** Seeks the timeline; callers should invoke this after a successful provider seek. */
    public synchronized void seek(long positionMs) {
        if (provider == Provider.NONE) return;
        anchorPositionMs = clamp(positionMs, durationMs);
        anchorNanos = System.nanoTime();
        if (durationMs > 0L && anchorPositionMs >= durationMs) playing = false;
    }

    /** Clears provider and track identity, position, duration, and playing state. */
    public synchronized void clear() {
        provider = Provider.NONE;
        trackKey = "";
        durationMs = 0L;
        anchorPositionMs = 0L;
        anchorNanos = System.nanoTime();
        playing = false;
    }

    /** Returns an immutable sample interpolated to the instant this method is called. */
    public synchronized Snapshot snapshot() {
        long now = System.nanoTime();
        long position = positionAt(now);
        boolean active = playing && (durationMs == 0L || position < durationMs);
        if (playing && !active) {
            anchorPositionMs = position;
            anchorNanos = now;
            playing = false;
        }
        return new Snapshot(provider, trackKey, durationMs, position, active);
    }

    private long positionAt(long nowNanos) {
        if (!playing) return clamp(anchorPositionMs, durationMs);
        long elapsedNanos = Math.max(0L, nowNanos - anchorNanos);
        long elapsedMs = elapsedNanos / 1_000_000L;
        long position = elapsedMs > Long.MAX_VALUE - anchorPositionMs
                ? Long.MAX_VALUE : anchorPositionMs + elapsedMs;
        return clamp(position, durationMs);
    }

    private static long clamp(long position, long duration) {
        long safe = Math.max(0L, position);
        return duration > 0L ? Math.min(safe, duration) : safe;
    }

    public enum Provider { NONE, YOUTUBE_MUSIC, SPOTIFY }

    public record Snapshot(Provider provider, String trackKey, long durationMs,
                           long positionMs, boolean playing) {
        public Snapshot {
            provider = Objects.requireNonNullElse(provider, Provider.NONE);
            trackKey = trackKey == null ? "" : trackKey;
            durationMs = Math.max(0L, durationMs);
            positionMs = clamp(positionMs, durationMs);
            if (provider == Provider.NONE) {
                trackKey = "";
                durationMs = 0L;
                positionMs = 0L;
                playing = false;
            }
        }

        public boolean hasTrack() {
            return provider != Provider.NONE && !trackKey.isBlank();
        }

        public float progress() {
            return durationMs <= 0L ? 0f
                    : Math.max(0f, Math.min(1f, (float) positionMs / (float) durationMs));
        }
    }
}
