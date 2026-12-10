package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for LRC and enhanced-LRC timestamps. It performs no network or game-thread work. */
public final class LyricsParser {
    private static final Pattern LINE_TIME = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern WORD_TIME = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?>");
    private static final Pattern OFFSET = Pattern.compile("(?i)^\\[offset\\s*:\\s*([+-]?\\d+)\\]$");
    private static final Pattern YRC_LINE = Pattern.compile("^\\[(\\d+),(\\d+)](.*)$");
    private static final Pattern YRC_WORD = Pattern.compile("\\((\\d+),(\\d+),\\d+\\)([^()]*)");

    private LyricsParser() {}

    public static LyricsDocument parseLrc(String input, String source, long durationMs) {
        if (input == null || input.isBlank()) {
            return new LyricsDocument(List.of(), false, source, durationMs);
        }

        ArrayList<RawLine> raw = new ArrayList<>();
        long offsetMs = 0L;
        for (String row : input.replace("\r", "").split("\n")) {
            String line = row.trim();
            if (line.isEmpty()) continue;
            Matcher offset = OFFSET.matcher(line);
            if (offset.matches()) {
                try { offsetMs = clampOffset(Long.parseLong(offset.group(1))); } catch (NumberFormatException ignored) {}
                continue;
            }

            Matcher timestamp = LINE_TIME.matcher(line);
            ArrayList<Long> starts = new ArrayList<>();
            int contentStart = 0;
            int timestampCursor = 0;
            while (timestamp.find() && timestamp.start() == timestampCursor) {
                long parsed = parseTimestamp(timestamp.group(1), timestamp.group(2), timestamp.group(3));
                if (parsed < 0L) break;
                starts.add(parsed);
                contentStart = timestamp.end();
                timestampCursor = timestamp.end();
            }
            if (starts.isEmpty()) continue;

            String payload = line.substring(contentStart).trim();
            if (payload.isEmpty()) continue;
            List<LyricsLine.WordTiming> words = parseWordTimings(payload, offsetMs);
            String plainText = stripWordTags(payload).trim();
            if (plainText.isEmpty()) continue;
            for (long start : starts) {
                raw.add(new RawLine(applyOffset(start, offsetMs), plainText, words));
            }
        }

        raw.sort(Comparator.comparingLong(RawLine::startMs));
        ArrayList<LyricsLine> lines = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            RawLine current = raw.get(i);
            long nextStart = i + 1 < raw.size() ? raw.get(i + 1).startMs : -1L;
            long fallbackEnd = durationMs > current.startMs
                    ? Math.min(durationMs, safeAdd(current.startMs, 6000L))
                    : safeAdd(current.startMs, 5000L);
            long end = nextStart > current.startMs ? nextStart : fallbackEnd;
            end = Math.min(end, safeAdd(current.startMs, 9000L));
            if (!current.words.isEmpty()) {
                long lastWordEnd = current.words.get(current.words.size() - 1).endMs();
                end = Math.max(end, lastWordEnd);
            }
            lines.add(new LyricsLine(i, current.text, current.startMs, end, current.words));
        }
        return new LyricsDocument(lines, !lines.isEmpty(), source, durationMs);
    }

    /**
     * Parses NetEase YRC (word-timed) lyrics. YRC timestamps and durations are milliseconds,
     * unlike the minute/second timestamps used by LRC. The grouping follows LyricsZymu's
     * original behavior: split at whitespace and CJK glyph boundaries.
     */
    public static LyricsDocument parseYrc(String input, String source, long durationMs) {
        if (input == null || input.isBlank()) {
            return new LyricsDocument(List.of(), false, source, durationMs);
        }

        long offsetMs = extractOffsetMs(input);
        ArrayList<LyricsLine> lines = new ArrayList<>();
        for (String row : input.replace("\r", "").split("\n")) {
            Matcher lineMatcher = YRC_LINE.matcher(row.trim());
            if (!lineMatcher.matches()) continue;

            long startMs;
            long lineDurationMs;
            try {
                startMs = applyOffset(Long.parseLong(lineMatcher.group(1)), offsetMs);
                lineDurationMs = Math.max(0L, Long.parseLong(lineMatcher.group(2)));
            } catch (NumberFormatException ignored) {
                continue;
            }

            Matcher wordMatcher = YRC_WORD.matcher(lineMatcher.group(3));
            ArrayList<LyricsLine.WordTiming> words = new ArrayList<>();
            StringBuilder completeText = new StringBuilder();
            StringBuilder pendingText = new StringBuilder();
            long pendingStart = -1L;
            long pendingEnd = -1L;
            while (wordMatcher.find()) {
                long wordStart;
                long wordDuration;
                try {
                    wordStart = applyOffset(Long.parseLong(wordMatcher.group(1)), offsetMs);
                    wordDuration = Math.max(0L, Long.parseLong(wordMatcher.group(2)));
                } catch (NumberFormatException ignored) {
                    continue;
                }
                String fragment = wordMatcher.group(3);
                if (pendingStart < 0L) pendingStart = wordStart;
                pendingText.append(fragment);
                pendingEnd = Math.max(wordStart, safeAdd(wordStart, wordDuration));
                completeText.append(fragment);

                if (endsYrcWord(fragment)) {
                    addYrcWord(words, pendingText, pendingStart, pendingEnd);
                    pendingStart = -1L;
                    pendingEnd = -1L;
                }
            }
            addYrcWord(words, pendingText, pendingStart, pendingEnd);

            String text = completeText.toString().trim();
            if (text.isEmpty() || words.isEmpty() || isYrcCreditLine(text)) continue;
            long endMs = Math.max(startMs, safeAdd(startMs, lineDurationMs));
            if (durationMs > 0L) endMs = Math.min(endMs, durationMs);
            if (endMs <= startMs) continue;
            ArrayList<LyricsLine.WordTiming> boundedWords = new ArrayList<>(words.size());
            for (LyricsLine.WordTiming word : words) {
                long wordStart = Math.max(startMs, Math.min(endMs, word.startMs()));
                long wordEnd = Math.max(wordStart, Math.min(endMs, word.endMs()));
                if (wordEnd > wordStart) {
                    boundedWords.add(new LyricsLine.WordTiming(word.text(), wordStart, wordEnd));
                }
            }
            if (boundedWords.isEmpty()) continue;
            lines.add(new LyricsLine(lines.size(), text, startMs, endMs, List.copyOf(boundedWords)));
        }
        return new LyricsDocument(lines, !lines.isEmpty(), source == null ? "NetEase YRC" : source, durationMs);
    }

    private static long extractOffsetMs(String input) {
        long offset = 0L;
        // YRC metadata is line-oriented just like LRC; split on actual line endings,
        // not the two-character sequences "\\r" and "\\n".
        for (String row : input.replace("\r", "").split("\n")) {
            Matcher matcher = OFFSET.matcher(row.trim());
            if (matcher.matches()) {
                try { offset = clampOffset(Long.parseLong(matcher.group(1))); }
                catch (NumberFormatException ignored) { }
            }
        }
        return offset;
    }

    private static boolean endsYrcWord(String fragment) {
        if (fragment.endsWith(" ")) return true;
        for (int i = 0; i < fragment.length(); i++) {
            Character.UnicodeScript script = Character.UnicodeScript.of(fragment.charAt(i));
            if (script == Character.UnicodeScript.HAN
                    || script == Character.UnicodeScript.HIRAGANA
                    || script == Character.UnicodeScript.KATAKANA
                    || script == Character.UnicodeScript.HANGUL) return true;
        }
        return false;
    }

    private static void addYrcWord(List<LyricsLine.WordTiming> words, StringBuilder text,
                                   long startMs, long endMs) {
        String value = text.toString().trim();
        if (!value.isEmpty() && startMs >= 0L) {
            words.add(new LyricsLine.WordTiming(value, startMs, Math.max(startMs, endMs)));
        }
        text.setLength(0);
    }

    private static boolean isYrcCreditLine(String text) {
        String lower = text.toLowerCase(java.util.Locale.ROOT);
        if (text.matches(".*[\\u4e00-\\u9fff].*[:：].*")) return true;
        return lower.matches("\\s*(lyrics|lyricist|lyrics by|composer|producer|arranger|written by|mixed by|mastered by|recorded by|backing vocals?|vocals?|music|guitar|bass|drums|piano|strings)\\s*[:：].*");
    }

    /**
     * Parses the Musixmatch richsync payload used by LyricsZymu.
     * Segment timestamps (ts/te) and word offsets (o) are seconds in the
     * provider response; Nebula's timeline stores milliseconds.
     */
    public static LyricsDocument parseRichsync(String input, String source, long durationMs) {
        if (input == null || input.isBlank()) {
            return new LyricsDocument(List.of(), false, source, durationMs);
        }

        try {
            JsonElement root = JsonParser.parseString(input);
            if (!root.isJsonArray()) return new LyricsDocument(List.of(), false, source, durationMs);

            ArrayList<LyricsLine> lines = new ArrayList<>();
            JsonArray segments = root.getAsJsonArray();
            for (JsonElement element : segments) {
                if (!element.isJsonObject()) continue;
                JsonObject segment = element.getAsJsonObject();
                if (!segment.has("ts") || !segment.has("te") || !segment.has("l")
                        || !segment.get("l").isJsonArray()) continue;

                double segmentStartSeconds = segment.get("ts").getAsDouble();
                double segmentEndSeconds = segment.get("te").getAsDouble();
                if (!Double.isFinite(segmentStartSeconds) || !Double.isFinite(segmentEndSeconds)
                        || segmentStartSeconds < 0.0 || segmentEndSeconds < segmentStartSeconds) continue;

                long parsedStartMs = secondsToMillis(segmentStartSeconds);
                long parsedEndMs = secondsToMillis(segmentEndSeconds);
                if (parsedStartMs < 0L || parsedEndMs < parsedStartMs) continue;
                long startMs = parsedStartMs;
                long endMs = Math.max(startMs, parsedEndMs);
                if (durationMs > 0L) {
                    if (startMs >= durationMs) continue;
                    endMs = Math.min(endMs, durationMs);
                }

                ArrayList<String> wordTexts = new ArrayList<>();
                ArrayList<Long> wordStarts = new ArrayList<>();
                StringBuilder lineText = new StringBuilder();
                StringBuilder pendingWord = new StringBuilder();
                long pendingWordStart = -1L;
                JsonArray fragments = segment.getAsJsonArray("l");

                for (JsonElement fragmentElement : fragments) {
                    if (!fragmentElement.isJsonObject()) continue;
                    JsonObject fragment = fragmentElement.getAsJsonObject();
                    if (!fragment.has("c") || !fragment.has("o")) continue;

                    String content = fragment.get("c").isJsonNull() ? "" : fragment.get("c").getAsString();
                    double offsetSeconds = fragment.get("o").getAsDouble();
                    if (!Double.isFinite(offsetSeconds) || offsetSeconds < 0.0) continue;
                    double absoluteSeconds = segmentStartSeconds + offsetSeconds;
                    if (!Double.isFinite(absoluteSeconds)) continue;
                    long parsedFragmentStart = secondsToMillis(absoluteSeconds);
                    if (parsedFragmentStart < startMs || parsedFragmentStart > endMs) continue;
                    long fragmentStart = parsedFragmentStart;

                    if (content.isBlank()) {
                        flushRichsyncWord(wordTexts, wordStarts, pendingWord, pendingWordStart);
                        pendingWordStart = -1L;
                        continue;
                    }

                    if (pendingWord.length() == 0) pendingWordStart = fragmentStart;
                    lineText.append(content);
                    pendingWord.append(content.strip());
                    if (content.endsWith(" ")) {
                        flushRichsyncWord(wordTexts, wordStarts, pendingWord, pendingWordStart);
                        pendingWordStart = -1L;
                    }
                }
                flushRichsyncWord(wordTexts, wordStarts, pendingWord, pendingWordStart);
                ArrayList<LyricsLine.WordTiming> words = new ArrayList<>(wordTexts.size());
                for (int wordIndex = 0; wordIndex < wordTexts.size(); wordIndex++) {
                    long wordStart = wordStarts.get(wordIndex);
                    long nextWordStart = wordIndex + 1 < wordStarts.size()
                            ? wordStarts.get(wordIndex + 1) : endMs;
                    long minimumWordEnd = Math.min(endMs, safeAdd(wordStart, 60L));
                    long wordEnd = Math.max(minimumWordEnd, Math.min(endMs, nextWordStart));
                    if (wordEnd > wordStart) {
                        words.add(new LyricsLine.WordTiming(wordTexts.get(wordIndex), wordStart, wordEnd));
                    }
                }

                String text = segment.has("x") && !segment.get("x").isJsonNull()
                        ? segment.get("x").getAsString().trim() : lineText.toString().trim();
                if (text.isEmpty()) {
                    StringBuilder reconstructed = new StringBuilder();
                    for (LyricsLine.WordTiming word : words) {
                        if (reconstructed.length() > 0) reconstructed.append(' ');
                        reconstructed.append(word.text());
                    }
                    text = reconstructed.toString();
                }
                if (text.isEmpty()) continue;

                // Richsync word offsets are relative to the segment start.
                // Clamp malformed/out-of-segment word timing without losing its text.
                ArrayList<LyricsLine.WordTiming> normalizedWords = new ArrayList<>(words.size());
                for (LyricsLine.WordTiming word : words) {
                    long wordStart = Math.max(startMs, Math.min(endMs, word.startMs()));
                    long wordEnd = Math.max(wordStart, Math.min(endMs, word.endMs()));
                    normalizedWords.add(new LyricsLine.WordTiming(word.text(), wordStart, wordEnd));
                }
                lines.add(new LyricsLine(lines.size(), text, startMs, endMs, List.copyOf(normalizedWords)));
            }
            return new LyricsDocument(lines, !lines.isEmpty(), source == null ? "Musixmatch" : source, durationMs);
        } catch (RuntimeException malformedPayload) {
            return new LyricsDocument(List.of(), false, source == null ? "Musixmatch" : source, durationMs);
        }
    }

    private static void flushRichsyncWord(List<String> words, List<Long> starts,
                                          StringBuilder pending, long startMs) {
        String value = pending.toString().trim();
        if (!value.isEmpty() && startMs >= 0L) {
            words.add(value);
            starts.add(startMs);
        }
        pending.setLength(0);
    }

    private static List<LyricsLine.WordTiming> parseWordTimings(String payload, long offsetMs) {
        Matcher matcher = WORD_TIME.matcher(payload);
        ArrayList<LyricsLine.WordTiming> words = new ArrayList<>();
        ArrayList<Long> starts = new ArrayList<>();
        ArrayList<String> tokens = new ArrayList<>();
        int cursor = 0;
        while (matcher.find()) {
            if (!starts.isEmpty()) {
                tokens.add(payload.substring(cursor, matcher.start()));
            }
            long timestamp = parseTimestamp(matcher.group(1), matcher.group(2), matcher.group(3));
            if (timestamp < 0L) continue;
            starts.add(applyOffset(timestamp, offsetMs));
            cursor = matcher.end();
        }
        if (starts.isEmpty()) return List.of();
        tokens.add(payload.substring(cursor));
        for (int i = 0; i < starts.size(); i++) {
            String text = tokens.get(i).trim();
            if (text.isEmpty()) continue;
            long start = starts.get(i);
            long end = i + 1 < starts.size() ? starts.get(i + 1) : safeAdd(start, 350L);
            words.add(new LyricsLine.WordTiming(text, start, Math.max(start, end)));
        }
        return List.copyOf(words);
    }

    private static String stripWordTags(String payload) {
        return WORD_TIME.matcher(payload).replaceAll("");
    }

    private static long parseTimestamp(String minutes, String seconds, String fraction) {
        long min = Long.parseLong(minutes);
        long sec = Long.parseLong(seconds);
        if (sec > 59L) return -1L;
        long millis = 0L;
        if (fraction != null && !fraction.isEmpty()) {
            String normalized = fraction.length() == 1 ? fraction + "00"
                    : fraction.length() == 2 ? fraction + "0" : fraction.substring(0, 3);
            millis = Long.parseLong(normalized);
        }
        try {
            return Math.addExact(Math.addExact(Math.multiplyExact(min, 60_000L),
                    Math.multiplyExact(sec, 1_000L)), millis);
        } catch (ArithmeticException overflow) {
            return -1L;
        }
    }

    /** Converts provider seconds to milliseconds without accepting overflow or infinity. */
    private static long secondsToMillis(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0.0
                || seconds > Long.MAX_VALUE / 1000.0) return -1L;
        double millis = seconds * 1000.0;
        if (!Double.isFinite(millis) || millis > Long.MAX_VALUE) return -1L;
        return Math.round(millis);
    }

    private static long clampOffset(long offsetMs) {
        return Math.max(-60_000L, Math.min(60_000L, offsetMs));
    }

    /** LRC/YRC offsets: positive values move lyrics earlier on the playback timeline. */
    private static long applyOffset(long timestampMs, long offsetMs) {
        if (timestampMs <= offsetMs) return 0L;
        return timestampMs - offsetMs;
    }

    private static long safeAdd(long left, long right) {
        try { return Math.addExact(left, right); }
        catch (ArithmeticException overflow) { return Long.MAX_VALUE; }
    }

    private record RawLine(long startMs, String text, List<LyricsLine.WordTiming> words) {}
}