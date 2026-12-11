package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Contract checks for immutable lyric snapshots crossing the runtime boundary. */
public final class NowPlayingSnapshotContractTest {
    private NowPlayingSnapshotContractTest() {
    }

    public static void main(String[] args) {
        String[] words = {"hello", "world"};
        long[] wordTimes = {100L, 500L};
        NowPlaying.Line line = new NowPlaying.Line(100L, "hello world", words, wordTimes);
        List<NowPlaying.Line> sourceLines = new ArrayList<>(List.of(line));
        NowPlaying snapshot = new NowPlaying(
                "track-1", "Title", "Artist", 2_000L, true, 100L,
                1_000L, sourceLines, NowPlaying.LyricsState.SYNCED);

        words[0] = "mutated";
        wordTimes[0] = 999L;
        sourceLines.clear();
        check(snapshot.lines.size() == 1, "snapshot owns an immutable list copy");
        check("hello".equals(snapshot.lines.get(0).words()[0]),
                "line owns a copy of its input words");
        check(snapshot.lines.get(0).wordTimes()[0] == 100L,
                "line owns a copy of its input word timings");

        String[] exposedWords = snapshot.lines.get(0).words();
        exposedWords[0] = "changed";
        long[] exposedTimes = snapshot.lines.get(0).wordTimes();
        exposedTimes[0] = 777L;
        check("hello".equals(snapshot.lines.get(0).words()[0]),
                "word accessor returns a defensive copy");
        check(snapshot.lines.get(0).wordTimes()[0] == 100L,
                "word timing accessor returns a defensive copy");

        LyricTiming timing = LyricTiming.of(snapshot.lines);
        long[][] derivedStarts = timing.wordStarts();
        long originalStart = derivedStarts[0][0];
        derivedStarts[0][0] = originalStart + 10_000L;
        check(timing.wordStarts()[0][0] == originalStart,
                "derived word timing accessor returns a deep copy");

        try {
            snapshot.lines.add(new NowPlaying.Line(2_000L, "extra", new String[0]));
            throw new AssertionError("snapshot line list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected immutable snapshot contract.
        }

        NowPlaying.Line irregularLine = new NowPlaying.Line(
                0L, "hello  world", new String[] {"hello", null, "world"});
        check("".equals(irregularLine.words()[1]),
                "null lyric word tokens normalize to empty strings");
        NowPlaying irregular = new NowPlaying(
                "track-2", "Title", "Artist", 2_000L, false, 0L,
                1_000L, List.of(irregularLine), NowPlaying.LyricsState.SYNCED);
        check(LyricTiming.of(irregular.lines) != null,
                "empty lyric tokens do not break timing derivation");

        NowPlaying empty = new NowPlaying(
                null, null, null, -1L, false, -1L, 0L, null, null);
        check(empty.lines.isEmpty(), "null line list normalizes to empty");
        check(empty.durationMs == -1L, "existing duration semantics remain unchanged");
        System.out.println("NowPlaying snapshot contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
