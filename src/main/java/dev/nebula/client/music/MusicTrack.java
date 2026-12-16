package dev.nebula.client.music;

import java.util.Locale;

/** Immutable playback snapshot used by the Nebula Music Hub. */
public final class MusicTrack {
    public final String title;
    public final String artist;
    public final String album;
    public final String source;
    public final long durationMs;
    public final long positionMs;
    public final long sampledAtNanos;
    public final boolean playing;

    public MusicTrack(String title, String artist, String album, String source,
                      long durationMs, long positionMs, boolean playing) {
        this.title = clean(title);
        this.artist = clean(artist);
        this.album = clean(album);
        this.source = clean(source);
        this.durationMs = Math.max(0L, durationMs);
        this.positionMs = Math.max(0L, positionMs);
        this.playing = playing;
        this.sampledAtNanos = System.nanoTime();
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public long positionNow() {
        long position = positionMs;
        if (playing) position += Math.max(0L, (System.nanoTime() - sampledAtNanos) / 1_000_000L);
        return durationMs > 0L ? Math.min(position, durationMs) : position;
    }

    public boolean isEmpty() {
        return title.isEmpty();
    }

    public String key() {
        return (artist + "\u0000" + title).toLowerCase(Locale.ROOT);
    }
}
