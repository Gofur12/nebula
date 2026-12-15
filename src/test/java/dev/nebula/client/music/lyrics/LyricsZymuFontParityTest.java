package dev.nebula.client.music.lyrics;

import dev.nebula.client.font.NebulaFont;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Guards the migrated LyricsZymu font catalogue against selector/resource drift.
 * The expected identifiers are taken from the source repository's packaged font families.
 */
public final class LyricsZymuFontParityTest {
    private static final Set<String> SOURCE_FONTS = Set.of(
            "bebas", "caveatbrush", "comfortaa", "courgette", "damion",
            "fredoka", "grandhotel", "kaushan", "lobster", "lyricszymu_script",
            "marck", "norican", "outfit", "outfit_bold", "pacifico",
            "poppins", "quicksand", "righteous", "syne", "yellowtail", "yesteryear"
    );

    private LyricsZymuFontParityTest() {
    }

    public static void main(String[] args) throws IOException {
        for (String id : SOURCE_FONTS) {
            checkSelectorEntry(id);
            checkFontResource(id, false);
            checkFontResource(id, true);
            checkTtfResource(id);
        }
        checkTtfResource("arabic");
    }

    private static void checkSelectorEntry(String id) {
        check(NebulaFont.byId(id).id.equals(id), "font missing from Nebula selector: " + id);
    }

    private static void checkFontResource(String id, boolean lyricsVariant) throws IOException {
        String name = id + (lyricsVariant ? "_lyrics" : "") + ".json";
        String path = "/assets/lyricszymu/font/" + name;
        String json = read(path);
        check(json.contains("\"type\": \"ttf\""), "TTF provider missing: " + path);
        check(json.contains("\"file\": \"lyricszymu:font/ttf/" + id + ".ttf\""),
                "font provider path mismatch: " + path);
        check(json.contains("\"file\": \"lyricszymu:font/ttf/arabic.ttf\""),
                "Arabic fallback missing: " + path);
    }

    private static void checkTtfResource(String id) throws IOException {
        read("/assets/lyricszymu/font/ttf/" + id + ".ttf");
    }

    private static String read(String path) throws IOException {
        try (InputStream input = LyricsZymuFontParityTest.class.getResourceAsStream(path)) {
            if (input == null) throw new AssertionError("Missing migrated font resource: " + path);
            byte[] bytes = input.readAllBytes();
            if (path.endsWith(".ttf")) {
                if (bytes.length == 0) throw new AssertionError("Empty migrated font file: " + path);
                return "";
            }
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
