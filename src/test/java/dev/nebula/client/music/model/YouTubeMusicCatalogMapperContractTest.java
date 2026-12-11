package dev.nebula.client.music.model;

/** Dependency-free checks for the YouTube Music catalog-field mapper. */
public final class YouTubeMusicCatalogMapperContractTest {
    private YouTubeMusicCatalogMapperContractTest() {
    }

    public static void main(String[] args) {
        CatalogItem item = YouTubeMusicCatalogMapper.fromFields(
                "yt-video123",
                "  Song Title  ",
                "  Artist Name ",
                " Album Name ",
                213_000L,
                "https://img.youtube.invalid/video123.jpg",
                "https://music.youtube.com/watch?v=video123",
                "video123",
                false
        );

        check("YT Music".equals(item.platform()), "platform identity");
        check("yt-video123".equals(item.id()), "source catalog ID");
        check(item.type() == CatalogItem.Type.TRACK, "YouTube Music results are tracks");
        check(item.isPlayableTrack(), "track playability");
        check("Song Title".equals(item.title()), "title normalization");
        check("Artist Name • Album Name".equals(item.subtitle()), "artist and album metadata");
        check(item.durationMs() == 213_000L, "duration preservation");
        check("https://img.youtube.invalid/video123.jpg".equals(item.artworkUri()),
                "thumbnail preservation");
        check("https://music.youtube.com/watch?v=video123".equals(item.externalUri()),
                "external watch URL preservation");
        check("video123".equals(item.providerUri()), "video ID retained as provider identity");
        check(!item.preview(), "preview flag preservation");

        CatalogItem noAlbum = YouTubeMusicCatalogMapper.fromFields(
                null, "Song", "Artist", null, -5L, null, null, null, true);
        check(noAlbum.id().isEmpty(), "null ID normalization");
        check("Artist".equals(noAlbum.subtitle()), "artist-only subtitle");
        check(noAlbum.durationMs() == 0L, "negative duration clamp");
        check(noAlbum.artworkUri().isEmpty(), "null artwork normalization");
        check(noAlbum.externalUri().isEmpty(), "null external URL normalization");
        check(noAlbum.providerUri().isEmpty(), "null video ID normalization");
        check(noAlbum.preview(), "preview flag true preservation");

        CatalogItem sameArtistAlbum = YouTubeMusicCatalogMapper.fromFields(
                "yt-2", "Song", "Artist", " artist ", 1L, "", "", "2", false);
        check("Artist".equals(sameArtistAlbum.subtitle()), "duplicate album label omitted");

        CatalogItem albumOnly = YouTubeMusicCatalogMapper.fromFields(
                "yt-3", "Song", null, "  Album  ", 1L, "", "", "3", false);
        check("Album".equals(albumOnly.subtitle()), "album-only subtitle when artist is absent");

        CatalogItem blankLabels = YouTubeMusicCatalogMapper.fromFields(
                "yt-4", "Song", "  ", "  ", 1L, "", "", "4", false);
        check(blankLabels.subtitle().isEmpty(), "blank artist and album produce an empty subtitle");

        CatalogItem caseVariantDuplicate = YouTubeMusicCatalogMapper.fromFields(
                "yt-5", "Song", " ARTIST ", "artist", 1L, "", "", "5", false);
        check("ARTIST".equals(caseVariantDuplicate.subtitle()),
                "case-insensitive duplicate album keeps artist display casing");

        System.out.println("YouTube Music catalog mapper contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
