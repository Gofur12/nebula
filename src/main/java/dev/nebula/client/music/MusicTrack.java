package dev.nebula.client.music;

import java.util.Locale;

/**
 * Immutable playback snapshot shared by music sources, lyrics synchronization and the HUD.
 * Position is sampled against a monotonic clock so display time is independent of wall-clock changes.
 */
public final class MusicTrack {
    private final String id, title, artist, album, source, coverUri;
    private final long durationMs, positionMs, sampledAtNanos;
    private final boolean playing;

    public MusicTrack(String id, String title, String artist, String album, String source,
                      String coverUri, long durationMs, long positionMs, boolean playing) {
        this(id, title, artist, album, source, coverUri, durationMs, positionMs, playing, System.nanoTime());
    }

    private MusicTrack(String id, String title, String artist, String album, String source,
                       String coverUri, long durationMs, long positionMs, boolean playing, long sampledAtNanos) {
        this.id = clean(id);
        this.title = clean(title);
        this.artist = clean(artist);
        this.album = clean(album);
        this.source = clean(source);
        this.coverUri = clean(coverUri);
        this.durationMs = Math.max(0L, durationMs);
        this.positionMs = clamp(positionMs, this.durationMs);
        this.playing = playing;
        this.sampledAtNanos = sampledAtNanos;
    }

    public MusicTrack withPlayback(long positionMs, boolean playing) {
        return new MusicTrack(id, title, artist, album, source, coverUri,
                durationMs, positionMs, playing);
    }

    public MusicTrack withMetadata(String title, String artist, String album, String coverUri) {
        return new MusicTrack(id, title, artist, album, source, coverUri,
                durationMs, positionNow(), playing);
    }

    public String id() { return id; }
    public String title() { return title; }
    public String artist() { return artist; }
    public String album() { return album; }
    public String source() { return source; }
    public String coverUri() { return coverUri; }
    public long durationMs() { return durationMs; }
    public boolean playing() { return playing; }

    public long positionNow() {
        long position = positionMs;
        if (playing) {
            long elapsed = Math.max(0L, (System.nanoTime() - sampledAtNanos) / 1_000_000L);
            position = Long.MAX_VALUE - position < elapsed ? Long.MAX_VALUE : position + elapsed;
        }
        return clamp(position, durationMs);
    }

    public boolean isEmpty() { return title.isEmpty(); }

    /** Stable source-aware key; deliberately excludes mutable playback position. */
    public String identityKey() {
        if (!id.isEmpty()) return (source + '\u0000' + id).toLowerCase(Locale.ROOT);
        return (source + '\u0000' + artist + '\u0000' + title).toLowerCase(Locale.ROOT);
    }

    private static String clean(String value) { return value == null ? "" : value.trim(); }
    private static long clamp(long value, long duration) {
        long safe = Math.max(0L, value);
        return duration > 0L ? Math.min(safe, duration) : safe;
    }
}
