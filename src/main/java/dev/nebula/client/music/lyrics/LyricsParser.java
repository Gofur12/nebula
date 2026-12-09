package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for LRC and enhanced-LRC timestamps. It performs no network or game-thread work. */
public final class LyricsParser {
    private static final Pattern LINE_TIME = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern WORD_TIME = Pattern.compile("<(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?>");
    private static final Pattern OFFSET = Pattern.compile("(?i)^\\[offset\\s*:\\s*([+-]?\\d+)\\]$");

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
                try { offsetMs = Long.parseLong(offset.group(1)); } catch (NumberFormatException ignored) {}
                continue;
            }

            Matcher timestamp = LINE_TIME.matcher(line);
            ArrayList<Long> starts = new ArrayList<>();
            int contentStart = 0;
            while (timestamp.find()) {
                starts.add(parseTimestamp(timestamp.group(1), timestamp.group(2), timestamp.group(3)));
                contentStart = timestamp.end();
            }
            if (starts.isEmpty()) continue;

            String payload = line.substring(contentStart).trim();
            if (payload.isEmpty()) continue;
            List<LyricsLine.WordTiming> words = parseWordTimings(payload, offsetMs);
            String plainText = stripWordTags(payload).trim();
            if (plainText.isEmpty()) continue;
            for (long start : starts) {
                raw.add(new RawLine(Math.max(0L, start + offsetMs), plainText, words));
            }
        }

        raw.sort(Comparator.comparingLong(RawLine::startMs));
        ArrayList<LyricsLine> lines = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            RawLine current = raw.get(i);
            long nextStart = i + 1 < raw.size() ? raw.get(i + 1).startMs : -1L;
            long fallbackEnd = durationMs > current.startMs
                    ? Math.min(durationMs, current.startMs + 6000L)
                    : current.startMs + 5000L;
            long end = nextStart > current.startMs ? nextStart : fallbackEnd;
            end = Math.min(end, current.startMs + 9000L);
            if (!current.words.isEmpty()) {
                long lastWordEnd = current.words.get(current.words.size() - 1).endMs();
                end = Math.max(end, lastWordEnd);
            }
            lines.add(new LyricsLine(i, current.text, current.startMs, end, current.words));
        }
        return new LyricsDocument(lines, !lines.isEmpty(), source, durationMs);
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
            starts.add(Math.max(0L, parseTimestamp(matcher.group(1), matcher.group(2), matcher.group(3)) + offsetMs));
            cursor = matcher.end();
        }
        if (starts.isEmpty()) return List.of();
        tokens.add(payload.substring(cursor));
        for (int i = 0; i < starts.size(); i++) {
            String text = tokens.get(i).trim();
            if (text.isEmpty()) continue;
            long start = starts.get(i);
            long end = i + 1 < starts.size() ? starts.get(i + 1) : start + 350L;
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
        long millis = 0L;
        if (fraction != null && !fraction.isEmpty()) {
            String normalized = fraction.length() == 1 ? fraction + "00"
                    : fraction.length() == 2 ? fraction + "0" : fraction.substring(0, 3);
            millis = Long.parseLong(normalized);
        }
        return min * 60_000L + sec * 1_000L + millis;
    }

    private record RawLine(long startMs, String text, List<LyricsLine.WordTiming> words) {}
}