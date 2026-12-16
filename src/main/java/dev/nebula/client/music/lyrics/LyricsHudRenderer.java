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
    private static final KineticParticle[] KINETIC_PARTICLES = new KineticParticle[42];
    private static long kineticParticleTickMs;
    private static long kineticParticleEmitMs;
    private static int kineticParticleCursor;
    static {
        for (int i = 0; i < KINETIC_PARTICLES.length; i++) KINETIC_PARTICLES[i] = new KineticParticle();
    }
    private LyricsHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        NebulaConfig config = NebulaConfig.get();
        if (config.lyricsZymu == null || !config.lyricsZymu.enabled || !config.lyricsZymu.lyricsShown()) return;
        NowPlaying snapshot = NebulaClient.musicSnapshot();
        if (!snapshot.hasTrack() || snapshot.lines.isEmpty()) return;

        long progress = snapshot.progressNow(config.lyricsZymu.lyricOffsetMs);
        int activeIndex = snapshot.lineIndex(progress);
        if (activeIndex < 0 || activeIndex >= snapshot.lines.size()) return;

        LyricsStyleSettings.Style style =
                LyricsStyleSettings.Style.fromSourceName(config.lyricsStyle);
        // World-anchored styles are rendered by the shared world-space pass.
        if (style == LyricsStyleSettings.Style.WORLD_3D
                || style == LyricsStyleSettings.Style.SKY
                || style == LyricsStyleSettings.Style.FLOATING
                || (style == LyricsStyleSettings.Style.KINETIC
                && config.lyricsZymu.kineticDimension == Dev.lyricszymu.config.LZConfig.KineticDimension.MODE_3D)) return;
        LyricsStyleSettings.Position position =
                LyricsStyleSettings.Position.fromName(config.lyricsPosition);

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
            contentWidth = Math.max(contentWidth, Math.min(maxWidth, textWidth(font, value)));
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
            long lineAgeMs = Math.max(0L, progress - active.timeMs());
            long lineRemainingMs = Math.max(0L, snapshot.lineEnd(activeIndex) - progress);
            renderStyle(graphics, font, style, words, activeText, active,
                    snapshot.wordPosition(activeIndex, progress), contentWidth, lineY,
                    opacity, config.lyricsGlow, config.lyricsAnimated, config.lyricsExtraEffects,
                    snapshot.beatPulse(progress), lineAgeMs, lineRemainingMs);
            graphics.disableScissor();
        }

        graphics.pose().popMatrix();
    }

    private static void renderStyle(GuiGraphics g, Font font, LyricsStyleSettings.Style style,
                                    String[] words, String fallback, NowPlaying.Line line,
                                    float wordPosition, int width, int y, float opacity,
                                    int glow, boolean animated, boolean effects, float beatPulse,
                                    long lineAgeMs, long lineRemainingMs) {
        var lyricConfig = NebulaConfig.get().lyricsZymu;
        if (lyricConfig != null) opacity *= Math.max(0.0f, Math.min(1.0f, lyricConfig.textOpacity));
        long now = System.currentTimeMillis();
        float speed = Math.max(0.3f, Math.min(3.0f, lyricConfig == null ? 1.0f : lyricConfig.animSpeed));
        float enter = Math.max(0.0f, Math.min(1.0f, lineAgeMs / (360.0f / speed)));
        float leave = Math.max(0.0f, Math.min(1.0f, lineRemainingMs / (300.0f / speed)));
        if (style == LyricsStyleSettings.Style.KINETIC && lyricConfig != null) {
            if (lyricConfig.enterAnim == Dev.lyricszymu.config.LZConfig.EnterAnim.FADE) opacity *= enter;
            if (lyricConfig.exitAnim == Dev.lyricszymu.config.LZConfig.ExitAnim.FADE) opacity *= leave;
            if (lyricConfig.exitAnim == Dev.lyricszymu.config.LZConfig.ExitAnim.FLOAT_UP)
                y -= Math.round((1.0f - leave) * 8.0f);
            if (lyricConfig.exitAnim == Dev.lyricszymu.config.LZConfig.ExitAnim.DRIFT)
                y += Math.round((1.0f - leave) * 5.0f);
            if (lyricConfig.enterAnim == Dev.lyricszymu.config.LZConfig.EnterAnim.RISE)
                y += Math.round((1.0f - enter) * 10.0f);
        }
        int activeWord = wordPosition < 0.0f ? -1 : Math.min(words.length - 1, (int) wordPosition);
        float fraction = activeWord < 0 ? 0.0f : Math.max(0.0f, Math.min(1.0f, wordPosition - activeWord));
        int textWidth = Math.min(width, textWidth(font, fallback));
        int x = Math.max(0, (width - textWidth) / 2);
        Dev.lyricszymu.render.Themes.Theme palette = Dev.lyricszymu.render.Themes.byId(
                lyricConfig == null ? "lavender" : lyricConfig.theme);
        int baseColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customMain : palette.main();
        int accentColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customA : palette.a();
        int glowColor = lyricConfig != null && lyricConfig.customTheme ? lyricConfig.customB : palette.b();
        if (lyricConfig != null && lyricConfig.singleColor != 0) baseColor = lyricConfig.singleColor;
        int base = withAlpha(baseColor, (int) (opacity * 255));
        int accent = withAlpha(accentColor, (int) (opacity * 255));
        int background = withAlpha(0xFF100B20, (int) (opacity * 190));
        Dev.lyricszymu.config.LZConfig.KineticColorMode colorMode = style != LyricsStyleSettings.Style.KINETIC
                || lyricConfig == null || lyricConfig.kineticColorMode == null
                ? Dev.lyricszymu.config.LZConfig.KineticColorMode.PASTEL : lyricConfig.kineticColorMode;
        if (colorMode == Dev.lyricszymu.config.LZConfig.KineticColorMode.TERMINAL) {
            int left = Math.max(0, x - 12);
            int top = Math.max(0, y - 6);
            g.fill(left, top, Math.min(width, x + textWidth + 12), y + font.lineHeight + 7,
                    withAlpha(0xFF071711, (int) (opacity * 225)));
            g.renderOutline(left, top, Math.min(width - left, textWidth + 24), font.lineHeight + 13,
                    withAlpha(0xFF38D98B, (int) (opacity * 190)));
            drawText(g, font, "> ", Math.max(0, x - 8), y, withAlpha(0xFF43E59A, (int)(opacity*230)), false);
        }

        switch (style) {
            case WORLD_3D -> {
                // World-space pass owns this source style; the HUD returns above.
            }
            case FLOATING -> {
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
            case KINETIC -> {
                // Kinetic uses the source-timed word fill below.
            }
        }

        boolean glowAllowed = lyricConfig == null || (lyricConfig.glow
                && lyricConfig.textStyle == Dev.lyricszymu.config.LZConfig.TextStyle.NEON);
        if (style == LyricsStyleSettings.Style.KINETIC && lyricConfig != null
                && lyricConfig.enterAnim == Dev.lyricszymu.config.LZConfig.EnterAnim.NEON)
            glowAllowed = true;
        if (lyricConfig != null && lyricConfig.beatGlow) glowAllowed &= beatPulse > 0.12f;
        if (glowAllowed && glow > 0 && style != LyricsStyleSettings.Style.WORLD_3D) {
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
        int kineticCharacterOffset = 0;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            int wordWidth = textWidth(font, word);
            float blend = words.length <= 1 ? 0f : i / (float) (words.length - 1);
            int gradientColor = lyricConfig != null && lyricConfig.twoColor
                    ? lerpRgb(baseColor, accentColor, blend * lyricConfig.twoColorStrength)
                    : WHITE;
            int color = resolveKineticWordColor(colorMode, i, words.length, now, gradientColor,
                    accentColor, lyricConfig == null ? 0xFF39D98A : lyricConfig.kineticNeonColor.argb,
                    opacity);
            if (i < activeWord && colorMode == Dev.lyricszymu.config.LZConfig.KineticColorMode.PASTEL)
                color = withAlpha(lerpRgb(baseColor, accentColor, blend * Math.max(0.0f, lyricConfig == null ? 0.6f : lyricConfig.twoColorStrength)), (int)(opacity * 230));
            int wordY = y + (lyricConfig != null && lyricConfig.arcLayout
                    ? Math.round((float) Math.sin(i * 0.62f) * 3.0f) : 0);
            float wordScale = lyricConfig != null && lyricConfig.varySizes && i != activeWord
                    ? 0.94f + 0.10f * (float) Math.sin(i * 1.17f + beatPulse * 2.0f) : 1.0f;
            // The source Kinetic renderer gives each newly active word a short
            // back-eased pop instead of switching its highlight at full size.
            if (style == LyricsStyleSettings.Style.KINETIC && i == activeWord
                    && lyricConfig != null
                    && lyricConfig.enterAnim == Dev.lyricszymu.config.LZConfig.EnterAnim.WORD) {
                // Keep the source-timed scissor reveal aligned with the glyphs:
                // animate the baseline, not the glyph width or layout cursor.
                float pop = Math.max(0.0f, Math.min(1.0f, fraction * 2.8f));
                wordY -= Math.round((1.0f - pop) * 2.0f);
            }
            boolean kinetic3d = style == LyricsStyleSettings.Style.KINETIC
                    && lyricConfig != null
                    && lyricConfig.kineticDimension == Dev.lyricszymu.config.LZConfig.KineticDimension.MODE_3D;
            boolean kineticPerCharacter = style == LyricsStyleSettings.Style.KINETIC
                    && colorMode != Dev.lyricszymu.config.LZConfig.KineticColorMode.PASTEL
                    && colorMode != Dev.lyricszymu.config.LZConfig.KineticColorMode.TERMINAL;
            if (kineticPerCharacter) {
                drawKineticCharacters(g, font, word, cursor, wordY, wordScale,
                        colorMode, lyricConfig == null ? 0xFF39D98A : lyricConfig.kineticNeonColor.argb,
                        now, opacity, kineticCharacterOffset);
            } else if (wordScale != 1.0f || kinetic3d) {
                g.pose().pushMatrix();
                g.pose().translate(cursor, wordY);
                g.pose().scale(wordScale, wordScale);
                if (kinetic3d) {
                    int depthColor = withAlpha(lyricConfig.kineticNeonColor.argb,
                            (int) (opacity * 105));
                    for (int depth = 4; depth >= 1; depth--) {
                        drawText(g, font, word, depth, depth, depthColor, false);
                    }
                }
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
            cursor += wordWidth + textWidth(font, " ");
            kineticCharacterOffset += word.codePointCount(0, word.length());
        }
        if (style == LyricsStyleSettings.Style.KINETIC && effects && lyricConfig != null) {
            renderKineticParticles(g, x, y, textWidth, font.lineHeight, opacity,
                    lyricConfig.kineticColorMode, accentColor, glowColor, now);
        }
    }


    /** Source-style ambient sparkle pool for Kinetic 2D. */
    private static void renderKineticParticles(GuiGraphics g, int x, int y, int width, int lineHeight,
                                               float opacity,
                                               Dev.lyricszymu.config.LZConfig.KineticColorMode mode,
                                               int accent, int glow, long now) {
        float dt = kineticParticleTickMs == 0L ? 0.016f
                : Math.max(0.0f, Math.min(0.1f, (now - kineticParticleTickMs) / 1000.0f));
        kineticParticleTickMs = now;
        for (KineticParticle particle : KINETIC_PARTICLES) {
            if (!particle.active) continue;
            particle.age += dt;
            if (particle.age >= particle.life) { particle.active = false; continue; }
            particle.x += particle.vx * dt;
            particle.y += particle.vy * dt;
            particle.vx *= 0.985f;
            float life = particle.age / particle.life;
            int alpha = Math.max(0, Math.min(255, Math.round((float)Math.sin(life * Math.PI) * opacity * 255.0f)));
            if (alpha < 6) continue;
            int color = alpha << 24 | particle.color & 0x00FFFFFF;
            int px = x + Math.round(particle.x), py = y + Math.round(particle.y);
            if (particle.star) {
                g.fill(px - 1, py - 1, px + 2, py + 2, withAlpha(WHITE, alpha));
                g.fill(px, py - 3, px + 1, py + 4, color);
                g.fill(px - 3, py, px + 4, py + 1, color);
            } else {
                int size = particle.size > 0.9f ? 2 : 1;
                g.fill(px, py, px + size, py + size, color);
            }
        }
        if (now - kineticParticleEmitMs >= 145L) {
            kineticParticleEmitMs = now;
            long seed = now / 145L * 0x9E3779B97F4A7C15L;
            KineticParticle particle = KINETIC_PARTICLES[Math.floorMod(kineticParticleCursor++, KINETIC_PARTICLES.length)];
            particle.active = true;
            particle.x = (float)((unitNoise(seed) - 0.5) * Math.max(16, width));
            particle.y = (float)((unitNoise(seed ^ 0xD1B54A32D192ED03L) - 0.5) * (lineHeight + 12));
            particle.vx = (float)((unitNoise(seed ^ 0x94D049BB133111EBL) - 0.5) * 8.0);
            particle.vy = -(7.0f + (float)unitNoise(seed ^ 0xBF58476D1CE4E5B9L) * 11.0f);
            particle.age = 0.0f;
            particle.life = 0.9f + (float)unitNoise(seed ^ 0x632BE59BD9B4E019L) * 0.65f;
            particle.star = mode != Dev.lyricszymu.config.LZConfig.KineticColorMode.TERMINAL
                    && unitNoise(seed ^ 0x8CB92BA72F3D8DD7L) < 0.55;
            particle.size = 0.65f + (float)unitNoise(seed ^ 0xDB4F0B9175AE2165L) * 0.45f;
            particle.color = mode == Dev.lyricszymu.config.LZConfig.KineticColorMode.TERMINAL
                    ? 0xFF45D98C : (unitNoise(seed ^ 0xBBE0563303A4615FL) < 0.5 ? accent : glow);
        }
    }

    private static double unitNoise(long value) {
        value ^= value >>> 30; value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27; value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (value >>> 11) * 0x1.0p-53;
    }

    private static final class KineticParticle {
        boolean active, star;
        float x, y, vx, vy, age, life, size;
        int color;
    }

    /**
     * Kinetic's source renderer colors non-pastel words per Unicode character.
     * Keep glyph positioning in Nebula's selected font while retaining the
     * source's staggered rainbow/neon phase and subtle colored edge passes.
     */
    private static void drawKineticCharacters(GuiGraphics g, Font font, String word,
                                               int x, int y, float scale,
                                               Dev.lyricszymu.config.LZConfig.KineticColorMode mode,
                                               int neon, long nowMs, float opacity,
                                               int characterOffset) {
        double seconds = nowMs / 1000.0;
        int cursor = x;
        int character = 0;
        for (int offset = 0; offset < word.length();) {
            int codePoint = word.codePointAt(offset);
            String glyph = new String(Character.toChars(codePoint));
            int glyphWidth = textWidth(font, glyph);
            int globalIndex = characterOffset + character++;
            int color;
            if (mode == Dev.lyricszymu.config.LZConfig.KineticColorMode.RAINBOW) {
                float hue = (float) ((seconds * 0.44 - globalIndex * 0.055) % 1.0);
                if (hue < 0.0f) hue += 1.0f;
                color = withAlpha(rainbowColor(hue * 360.0f), (int) (opacity * 245));
                int edge = withAlpha(color, (int) (opacity * 78));
                drawText(g, font, glyph, cursor + 1, y + 1, edge, false);
            } else {
                double phase = (seconds + (globalIndex % 3) * 0.035) % 2.4;
                float pulse;
                if (mode == Dev.lyricszymu.config.LZConfig.KineticColorMode.NEON_BLINK) {
                    pulse = phase < 2.02 ? 0.97f + 0.03f * (float) Math.sin(seconds * 46.0 + globalIndex * 0.4)
                            : phase < 2.08 ? 0.24f : phase < 2.14 ? 1.0f
                            : phase < 2.2 ? 0.34f : 1.0f;
                } else {
                    pulse = 0.56f + 0.44f * (float) Math.sin(seconds * 3.0 - globalIndex * 0.14);
                }
                color = withAlpha(lerpRgb(neon, WHITE,
                        mode == Dev.lyricszymu.config.LZConfig.KineticColorMode.NEON_BLINK
                                ? 0.42f * pulse : 0.38f * pulse),
                        Math.max(6, (int) (opacity * (mode == Dev.lyricszymu.config.LZConfig.KineticColorMode.NEON_BLINK
                                ? 255.0f * pulse : 255.0f * (0.58f + 0.42f * pulse)))));
                int edgeAlpha = (int) (opacity * pulse * 96.0f);
                if (edgeAlpha >= 10) {
                    int edge = withAlpha(neon, edgeAlpha);
                    drawText(g, font, glyph, cursor - 1, y - 1, edge, false);
                    drawText(g, font, glyph, cursor + 1, y + 1, edge, false);
                }
            }
            g.pose().pushMatrix();
            g.pose().translate(cursor, y);
            g.pose().scale(scale, scale);
            drawText(g, font, glyph, 0, 0, color, true);
            g.pose().popMatrix();
            cursor += Math.max(1, Math.round(glyphWidth * scale));
            offset += Character.charCount(codePoint);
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
            cursor += textWidth(font, glyph) + tracking;
        }
    }

    private static String[] words(NowPlaying.Line line) {
        String[] words = line.words();
        return words.length == 0
                ? (line.text().isBlank() ? new String[0] : line.text().trim().split("\\s+"))
                : words;
    }

    private static void drawCentered(GuiGraphics g, Font font, String text, int width, int y, int color) {
        drawText(g, font, text, Math.max(0, (width - textWidth(font, text)) / 2), y, color, true);
    }

    private static NebulaFont lyricsFont() {
        var config = NebulaConfig.get();
        return NebulaFont.byId(config.lyricsZymu == null ? "inter" : config.lyricsZymu.font);
    }

    private static int textWidth(Font font, String text) {
        return font.width(FontManager.styled(text, lyricsFont()));
    }

    private static String fit(Font font, String text, int width) {
        if (textWidth(font, text) <= width) return text;
        int end = 0;
        while (end < text.length()) {
            int next = text.offsetByCodePoints(end, 1);
            if (textWidth(font, text.substring(0, next)) > width) break;
            end = next;
        }
        return end == 0 ? "" : text.substring(0, end);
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

    private static int resolveKineticWordColor(Dev.lyricszymu.config.LZConfig.KineticColorMode mode,
                                                  int index, int count, long now, int pastel,
                                                  int accent, int neon, float opacity) {
        float alpha = Math.max(0.0f, Math.min(1.0f, opacity));
        return switch (mode) {
            case RAINBOW -> withAlpha(rainbowColor((now / 28.0f + index * 34.0f) % 360.0f), (int)(alpha * 245));
            case NEON_BLINK -> {
                long phase = (now / 100L + index * 3L) % 24L;
                float blink = phase == 20L ? 0.22f : phase == 21L ? 0.45f : 1.0f;
                yield withAlpha(lerpRgb(neon, WHITE, 0.28f * blink), (int)(alpha * (100 + 145 * blink)));
            }
            case NEON_PULSE -> {
                float pulse = 0.58f + 0.42f * (float)Math.sin(now / 170.0 + index * 0.42);
                yield withAlpha(lerpRgb(neon, WHITE, 0.34f * pulse), (int)(alpha * (120 + 135 * pulse)));
            }
            case TERMINAL -> withAlpha(index == count - 1 ? 0xFFB5FFD8 : 0xFF45D98C, (int)(alpha * 240));
            case PASTEL -> withAlpha(pastel, (int)(alpha * 230));
        };
    }

    private static int rainbowColor(float hueDegrees) {
        float hue = (hueDegrees % 360.0f) / 60.0f;
        int sector = (int)Math.floor(hue);
        float fraction = hue - sector;
        float q = 1.0f - fraction;
        float t = fraction;
        float r, g, b;
        switch (sector) {
            case 0 -> { r = 1.0f; g = t; b = 0.0f; }
            case 1 -> { r = q; g = 1.0f; b = 0.0f; }
            case 2 -> { r = 0.0f; g = 1.0f; b = t; }
            case 3 -> { r = 0.0f; g = q; b = 1.0f; }
            case 4 -> { r = t; g = 0.0f; b = 1.0f; }
            default -> { r = 1.0f; g = 0.0f; b = q; }
        }
        return 0xFF000000 | (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }
}
