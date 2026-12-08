package dev.nebula.client.visual.lyrics;

import java.util.Locale;

/** Playback snapshot model ported from Lyrics Zymu; clock advances without polling. */
public final class ZymuTrack {
    public final String title, artist, album, sourceApp, genre;
    public final long durationMs, positionMs, sampledAtNanos, rawPositionMs, updatedAt;
    public final boolean playing;

    public ZymuTrack(String title, String artist, String album, long durationMs, long positionMs,
                     boolean playing, String sourceApp) {
        this(title, artist, album, durationMs, positionMs, playing, sourceApp, -1L, -1L,
                System.nanoTime(), null);
    }

    public ZymuTrack(String title, String artist, String album, long durationMs, long positionMs,
                     boolean playing, String sourceApp, long rawPositionMs, long updatedAt,
                     long sampledAtNanos, String genre) {
        this.title = clean(title);
        this.artist = clean(artist);
        this.album = clean(album);
        this.durationMs = Math.max(0L, durationMs);
        this.positionMs = Math.max(0L, positionMs);
        this.playing = playing;
        this.sourceApp = clean(sourceApp);
        this.rawPositionMs = rawPositionMs;
        this.updatedAt = updatedAt;
        this.sampledAtNanos = sampledAtNanos;
        this.genre = genre == null || genre.isBlank()
                ? LyricsZymuTitleCleaner.inferGenre(this.title, this.artist, this.album)
                : LyricsZymuTitleCleaner.normalizeGenreOrDefault(genre);
    }

    public String key() {
        return (artist + "\u0000" + title).toLowerCase(Locale.ROOT);
    }

    public long positionNow() {
        long position = positionMs;
        if (playing) position += Math.max(0L, (System.nanoTime() - sampledAtNanos) / 1_000_000L);
        return durationMs > 0L ? Math.min(position, durationMs) : position;
    }

    public boolean isEmpty() { return title.isEmpty(); }

    public ZymuTrack keepClock(ZymuTrack newer) {
        if (newer == null) return this;
        String preferredGenre = newer.genre == null || "General".equals(newer.genre) ? genre : newer.genre;
        return new ZymuTrack(newer.title, newer.artist, newer.album, newer.durationMs, positionMs,
                newer.playing, newer.sourceApp, newer.rawPositionMs, newer.updatedAt, sampledAtNanos,
                preferredGenre);
    }

    private static String clean(String value) { return value == null ? "" : value.trim(); }
}
