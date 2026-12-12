package dev.nebula.client.music.lyrics;

/** Portable contract checks for persisted Lyrics presentation values. */
public final class LyricsStyleSettingsContractTest {
    private LyricsStyleSettingsContractTest() {
    }

    public static void main(String[] args) {
        LyricsStyleSettings defaults = LyricsStyleSettings.defaults();
        check(defaults.style() == LyricsStyleSettings.Style.KINETIC, "default style");
        check(defaults.position() == LyricsStyleSettings.Position.BOTTOM_CENTER, "default placement");
        check(close(defaults.textSize(), 22.0F), "default text size");

        LyricsStyleSettings clamped = new LyricsStyleSettings(
                LyricsStyleSettings.Style.WORLD_3D, "  custom font  ", 999.0F,
                0xFFFFFFFF, 0xFF000000, 0xFFAA55FF,
                2.0F, -1.0F, true, 9.0F,
                LyricsStyleSettings.Position.CENTER, 0.1F, false);
        check(close(clamped.textSize(), 72.0F), "text size upper clamp");
        check(close(clamped.opacity(), 1.0F), "opacity upper clamp");
        check(close(clamped.glow(), 0.0F), "glow lower clamp");
        check(close(clamped.transitionSpeed(), 4.0F), "transition speed upper clamp");
        check(close(clamped.scale(), 0.5F), "scale lower clamp");
        check("custom font".equals(clamped.font()), "font normalization");

        check(LyricsStyleSettings.Style.fromSourceName("World3DLyrics")
                == LyricsStyleSettings.Style.KINETIC, "unknown source style safely falls back");
        check(LyricsStyleSettings.Style.fromSourceName("World3DLyrics")
                != LyricsStyleSettings.Style.WORLD_3D, "unknown source name is not misidentified");
    }

    private static boolean close(float actual, float expected) {
        return Math.abs(actual - expected) < 0.001F;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
