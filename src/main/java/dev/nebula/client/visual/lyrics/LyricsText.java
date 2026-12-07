package dev.nebula.client.visual.lyrics;

import dev.nebula.client.config.NebulaConfig;
import java.util.Locale;

/** Shared LyricsZymu-compatible text presentation without mutating lyric timing data. */
public final class LyricsText {
    private LyricsText() { }

    public static String display(String value) {
        if (value == null || !NebulaConfig.get().lyricsAllCaps) return value;
        String language = NebulaConfig.get().language;
        Locale locale = language != null && (language.toLowerCase(Locale.ROOT).startsWith("tr")
                || language.toLowerCase(Locale.ROOT).startsWith("az"))
                ? Locale.forLanguageTag("tr") : Locale.ROOT;
        return value.toUpperCase(locale);
    }
}
