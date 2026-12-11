package dev.nebula.client.music.model;

import java.util.Locale;

/**
 * Immutable snapshot of the currently observed media track.
 *
 * <p>This is the portable model layer migrated from Lyrics-nebula. It has no
 * Minecraft, Fabric, UI, or audio-device dependencies.</p>
 */
public final class Track {
    public final String title;
    public final String artist;
    public final String album;
    public final long durationMs;
    public final long positionMs;
    public final long sampledAtNanos;
    public final boolean playing;
    public final String sourceApp;
    public final long rawPositionMs;
    public final long updatedFt;

    public Track(String title, String artist, String album, long durationMs,
                 long positionMs, boolean playing, String sourceApp) {
        this(title, artist, album, durationMs, positionMs, playing, sourceApp, -1L);
    }

    public Track(String title, String artist, String album, long durationMs,
                 long positionMs, boolean playing, String sourceApp, long rawPositionMs) {
        this(title, artist, album, durationMs, positionMs, playing, sourceApp,
                rawPositionMs, -1L, System.nanoTime());
    }

    public Track(String title, String artist, String album, long durationMs,
                 long positionMs, boolean playing, String sourceApp,
                 long rawPositionMs, long updatedFt, long sampledAtNanos) {
        this.title = title == null ? "" : title.trim();
        this.artist = artist == null ? "" : artist.trim();
        this.album = album == null ? "" : album.trim();
        this.durationMs = Math.max(0L, durationMs);
        this.positionMs = Math.max(0L, positionMs);
        this.sampledAtNanos = sampledAtNanos;
        this.playing = playing;
        this.sourceApp = sourceApp == null ? "" : sourceApp;
        this.rawPositionMs = rawPositionMs;
        this.updatedFt = updatedFt;
    }

    public Track keepClock(Track fresh) {
        return new Track(
                fresh.title, fresh.artist, fresh.album, fresh.durationMs,
                this.positionMs, fresh.playing, fresh.sourceApp,
                fresh.rawPositionMs, fresh.updatedFt, this.sampledAtNanos
        );
    }

    public static Track at(Track fresh, long positionMs) {
        return new Track(
                fresh.title, fresh.artist, fresh.album, fresh.durationMs,
                positionMs, fresh.playing, fresh.sourceApp,
                fresh.rawPositionMs, fresh.updatedFt, System.nanoTime()
        );
    }

    public String key() {
        return (this.artist + "\u0000" + this.title).toLowerCase(Locale.ROOT);
    }

    /**
     * Returns the lyric-adjusted playback clock. Source MediaManager.position()
     * already includes global and per-song lyric offsets; callers must not add
     * those offsets again after using this value.
     */
    public long lyricPositionNow() {
        return positionNow();
    }

    /**
     * Returns the provider/raw playback clock without lyric offsets, or -1
     * when the snapshot does not carry a raw clock.
     */
    public long rawPositionNow() {
        if (this.rawPositionMs < 0L) {
            return -1L;
        }
        return advance(this.rawPositionMs);
    }

    public long positionNow() {
        return advance(this.positionMs);
    }

    private long advance(long sampledPositionMs) {
        long position = sampledPositionMs;
        if (this.playing) {
            long elapsedNanos = Math.max(0L, System.nanoTime() - this.sampledAtNanos);
            position += elapsedNanos / 1_000_000L;
        }
        position = Math.max(0L, position);
        if (this.durationMs > 0L) {
            position = Math.min(position, this.durationMs);
        }
        return position;
    }

    public boolean isEmpty() {
        return this.title.isEmpty();
    }
}
