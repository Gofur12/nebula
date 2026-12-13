package dev.nebula.client.music.lyrics;

import java.util.List;

/** Dependency-free parser and playback snapshot contract checks. */
public final class LyricsParserContractTest {
    private LyricsParserContractTest() {}

    public static void main(String[] args) {
        lrcParsesOffsetsAndMultipleTimestamps();
        enhancedLrcPreservesWordTiming();
        enhancedLrcNormalizesOutOfOrderWordTiming();
        yrcParsesMillisecondWordTimingAndCjk();
        playbackSnapshotTracksLineAndWordProgress();
        System.out.println("Lyrics parser contract checks passed.");
    }

    private static void lrcParsesOffsetsAndMultipleTimestamps() {
        LyricsDocument document = LyricsParser.parseLrc(
                "[offset:-250]\r\n[00:01.00][00:03.50]First line\r\n[00:05.00]Second line",
                "test", 10_000L);
        check(document.lines().size() == 3, "expands multiple LRC timestamps");
        check(document.lines().get(0).startMs() == 750L, "applies negative offset");
        check(document.lines().get(1).startMs() == 3_250L, "sorts expanded timestamps");
        check(document.lines().get(2).startMs() == 4_750L, "parses CRLF input");
        check(document.lines().get(0).endMs() == 3_250L, "uses next line as end");
    }

    private static void enhancedLrcPreservesWordTiming() {
        LyricsDocument document = LyricsParser.parseLrc(
                "[00:01.00]<00:01.00>Hello <00:01.60>world",
                "test", 5_000L);
        LyricsLine line = document.lines().get(0);
        check(line.words().size() == 2, "parses enhanced LRC words");
        check(line.words().get(0).startMs() == 1_000L, "preserves first word time");
        check(line.words().get(1).startMs() == 1_600L, "preserves second word time");
        check("Hello world".equals(line.text()), "strips inline word tags from line text");
    }


    private static void enhancedLrcNormalizesOutOfOrderWordTiming() {
        LyricsDocument document = LyricsParser.parseLrc(
                "[00:01.00]<00:02.00>later <00:01.00>earlier",
                "test", 5_000L);
        LyricsLine line = document.lines().get(0);
        check(line.words().get(0).startMs() == 1_000L,
                "normalizes enhanced-LRC word timestamps into playback order");
        check("earlier".equals(line.words().get(0).text()),
                "keeps each word paired with its original timestamp");
        check("later".equals(line.words().get(1).text()),
                "retains later word after sorting");
        LyricsPlaybackSnapshot sample = LyricsPlaybackSnapshot.sample(document, 1_500L, 250L);
        check(sample.activeWordIndex() == 0,
                "karaoke playback selects chronologically active word after normalization");
    }

    private static void yrcParsesMillisecondWordTimingAndCjk() {
        LyricsDocument document = LyricsParser.parseYrc(
                "[1000,2000](1000,400,0)Hello (1400,300,0) world\r\n"
                        + "[3200,1000](3200,300,0)你(3500,300,0)好",
                "NetEase YRC", 8_000L);
        check(document.lines().size() == 2, "parses YRC lines from CRLF input");
        check(document.lines().get(0).startMs() == 1_000L, "YRC uses milliseconds");
        check(document.lines().get(0).words().size() == 2, "groups YRC Latin words");
        check(document.lines().get(1).words().size() == 2, "splits CJK glyph timings");
        check("你好".equals(document.lines().get(1).text()), "preserves CJK line text");
    }

    private static void playbackSnapshotTracksLineAndWordProgress() {
        LyricsDocument document = new LyricsDocument(List.of(
                new LyricsLine(0, "one two", 1_000L, 2_000L, List.of(
                        new LyricsLine.WordTiming("one", 1_000L, 1_500L),
                        new LyricsLine.WordTiming("two", 1_500L, 2_000L))),
                new LyricsLine(1, "next", 2_500L, 3_000L, List.of())
        ), true, "test", 3_000L);
        LyricsPlaybackSnapshot snapshot = LyricsPlaybackSnapshot.sample(document, 1_750L, 400L);
        check(snapshot.currentIndex() == 0, "selects active line");
        check(snapshot.activeWordIndex() == 1, "selects active word");
        check(snapshot.lineProgress() > 0.7f && snapshot.lineProgress() < 0.8f,
                "computes line progress");
        check(snapshot.transitionProgress() == 1f, "caps transition progress");
        check(snapshot.nextLine() != null && "next".equals(snapshot.nextLine().text()),
                "exposes adjacent line");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
