package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Contract checks for copying source lyric timing without importing source classes. */
public final class LyricsSnapshotMapperContractTest {
    private LyricsSnapshotMapperContractTest() {
    }

    public static void main(String[] args) {
        Word firstWord = new Word("hello", 120L);
        Word secondWord = new Word("there", 480L);
        Line first = new Line(100L, "hello there", new ArrayList<>(List.of(firstWord, secondWord)));
        Line second = new Line(900L, "again", new ArrayList<>(List.of(new Word("again", 900L))));
        List<Line> source = new ArrayList<>(List.of(first, second));

        List<NowPlaying.Line> snapshot = LyricsSnapshotMapper.copyOf(
                source,
                line -> line.start,
                line -> line.text,
                line -> line.words,
                word -> word.start,
                word -> word.text
        );
        check(snapshot.size() == 2, "preserves source line count");
        check(snapshot.get(0).timeMs() == 100L, "preserves first line timestamp");
        check("hello there".equals(snapshot.get(0).text()), "preserves line text");
        check(snapshot.get(0).words().length == 2, "preserves word count");
        check(snapshot.get(0).wordTimes()[0] == 120L
                && snapshot.get(0).wordTimes()[1] == 480L,
                "preserves source word-start timestamps");
        check(snapshot.get(1).timeMs() == 900L, "preserves source order");

        List<NowPlaying.Line> exactEnds = LyricsSnapshotMapper.copyOf(
                List.of(new Line(100L, "exact end", List.of(new Word("exact", 100L)))),
                line -> line.start,
                line -> 640L,
                line -> line.text,
                line -> line.words,
                word -> word.start,
                word -> word.text
        );
        check(exactEnds.get(0).endMs() == 640L, "copies exact source line end");
        check(exactEnds.get(0).timeMs() == 100L, "keeps source line start with exact end");

        List<NowPlaying.Line> exactWordEnds = LyricsSnapshotMapper.copyOf(
                List.of(new Line(100L, "timed words", List.of(
                        new Word("timed", 100L, 330L), new Word("words", 340L, 620L)))),
                line -> line.start, line -> 700L, line -> line.text, line -> line.words,
                word -> word.start, word -> word.end, word -> word.text);
        check(exactWordEnds.get(0).wordTimes()[1] == 340L, "copies exact word starts");
        check(exactWordEnds.get(0).wordEnds()[0] == 330L
                        && exactWordEnds.get(0).wordEnds()[1] == 620L,
                "copies exact word ends");
        long[] escapedEnds = exactWordEnds.get(0).wordEnds();
        escapedEnds[0] = 99_999L;
        check(exactWordEnds.get(0).wordEnds()[0] == 330L,
                "word-end arrays are defensive copies");

        List<NowPlaying.Line> timedSnapshot = LyricsSnapshotMapper.copyOf(
                List.of(new Line(100L, "timed", List.of(new Word("timed", 100L)))),
                line -> line.start,
                line -> 640L,
                line -> line.text,
                line -> line.words,
                word -> word.start,
                word -> word.text
        );
        check(timedSnapshot.get(0).endMs() == 640L,
                "preserves exact source line-end timestamp");
        check(timedSnapshot.get(0).timeMs() == 100L,
                "preserves line start alongside exact end timestamp");

        firstWord.start = 700L;
        first.text = "mutated";
        source.clear();
        check("hello there".equals(snapshot.get(0).text()),
                "snapshot is independent from source line mutation");
        check(snapshot.get(0).wordTimes()[0] == 120L,
                "snapshot is independent from source word timing mutation");
        check(snapshot.size() == 2, "snapshot is independent from source list mutation");
        expectUnsupported(() -> snapshot.add(new NowPlaying.Line(1L, "x", new String[0])));

        List<NowPlaying.Line> linesWithoutWords = LyricsSnapshotMapper.copyOf(
                List.of(new Line(5L, "plain", null)),
                line -> line.start,
                line -> line.text,
                line -> line.words,
                word -> word.start,
                word -> word.text
        );
        check(linesWithoutWords.get(0).words().length == 0,
                "supports source lines without word timing");

        expectNull(() -> LyricsSnapshotMapper.copyOf(
                null, line -> 0L, line -> "", line -> List.of(), word -> 0L, word -> ""));
        expectNull(() -> LyricsSnapshotMapper.copyOf(
                List.of(new Line(0L, "", null)), null, line -> "", line -> null, word -> 0L, word -> ""));
        expectNull(() -> LyricsSnapshotMapper.copyOf(
                List.of(new Line(0L, "", null)), line -> 0L, line -> "", line -> null, null, word -> ""));
    }

    private static void expectUnsupported(Runnable action) {
        try {
            action.run();
            throw new AssertionError("expected immutable snapshot");
        } catch (UnsupportedOperationException expected) {
        }
    }

    private static void expectNull(Runnable action) {
        try {
            action.run();
            throw new AssertionError("expected null dependency rejection");
        } catch (NullPointerException expected) {
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final class Line {
        private final long start;
        private String text;
        private final List<Word> words;

        private Line(long start, String text, List<Word> words) {
            this.start = start;
            this.text = text;
            this.words = words;
        }
    }

    private static final class Word {
        private final String text;
        private long start;
        private final long end;

        private Word(String text, long start) {
            this(text, start, -1L);
        }

        private Word(String text, long start, long end) {
            this.text = text;
            this.start = start;
            this.end = end;
        }
    }
}
