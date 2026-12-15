package dev.nebula.client.music.lyrics;

import java.util.Locale;

/**
 * Validated presentation settings shared by the native lyrics renderers.
 *
 * This is configuration data only; it does not claim that a renderer has been ported or
 * registered. Each renderer adapter can consume the same settings without owning duplicate
 * configuration state.
 */
public record LyricsStyleSettings(
        Style style,
        String font,
        float textSize,
        int activeColor,
        int inactiveColor,
        int accentColor,
        float opacity,
        float glow,
        boolean animated,
        float transitionSpeed,
        Position position,
        float scale,
        boolean extraEffects
) {
    public LyricsStyleSettings {
        style = style == null ? Style.KINETIC : style;
        font = normalizeFont(font);
        textSize = clamp(textSize, 8f, 72f);
        opacity = clamp(opacity, 0f, 1f);
        glow = clamp(glow, 0f, 2f);
        transitionSpeed = clamp(transitionSpeed, 0.1f, 4f);
        position = position == null ? Position.BOTTOM_CENTER : position;
        scale = clamp(scale, 0.5f, 2.5f);
    }

    public static LyricsStyleSettings defaults() {
        return new LyricsStyleSettings(
                Style.KINETIC, "default", 22f,
                0xFFFFFFFF, 0xFFB8B8C8, 0xFFB56CFF,
                1f, 0.35f, true, 1f,
                Position.BOTTOM_CENTER, 1f, true
        );
    }

    private static String normalizeFont(String value) {
        if (value == null || value.isBlank()) return "default";
        String normalized = value.trim();
        return normalized.length() > 64 ? normalized.substring(0, 64) : normalized;
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    /** Stable identifiers correspond to the renderer names in the LyricsZymu source. */
    public enum Style {
        KINETIC("KineticLyrics"),
        SKY("SkyLyrics"),
        FLOATING("FloatingLyrics"),
        SCREEN("ScreenLyrics"),
        WALL("WallLyrics"),
        WORLD("WorldLyrics"),
        WORLD_3D("World3DLyrics"),
        AIR("AirLyrics"),
        COLLAGE_POP("CollagePopLyrics"),
        SPARKLE_DRIFT("SparkleDriftLyrics"),
        STICKER_PULSE("StickerPulseLyrics"),
        CINEMATIC("CinematicTypography"),
        TYPEWRITER("TypewriterLyrics"),
        VERTICAL("VerticalTypography"),
        SPLIT("SplitTypography"),
        MASK_REVEAL("MaskRevealLyrics"),
        STACKED("StackedTypography"),
        MINIMAL("MinimalLyrics"),
        GLITCH("GlitchTypography");

        private final String sourceName;

        Style(String sourceName) {
            this.sourceName = sourceName;
        }

        public String sourceName() {
            return sourceName;
        }

        public static Style fromSourceName(String name) {
            if (name == null) return KINETIC;
            String candidate = name.trim().toLowerCase(Locale.ROOT);
            if (candidate.equals("world3d") || candidate.equals("world3dlyrics")) return WORLD_3D;
            if (candidate.equals("kinetic") || candidate.equals("kineticlyrics")) return KINETIC;
            if (candidate.equals("sky") || candidate.equals("skylyrics")) return SKY;
            if (candidate.equals("floating") || candidate.equals("floatinglyrics")) return FLOATING;
            if (candidate.equals("screen") || candidate.equals("screenlyrics")) return SCREEN;
            if (candidate.equals("wall") || candidate.equals("walllyrics")) return WALL;
            for (Style style : values()) {
                if (style.sourceName.toLowerCase(Locale.ROOT).equals(candidate)
                        || style.name().toLowerCase(Locale.ROOT).equals(candidate)) {
                    return style;
                }
            }
            return KINETIC;
        }
    }

    public enum Position {
        TOP_LEFT,
        TOP_CENTER,
        TOP_RIGHT,
        CENTER_LEFT,
        CENTER,
        CENTER_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_CENTER,
        BOTTOM_RIGHT;

        public static Position fromName(String name) {
            if (name == null || name.isBlank()) return BOTTOM_CENTER;
            try {
                return valueOf(name.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                return BOTTOM_CENTER;
            }
        }
    }
}
