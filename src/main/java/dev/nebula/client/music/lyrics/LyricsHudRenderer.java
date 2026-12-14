package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import dev.nebula.client.music.model.NowPlaying;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;

/**
 * Single Nebula-owned in-game lyrics overlay. It consumes immutable music snapshots;
 * it never polls a provider or creates a playback clock of its own.
 */
public final class LyricsHudRenderer {
    private static final int WHITE = 0xFFFFFFFF;
    private static final int MUTED = 0xFFB9B4CA;
    private static final int VIOLET = 0xFFBE83FF;

    private LyricsHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        NebulaConfig config = NebulaConfig.get();
        if (config.lyricsZymu == null || !config.lyricsZymu.enabled || !config.lyricsZymu.lyricsShown()) return;
        NowPlaying snapshot = NebulaClient.musicSnapshot();
        if (!snapshot.hasTrack() || snapshot.lines.isEmpty()) return;

        long progress = snapshot.progressNow(0);
        int activeIndex = snapshot.lineIndex(progress);
        if (activeIndex < 0 || activeIndex >= snapshot.lines.size()) return;

        LyricsStyleSettings.Style style =
                LyricsStyleSettings.Style.fromSourceName(config.lyricsStyle);
        // WORLD_3D is rendered by the world-space pass, not duplicated in the screen HUD.
        if (style == LyricsStyleSettings.Style.WORLD_3D) return;
        LyricsStyleSettings.Position position;
        try {
            position = LyricsStyleSettings.Position.valueOf(config.lyricsPosition);
        } catch (IllegalArgumentException | NullPointerException ignored) {
            position = LyricsStyleSettings.Position.BOTTOM_CENTER;
        }

        Font font = mc.font;
        NowPlaying.Line active = snapshot.lines.get(activeIndex);
        String[] words = words(active);
        if (config.lyricsZymu.allCaps) {
            for (int i = 0; i < words.length; i++) words[i] = words[i].toUpperCase(java.util.Locale.ROOT);
        }
        String activeText = config.lyricsZymu.allCaps
                ? active.text().trim().toUpperCase(java.util.Locale.ROOT) : active.text().trim();
        if (activeText.isEmpty()) return;

        float scale = Math.max(0.5f, Math.min(2.5f, config.lyricsScale / 100.0f));
        float opacity = Math.max(0.0f, Math.min(1.0f, config.lyricsOpacity / 100.0f));
        if (opacity <= 0.01f) return;

