package dev.nebula.client.music.model;

/**
 * Maps the stable display fields of a Lyrics Zymu YouTube Music result into
 * Nebula's provider-neutral catalog model.
 *
 * <p>This mapper intentionally accepts values rather than the source
 * NativeTrack class: the source class is not yet available on Nebula's
 * verified Mojang-mapped compile classpath.</p>
 */
public final class YouTubeMusicCatalogMapper {
    private static final String PLATFORM = "YT Music";

    private YouTubeMusicCatalogMapper() {
    }

    /**
     * Creates a display-safe catalog snapshot from the YouTube Music fields
     * emitted by the source search parser.
     *
     * @param id source catalog ID (normally {@code yt-} plus the video ID)
     * @param title video/song title
     * @param artist artist/channel label
     * @param album album/context label, if supplied by the search result
     * @param durationMs duration in milliseconds
     * @param artworkUri thumbnail URL
     * @param externalUri YouTube Music watch URL
     * @param videoId YouTube video identifier
     * @param preview whether the source marks the item as a preview
     */
    public static CatalogItem fromFields(
            String id,
            String title,
            String artist,
            String album,
            long durationMs,
            String artworkUri,
            String externalUri,
            String videoId,
            boolean preview
    ) {
        String safeArtist = safe(artist);
        String safeAlbum = safe(album);
        String subtitle = safeAlbum.isEmpty() || safeAlbum.equalsIgnoreCase(safeArtist)
                ? safeArtist
                : safeArtist.isEmpty() ? safeAlbum : safeArtist + " • " + safeAlbum;

        return new CatalogItem(
                PLATFORM,
                id,
                CatalogItem.Type.TRACK,
                title,
                subtitle,
                durationMs,
                artworkUri,
                externalUri,
                safe(videoId),
                preview
        );
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
