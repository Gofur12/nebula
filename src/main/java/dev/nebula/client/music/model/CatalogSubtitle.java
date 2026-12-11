package dev.nebula.client.music.model;

/** Shared display-label formatting for provider-neutral catalog snapshots. */
final class CatalogSubtitle {
    private CatalogSubtitle() {
    }

    /**
     * Formats artist and album labels without duplicate, blank, or null fragments.
     * Comparison is case-insensitive after trimming, while original display casing is kept.
     */
    static String fromArtistAndAlbum(String artist, String album) {
        String safeArtist = safe(artist);
        String safeAlbum = safe(album);
        if (safeAlbum.isEmpty() || safeAlbum.equalsIgnoreCase(safeArtist)) {
            return safeArtist;
        }
        if (safeArtist.isEmpty()) {
            return safeAlbum;
        }
        return safeArtist + " • " + safeAlbum;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }
}
