package dev.nebula.client.music.model;

/**
 * Maps metadata from the Lyrics Zymu local-library scanner into Nebula's
 * provider-neutral catalog model.
 *
 * <p>The mapper deliberately has no parameter for a filesystem path or a
 * resolved stream URL. Those values remain inside the source playback owner
 * and must never leak into catalog/UI snapshots.</p>
 */
public final class LocalMusicCatalogMapper {
    private static final String PLATFORM = "Musik HP";

    private LocalMusicCatalogMapper() {
    }

    /**
     * Creates a display-safe local-track snapshot.
     *
     * @param id source-local stable ID (the source currently prefixes it with {@code loc-})
     * @param title display title parsed from the filename
     * @param artist display artist parsed from the filename
     * @param album parent-folder label supplied by the source scanner
     * @param durationMs known duration, or zero when the scanner has not decoded it
     * @param artworkUri optional artwork URI, if resolved by a future safe metadata adapter
     */
    public static CatalogItem fromFields(
            String id,
            String title,
            String artist,
            String album,
            long durationMs,
            String artworkUri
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
                "",
                "",
                false
        );
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
