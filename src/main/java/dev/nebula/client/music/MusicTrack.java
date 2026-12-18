package dev.nebula.client.music;

import java.util.Locale;
import java.util.Objects;

/**
 * Immutable playback snapshot shared by music sources, lyrics synchronization and the HUD.
 * Position is sampled against a monotonic clock so the displayed clock does not depend on
 * wall-clock changes while a track is playing.
 */
public final class MusicTrack {
    private final String id;
    private final String title;
    private final String artist;
    private final String album;
    private final String source;
    private final String coverUri;
    private final long durationMs;
    private final long positionMs;
    private final long sampledAtNanos;
    private final boolean playing;

    public MusicTrack(
            String id,
            String title,
            String artist,
            String album,
            String source,
            String coverUri,
            long durationMs,
            long positionMs,
            boolean playing
    ) {
        this(id, title, artist, album, source, coverUri, durationMs, positionMs, playing, System.nanoTime());
    }

    private MusicTrack(
            String id,
            String title,
            String artist,
            String album,
            String source,
            String coverUri,
            long durationMs,
            long positionMs,
            boolean playing,
            long sampledAtNanos
    ) {
        this.id = clean(id);
        this.title = clean(title);
        this.artist = clean(artist);
        this.album = clean(album);
        this.source = clean(source);
        this.coverUri = clean(coverUri);
        this.durationMs = Math.max(0L, durationMs);
        this.positionMs = clampPosition(positionMs, this.durationMs);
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
        long current = positionMs;
        if (playing) {
            long elapsed = Math.max(0L, (System.nanoTime() - sampledAtNanos) / 1_000_000L);
            current = saturatingAdd(current, elapsed);
        }
        return clampPosition(current, durationMs);
    }

    public boolean isEmpty() {
        return title.isEmpty();
    }

    /** Stable matching key for source reconciliation; never uses mutable playback position. */
    public String identityKey() {
        if (!id.isEmpty()) {
            return source.toLowerCase(Locale.ROOT) + '\u0000' + id.toLowerCase(Locale.ROOT);
        }
        return (source + '\u0000' + artist + '\u0000' + title).toLowerCase(Locale.ROOT);
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static long clampPosition(long position, long duration) {
        long safe = Math.max(0L, position);
        return duration > 0L ? Math.min(safe, duration) : safe;
    }

    private static long saturatingAdd(long left, long right) {
        if (Long.MAX_VALUE - left < right) return Long.MAX_VALUE;
        return left + right;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof MusicTrack that)) return false;
        return durationMs == that.durationMs
                && positionNow() == that.positionNow()
                && playing == that.playing
                && id.equals(that.id)
                && title.equals(that.title)
                && artist.equals(that.artist)
                && album.equals(that.album)
                && source.equals(that.source)
                && coverUri.equals(that.coverUri);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, artist, album, source, coverUri, durationMs, playing);
    }
}
