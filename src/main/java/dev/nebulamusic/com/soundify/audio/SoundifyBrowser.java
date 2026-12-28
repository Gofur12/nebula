package dev.nebulamusicmusic.com.soundify.audio;

import dev.nebulamusicmusic.config.ConfigManager;
import java.util.List;

/** Lightweight preview cursor for the bundled sound catalog. Client thread only. */
public final class SoundifyBrowser {
    private static List<SoundifyCatalog.Entry> entries;
    private static int cursor;
    private SoundifyBrowser() {}

    public static String previewNext(String category) {
        if (entries == null) entries = SoundifyCatalog.load();
        List<SoundifyCatalog.Entry> matches = SoundifyCatalog.search(entries, category, "");
        if (matches.isEmpty()) return "No sounds";
        SoundifyCatalog.Entry entry = matches.get(Math.floorMod(cursor++, matches.size()));
        SoundifyPreview.play(entry, ConfigManager.get().soundifyVolume);
        return entry.name();
    }
}
