package dev.nebula.client.visual.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Compact, optional synchronized-lyrics overlay rendered through Fabric's HUD registry. */
public final class LyricsHudRenderer {
    private LyricsHudRenderer() {}

    public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui
                || !NebulaFeatureRuntime.enabled("lyrics_hud")) return;

        LyricsTrack track = NebulaClient.lyricsMobileBridge().latest();
        if (track == null) return;
        LyricsLookupResult result = NebulaClient.lyricsLookup().latest();
        if (result == null || !track.identityKey().equals(result.trackKey())
                || result.document() == null || result.document().isEmpty()) return;

        LyricsDocument document = result.document();
        long position = track.positionNowMs();
        String current;
        String next = "";
        LyricLine activeLine = null;
        if (document.synchronizedLyrics()) {
            int active = document.activeIndex(position);
            if (active < 0) return;
            activeLine = document.lines().get(active);
            current = activeLine.text();
            if (active + 1 < document.lines().size()) next = document.lines().get(active + 1).text();
        } else {
            current = document.lines().get(0).text();
            if (document.lines().size() > 1) next = document.lines().get(1).text();
        }

        int screenWidth = graphics.guiWidth();
        int maxWidth = Math.max(80, screenWidth - 28);
        String title = track.title();
        String line = mc.font.plainSubstrByWidth(current, maxWidth - 24);
        String following = next.isBlank() ? "" : mc.font.plainSubstrByWidth(next, maxWidth - 24);
        int currentWidth = activeLine != null && activeLine.wordSynchronized()
                ? wordLineWidth(mc, activeLine.words()) : mc.font.width(line);
        int width = Math.min(maxWidth, Math.max(mc.font.width(title), currentWidth) + 24);
        if (!following.isBlank()) width = Math.min(maxWidth, Math.max(width, mc.font.width(following) + 24));
        int height = following.isBlank() ? 38 : 49;
        int x = (screenWidth - width) / 2;
        int y = Math.max(8, graphics.guiHeight() - 88 - height);

        NebulaConfig cfg = NebulaConfig.get();
        int accent = 0xFFB69CFF;
        int alpha = cfg.hudTransparency <= 0 ? 0xD8 : Math.max(0x50, Math.min(0xE8, 0xE8 - cfg.hudTransparency));
        graphics.fill(x, y, x + width, y + height, (alpha << 24) | 0x101329);
        graphics.fill(x, y, x + width, y + 2, accent);
        graphics.drawString(mc.font, mc.font.plainSubstrByWidth(title, width - 16),
                x + 8, y + 6, 0xFFB9B0D8, true);
        if (activeLine != null && activeLine.wordSynchronized()) {
            drawWordLine(graphics, mc, activeLine, position, x + 8, y + 18);
        } else {
            graphics.drawString(mc.font, line, x + 8, y + 18, 0xFFFFFFFF, true);
        }
        if (!following.isBlank()) {
            graphics.drawString(mc.font, following, x + 8, y + 32, 0xFF9D9AAF, true);
        }
    }

    private static int wordLineWidth(Minecraft mc, java.util.List<LyricWord> words) {
        int width = 0;
        LyricWord previous = null;
        for (LyricWord word : words) {
            if (previous != null && needsWordSpace(previous.text(), word.text())) width += mc.font.width(" ");
            width += mc.font.width(word.text());
            previous = word;
        }
        return width;
    }

    private static void drawWordLine(GuiGraphics graphics, Minecraft mc, LyricLine line,
                                     long position, int x, int y) {
        int active = line.activeWordIndex(position);
        LyricWord previous = null;
        for (int i = 0; i < line.words().size(); i++) {
            LyricWord word = line.words().get(i);
            if (previous != null && needsWordSpace(previous.text(), word.text())) x += mc.font.width(" ");
            int color = i == active ? 0xFFFFFFFF : 0xFF8E8BA4;
            graphics.drawString(mc.font, word.text(), x, y, color, true);
            x += mc.font.width(word.text());
            previous = word;
        }
    }

    private static boolean needsWordSpace(String left, String right) {
        return !containsCjk(left) && !containsCjk(right);
    }

    private static boolean containsCjk(String value) {
        return value.codePoints().anyMatch(c -> (c >= 0x4E00 && c <= 0x9FFF)
                || (c >= 0xAC00 && c <= 0xD7AF) || (c >= 0x3040 && c <= 0x30FF));
    }
}
