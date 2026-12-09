package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for standard LRC timestamps, including multi-tag lines and the LRC offset tag. */
public final class LrcParser {
    private static final Pattern TIMESTAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern OFFSET = Pattern.compile("(?i)\\[offset\\s*:\\s*([+-]?\\d+)\\]");
    private static final Pattern WORD_TIMESTAMP = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?>");
    private LrcParser() {}

    private static long parseTimestamp(String minutesText, String secondsText, String fraction) {
        long minutes = Long.parseLong(minutesText);
        long seconds = Long.parseLong(secondsText);
        if (seconds >= 60L) return -1L;
        long millis = 0L;
        if (fraction != null) {
            millis = switch (fraction.length()) {
                case 1 -> Long.parseLong(fraction) * 100L;
                case 2 -> Long.parseLong(fraction) * 10L;
                default -> Long.parseLong(fraction.substring(0, 3));
            };
        }
        try {
            return Math.addExact(Math.multiplyExact(Math.addExact(
                    Math.multiplyExact(minutes, 60L), seconds), 1000L), millis);
        } catch (ArithmeticException overflow) {
            return -1L;
        }
    }

    /** Matches LyricsZymu: the final valid offset tag is clamped, then subtracted. */
    private static long applyOffset(long timestamp, long offsetMs) {
        try {
            return Math.max(0L, Math.subtractExact(timestamp, offsetMs));
        } catch (ArithmeticException overflow) {
            return offsetMs < 0L ? Long.MAX_VALUE : 0L;
        }
    }

    public static LyricsDocument parse(String input, String source) {
        if (input == null || input.isBlank()) {
            return new LyricsDocument(List.of(), source, true);
        }

        long offsetMs = 0L;
        Matcher offsetMatcher = OFFSET.matcher(input);
        while (offsetMatcher.find()) {
            try {
                offsetMs = Long.parseLong(offsetMatcher.group(1));
            } catch (NumberFormatException ignored) {
                // Keep the last valid offset, as LyricsZymu does.
            }
        }
        offsetMs = Math.max(-60_000L, Math.min(60_000L, offsetMs));

        List<LyricLine> result = new ArrayList<>();
        for (String rawLine : input.replace("\r", "").split("\n")) {
            Matcher matcher = TIMESTAMP.matcher(rawLine);
            List<Long> timestamps = new ArrayList<>();
            int endOfLastTimestamp = -1;
            while (matcher.find()) {
                long timestamp = parseTimestamp(matcher.group(1), matcher.group(2), matcher.group(3));
                if (timestamp >= 0L) timestamps.add(applyOffset(timestamp, offsetMs));
                endOfLastTimestamp = matcher.end();
            }
            if (timestamps.isEmpty()) continue;

            String lyricSource = rawLine.substring(endOfLastTimestamp);
            String lyric = WORD_TIMESTAMP.matcher(lyricSource).replaceAll("").strip();
            if (lyric.isEmpty()) continue;
            Matcher wordMatcher = WORD_TIMESTAMP.matcher(lyricSource);
            List<Long> wordStarts = new ArrayList<>();
            List<String> wordTexts = new ArrayList<>();
            int cursor = 0;
            long baseTimestamp = timestamps.get(0);
            while (wordMatcher.find()) {
                String before = lyricSource.substring(cursor, wordMatcher.start());
                if (!before.isBlank()) {
                    long start = wordStarts.isEmpty() ? baseTimestamp : wordStarts.get(wordStarts.size() - 1);
                    if (wordTexts.isEmpty()) {
                        wordStarts.add(start);
                        wordTexts.add(before.strip());
                    } else {
                        int last = wordTexts.size() - 1;
                        wordTexts.set(last, (wordTexts.get(last) + " " + before.strip()).strip());
                    }
                }
                long wordTime = parseTimestamp(wordMatcher.group(1), wordMatcher.group(2),
                        wordMatcher.group(3));
                if (wordTime >= 0L) {
                    wordStarts.add(applyOffset(wordTime, offsetMs));
                    wordTexts.add("");
                }
                cursor = wordMatcher.end();
            }
            String tail = lyricSource.substring(cursor).strip();
            if (!tail.isEmpty()) {
                if (wordTexts.isEmpty()) {
                    wordStarts.add(baseTimestamp);
                    wordTexts.add(tail);
                } else {
                    int last = wordTexts.size() - 1;
                    wordTexts.set(last, tail);
                }
            }
            List<LyricWord> baseWords = new ArrayList<>();
            for (int i = 0; i < wordTexts.size(); i++) {
                String word = wordTexts.get(i);
                if (word.isBlank()) continue;
                long start = wordStarts.get(i);
                long end = i + 1 < wordStarts.size()
                        ? Math.max(start + 40L, wordStarts.get(i + 1))
                        : start + 650L;
                baseWords.add(new LyricWord(start, end, word));
            }
            for (long timestamp : timestamps) {
                if (baseWords.isEmpty()) {
                    result.add(new LyricLine(timestamp, lyric));
                } else {
                    long shift = timestamp - baseTimestamp;
                    List<LyricWord> shifted = baseWords.stream()
                            .map(word -> new LyricWord(Math.max(0L, word.startMs() + shift),
                                    Math.max(0L, word.endMs() + shift), word.text()))
                            .toList();
                    result.add(new LyricLine(timestamp, lyric, shifted));
                }
            }
        }
        return new LyricsDocument(result, source, true);
    }
}
