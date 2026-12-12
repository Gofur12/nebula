package dev.nebula.client.music.model;

/** Dependency-free contract checks for the Lyrics Zymu now-playing boundary. */
public final class LyricsZymuNowPlayingMapperContractTest {
    private LyricsZymuNowPlayingMapperContractTest() {}

    public static void main(String[] args) {
        Object source = new Object();
        LyricsZymuNowPlayingMapper<Object> mapper = new LyricsZymuNowPlayingMapper<>(
                new LyricsZymuNowPlayingMapper.Access<>() {
                    public String title(Object value) { return " Track "; }
                    public String artist(Object value) { return " Artist "; }
                    public String album(Object value) { return " Album "; }
                    public long durationMs(Object value) { return 240_000L; }
                    public long updatedAt(Object value) { return 1234L; }
                });

        Track snapshot = mapper.map(source, 12_500L, 10_000L, true, 99L);
        check("Track".equals(snapshot.title), "title trimmed");
        check("Artist".equals(snapshot.artist), "artist trimmed");
        check("Album".equals(snapshot.album), "album trimmed");
        check(snapshot.durationMs == 240_000L, "duration copied");
        check(snapshot.positionMs == 12_500L, "adjusted source clock copied exactly");
        check(snapshot.rawPositionMs == 10_000L, "raw source clock kept separately");
        check(snapshot.sampledAtNanos == 99L, "single monotonic sample retained");
        check(snapshot.playing, "playing state copied");
        check("Lyrics Zymu".equals(snapshot.sourceApp), "source identity set");
        check(snapshot.updatedFt == 1234L, "source update timestamp copied");
        check(snapshot.lyricPositionNow() >= 12_500L, "adjusted clock advances");
        check(snapshot.rawPositionNow() >= 10_000L, "raw clock advances independently");

        Track paused = mapper.map(source, 12_500L, -1L, false, 99L);
        check(paused.lyricPositionNow() == 12_500L, "paused adjusted clock stays fixed");
        check(paused.rawPositionNow() == -1L, "missing raw clock remains unavailable");

        Track capped = mapper.map(source, 300_000L, 300_000L, false, 99L);
        check(capped.lyricPositionNow() == 240_000L, "adjusted clock capped by duration");
        check(capped.rawPositionNow() == 240_000L, "raw clock capped by duration");

        expectNullSource(mapper);
    }

    private static void expectNullSource(LyricsZymuNowPlayingMapper<Object> mapper) {
        try {
            mapper.map(null, 0L, -1L, false, 0L);
            throw new AssertionError("null source must be rejected");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
