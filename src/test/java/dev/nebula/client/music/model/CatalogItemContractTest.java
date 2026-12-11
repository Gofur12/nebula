package dev.nebula.client.music.model;

/** Dependency-free contract checks for the provider catalog boundary model. */
public final class CatalogItemContractTest {
    private CatalogItemContractTest() {
    }

    public static void main(String[] args) {
        CatalogItem track = new CatalogItem(" YouTube Music ", "video-1",
                CatalogItem.Type.TRACK, " Song ", " Artist ", -1L,
                null, "https://example.invalid/watch", "yt:video-1", true);
        check("YouTube Music".equals(track.platform()), "platform trimming");
        check("Song".equals(track.title()), "title trimming");
        check("Artist".equals(track.subtitle()), "subtitle trimming");
        check(track.durationMs() == 0L, "negative duration clamp");
        check("".equals(track.artworkUri()), "null artwork normalization");
        check(track.isPlayableTrack(), "track playability");
        check(track.key().equals("youtube music\u0000track\u0000video-1"),
                "provider-scoped stable key");

        CatalogItem caseA = new CatalogItem("Spotify", "AbC123", CatalogItem.Type.TRACK,
                "Song", "Artist", 1000L, "", "", "spotify:track:AbC123", false);
        CatalogItem caseB = new CatalogItem("spotify", "aBc123", CatalogItem.Type.TRACK,
                "Song", "Artist", 1000L, "", "", "spotify:track:aBc123", false);
        check(!caseA.key().equals(caseB.key()),
                "case-sensitive provider IDs must not collapse into one catalog identity");
        check(caseA.key().startsWith("spotify\\u0000track\\u0000"),
                "provider and type namespace remains normalized");

        CatalogItem playlist = new CatalogItem("Spotify", "same-id",
                CatalogItem.Type.PLAYLIST, "Mix", "Owner", 99L,
                "cover:mix", "https://example.invalid/mix", "spotify:playlist:same-id", false);
        CatalogItem album = new CatalogItem("Spotify", "same-id",
                CatalogItem.Type.ALBUM, "Mix", "Owner", 99L,
                "cover:mix", "https://example.invalid/mix", "spotify:album:same-id", false);
        check(!playlist.isPlayableTrack(), "playlist must not be treated as a track");
        check(!album.isPlayableTrack(), "album must not be treated as a track");
        check(!playlist.key().equals(album.key()), "type participates in identity");
        check(!playlist.key().equals(new CatalogItem("YouTube Music", "same-id",
                CatalogItem.Type.PLAYLIST, "Mix", "Owner", 99L,
                "", "", "", false).key()), "platform participates in identity");

        CatalogItem unknown = new CatalogItem(null, null, null, null, null,
                0L, null, null, null, false);
        check(unknown.type() == CatalogItem.Type.OTHER, "missing type fails closed");
        check(!unknown.isPlayableTrack(), "unknown item is not playable");
        check(unknown.key().equals("\u0000other\u0000\u0000"), "empty identity normalization");

        System.out.println("CatalogItem contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
