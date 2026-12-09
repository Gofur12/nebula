package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for NetEase YRC rich-sync lines and per-word timing tags. */
public final class YrcParser {
    private static final Pattern LINE = Pattern.compile("^\\[(\\d+),(\\d+)\\](.*)$");
    private static final Pattern WORD = Pattern.compile("\\((\\d+),(\\d+),\\d+\\)([^()]*)");
    private static final Pattern OFFSET = Pattern.compile("(?i)\\[offset\\s*:\\s*([+-]?\\d+)\\]");
    private static final Pattern CREDITS = Pattern.compile(
            "(?i)\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*");

    private YrcParser() {}

    public static LyricsDocument parse(String input, long durationMs) {
        if (input == null || input.isBlank()) return new LyricsDocument(List.of(), "NetEase YRC", true);
        long offset = 0L;
        Matcher offsetMatcher = OFFSET.matcher(input);
        if (offsetMatcher.find()) {
            try { offset = Long.parseLong(offsetMatcher.group(1)); }
            catch (NumberFormatException ignored) { }
        }

        List<LyricLine> lines = new ArrayList<>();
        for (String raw : input.replace("\r", "").split("\n")) {
            Matcher lineMatcher = LINE.matcher(raw.trim());
            if (!lineMatcher.matches()) continue;
            long start = subtractOffset(parseLong(lineMatcher.group(1)), offset);
            long length = Math.max(0L, parseLong(lineMatcher.group(2)));
            Matcher wordMatcher = WORD.matcher(lineMatcher.group(3));
            List<LyricWord> words = new ArrayList<>();
            StringBuilder text = new StringBuilder();
            StringBuilder token = new StringBuilder();
            long tokenStart = -1L;
            long tokenEnd = -1L;

            while (wordMatcher.find()) {
                long wordStart = subtractOffset(parseLong(wordMatcher.group(1)), offset);
                long wordEnd = safeAdd(wordStart, parseLong(wordMatcher.group(2)));
                if (wordEnd < wordStart) continue;
                String chunk = wordMatcher.group(3);
                if (tokenStart < 0L) tokenStart = wordStart;
                token.append(chunk);
                tokenEnd = wordEnd;
                text.append(chunk);
                if (chunk.endsWith(" ") || containsCjk(chunk)) {
                    addWord(words, token, tokenStart, tokenEnd);
                    token.setLength(0);
                    tokenStart = -1L;
                }
            }
            addWord(words, token, tokenStart, tokenEnd);
            String lyric = text.toString().strip();
            if (lyric.isBlank() || words.isEmpty() || CREDITS.matcher(lyric).matches()
                    || lyric.matches(".*[\\u4e00-\\u9fff].*[:：].*")) continue;
            // Validate the line end as well; malformed provider values must not wrap
            // into negative timestamps and corrupt the document's ordering.
            long end = length > 0L ? safeAdd(start, length)
                    : (durationMs > start ? Math.min(durationMs, safeAdd(start, 6000L))
                    : safeAdd(start, 5000L));
            if (end < start) continue;
            lines.add(new LyricLine(start, lyric, words));
        }
        return new LyricsDocument(lines.size() >= 3 ? lines : List.of(), "NetEase YRC", true);
    }

    private static void addWord(List<LyricWord> words, StringBuilder token, long start, long end) {
        String value = token.toString().strip();
        if (!value.isEmpty() && start >= 0L && end >= start) words.add(new LyricWord(start, end, value));
    }

    private static boolean containsCjk(String value) {
        return value.codePoints().anyMatch(c -> c == 0x3000
                || (c >= 0x4E00 && c <= 0x9FFF)
                || (c >= 0xAC00 && c <= 0xD7AF) || (c >= 0x3040 && c <= 0x30FF));
    }

    private static long subtractOffset(long timestamp, long offset) {
        try {
            return Math.max(0L, Math.subtractExact(timestamp, offset));
        } catch (ArithmeticException overflow) {
            return offset < 0L ? Long.MAX_VALUE : 0L;
        }
    }

    private static long safeAdd(long left, long right) {
        try {
            return Math.addExact(left, right);
        } catch (ArithmeticException overflow) {
            return Long.MAX_VALUE;
        }
    }

    private static long parseLong(String value) {
        try { return Long.parseLong(value); }
        catch (NumberFormatException ignored) { return 0L; }
    }
}
