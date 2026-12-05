package dev.nebula.client.visual.lyrics;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Camera-relative lyrics presentation with a timestamp-driven cue timeline. */
public final class LyricsHudRenderer {
    private static final LyricsTimeline TIMELINE = new LyricsTimeline();
    private static String previewCurrent = "The stars are waking in the quiet night";
    private static String previewNext = "A thousand lights are guiding me home";

    private LyricsHudRenderer() {}

    /** Provider adapters publish timestamped lyric cues here (timestamps are song-relative milliseconds). */
    public static void setTimeline(List<LyricsTimeline.Cue> cues, long positionMillis, boolean playing) {
        TIMELINE.setTimeline(cues, positionMillis, playing);
    }

    /** Update the playback clock from the active music provider. */
    public static void updatePlaybackPosition(long positionMillis, boolean playing) {
        TIMELINE.updatePlaybackPosition(positionMillis, playing);
    }

    /** Simple preview hook retained for UI testing before a provider is connected. */
    public static void setLines(String current, String next) {
        previewCurrent = current == null ? "" : current;
        previewNext = next == null ? "" : next;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.lyricsEnabled || !"camera".equals(cfg.lyricsPlacement)
                || mc.player == null || mc.options.hideGui || mc.screen != null || cfg.lyricsOpacity <= 0) return;

        LyricsTimeline.Lines timed = TIMELINE.currentLines();
        String current = timed == null ? previewCurrent : timed.current();
        String next = timed == null ? previewNext : timed.next();
        if (current == null || current.isBlank()) return;

        int width = graphics.guiWidth();
        int centerX = width / 2;
        int centerY = graphics.guiHeight() / 2 + cfg.lyricsYOffset;
        float scale = cfg.lyricsScale / 100.0F;
        int alpha = Math.max(0, Math.min(255, cfg.lyricsOpacity * 255 / 100));
        int mainColor = (alpha << 24) | 0x00F4EEFF;
        int secondaryColor = ((alpha * 62 / 100) << 24) | 0x00B8A9D8;
        int lineGap = Math.max(8, 16 * cfg.lyricsLineSpacing / 100);
        int panelWidth = Math.min(width - 24, Math.max(mc.font.width(current) + 24, 220));
        boolean minimal = "minimal".equals(cfg.lyricsStyle);
        int panelHeight = minimal ? 28 : lineGap * 2 + 12;
        int panelAlpha = alpha * ("neon".equals(cfg.lyricsStyle) ? 42 : 28) / 100;

        graphics.pose().pushPose();
        graphics.pose().translate(centerX, centerY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.fill(-panelWidth / 2, -panelHeight / 2, panelWidth / 2, panelHeight / 2,
                (panelAlpha << 24) | 0x00130D24);
        if (minimal) {
            graphics.drawCenteredString(mc.font, Component.literal(current), 0, -mc.font.lineHeight / 2, mainColor);
        } else {
            graphics.drawCenteredString(mc.font, Component.literal(current), 0, -lineGap, mainColor);
            if (next != null && !next.isBlank()) {
                graphics.drawCenteredString(mc.font, Component.literal(next), 0, 2, secondaryColor);
            }
            if ("karaoke".equals(cfg.lyricsStyle) || "neon".equals(cfg.lyricsStyle)) {
                int lineColor = (alpha << 24) | ("neon".equals(cfg.lyricsStyle) ? 0x006E5BFF : 0x00A855F7);
                graphics.fill(-panelWidth / 2 + 8, lineGap + 3, panelWidth / 2 - 8, lineGap + 4, lineColor);
            }
        }
        graphics.pose().popPose();
    }
}
