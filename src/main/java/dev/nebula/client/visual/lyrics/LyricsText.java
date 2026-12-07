package dev.nebula.client.visual.lyrics;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import net.minecraft.network.chat.Component;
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

    /** Component styled with the selected lyrics family, falling back to the client font. */
    public static Component component(String value) {
        String id = NebulaConfig.get().lyricsFontId;
        return FontManager.styled(display(value), NebulaFont.byId(id));
    }

    public static int width(net.minecraft.client.Minecraft mc, String value) {
        return mc.font.width(component(value));
    }
}
