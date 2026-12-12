package dev.nebula.client.music.model;

import java.util.Objects;

/**
 * Maps Lyrics Zymu track metadata without depending on its intermediary Minecraft
 * classes or exposing resolved stream URLs and local filesystem paths.
 *
 * <p>The host supplies accessors for the source track type at the integration
 * boundary. The mapper is metadata-only and never mutates the source object.</p>
 */
public final class LyricsZymuTrackMapper<S> {
    private final Access<S> access;

    public LyricsZymuTrackMapper(Access<S> access) {
        this.access = Objects.requireNonNull(access, "access");
    }

    public CatalogItem map(S source) {
        Objects.requireNonNull(source, "source");
        String spotifyUri = safe(access.spotifyUri(source));
        String youtubeId = safe(access.youtubeVideoId(source));
        String providerUri = !spotifyUri.isEmpty() ? spotifyUri : youtubeId;
        return new CatalogItem(
                access.platform(source),
                access.id(source),
                CatalogItem.Type.TRACK,
                access.title(source),
                access.artist(source),
                access.durationMs(source),
                access.coverUrl(source),
                access.externalUrl(source),
                providerUri,
                access.preview(source));
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    /** Metadata fields only: deliberately no stream URL or local path accessors. */
    public interface Access<S> {
        String id(S source);
        String platform(S source);
        String title(S source);
        String artist(S source);
        long durationMs(S source);
        String coverUrl(S source);
        String externalUrl(S source);
        String spotifyUri(S source);
        String youtubeVideoId(S source);
        boolean preview(S source);
    }
}
