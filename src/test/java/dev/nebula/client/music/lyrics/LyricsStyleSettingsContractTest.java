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
                == LyricsStyleSettings.Style.WORLD_3D, "source renderer identifier maps correctly");
        check(LyricsStyleSettings.Style.fromSourceName("unknown")
                == LyricsStyleSettings.Style.KINETIC, "unknown source style safely falls back");
        check(LyricsStyleSettings.Style.fromSourceName("SKY") == LyricsStyleSettings.Style.SKY, "source SKY mode maps");
        check(LyricsStyleSettings.Style.fromSourceName("FloatingLyrics") == LyricsStyleSettings.Style.FLOATING, "source FLOATING mode maps");
        check(LyricsStyleSettings.Style.fromSourceName("SCREEN") == LyricsStyleSettings.Style.SCREEN, "source SCREEN mode maps");
        check(LyricsStyleSettings.Style.fromSourceName("WallLyrics") == LyricsStyleSettings.Style.WALL, "source WALL mode maps");
        check(LyricsStyleSettings.Style.fromSourceName("WORLD_3D") == LyricsStyleSettings.Style.WORLD_3D, "source WORLD_3D mode maps");
        check(LyricsStyleSettings.Style.fromSourceName("KineticLyrics") == LyricsStyleSettings.Style.KINETIC, "source KINETIC mode maps");
        check(LyricsStyleSettings.Position.fromName("top_left") == LyricsStyleSettings.Position.TOP_LEFT,
                "position names are case insensitive");
        check(LyricsStyleSettings.Position.fromName("invalid") == LyricsStyleSettings.Position.BOTTOM_CENTER,
                "unknown positions safely fall back");
        check(LyricsStyleSettings.Position.fromName(null) == LyricsStyleSettings.Position.BOTTOM_CENTER,
                "missing positions safely fall back");
        check(LyricsStyleSettings.Position.fromName("  TOP_RIGHT  ")
                == LyricsStyleSettings.Position.TOP_RIGHT, "position parser trims whitespace");
        check(LyricsStyleSettings.Style.fromSourceName("CinematicTypography") == LyricsStyleSettings.Style.CINEMATIC, "cinematic typography maps");
        check(LyricsStyleSettings.Style.fromSourceName("TypewriterLyrics") == LyricsStyleSettings.Style.TYPEWRITER, "typewriter typography maps");
        check(LyricsStyleSettings.Style.fromSourceName("GlitchTypography") == LyricsStyleSettings.Style.GLITCH, "glitch typography maps");
        check(LyricsStyleSettings.Style.fromSourceName("VerticalTypography") == LyricsStyleSettings.Style.VERTICAL, "vertical typography maps");
    }

    private static boolean close(float actual, float expected) {
        return Math.abs(actual - expected) < 0.001F;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
