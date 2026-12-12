package dev.nebula.client.music.model;

/** Contract checks for metadata-only Lyrics Zymu track mapping. */
public final class LyricsZymuTrackMapperContractTest {
    private LyricsZymuTrackMapperContractTest() { }

    public static void main(String[] args) {
        Source source = new Source();
        LyricsZymuTrackMapper<Source> mapper = new LyricsZymuTrackMapper<>(
                new LyricsZymuTrackMapper.Access<>() {
                    public String id(Source s) { return s.id; }
                    public String platform(Source s) { return s.platform; }
                    public String title(Source s) { return s.title; }
                    public String artist(Source s) { return s.artist; }
                    public long durationMs(Source s) { return s.duration; }
                    public String coverUrl(Source s) { return s.cover; }
                    public String externalUrl(Source s) { return s.external; }
                    public String spotifyUri(Source s) { return s.spotify; }
                    public String youtubeVideoId(Source s) { return s.youtube; }
                    public boolean preview(Source s) { return s.preview; }
                });

        CatalogItem item = mapper.map(source);
        check(item.type() == CatalogItem.Type.TRACK, "source entries map as tracks");
        check(item.id().equals("track-7") && item.platform().equals("Spotify"),
                "provider identity is preserved");
        check(item.title().equals("Track") && item.subtitle().equals("Artist"),
                "display metadata is preserved");
        check(item.durationMs() == 1234L && item.artworkUri().equals("cover-uri"),
                "duration and artwork are preserved");
        check(item.externalUri().equals("external-uri") && item.providerUri().equals("spotify:track:7"),
                "provider-facing URIs are mapped");
        check(item.preview(), "preview flag is preserved");
        source.title = "changed";
        check(item.title().equals("Track"), "mapped item is independent of source mutation");
        System.out.println("Lyrics Zymu track mapper contract checks passed.");
    }

    private static final class Source {
        String id = "track-7", platform = "Spotify", title = "Track", artist = "Artist";
        String cover = "cover-uri", external = "external-uri", spotify = "spotify:track:7", youtube = "video-7";
        long duration = 1234L;
        boolean preview = true;
        // Source stream URL and local path intentionally have no mapper accessor.
        String streamUrl = "private-stream";
        String localPath = "/private/path";
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
