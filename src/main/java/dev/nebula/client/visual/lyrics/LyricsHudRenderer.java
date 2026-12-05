package dev.nebula.client.visual.lyrics;

import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Camera-relative lyrics presentation; provider adapters supply timestamped lines later. */
public final class LyricsHudRenderer {
    private static String currentLine = "The stars are waking in the quiet night";
    private static String nextLine = "A thousand lights are guiding me home";

    private LyricsHudRenderer() {}

    public static void setLines(String current, String next) {
        currentLine = current == null ? "" : current;
        nextLine = next == null ? "" : next;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        NebulaConfig cfg = NebulaConfig.get();
        if (!cfg.lyricsEnabled || !"camera".equals(cfg.lyricsPlacement)
                || mc.player == null || mc.options.hideGui || mc.screen != null || cfg.lyricsOpacity <= 0) return;

        int width = graphics.guiWidth();
        int centerX = width / 2;
        int centerY = graphics.guiHeight() / 2 + cfg.lyricsYOffset;
        float scale = cfg.lyricsScale / 100.0F;
        int alpha = Math.max(0, Math.min(255, cfg.lyricsOpacity * 255 / 100));
        int mainColor = (alpha << 24) | 0x00F4EEFF;
        int secondaryColor = ((alpha * 62 / 100) << 24) | 0x00B8A9D8;
        String current = currentLine.isBlank() ? " " : currentLine;
        String next = nextLine.isBlank() ? " " : nextLine;
        int panelWidth = Math.min(width - 24, Math.max(mc.font.width(current) + 24, 220));
        boolean minimal = "minimal".equals(cfg.lyricsStyle);
        int panelHeight = minimal ? 28 : 44;
        int panelAlpha = alpha * ("neon".equals(cfg.lyricsStyle) ? 42 : 28) / 100;

        graphics.pose().pushPose();
        graphics.pose().translate(centerX, centerY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.fill(-panelWidth / 2, -panelHeight / 2, panelWidth / 2, panelHeight / 2,
                (panelAlpha << 24) | 0x00130D24);
        if (minimal) {
            graphics.drawCenteredString(mc.font, Component.literal(current), 0, -mc.font.lineHeight / 2, mainColor);
        } else {
            graphics.drawCenteredString(mc.font, Component.literal(current), 0, -13, mainColor);
            graphics.drawCenteredString(mc.font, Component.literal(next), 0, 3, secondaryColor);
            if ("karaoke".equals(cfg.lyricsStyle) || "neon".equals(cfg.lyricsStyle)) {
                int lineColor = (alpha << 24) | ("neon".equals(cfg.lyricsStyle) ? 0x006E5BFF : 0x00A855F7);
                graphics.fill(-panelWidth / 2 + 8, 18, panelWidth / 2 - 8, 19, lineColor);
            }
        }
        graphics.pose().popPose();
    }
}
