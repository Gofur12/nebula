package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parser for standard LRC timestamp lines. */
public final class MusicLyricsParser {
    private static final Pattern TIMESTAMP = Pattern.compile("\\[(\\d{1,3}):(\\d{1,2})(?:[.:](\\d{1,3}))?\\]");
    private MusicLyricsParser() {}

    public static MusicLyrics parseLrc(String trackKey, String source) {
        if (source == null || source.isBlank()) {
            return new MusicLyrics(trackKey, MusicLyrics.Status.NOT_FOUND, List.of());
        }
        List<MusicLyrics.Line> lines = new ArrayList<>();
        for (String raw : source.split("\\R")) {
            Matcher matcher = TIMESTAMP.matcher(raw);
            List<Long> times = new ArrayList<>();
            int end = 0;
            while (matcher.find()) {
                long minutes = Long.parseLong(matcher.group(1));
                long seconds = Long.parseLong(matcher.group(2));
                String fraction = matcher.group(3);
                long millis = fraction == null ? 0L : fraction.length() == 1
                        ? Long.parseLong(fraction) * 100L
                        : fraction.length() == 2 ? Long.parseLong(fraction) * 10L
                        : Long.parseLong(fraction.substring(0, 3));
                times.add(minutes * 60_000L + seconds * 1_000L + millis);
                end = matcher.end();
            }
            String text = raw.substring(Math.min(end, raw.length())).trim();
            if (text.isEmpty()) continue;
            for (long time : times) lines.add(new MusicLyrics.Line(time, text));
        }
        return new MusicLyrics(trackKey, lines.isEmpty()
                ? MusicLyrics.Status.NOT_FOUND : MusicLyrics.Status.SYNCED, lines);
    }
}
