package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.MusicArtworkTextureCache;
import dev.nebula.client.music.model.NowPlaying;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Compact Dynamic-Island-style now-playing HUD, rendered from Nebula's shared music snapshot. */
public final class DynamicMusicHudRenderer {
    private static final int PANEL = 0xE9100D1B;
    private static final int ACCENT = 0xFFB78BFF;
    private static final int TEXT = 0xFFF5F0FF;
    private static final int MUTED = 0xFFB7ADC8;

    private DynamicMusicHudRenderer() {}

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui
                || !NebulaFeatureRuntime.enabled("dynamic_music_hud")) return;

        NowPlaying track = NebulaClient.musicSnapshot();
        if (track == null || !track.hasTrack()) return;

        int screenWidth = g.guiWidth();
        int width = Math.min(286, Math.max(190, screenWidth - 20));
        int height = 58;
        int x = (screenWidth - width) / 2;
        // A subtle breathing edge keeps the island alive without distracting gameplay.
        int pulse = track.playing ? (int) (Math.sin(System.currentTimeMillis() / 420.0) * 18.0) : 0;
        int y = 8;

        g.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0x885D3D8D + (pulse << 24));
        g.fill(x, y, x + width, y + height, PANEL);
        g.fill(x + 1, y + 1, x + width - 1, y + 2, ACCENT);

        int cover = 42;
        int coverX = x + 8;
        int coverY = y + 8;
        MusicArtworkTextureCache.render(g, NebulaClient.musicArtwork(), coverX, coverY, cover, cover);

        int textX = coverX + cover + 9;
        int textWidth = width - (textX - x) - 9;
        String title = fit(mc, track.title.isBlank() ? "Unknown track" : track.title, textWidth);
        String artist = fit(mc, track.artist.isBlank() ? track.sourceApp : track.artist, textWidth);
        g.drawString(mc.font, title, textX, y + 9, TEXT, true);
        g.drawString(mc.font, artist, textX, y + 21, MUTED, false);

        long progress = track.progressNow(0);
        String elapsed = clock(progress);
        String total = track.durationMs > 0L ? clock(track.durationMs) : "--:--";
        g.drawString(mc.font, elapsed, textX, y + 36, ACCENT, true);
        String duration = total;
        g.drawString(mc.font, duration, x + width - 8 - mc.font.width(duration), y + 36, MUTED, false);

        int barX = textX;
        int barY = y + 51;
        int barW = Math.max(20, textWidth);
        g.fill(barX, barY, barX + barW, barY + 2, 0xFF393047);
        if (track.durationMs > 0L) {
            int filled = (int) (barW * Math.min(1.0, Math.max(0.0, progress / (double) track.durationMs)));
            if (filled > 0) g.fill(barX, barY, barX + filled, barY + 2, ACCENT);
        }
        g.drawString(mc.font, track.playing ? "▶" : "Ⅱ", x + width - 17, y + 4, ACCENT, false);
    }

    private static String fit(Minecraft mc, String value, int width) {
        return mc.font.plainSubstrByWidth(value == null ? "" : value, Math.max(1, width));
    }

    private static String clock(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }
}
