package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Contract checks for metadata-only source playlist mapping. */
public final class LyricsZymuPlaylistMapperContractTest {
    private LyricsZymuPlaylistMapperContractTest() { }

    public static void main(String[] args) {
        LyricsZymuTrackMapper<TrackSource> trackMapper = new LyricsZymuTrackMapper<>(
                new LyricsZymuTrackMapper.Access<>() {
                    public String id(TrackSource s) { return s.id; }
                    public String platform(TrackSource s) { return s.platform; }
                    public String title(TrackSource s) { return s.title; }
                    public String artist(TrackSource s) { return s.artist; }
                    public long durationMs(TrackSource s) { return s.duration; }
                    public String coverUrl(TrackSource s) { return s.cover; }
                    public String externalUrl(TrackSource s) { return s.external; }
                    public String spotifyUri(TrackSource s) { return s.spotify; }
                    public String youtubeVideoId(TrackSource s) { return s.youtube; }
                    public boolean preview(TrackSource s) { return false; }
                });
        LyricsZymuPlaylistMapper<PlaylistSource, TrackSource> mapper =
                new LyricsZymuPlaylistMapper<>(
                        new LyricsZymuPlaylistMapper.Access<>() {
                            public String id(PlaylistSource p) { return p.id; }
                            public String name(PlaylistSource p) { return p.name; }
                            public long createdAt(PlaylistSource p) { return p.createdAt; }
                            public Iterable<? extends TrackSource> tracks(PlaylistSource p) { return p.tracks; }
                        }, trackMapper);

        PlaylistSource source = new PlaylistSource();
        PlaylistSnapshot snapshot = mapper.map(source);
        check(snapshot.id().equals("playlist-1") && snapshot.name().equals("Focus"),
                "playlist identity and name are preserved");
        check(snapshot.createdAt() == 99L && snapshot.tracks().size() == 2,
                "creation time and ordered tracks are preserved");
        check(snapshot.tracks().get(0).id().equals("a") && snapshot.tracks().get(1).id().equals("b"),
                "track order is preserved");
        source.tracks.clear();
        check(snapshot.tracks().size() == 2, "snapshot is independent of source mutation");
        try {
            snapshot.tracks().clear();
            throw new AssertionError("snapshot tracks must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
        System.out.println("Lyrics Zymu playlist mapper contract checks passed.");
    }

    private static final class TrackSource {
        final String id, platform, title, artist, cover, external, spotify, youtube;
        final long duration;
        TrackSource(String id) {
            this.id=id; platform="Spotify"; title=id; artist="Artist"; cover="";
            external=""; spotify=""; youtube=""; duration=100L;
        }
    }

    private static final class PlaylistSource {
        String id="playlist-1", name="Focus";
        long createdAt=99L;
        List<TrackSource> tracks = new ArrayList<>(List.of(new TrackSource("a"), new TrackSource("b")));
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
