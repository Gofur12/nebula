package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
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
        LyricsStyleSettings.Position position;
        try {
            position = LyricsStyleSettings.Position.valueOf(config.lyricsPosition);
        } catch (IllegalArgumentException | NullPointerException ignored) {
            position = LyricsStyleSettings.Position.BOTTOM_CENTER;
        }

        Font font = mc.font;
        NowPlaying.Line active = snapshot.lines.get(activeIndex);
        String[] words = words(active);
        String activeText = active.text().trim();
        if (activeText.isEmpty()) return;

        float scale = Math.max(0.5f, Math.min(2.5f, config.lyricsScale / 100.0f));
        float opacity = Math.max(0.0f, Math.min(1.0f, config.lyricsOpacity / 100.0f));
        if (opacity <= 0.01f) return;

        // Keep the overlay inside the usable viewport, including narrow mobile layouts.
        int maxWidth = Math.max(1, (int) (graphics.guiWidth() * 0.78f / scale));
        String previous = activeIndex > 0 ? snapshot.lines.get(activeIndex - 1).text().trim() : "";
        String next = activeIndex + 1 < snapshot.lines.size()
                ? snapshot.lines.get(activeIndex + 1).text().trim() : "";

        int contentWidth = Math.max(1, Math.min(maxWidth, Math.max(font.width(activeText),
                Math.max(font.width(previous), font.width(next)))));
        int lineHeight = font.lineHeight + 5;
        int blockHeight = lineHeight * ((previous.isEmpty() ? 0 : 1) + 1 + (next.isEmpty() ? 0 : 1)) + 18;
        int x = horizontal(position, graphics.guiWidth(), (int) (contentWidth * scale));
        int y = vertical(position, graphics.guiHeight(), (int) (blockHeight * scale));
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);

        int row = 0;
        if (!previous.isEmpty()) {
            drawCentered(graphics, font, fit(font, previous, maxWidth), contentWidth,
                    row++ * lineHeight + 5, withAlpha(MUTED, (int) (opacity * 145)));
        }

        int activeY = row * lineHeight + 5;
        // Source word timings can describe a line wider than the viewport. Clip the
        // complete styled line instead of letting its trailing words overlap other HUDs.
        graphics.enableScissor(0, activeY - 5, contentWidth, activeY + font.lineHeight + 7);
        renderStyle(graphics, font, style, words, activeText, active,
                snapshot.wordPosition(activeIndex, progress), contentWidth, activeY,
                opacity, config.lyricsGlow, config.lyricsAnimated, config.lyricsExtraEffects);
        graphics.disableScissor();
        row++;

        if (!next.isEmpty()) {
            drawCentered(graphics, font, fit(font, next, maxWidth), contentWidth,
                    row * lineHeight + 5, withAlpha(MUTED, (int) (opacity * 145)));
        }

        graphics.pose().popMatrix();
    }

    private static void renderStyle(GuiGraphics g, Font font, LyricsStyleSettings.Style style,
                                    String[] words, String fallback, NowPlaying.Line line,
                                    float wordPosition, int width, int y, float opacity,
                                    int glow, boolean animated, boolean effects) {
        int activeWord = wordPosition < 0.0f ? -1 : Math.min(words.length - 1, (int) wordPosition);
        float fraction = activeWord < 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, wordPosition - activeWord));
        int textWidth = Math.min(width, font.width(fallback));
        int x = Math.max(0, (width - textWidth) / 2);
        int base = withAlpha(WHITE, (int) (opacity * 255));
        int accent = withAlpha(VIOLET, (int) (opacity * 255));
        int background = withAlpha(0xFF100B20, (int) (opacity * 190));

        switch (style) {
            case WORLD -> {
                g.fill(x - 12, y - 5, x + textWidth + 12, y + font.lineHeight + 7, background);
                g.fill(x - 12, y - 5, x + textWidth + 12, y - 3, accent);
            }
            case WORLD_3D -> {
                for (int depth = 5; depth >= 1; depth--) {
                    g.drawString(font, fallback, x + depth, y + depth,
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
                    g.drawString(font, fallback, x + depth, y + depth,
                            withAlpha(0xFF30244D, (int) (opacity * 175)), false);
                }
            }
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

        if (glow > 0 && style != LyricsStyleSettings.Style.WORLD_3D) {
            int glowAlpha = (int) (Math.min(100, glow) * opacity * 1.2f);
            if (glowAlpha > 0) {
                g.drawString(font, fallback, x, y + 1, withAlpha(0xFF9A5CFF, glowAlpha), false);
            }
        }

        if (words.length == 0) {
            g.drawString(font, fallback, x, y, base, true);
            return;
        }
        int cursor = x;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            int wordWidth = font.width(word);
            int color = i < activeWord ? accent : withAlpha(WHITE, (int) (opacity * 220));
            g.drawString(font, word, cursor, y, color, true);
            if (i == activeWord && fraction > 0.0f) {
                int reveal = Math.round(wordWidth * fraction);
                g.enableScissor(cursor, y, cursor + reveal, y + font.lineHeight);
                g.drawString(font, word, cursor, y, base, true);
                g.disableScissor();
            }
            cursor += wordWidth + font.width(" ");
        }
    }

    private static String[] words(NowPlaying.Line line) {
        String[] words = line.words();
        return words.length == 0
                ? (line.text().isBlank() ? new String[0] : line.text().trim().split("\\s+"))
                : words;
    }

    private static void drawCentered(GuiGraphics g, Font font, String text, int width, int y, int color) {
        g.drawString(font, text, Math.max(0, (width - font.width(text)) / 2), y, color, true);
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

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }
}
