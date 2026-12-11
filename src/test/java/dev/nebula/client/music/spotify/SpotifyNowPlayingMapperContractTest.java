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
        check(track.lyricPositionNow() >= track.positionMs,
                "lyric clock advances from the already-adjusted position without adding offsets");
        check(track.rawPositionNow() >= track.rawPositionMs,
                "raw clock advances independently from the provider position");

        long clockSample = System.nanoTime() - 30_000_000L;
        Track offsetTrack = new Track("Offset", "Artist", "", 90_000L,
                12_000L, true, "Lyrics Zymu", 10_000L, -1L, clockSample);
        long lyricClock = offsetTrack.lyricPositionNow();
        long rawClock = offsetTrack.rawPositionNow();
        check(lyricClock >= 12_020L, "adjusted lyric clock advances monotonically");
        check(rawClock >= 10_020L, "raw provider clock advances monotonically");
        check(lyricClock - rawClock >= 1_900L,
                "existing lyric offset remains represented exactly once");

        Track pausedClock = new Track("Paused", "", "", 90_000L,
                12_000L, false, "Lyrics Zymu", 10_000L, -1L, clockSample);
        check(pausedClock.lyricPositionNow() == 12_000L,
                "paused lyric clock does not advance");
        check(pausedClock.rawPositionNow() == 10_000L,
                "paused raw clock does not advance");

        Track unknownRaw = new Track("Unknown", "", "", 90_000L,
                12_000L, true, "Unknown", -1L, -1L, clockSample);
        check(unknownRaw.rawPositionNow() == -1L,
                "unavailable raw clock remains explicitly unavailable");

        Track capped = new Track("Capped", "", "", 20_000L,
                19_990L, true, "Test", 19_980L, -1L,
                System.nanoTime() - 100_000_000L);
        check(capped.lyricPositionNow() == 20_000L,
                "adjusted clock is capped at track duration");
        check(capped.rawPositionNow() == 20_000L,
                "raw clock is capped at track duration too");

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
