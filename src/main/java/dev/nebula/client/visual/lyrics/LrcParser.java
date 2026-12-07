package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for standard LRC timestamps, including multi-tag lines and the LRC offset tag. */
public final class LrcParser {
    private static final Pattern TIMESTAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?]");
    private static final Pattern OFFSET = Pattern.compile("(?i)\\[offset\\s*:\\s*([+-]?\\d+)\\]");
    private LrcParser() {}

    public static LyricsDocument parse(String input, String source) {
        if (input == null || input.isBlank()) {
            return new LyricsDocument(List.of(), source, true);
        }

        long offsetMs = 0L;
        Matcher offsetMatcher = OFFSET.matcher(input);
        if (offsetMatcher.find()) {
            try {
                offsetMs = Long.parseLong(offsetMatcher.group(1));
            } catch (NumberFormatException ignored) {
                offsetMs = 0L;
            }
        }

        List<LyricLine> result = new ArrayList<>();
        for (String rawLine : input.replace("\\r", "").split("\\n")) {
            Matcher matcher = TIMESTAMP.matcher(rawLine);
            List<Long> timestamps = new ArrayList<>();
            int endOfLastTimestamp = -1;
            while (matcher.find()) {
                long minutes = Long.parseLong(matcher.group(1));
                long seconds = Long.parseLong(matcher.group(2));
                String fraction = matcher.group(3);
                long millis = 0L;
                if (fraction != null) {
                    millis = switch (fraction.length()) {
                        case 1 -> Long.parseLong(fraction) * 100L;
                        case 2 -> Long.parseLong(fraction) * 10L;
                        default -> Long.parseLong(fraction.substring(0, 3));
                    };
                }
                if (seconds < 60) {
                    timestamps.add(Math.max(0L, (minutes * 60L + seconds) * 1000L + millis + offsetMs));
                }
                endOfLastTimestamp = matcher.end();
            }
            if (timestamps.isEmpty()) continue;

            String lyric = rawLine.substring(endOfLastTimestamp).strip();
            if (lyric.isEmpty()) continue;
            for (long timestamp : timestamps) result.add(new LyricLine(timestamp, lyric));
        }
        return new LyricsDocument(result, source, true);
    }
}
