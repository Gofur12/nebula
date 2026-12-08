package dev.nebula.client.visual.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Lyrics HUD renderer with the nine style identities used by LyricsZymu. */
public final class LyricsHudRenderer {
    private LyricsHudRenderer() {}

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui
                || !NebulaFeatureRuntime.enabled("lyrics_hud")) return;
        if ("WORLD_3D".equalsIgnoreCase(NebulaConfig.get().lyricsStyle)) return;

        LyricsTrack track = currentLyricsTrack();
        if (track == null) return;
        NebulaClient.lyricsLookup().request(track);
        LyricsLookupResult result = NebulaClient.lyricsLookup().latest();
        if (result == null || !track.identityKey().equals(result.trackKey())
                || result.document() == null || result.document().isEmpty()) return;

        LyricsDocument document = result.document();
        NebulaConfig cfg = NebulaConfig.get();
        int songOffset = cfg.lyricsSongOffsets == null ? 0 : cfg.lyricsSongOffsets.getOrDefault(track.identityKey(), 0);
        long position = Math.max(0L, track.positionNowMs() + songOffset);
        int activeIndex;
        if (document.synchronizedLyrics()) {
            activeIndex = document.activeIndex(position);
        } else {
            long duration = track.durationMs() > 0L ? track.durationMs()
                    : Math.max(1L, document.lines().size()) * 4_000L;
            long lineDuration = Math.max(1L, duration / Math.max(1, document.lines().size()));
            activeIndex = (int) Math.min(document.lines().size() - 1, position / lineDuration);
        }
        if (activeIndex < 0 || activeIndex >= document.lines().size()) return;
        LyricLine activeLine = document.synchronizedLyrics() ? document.lines().get(activeIndex) : null;
        String current = LyricsText.display(document.lines().get(activeIndex).text());
        String next = activeIndex + 1 < document.lines().size()
                ? LyricsText.display(document.lines().get(activeIndex + 1).text()) : "";

        String style = normalizeStyle(cfg.lyricsStyle);
        int lyricAlpha = Math.round(255.0f * (cfg.lyricsOpacity / 100.0f));
        int accent = withAlpha(0xFF000000 | (cfg.lyricsAccentColor & 0xFFFFFF), lyricAlpha);
        float scale = Math.max(0.6f, Math.min(1.6f, cfg.lyricsTextScale / 100.0f));
        int screenWidth = graphics.guiWidth();
        int maxWidth = Math.max(80, screenWidth - 28);
        String title = mc.font.plainSubstrByWidth(track.title(), maxWidth - 20);
        String line = current;
        String following = next;
        int lyricSpaceWidth = activeLine != null && activeLine.wordSynchronized()
                ? LyricsText.width(mc, " ") : 0;
        int lineWidth = activeLine != null && activeLine.wordSynchronized()
                ? wordLineWidth(mc, activeLine.words(), lyricSpaceWidth) : LyricsText.width(mc, line);
        int width = Math.min(maxWidth, Math.max(LyricsText.width(mc, title), (int)(lineWidth * scale)) + 24);
        if (!following.isBlank()) width = Math.min(maxWidth, Math.max(width, (int)(LyricsText.width(mc, following) * scale) + 24));
        int height = following.isBlank() ? 38 : 50;
        boolean kineticStyle = "KINETIC".equals(style);
        boolean sparkleStyle = "SPARKLE_DRIFT".equals(style);
        long animationTimeMs = kineticStyle || sparkleStyle ? System.currentTimeMillis() : 0L;
        float beatPulse = cfg.lyricsBeatPulse ? document.beatPulse(position) : 0.0f;
        float pulse = kineticStyle && cfg.lyricsStyleAnimation
                ? Math.max((float)(0.5 + 0.5 * Math.sin(animationTimeMs / 260.0)), beatPulse * 0.9f)
                : 0.5f + beatPulse * 0.35f;
        int x = (screenWidth - width) / 2;
        int y = Math.max(8, graphics.guiHeight() - 88 - height);
        int alpha = cfg.hudTransparency <= 0 ? 0xD8 : Math.max(0x50, Math.min(0xE8, 0xE8 - cfg.hudTransparency));

        switch (style) {
            case "FLOATING" -> {
                y -= 12;
                graphics.fill(x + 3, y + 3, x + width + 3, y + height + 3, 0x55000000);
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x17142B);
                graphics.fill(x, y, x + 3, y + height, accent);
            }
            case "SCREEN" -> {
                y = Math.max(10, graphics.guiHeight() / 2 - height / 2);
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x080812);
                graphics.fill(x, y + height - 2, x + width, y + height, accent);
            }
            case "WALL" -> {
                x = 12;
                y = graphics.guiHeight() / 2 - height / 2;
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x11111D);
                graphics.fill(x, y, x + width, y + 2, accent);
            }
            case "WORLD_3D" -> {
                // HUD-safe fallback; the dedicated world-space renderer is a separate porting stage.
                y = Math.max(8, graphics.guiHeight() / 2 + 34);
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x101329);
                graphics.fill(x, y, x + width, y + 2, accent);
            }
            case "KINETIC" -> {
                int offset = (int)(Math.sin(animationTimeMs / 145.0) * 3.0);
                y += offset;
                graphics.fill(x - 5, y - 3, x + width + 5, y + height + 3, (alpha << 24) | 0x171025);
                graphics.fill(x, y, x + Math.max(5, (int)(width * pulse)), y + 2, accent);
            }
            case "COLLAGE_POP" -> {
                y -= 7;
                graphics.fill(x - 4, y - 3, x + width + 4, y + height + 3, 0xD8F6E8FF);
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x25152E);
                graphics.fill(x + 4, y + 4, x + 7, y + height - 4, accent);
            }
            case "STICKER_PULSE" -> {
                graphics.fill(x - 4, y - 4, x + width + 4, y + height + 4, 0xEFFFFFFF);
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x24182E);
                graphics.fill(x + width - 5, y + 5, x + width - 2, y + 8, accent);
            }
            case "SPARKLE_DRIFT" -> {
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x11132A);
                int sx = x + 6 + (int)((animationTimeMs / 37L) % Math.max(1, width - 12));
                graphics.fill(sx, y + 3, sx + 2, y + 5, 0xFFFFFFFF);
                graphics.fill(x, y + height - 2, x + width, y + height, accent);
            }
            default -> {
                graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x101329);
                graphics.fill(x, y, x + width, y + 2, accent);
            }
        }

        int titleColor = withAlpha(style.equals("COLLAGE_POP") ? 0xFFFFE8F7 : 0xFFB9B0D8, lyricAlpha);
        // Scale the glyphs around the lyric panel origin; the panel geometry remains stable.
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().scale(scale, scale);
        graphics.pose().translate((float) -x, (float) -y);
        graphics.drawString(mc.font, title, x + 8, y + 6, titleColor, true);
        if (activeLine != null && activeLine.wordSynchronized()) {
            drawWordLine(graphics, mc, activeLine, position, x + 8, y + 19, accent, lyricSpaceWidth);
        } else {
            graphics.drawString(mc.font, LyricsText.component(line), x + 8, y + 19, withAlpha(0xFFFFFFFF, lyricAlpha), true);
        }
        if (!following.isBlank()) graphics.drawString(mc.font, LyricsText.component(following), x + 8, y + 34, withAlpha(0xFF9D9AAF, lyricAlpha), true);
        graphics.pose().popMatrix();
    }

    private static LyricsTrack currentLyricsTrack() {
        // Prefer the provider that is actively playing. Keep a paused Spotify
        // track as the fallback when YouTube Music is not actively playing.
        if (SpotifyPlaybackBridge.hasCurrentTrack()
                && (SpotifyPlaybackBridge.currentPlaying() || !AndroidYoutubePlayer.playing())) {
            return new LyricsTrack(SpotifyPlaybackBridge.currentTitle(),
                    SpotifyPlaybackBridge.currentArtist(), "", "Spotify",
                    SpotifyPlaybackBridge.currentDurationMs(),
                    SpotifyPlaybackBridge.currentProgressMs(), System.nanoTime(),
                    SpotifyPlaybackBridge.currentPlaying());
        }
        String youtubeTitle = AndroidYoutubePlayer.title();
        if (!youtubeTitle.isBlank()) {
            return new LyricsTrack(youtubeTitle, AndroidYoutubePlayer.artist(), "",
                    "YouTube Music", AndroidYoutubePlayer.durationMs(),
                    AndroidYoutubePlayer.positionMs(), System.nanoTime(),
                    AndroidYoutubePlayer.playing());
        }
        return NebulaClient.lyricsMobileBridge().latest();
    }

    private static String normalizeStyle(String style) {
        if (style == null) return "SKY";
        return switch (style.toUpperCase(java.util.Locale.ROOT)) {
            case "FLOATING", "SCREEN", "WALL", "WORLD_3D", "KINETIC", "COLLAGE_POP",
                    "STICKER_PULSE", "SPARKLE_DRIFT" -> style.toUpperCase(java.util.Locale.ROOT);
            default -> "SKY";
        };
    }

    private static int wordLineWidth(Minecraft mc, java.util.List<LyricWord> words, int spaceWidth) {
        int width = 0;
        LyricWord previous = null;
        boolean previousCjk = false;
        for (LyricWord word : words) {
            boolean currentCjk = containsCjk(LyricsText.display(word.text()));
            if (previous != null && !previousCjk && !currentCjk) width += spaceWidth;
            width += LyricsText.width(mc, word.text());
            previous = word;
            previousCjk = currentCjk;
        }
        return width;
    }

    private static void drawWordLine(GuiGraphics graphics, Minecraft mc, LyricLine line,
                                     long position, int x, int y, int accent, int spaceWidth) {
        LyricWord previous = null;
        boolean previousCjk = false;
        for (int i = 0; i < line.words().size(); i++) {
            LyricWord word = line.words().get(i);
            String value = LyricsText.display(word.text());
            boolean currentCjk = containsCjk(value);
            if (previous != null && !previousCjk && !currentCjk) x += spaceWidth;
            int split = 0;
            if (position >= word.endMs()) {
                split = value.length();
            } else if (position > word.startMs() && word.endMs() > word.startMs()) {
                float progress = Math.max(0.0f, Math.min(1.0f,
                        (float) (position - word.startMs()) / (float) (word.endMs() - word.startMs())));
                int codePoints = value.codePointCount(0, value.length());
                split = value.offsetByCodePoints(0, Math.min(codePoints,
                        Math.round(codePoints * progress)));
            }
            String sung = value.substring(0, split);
            String pending = value.substring(split);
            if (!sung.isEmpty()) {
                graphics.drawString(mc.font, LyricsText.component(sung), x, y, accent, true);
                x += LyricsText.width(mc, sung);
            }
            if (!pending.isEmpty()) {
                graphics.drawString(mc.font, LyricsText.component(pending), x, y, withAlpha(0xFF8E8BA4, (NebulaConfig.get().lyricsOpacity * 255) / 100), true);
                x += LyricsText.width(mc, pending);
            }
            previous = word;
            previousCjk = currentCjk;
        }
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static boolean containsCjk(String value) {
        // Avoid creating an IntStream for every word on every HUD frame.
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            if ((codePoint >= 0x4E00 && codePoint <= 0x9FFF)
                    || (codePoint >= 0x3400 && codePoint <= 0x4DBF)
                    || (codePoint >= 0x20000 && codePoint <= 0x2FA1F)
                    || (codePoint >= 0xAC00 && codePoint <= 0xD7AF)
                    || (codePoint >= 0x3040 && codePoint <= 0x30FF)) {
                return true;
            }
            offset += Character.charCount(codePoint);
        }
        return false;
    }
}
