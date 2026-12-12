package dev.nebula.client.music.model;

import java.util.List;

/** Contract checks for exact source word-end timing in karaoke highlighting. */
public final class LyricTimingContractTest {
    private LyricTimingContractTest() {
    }

    public static void main(String[] args) {
        NowPlaying.Line exact = new NowPlaying.Line(
                100L, 700L, "hello world", new String[]{"hello", "world"},
                new long[]{100L, 400L}, new long[]{300L, 650L});
        LyricTiming timing = LyricTiming.of(List.of(exact));

        check(close(timing.wordPosition(0, 200L, 700L), 0.5F),
                "uses exact first word duration");
        check(close(timing.wordPosition(0, 350L, 700L), 0.999F),
                "holds completed word until next word begins");
        check(close(timing.wordPosition(0, 525L, 700L), 1.5F),
                "uses exact second word duration");
        check(close(timing.wordPosition(0, 650L, 700L), 1.999F),
                "clamps completed final word");

        NowPlaying.Line fallback = new NowPlaying.Line(
                100L, 700L, "fallback words", new String[]{"fallback", "words"},
                new long[]{100L, 400L}, null);
        LyricTiming fallbackTiming = LyricTiming.of(List.of(fallback));
        check(fallbackTiming.wordPosition(0, 250L, 700L) > 0.0F,
                "retains interpolation when exact word ends are absent");
    }

    private static boolean close(float actual, float expected) {
        return Math.abs(actual - expected) < 0.01F;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
