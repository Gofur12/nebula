package dev.nebula.client.music.model;

import java.util.List;

/** Contract checks for copying Lyrics Zymu playback into Nebula's immutable snapshot. */
public final class LyricsZymuSnapshotAdapterContractTest {
    private LyricsZymuSnapshotAdapterContractTest() {}

    public static void main(String[] args) {
        LyricsZymuSnapshotAdapter<SourceTrack, SourceLine, SourceWord> adapter =
                new LyricsZymuSnapshotAdapter<>(new LyricsZymuSnapshotAdapter.Access<>() {
                    public String trackId(SourceTrack t) { return t.id; }
                    public String title(SourceTrack t) { return t.title; }
                    public String artist(SourceTrack t) { return t.artist; }
                    public String album(SourceTrack t) { return t.album; }
                    public String sourceApp(SourceTrack t) { return t.sourceApp; }
                    public long durationMs(SourceTrack t) { return t.duration; }
                    public long lineStartMs(SourceLine l) { return l.start; }
                    public long lineEndMs(SourceLine l) { return l.end; }
                    public String lineText(SourceLine l) { return l.text; }
                    public Iterable<? extends SourceWord> words(SourceLine l) { return l.words; }
                    public long wordStartMs(SourceWord w) { return w.start; }
                    public long wordEndMs(SourceWord w) { return w.end; }
                    public String wordText(SourceWord w) { return w.text; }
                });

        check(adapter.copy(null, List.of(), 0L, 1L, false,
                NowPlaying.LyricsState.NONE) == NowPlaying.EMPTY, "null track clears snapshot");

        SourceTrack track = new SourceTrack("artist\u0000song", "Song", "Artist", "Album", "YT Music", 120_000L);
        SourceLine line = new SourceLine(4_000L, 5_600L, "hello world", List.of(
                new SourceWord("hello", 4_000L, 4_400L), new SourceWord("world", 4_500L, 5_100L)));
        NowPlaying snapshot = adapter.copy(track, List.of(line), 4_250L, 10_000L,
                true, NowPlaying.LyricsState.SYNCED);

        check("Song".equals(snapshot.title), "track title copied");
        check("Artist".equals(snapshot.artist), "artist copied");
        check("Album".equals(snapshot.album), "album copied");
        check("YT Music".equals(snapshot.sourceApp), "source application copied");
        check(snapshot.progressMs == 4_250L, "already-adjusted playback position copied");
        check(snapshot.playing, "playing state copied");
        check(snapshot.lines.size() == 1, "lyric line copied");
        check(snapshot.lines.get(0).wordTimes()[1] == 4_500L, "word timing copied");
        check(snapshot.lines.get(0).wordEnds()[0] == 4_400L
                        && snapshot.lines.get(0).wordEnds()[1] == 5_100L,
                "exact word-end timing copied");
        check(snapshot.lines.get(0).endMs() == 5_600L, "source line end copied");
        check(snapshot.lineEnd(0) == 5_600L, "source line end drives lyric timing");
        check(snapshot.lyricsState == NowPlaying.LyricsState.SYNCED, "lyrics state copied");
        check(snapshot.progressNow(0) >= 4_250L, "monotonic display progress supported");

        long[] escaped = snapshot.lines.get(0).wordTimes();
        escaped[1] = 99_999L;
        check(snapshot.lines.get(0).wordTimes()[1] == 4_500L, "published word times are defensive copies");
        long[] escapedEnds = snapshot.lines.get(0).wordEnds();
        escapedEnds[0] = 99_999L;
        check(snapshot.lines.get(0).wordEnds()[0] == 4_400L, "published word ends are defensive copies");
        System.out.println("Lyrics Zymu snapshot adapter contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private record SourceTrack(String id, String title, String artist, String album,
                               String sourceApp, long duration) {}
    private record SourceLine(long start, long end, String text, List<SourceWord> words) {}
    private record SourceWord(String text, long start, long end) {}
}
