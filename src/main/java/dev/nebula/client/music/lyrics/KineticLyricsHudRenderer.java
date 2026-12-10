package dev.nebula.client.music.lyrics;

import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import dev.nebula.client.music.MusicHubController;
import dev.nebula.client.music.MusicPlaybackClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import java.util.List;

/** Native HUD adapter for the LyricsZymu KineticLyrics layout model. */
public final class KineticLyricsHudRenderer {
    private KineticLyricsHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        MusicHubController hub = MusicHubController.get();
        render(graphics, hub.lyricsTimeline());
    }

    /** Render against the timeline selected by the shared style dispatcher. */
    public static void render(GuiGraphics graphics, LyricsTimeline timeline) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.player == null || minecraft.level == null
                || minecraft.options.hideGui || graphics == null) return;
        MusicHubController hub = MusicHubController.get();
        MusicPlaybackClock.Snapshot playback = hub.playbackClock().snapshot();
        if (!playback.hasTrack()) return;
        LyricsStyleSettings settings = hub.lyricsStyle();
        if (settings == null || settings.style() != LyricsStyleSettings.Style.KINETIC) return;
        KineticLyricsLayout.Frame frame = KineticLyricsLayout.sample(timeline, settings);
        if (frame.isEmpty()) return;

        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();
        float scale = settings.scale();
        float lineHeight = settings.textSize() * scale * 1.32f;
        float totalHeight = Math.max(lineHeight, frame.lines().size() * lineHeight);
        float baseY = switch (settings.position()) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> 18f;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> (guiHeight - totalHeight) * 0.5f;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> guiHeight - totalHeight - 34f;
        };

        graphics.pose().pushMatrix();
        try {
            graphics.pose().scale(scale, scale);
            float inverseScale = 1f / scale;
            float scaledWidth = guiWidth * inverseScale;
            float scaledBaseY = baseY * inverseScale;
            for (KineticLyricsLayout.LineFrame line : frame.lines()) {
                if (line.line().text().isBlank()) continue;
                float y = scaledBaseY + line.yOffset() * inverseScale;
                var styledLine = FontManager.styled(line.line().text(), NebulaFont.byId(settings.font()));
                float width = minecraft.font.width(styledLine);
                float x = switch (settings.position()) {
                    case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> 14f * inverseScale;
                    case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> scaledWidth - width - 14f * inverseScale;
                    default -> (scaledWidth - width) * 0.5f;
                };
                int color = line.active() ? settings.activeColor() : settings.inactiveColor();
                drawWords(graphics, minecraft, line.words(), x, y, color,
                        settings.opacity() * line.opacity(),
                        line.active() && settings.glow() > 0f, settings.accentColor(), settings.font());
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    private static void drawWords(GuiGraphics graphics, Minecraft minecraft,
                                  List<KineticLyricsLayout.WordFrame> words,
                                  float x, float y, int color, float opacity,
                                  boolean glow, int accentColor, String fontId) {
        if (words == null || words.isEmpty()) return;
        float cursor = x;
        for (KineticLyricsLayout.WordFrame word : words) {
            float reveal = word.revealProgress();
            if (reveal <= 0.01f) continue;
            String value = word.text();
            var styled = FontManager.styled(value, NebulaFont.byId(fontId));
            int wordWidth = minecraft.font.width(FontManager.styled(value + " ", NebulaFont.byId(fontId)));
            if (glow) {
                graphics.drawString(minecraft.font, styled, Math.round(cursor), Math.round(y),
                        withAlpha(accentColor, opacity * reveal * 0.28f), false);
            }
            graphics.drawString(minecraft.font, styled, Math.round(cursor), Math.round(y),
                    withAlpha(color, opacity * reveal), true);
            cursor += wordWidth;
        }
    }

    private static int withAlpha(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF)
                * Math.max(0f, Math.min(1f, opacity)))));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
