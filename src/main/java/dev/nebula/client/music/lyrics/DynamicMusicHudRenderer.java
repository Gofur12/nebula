package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.music.MusicArtworkTextureCache;
import dev.nebula.client.music.model.NowPlaying;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.render.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Compact Dynamic-Island HUD sharing Nebula's global Liquid Glass settings and theme. */
public final class DynamicMusicHudRenderer {
    private static final int TEXT = 0xFFF5F0FF;
    private static final int MUTED = 0xFFB7ADC8;

    private DynamicMusicHudRenderer() {}

    public static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui
                || !NebulaFeatureRuntime.enabled("dynamic_music_hud")) return;

        NowPlaying track = NebulaClient.musicSnapshot();
        if (track == null || !track.hasTrack()) return;

        NebulaConfig cfg = NebulaConfig.get();
        Theme theme = ThemeManager.current();
        int sw = g.guiWidth();
        int width = Math.max(1, Math.min(286, sw - 16));
        int height = 62;
        int x = (sw - width) / 2;
        int y = 8;
        int radius = 18;
        float strength = cfg.glassStrength / 100f;
        float transparency = cfg.transparency / 100f;
        float pulse = track.playing ? (float) ((Math.sin(System.currentTimeMillis() / 420.0) + 1.0) * 0.5) : 0.25f;
        int accent = 0xFF000000 | theme.accent();
        int accent2 = 0xFF000000 | theme.accent2();

        if (cfg.glowEnabled && cfg.quality > 0) {
            Draw.glow(g, x, y, width, height, radius, theme.accent(),
                    (cfg.glow / 100f) * (0.16f + 0.18f * pulse));
        }

        if (cfg.liquidGlass) {
            float alpha = 0.94f - 0.48f * transparency;
            Draw.roundGradient(g, x, y, width, height, radius,
                    Draw.argb(theme.bgTop(), alpha), Draw.argb(theme.bgBottom(), alpha));
            int frostLayers = cfg.quality == 0 ? 0 : cfg.quality == 1 ? 1 : 1 + cfg.blur / 35;
            for (int i = 0; i < frostLayers; i++) {
                int inset = i + 1;
                Draw.round(g, x + inset, y + inset, width - inset * 2, height - inset * 2,
                        Math.max(2, radius - inset), Draw.argb(0xFFFFFF, 0.012f + cfg.blur / 100f * 0.025f));
            }
            Draw.roundGradient(g, x + 1, y + 1, width - 2, 22, radius - 1,
                    Draw.argb(0xFFFFFF, 0.055f + 0.10f * strength), Draw.argb(0xFFFFFF, 0f));
            Draw.outline(g, x, y, width, height, radius,
                    Draw.argb(theme.accent(), 0.22f + 0.42f * strength));
            if (cfg.glossyEnabled && cfg.quality > 0) {
                int sheenW = Math.max(24, width / 3);
                int sheenX = x + 3 + Math.round((width - sheenW - 6) * pulse);
                Draw.roundGradient(g, sheenX, y + 2, sheenW, 2, 1,
                        Draw.argb(0xFFFFFF, 0.18f * strength), Draw.argb(theme.accent2(), 0.025f));
            }
        } else {
            Draw.roundGradient(g, x, y, width, height, radius,
                    0xF5100D1B, 0xF00B0914);
            Draw.outline(g, x, y, width, height, radius, Draw.argb(theme.accent(), 0.55f));
        }

        int cover = Math.min(44, Math.max(20, width / 4));
        int coverX = x + 9;
        int coverY = y + 9;
        Draw.round(g, coverX - 1, coverY - 1, cover + 2, cover + 2, 9, Draw.argb(0xFFFFFF, 0.16f));
        MusicArtworkTextureCache.render(g, NebulaClient.musicArtwork(), coverX, coverY, cover, cover);

        int textX = coverX + cover + 10;
        int textWidth = Math.max(1, width - (textX - x) - 12);
        String title = fit(mc, track.title.isBlank() ? "Unknown track" : track.title, textWidth);
        String artist = fit(mc, track.artist.isBlank() ? track.sourceApp : track.artist, textWidth);
        g.drawString(mc.font, title, textX, y + 10, TEXT, true);
        g.drawString(mc.font, artist, textX, y + 23, MUTED, false);

        long progress = track.progressNow(0);
        String elapsed = clock(progress);
        String total = track.durationMs > 0L ? clock(track.durationMs) : "--:--";
        g.drawString(mc.font, elapsed, textX, y + 39, accent, true);
        g.drawString(mc.font, total, x + width - 10 - mc.font.width(total), y + 39, MUTED, false);

        int barX = textX;
        int barY = y + 54;
        int barW = Math.max(1, textWidth);
        Draw.round(g, barX, barY, barW, 2, 1, Draw.argb(0xFFFFFF, cfg.liquidGlass ? 0.15f : 0.20f));
        if (track.durationMs > 0L) {
            int filled = (int) (barW * Math.min(1.0, Math.max(0.0, progress / (double) track.durationMs)));
            if (filled > 0) Draw.roundGradient(g, barX, barY, filled, 2, 1, accent, accent2);
        }
        g.drawString(mc.font, track.playing ? "Ⅱ" : "▶", x + width - 19, y + 3, accent, false);
    }

    private static String fit(Minecraft mc, String value, int width) {
        return mc.font.plainSubstrByWidth(value == null ? "" : value, Math.max(1, width));
    }

    private static String clock(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }
}