        // Keep the overlay inside the usable viewport, including narrow mobile layouts.
        int maxWidth = Math.max(1, (int) (graphics.guiWidth() * 0.78f / scale));
        int maxLines = Math.max(1, Math.min(8, config.lyricsZymu.maxLines));
        int firstLine = Math.max(0, activeIndex - (maxLines - 1) / 2);
        int lastLine = Math.min(snapshot.lines.size(), firstLine + maxLines);
        firstLine = Math.max(0, lastLine - maxLines);
        int visibleLines = Math.max(1, lastLine - firstLine);
        int contentWidth = 1;
        for (int i = firstLine; i < lastLine; i++) {
            String value = snapshot.lines.get(i).text().trim();
            if (config.lyricsZymu.allCaps) value = value.toUpperCase(java.util.Locale.ROOT);
            contentWidth = Math.max(contentWidth, Math.min(maxWidth, font.width(value)));
        }
        int lineHeight = font.lineHeight + 5;
        int blockHeight = lineHeight * visibleLines + 18;
        int x = horizontal(position, graphics.guiWidth(), (int) (contentWidth * scale));
        int y = vertical(position, graphics.guiHeight(), (int) (blockHeight * scale));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);

        int row = 0;
        for (int index = firstLine; index < lastLine; index++) {
            NowPlaying.Line visible = snapshot.lines.get(index);
            String visibleText = visible.text().trim();
            if (config.lyricsZymu.allCaps) visibleText = visibleText.toUpperCase(java.util.Locale.ROOT);
            int lineY = row++ * lineHeight + 5;
            if (index != activeIndex) {
                drawCentered(graphics, font, fit(font, visibleText, maxWidth), contentWidth,
                        lineY, withAlpha(MUTED, (int) (opacity * 145)));
                continue;
            }
            // Source word timings can describe a line wider than the viewport. Clip the
            // complete styled line instead of letting its trailing words overlap other HUDs.
            graphics.enableScissor(0, lineY - 5, contentWidth, lineY + font.lineHeight + 7);
            renderStyle(graphics, font, style, words, activeText, active,
                    snapshot.wordPosition(activeIndex, progress), contentWidth, lineY,
                    opacity, config.lyricsGlow, config.lyricsAnimated, config.lyricsExtraEffects,
                    snapshot.beatPulse(progress));
            graphics.disableScissor();
        }

        graphics.pose().popMatrix();
    }

    private static void renderStyle(GuiGraphics g, Font font, LyricsStyleSettings.Style style,
                                    String[] words, String fallback, NowPlaying.Line line,
                                    float wordPosition, int width, int y, float opacity,
                                    int glow, boolean animated, boolean effects, float beatPulse) {
        var lyricConfig = NebulaConfig.get().lyricsZymu;
        if (lyricConfig != null) opacity *= Math.max(0.0f, Math.min(1.0f, lyricConfig.textOpacity));
        int activeWord = wordPosition < 0.0f ? -1 : Math.min(words.length - 1, (int) wordPosition);
        float fraction = activeWord < 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, wordPosition - activeWord));
        int textWidth = Math.min(width, font.width(fallback));
        int x = Math.max(0, (width - textWidth) / 2);
        int baseColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customMain : WHITE;
        int accentColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customA : VIOLET;
        int glowColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customB : 0xFF9A5CFF;
        int base = withAlpha(baseColor, (int) (opacity * 255));
        int accent = withAlpha(accentColor, (int) (opacity * 255));
        int background = withAlpha(0xFF100B20, (int) (opacity * 190));

        if (style == LyricsStyleSettings.Style.TYPEWRITER) {
            int revealWords = Math.max(0, activeWord);
            int revealChars = activeWord < 0 ? 0 : Math.round(words[activeWord].length() * fraction);
            StringBuilder typed = new StringBuilder();
            for (int i = 0; i < Math.min(words.length, revealWords); i++) typed.append(words[i]).append(' ');
            if (activeWord >= 0 && activeWord < words.length) typed.append(words[activeWord], 0, Math.min(words[activeWord].length(), revealChars));
            drawText(g, font, typed.toString(), x, y, accent, true);
            return;
        }
        if (style == LyricsStyleSettings.Style.VERTICAL) {
            String vertical = fallback.replace(" ", "");
            int step = Math.max(font.lineHeight, 8);
            int startY = y - Math.max(0, (vertical.length() - 1) * step / 2);
            for (int i = 0; i < vertical.length(); i++) {
                String glyph = vertical.substring(i, i + 1);
                drawText(g, font, glyph, Math.max(0, (width - font.width(glyph)) / 2), startY + i * step,
                        i <= activeWord ? accent : base, true);
            }
            return;
        }
        if (style == LyricsStyleSettings.Style.SPLIT) {
            String[] halves = fallback.split(" ", 2);
            String left = halves.length > 0 ? halves[0] : fallback;
            String right = halves.length > 1 ? halves[1] : "";
            drawText(g, font, left, Math.max(0, x - 12), y, accent, true);
            if (!right.isEmpty()) drawText(g, font, right,
                    Math.min(width - font.width(right), x + font.width(left) + 22), y + font.lineHeight / 2, base, true);
            return;
        }
        if (style == LyricsStyleSettings.Style.GLITCH && effects) {
            long phase = System.currentTimeMillis() / 90L;
            int offset = (int) Math.floorMod(phase, 3L) - 1;
            drawText(g, font, fallback, x - offset, y, withAlpha(0xFF5CEBFF, (int) (opacity * 105)), false);
            drawText(g, font, fallback, x + offset, y + 1, withAlpha(0xFFFF4FA3, (int) (opacity * 100)), false);
        }
        switch (style) {
            case WORLD -> {
                g.fill(x - 12, y - 5, x + textWidth + 12, y + font.lineHeight + 7, background);
                g.fill(x - 12, y - 5, x + textWidth + 12, y - 3, accent);
            }
            case WORLD_3D -> {
                for (int depth = 5; depth >= 1; depth--) {
                    drawText(g, font, fallback, x + depth, y + depth,
                            withAlpha(0xFF39205D, (int) (opacity * 190)), false);
                }
                if (effects) g.fill(x - 7, y - 4, x + textWidth + 7, y + font.lineHeight + 5,
                        withAlpha(0xFF160E2A, (int) (opacity * 155)));
            }
            case AIR, FLOATING -> {
                int floatOffset = animated ? (int) Math.round(Math.sin(System.currentTimeMillis() / 260.0) * 2.0) : 0;
                y += floatOffset;
            }
            case SKY -> {
                g.fill(x - 10, y - 5, x + textWidth + 10, y + font.lineHeight + 5,
                        withAlpha(0xFF17132D, (int) (opacity * 150)));
                g.fill(x - 10, y - 5, x + textWidth + 10, y - 3, accent);
            }
            case SCREEN -> {
                g.fill(x - 8, y - 4, x + textWidth + 8, y + font.lineHeight + 5,
                        withAlpha(0xFF080A16, (int) (opacity * 205)));
                g.renderOutline(x - 8, y - 4, textWidth + 16, font.lineHeight + 9,
                        withAlpha(0xFF8B72D8, (int) (opacity * 180)));
            }
            case WALL -> {
                for (int depth = 3; depth >= 1; depth--) {
                    drawText(g, font, fallback, x + depth, y + depth,
                            withAlpha(0xFF30244D, (int) (opacity * 175)), false);
                }
            }
            case CINEMATIC -> {
                g.fill(x - 18, y - 8, x + textWidth + 18, y + font.lineHeight + 10, withAlpha(0xFF090713, (int) (opacity * 205)));
                g.fill(x - 18, y - 8, x + textWidth + 18, y - 6, accent);
                g.fill(x - 18, y + font.lineHeight + 8, x + textWidth + 18, y + font.lineHeight + 10, withAlpha(0xFFB56CFF, (int) (opacity * 160)));
            }
            case MASK_REVEAL -> {
                g.fill(x - 8, y - 4, x + textWidth + 8, y + font.lineHeight + 5, background);
                float reveal = words.length == 0 ? 0f : Math.max(0f, Math.min(1f, wordPosition / words.length));
                g.fill(x - 8, y + font.lineHeight + 3, x - 8 + Math.round((textWidth + 16) * reveal), y + font.lineHeight + 5, accent);
            }
            case STACKED -> {
                g.fill(x - 10, y - 5, x + textWidth + 10, y + font.lineHeight + 6, background);
                g.fill(x - 10, y + font.lineHeight + 4, x + textWidth + 10, y + font.lineHeight + 6, accent);
            }
            case MINIMAL -> { }
            case COLLAGE_POP -> {
                g.fill(x - 8, y - 4, x + textWidth + 8, y + font.lineHeight + 5, background);
                g.fill(x - 5, y - 2, x + textWidth + 5, y + font.lineHeight + 3,
                        withAlpha(0xFF28143F, (int) (opacity * 170)));
            }
            case SPARKLE_DRIFT -> {
                if (effects) {
                    long tick = System.currentTimeMillis() / 180L;
                    for (int i = 0; i < 4; i++) {
                        int sx = x - 8 + Math.floorMod((int) (tick + i * 17), Math.max(1, textWidth + 16));
                        int sy = y - 4 + (i % 2) * (font.lineHeight + 3);
                        g.fill(sx, sy, sx + 2, sy + 2, accent);
                    }
                }
            }
            case STICKER_PULSE -> {
                int pulse = animated ? (int) (Math.sin(System.currentTimeMillis() / 190.0) * 2.0) : 0;
                g.fill(x - 10 - pulse, y - 5 - pulse, x + textWidth + 10 + pulse,
                        y + font.lineHeight + 6 + pulse, background);
                g.renderOutline(x - 10 - pulse, y - 5 - pulse, textWidth + 20 + pulse * 2,
                        font.lineHeight + 11 + pulse * 2, accent);
            }
            default -> {
                // Kinetic uses the source-timed word fill below.
            }
        }

        if (style == LyricsStyleSettings.Style.CINEMATIC) {
            drawTracked(g, font, fallback, x, y, accent, 1);
            return;
        }
        if (style == LyricsStyleSettings.Style.MINIMAL) {
            drawText(g, font, fallback, x, y, base, true);
            return;
        }
        boolean glowAllowed = lyricConfig == null || (lyricConfig.glow
                && lyricConfig.textStyle == Dev.lyricszymu.config.LZConfig.TextStyle.NEON);
        if (lyricConfig != null && lyricConfig.beatGlow) glowAllowed &= beatPulse > 0.12f;
        if (glowAllowed && glow > 0 && style != LyricsStyleSettings.Style.WORLD_3D && style != LyricsStyleSettings.Style.GLITCH) {
            int glowAlpha = (int) (Math.min(100, glow) * opacity * 1.2f * (lyricConfig != null && lyricConfig.beatGlow ? Math.max(0.2f, beatPulse) : 1f));
            if (glowAlpha > 0) {
                drawText(g, font, fallback, x, y + 1, withAlpha(glowColor, glowAlpha), false);
            }
        }

        if (words.length == 0) {
            drawText(g, font, fallback, x, y, base, true);
            return;
        }
        int cursor = x;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            int wordWidth = font.width(word);
            float blend = words.length <= 1 ? 0f : i / (float) (words.length - 1);
            int gradientColor = lyricConfig != null && lyricConfig.twoColor
                    ? withAlpha(lerpRgb(baseColor, accentColor, blend * lyricConfig.twoColorStrength), (int) (opacity * 220))
                    : withAlpha(WHITE, (int) (opacity * 220));
            int color = i < activeWord ? (lyricConfig != null && lyricConfig.twoColor ? gradientColor : accent) : gradientColor;
            int wordY = y + (lyricConfig != null && lyricConfig.arcLayout
                    ? Math.round((float) Math.sin(i * 0.62f) * 3.0f) : 0);
            float wordScale = lyricConfig != null && lyricConfig.varySizes && i != activeWord
                    ? 0.94f + 0.10f * (float) Math.sin(i * 1.17f + beatPulse * 2.0f) : 1.0f;
            if (wordScale != 1.0f) {
                g.pose().pushMatrix();
                g.pose().translate(cursor, wordY);
                g.pose().scale(wordScale, wordScale);
                drawText(g, font, word, 0, 0, color, true);
                g.pose().popMatrix();
            } else {
                drawText(g, font, word, cursor, wordY, color, true);
            }
            if (i == activeWord && fraction > 0.0f) {
                int reveal = Math.round(wordWidth * fraction);
                g.enableScissor(cursor, wordY, cursor + reveal, wordY + font.lineHeight);
                drawText(g, font, word, cursor, wordY, base, true);
                g.disableScissor();
            }
            cursor += wordWidth + font.width(" ");
        }
    }

    private static void drawText(GuiGraphics g, Font font, String text, int x, int y, int color, boolean shadow) {
        var config = NebulaConfig.get();
        String fontId = config.lyricsZymu == null ? "inter" : config.lyricsZymu.font;
        drawStringWithFont(g, font, text, x, y, color, shadow, NebulaFont.byId(fontId));
    }

    private static void drawStringWithFont(GuiGraphics g, Font font, String text, int x, int y,
                                           int color, boolean shadow, NebulaFont family) {
        g.drawString(font, FontManager.styled(text, family), x, y, color,
                shadow && (NebulaConfig.get().lyricsZymu == null || NebulaConfig.get().lyricsZymu.textShadow > 0));
    }

    private static void drawTracked(GuiGraphics g, Font font, String text, int x, int y, int color, int tracking) {
        int cursor = x;
        for (int i = 0; i < text.length(); i++) {
            String glyph = text.substring(i, i + 1);
            drawText(g, font, glyph, cursor, y, color, true);
            cursor += font.width(glyph) + tracking;
        }
    }

    private static String[] words(NowPlaying.Line line) {
        String[] words = line.words();
        return words.length == 0
                ? (line.text().isBlank() ? new String[0] : line.text().trim().split("\\s+"))
                : words;
    }

    private static void drawCentered(GuiGraphics g, Font font, String text, int width, int y, int color) {
        drawText(g, font, text, Math.max(0, (width - font.width(text)) / 2), y, color, true);
    }

    private static String fit(Font font, String text, int width) {
        return font.plainSubstrByWidth(text, width);
    }

    private static int horizontal(LyricsStyleSettings.Position p, int screen, int width) {
        return switch (p) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 18;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> Math.max(0, screen - width - 18);
            default -> Math.max(0, (screen - width) / 2);
        };
    }

    private static int vertical(LyricsStyleSettings.Position p, int screen, int height) {
        return switch (p) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 28;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> Math.max(0, (screen - height) / 2);
            default -> Math.max(0, screen - height - 54);
        };
    }

    private static int lerpRgb(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int r = Math.round(((from >> 16) & 255) + (((to >> 16) & 255) - ((from >> 16) & 255)) * t);
        int g = Math.round(((from >> 8) & 255) + (((to >> 8) & 255) - ((from >> 8) & 255)) * t);
        int b = Math.round((from & 255) + ((to & 255) - (from & 255)) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }
}
