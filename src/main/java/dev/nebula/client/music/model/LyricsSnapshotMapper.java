package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.ToLongFunction;

/** Copies source-owned lyric line/word timing into Nebula's immutable snapshot. */
public final class LyricsSnapshotMapper {
    private LyricsSnapshotMapper() {
    }

    public static <L, W> List<NowPlaying.Line> copyOf(
            Iterable<? extends L> sourceLines,
            ToLongFunction<? super L> lineStart,
            Function<? super L, String> lineText,
            Function<? super L, ? extends Iterable<? extends W>> lineWords,
            ToLongFunction<? super W> wordStart,
            Function<? super W, String> wordText
    ) {
        return copyOf(sourceLines, lineStart, lineEnd, lineText, lineWords,
                wordStart, ignored -> -1L, wordText);
    }

    public static <L, W> List<NowPlaying.Line> copyOf(
            Iterable<? extends L> sourceLines,
            ToLongFunction<? super L> lineStart,
            ToLongFunction<? super L> lineEnd,
            Function<? super L, String> lineText,
            Function<? super L, ? extends Iterable<? extends W>> lineWords,
            ToLongFunction<? super W> wordStart,
            ToLongFunction<? super W> wordEnd,
            Function<? super W, String> wordText
    ) {
        return copyOf(sourceLines, lineStart, ignored -> -1L, lineText, lineWords,
                wordStart, ignored -> -1L, wordText);
    }

    public static <L, W> List<NowPlaying.Line> copyOf(
            Iterable<? extends L> sourceLines,
            ToLongFunction<? super L> lineStart,
            ToLongFunction<? super L> lineEnd,
            Function<? super L, String> lineText,
            Function<? super L, ? extends Iterable<? extends W>> lineWords,
            ToLongFunction<? super W> wordStart,
            Function<? super W, String> wordText
    ) {
        Objects.requireNonNull(sourceLines, "sourceLines");
        Objects.requireNonNull(lineStart, "lineStart");
        Objects.requireNonNull(lineEnd, "lineEnd");
        Objects.requireNonNull(lineText, "lineText");
        Objects.requireNonNull(lineWords, "lineWords");
        Objects.requireNonNull(wordStart, "wordStart");
        Objects.requireNonNull(wordEnd, "wordEnd");
        Objects.requireNonNull(wordText, "wordText");

        List<NowPlaying.Line> snapshot = new ArrayList<>();
        for (L sourceLine : sourceLines) {
            Objects.requireNonNull(sourceLine, "source line");
            String text = lineText.apply(sourceLine);
            Iterable<? extends W> sourceWords = lineWords.apply(sourceLine);
            List<String> words = new ArrayList<>();
            List<Long> starts = new ArrayList<>();
            List<Long> ends = new ArrayList<>();
            if (sourceWords != null) {
                for (W sourceWord : sourceWords) {
                    Objects.requireNonNull(sourceWord, "source word");
                    words.add(wordText.apply(sourceWord));
                    starts.add(wordStart.applyAsLong(sourceWord));
                    ends.add(wordEnd.applyAsLong(sourceWord));
                }
            }

            String[] wordArray = words.toArray(String[]::new);
            long[] wordTimes = null;
            long[] wordEnds = null;
            if (!starts.isEmpty()) {
                wordTimes = new long[starts.size()];
                wordEnds = new long[ends.size()];
                for (int i = 0; i < starts.size(); i++) {
                    wordTimes[i] = starts.get(i);
                    wordEnds[i] = ends.get(i);
                }
            }
            snapshot.add(new NowPlaying.Line(
                    lineStart.applyAsLong(sourceLine),
                    lineEnd.applyAsLong(sourceLine),
                    text,
                    wordArray,
                    wordTimes,
                    wordEnds
            ));
        }
        return List.copyOf(snapshot);
    }
}
