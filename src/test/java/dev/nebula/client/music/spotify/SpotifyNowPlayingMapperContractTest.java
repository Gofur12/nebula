package dev.nebula.client.music.spotify;

import dev.nebula.client.music.model.Track;

/** Dependency-free checks for Spotify current-player clock mapping. */
public final class SpotifyNowPlayingMapperContractTest {
    private SpotifyNowPlayingMapperContractTest() {
    }

    public static void main(String[] args) {
        long sampledAt = 987_654_321L;
        SpotifyModels.Item item = new SpotifyModels.Item(
                "track", "spotify:track:abc", "abc", "Song", "Artist", 181_000L);
        SpotifyModels.PlayerState playing = new SpotifyModels.PlayerState(
                true, 42_500L, 182_000L, false, "off",
                "device-1", "Phone", 65, item, "Album", "https://image.invalid/cover.jpg");

        Track track = SpotifyNowPlayingMapper.from(playing, sampledAt);
        check("Song".equals(track.title), "title mapping");
        check("Artist".equals(track.artist), "artist mapping");
        check("Album".equals(track.album), "album mapping");
        check(track.durationMs == 182_000L, "player duration takes precedence");
        check(track.positionMs == 42_500L, "provider progress mapping");
        check(track.rawPositionMs == 42_500L, "raw progress excludes Nebula lyric offsets");
        check(track.playing, "playing state mapping");
        check("Spotify".equals(track.sourceApp), "source identity mapping");
        check(track.sampledAtNanos == sampledAt, "monotonic sample timestamp preserved");

        SpotifyModels.PlayerState fallbackDuration = new SpotifyModels.PlayerState(
                false, 10L, 0L, false, "off",
                "", "", -1, item, "", "");
        Track fallback = SpotifyNowPlayingMapper.from(fallbackDuration, sampledAt);
        check(fallback.durationMs == 181_000L, "item duration used when player duration is absent");
        check(!fallback.playing, "paused state preserved");

        Track empty = SpotifyNowPlayingMapper.from(SpotifyModels.PlayerState.empty(), sampledAt);
        check(empty.isEmpty(), "empty player state produces empty track");
        check(!empty.playing, "empty player state is never marked playing");
        check(empty.positionMs == 0L && empty.durationMs == 0L,
                "empty player clock is reset");
        check("Spotify".equals(empty.sourceApp), "empty state retains provider identity");

        boolean rejectedNull = false;
        try {
            SpotifyNowPlayingMapper.from(null, sampledAt);
        } catch (NullPointerException expected) {
            rejectedNull = true;
        }
        check(rejectedNull, "null player state rejected");

        System.out.println("Spotify now-playing mapper contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
