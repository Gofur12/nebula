package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Standard LRC and enhanced LRC parser, including repeated line timestamps and word timing. */
public final class MusicLyricsParser {
    private static final Pattern LINE_TIME = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?\\]");
    private static final Pattern WORD_TIME = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?>");
    private MusicLyricsParser() {}

    public static MusicLyrics parseLrc(String trackKey, String source) {
        if (source == null || source.isBlank())
            return new MusicLyrics(trackKey, MusicLyrics.Status.NOT_FOUND, List.of());
        List<MusicLyrics.Line> lines = new ArrayList<>();
        for (String raw : source.replace("\uFEFF", "").split("\\R")) {
            Matcher timestamps = LINE_TIME.matcher(raw);
            List<Long> starts = new ArrayList<>();
            int payloadStart = 0;
            while (timestamps.find()) {
                starts.add(toMillis(timestamps.group(1), timestamps.group(2), timestamps.group(3)));
                payloadStart = timestamps.end();
            }
            if (starts.isEmpty()) continue;
            String payload = raw.substring(payloadStart).trim();
            if (payload.isEmpty() || payload.startsWith("[") && payload.endsWith("]")) continue;
            Parsed parsed = parseEnhanced(payload);
            for (long start : starts) {
                long[] wordTimes = parsed.times.stream().mapToLong(Long::longValue).toArray();
                if (wordTimes.length == 0) wordTimes = estimate(start, parsed.words);
                lines.add(new MusicLyrics.Line(start, parsed.text,
                        parsed.words.toArray(String[]::new), wordTimes));
            }
        }
        return new MusicLyrics(trackKey, lines.isEmpty()
                ? MusicLyrics.Status.NOT_FOUND : MusicLyrics.Status.SYNCED, lines);
    }

    private static long toMillis(String minutes, String seconds, String fraction) {
        long ms = fraction == null ? 0L : fraction.length() == 1
                ? Long.parseLong(fraction) * 100L
                : fraction.length() == 2 ? Long.parseLong(fraction) * 10L
                : Long.parseLong(fraction.substring(0, 3));
        return Long.parseLong(minutes) * 60_000L + Long.parseLong(seconds) * 1_000L + ms;
    }

    private static Parsed parseEnhanced(String payload) {
        List<String> words = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        StringBuilder visible = new StringBuilder();
        Matcher matcher = WORD_TIME.matcher(payload);
        int cursor = 0;
        long nextTime = -1L;
        while (matcher.find()) {
            String chunk = payload.substring(cursor, matcher.start());
            append(chunk, words, visible);
            if (!chunk.isBlank()) {
                int count = wordCount(chunk);
                for (int i = 0; i < count; i++) times.add(nextTime < 0L ? -1L : nextTime);
            }
            nextTime = toMillis(matcher.group(1), matcher.group(2), matcher.group(3));
            cursor = matcher.end();
        }
        String tail = payload.substring(cursor);
        append(tail, words, visible);
        if (!tail.isBlank()) {
            int count = wordCount(tail);
            for (int i = 0; i < count; i++) times.add(nextTime);
        }
        // Timestamp tags mark the word immediately following them. Remove untagged prefix placeholders.
        while (!times.isEmpty() && times.get(0) < 0L) times.remove(0);
        if (times.size() != words.size()) times.clear();
        return new Parsed(visible.toString().trim(), words, times);
    }

    private static void append(String chunk, List<String> words, StringBuilder visible) {
        String trimmed = chunk.trim();
        if (trimmed.isEmpty()) return;
        if (visible.length() > 0) visible.append(' ');
        visible.append(trimmed);
        for (String word : trimmed.split("\\s+")) if (!word.isEmpty()) words.add(word);
    }

    private static int wordCount(String chunk) {
        String value = chunk.trim();
        return value.isEmpty() ? 0 : value.split("\\s+").length;
    }

    private static long[] estimate(long start, List<String> words) {
        long[] result = new long[words.size()];
        if (result.length == 0) return result;
        float total = 0f;
        for (String word : words) total += weight(word);
        long duration = Math.min(5000L, Math.max(300L, words.size() * 360L));
        float accumulated = 0f;
        for (int i = 0; i < words.size(); i++) {
            result[i] = start + Math.round(accumulated / Math.max(1f, total) * duration);
            accumulated += weight(words.get(i));
        }
        return result;
    }

    private static float weight(String word) {
        int syllables = 0;
        boolean vowel = false;
        for (int i = 0; i < word.length(); i++) {
            boolean current = "aeiouyAEIOUY".indexOf(word.charAt(i)) >= 0;
            if (current && !vowel) syllables++;
            vowel = current;
        }
        return Math.max(1, syllables) + (!word.isEmpty() && ".,!?".indexOf(word.charAt(word.length() - 1)) >= 0 ? .6f : 0f);
    }

    private record Parsed(String text, List<String> words, List<Long> times) {}
}
