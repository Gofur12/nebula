package dev.nebula.client.visual.lyrics;

/**
 * Immutable snapshot of the media item currently reported by a playback provider.
 * Position is sampled in milliseconds and extrapolated locally while playback is active.
 */
public record LyricsTrack(
        String title,
        String artist,
        String album,
        String source,
        long durationMs,
        long positionMs,
        long sampledAtNanos,
        boolean playing,
        String coverUrl
) {
    public LyricsTrack(String title, String artist, String album, String source,
                       long durationMs, long positionMs, long sampledAtNanos, boolean playing) {
        this(title, artist, album, source, durationMs, positionMs, sampledAtNanos, playing, "");
    }
    public LyricsTrack {
        title = clean(title);
        artist = clean(artist);
        album = clean(album);
        source = clean(source);
        coverUrl = clean(coverUrl);
        durationMs = Math.max(0L, durationMs);
        positionMs = Math.max(0L, positionMs);
        if (durationMs > 0L) positionMs = Math.min(positionMs, durationMs);
    }

    public long positionNowMs() {
        long position = positionMs;
        if (playing && sampledAtNanos > 0L) {
            position += Math.max(0L, System.nanoTime() - sampledAtNanos) / 1_000_000L;
        }
        return durationMs > 0L ? Math.min(position, durationMs) : position;
    }

    public boolean isEmpty() {
        return title.isBlank();
    }

    public String identityKey() {
        return (artist + "\u0000" + title).toLowerCase(java.util.Locale.ROOT);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
