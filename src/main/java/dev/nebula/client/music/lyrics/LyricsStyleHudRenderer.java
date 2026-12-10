package dev.nebula.client.music.lyrics;

import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import dev.nebula.client.music.MusicHubController;
import dev.nebula.client.music.MusicPlaybackClock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Native HUD adapters for the LyricsZymu 2D visual styles.
 *
 * The layout algorithms remain in their dedicated immutable models; this class only maps
 * those frames onto Minecraft GuiGraphics and never performs I/O or world mutations.
 */
public final class LyricsStyleHudRenderer {
    private LyricsStyleHudRenderer() {}

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (graphics == null || mc == null || mc.player == null || mc.level == null
                || mc.options.hideGui) return;

        MusicHubController hub = MusicHubController.get();
        MusicPlaybackClock.Snapshot playback = hub.playbackClock().snapshot();
        if (!playback.hasTrack()) return;

        LyricsStyleSettings settings = hub.lyricsStyle();
        if (settings == null) return;
        LyricsTimeline renderTimeline = settings.animated()
                ? hub.lyricsTimeline() : settledTimeline(hub.lyricsTimeline());
        switch (settings.style()) {
            case KINETIC -> KineticLyricsHudRenderer.render(graphics, renderTimeline);
            case COLLAGE_POP -> renderCollage(graphics, mc, renderTimeline, settings);
            case SPARKLE_DRIFT -> renderSparkle(graphics, mc, renderTimeline, settings);
            case STICKER_PULSE -> renderSticker(graphics, mc, renderTimeline, settings);
            // World-anchored styles are deliberately not drawn as fake HUD variants.
            case WORLD, WORLD_3D, AIR -> { }
        }
    }

    private static void renderCollage(GuiGraphics g, Minecraft mc, LyricsTimeline timeline,
                                      LyricsStyleSettings s) {
        if (!s.animated() && timeline.active() == null) return;
        CollagePopLyricsLayout.Frame frame = CollagePopLyricsLayout.sample(
                timeline, g.guiWidth(), s.scale(), 0L, false, s.transitionSpeed());
        if (frame.isEmpty()) return;
        float anchorX = anchorX(s.position(), g.guiWidth());
        float anchorY = anchorY(s.position(), g.guiHeight());
        g.pose().pushMatrix();
        try {
            g.pose().translate(anchorX, anchorY);
            for (CollagePopLyricsLayout.WordFrame word : frame.words()) {
                float scale = word.scale() * (s.textSize() / 22f);
                float x = word.x();
                float y = word.y();
                int color = withAlpha(word.color(), word.opacity() * s.opacity());
                drawCentered(g, mc, word.text(), x, y, scale, color, true, s.font());
                if (s.extraEffects() && word.keyword() && s.glow() > 0f) {
                    drawCentered(g, mc, word.text(), x, y, scale * 1.025f,
                            withAlpha(s.accentColor(), word.opacity() * s.opacity()
                                    * Math.min(0.45f, s.glow() * 0.2f)), false, s.font());
                }
            }
        } finally {
            g.pose().popMatrix();
        }
    }

    private static void renderSparkle(GuiGraphics g, Minecraft mc, LyricsTimeline timeline,
                                      LyricsStyleSettings s) {
        SparkleDriftLyricsLayout.Frame frame = SparkleDriftLyricsLayout.build(
                timeline, s.scale(), s.accentColor(), false, 0f, false, s.transitionSpeed());
        if (frame.isEmpty()) return;
        float centerX = anchorX(s.position(), g.guiWidth())
                + frame.slotRight() * Math.min(110f, g.guiWidth() * 0.16f);
        float centerY = anchorY(s.position(), g.guiHeight())
                - frame.slotUp() * Math.min(42f, g.guiHeight() * 0.08f);
        g.pose().pushMatrix();
        try {
            g.pose().translate(centerX, centerY);
            for (SparkleDriftLyricsLayout.WordFrame word : frame.words()) {
                if (word.opacity() <= 0.01f) continue;
                int color = word.highlighted() ? s.activeColor() : s.inactiveColor();
                drawCentered(g, mc, word.text(), word.x() * 520f,
                        word.y() * 180f, word.scale() * s.textSize() / 22f,
                        withAlpha(color, word.opacity() * s.opacity()), true, s.font());
            }
            if (s.animated() && s.extraEffects()) {
                for (SparkleDriftLyricsLayout.ParticleFrame particle : frame.particles()) {
                    float x = particle.x() * 520f;
                    float y = particle.y() * 180f;
                    String glyph = particle.plusGlyph() ? "+" : "✦";
                    int color = withAlpha(particle.color(), particle.opacity() * s.opacity());
                    drawCentered(g, mc, glyph, x, y,
                            Math.max(0.55f, particle.size() * 0.8f), color, false, s.font());
                }
            }
        } finally {
            g.pose().popMatrix();
        }
    }

    private static void renderSticker(GuiGraphics g, Minecraft mc, LyricsTimeline timeline,
                                      LyricsStyleSettings s) {
        StickerPulseLyricsLayout.Frame frame = StickerPulseLyricsLayout.build(
                timeline, g.guiWidth(), s.scale(), 1f, 0f,
                false, 0f, false, false, s.transitionSpeed());
        if (frame.isEmpty()) return;
        float anchorX = anchorX(s.position(), g.guiWidth());
        float anchorY = anchorY(s.position(), g.guiHeight());
        g.pose().pushMatrix();
        try {
            g.pose().translate(anchorX, anchorY);
            for (StickerPulseLyricsLayout.WordFrame word : frame.words()) {
                if (word.opacity() <= 0.01f) continue;
                float sx = word.scaleX() * s.textSize() / 22f;
                float sy = word.scaleY() * s.textSize() / 22f;
                int text = withAlpha(word.invertedSticker() ? 0xFFF5F2FF : s.activeColor(),
                        word.opacity() * s.opacity());
                int fill = withAlpha(word.invertedSticker() ? 0xFF171522
                        : (s.extraEffects() ? s.accentColor() : 0xFFF5F2FF),
                        word.opacity() * s.opacity() * 0.92f);
                int width = Math.max(8, Math.round(word.width() * sx));
                int height = Math.max(9, Math.round(10f * sy));
                int left = Math.round(word.x() - width * 0.5f);
                int top = Math.round(word.y() - height * 0.5f);
                g.fill(left - 3, top - 2, left + width + 3, top + height + 2, fill);
                if (s.extraEffects()) {
                    g.fill(left - 3, top - 2, left + width + 3, top - 1,
                            withAlpha(s.accentColor(), word.opacity() * s.opacity()));
                }
                drawCentered(g, mc, word.text(), word.x(), word.y() - 3f,
                        Math.max(0.55f, sx), text, true, s.font());
            }
        } finally {
            g.pose().popMatrix();
        }
    }

    private static void drawCentered(GuiGraphics g, Minecraft mc, String value,
                                     float x, float y, float scale, int color,
                                     boolean shadow, String fontId) {
        if (value == null || value.isEmpty() || scale <= 0f || color >>> 24 == 0) return;
        g.pose().pushMatrix();
        try {
            g.pose().translate(x, y);
            g.pose().scale(scale, scale);
            var styled = FontManager.styled(value, NebulaFont.byId(fontId));
            int width = mc.font.width(styled);
            g.drawString(mc.font, styled, -width / 2, 0, color, shadow);
        } finally {
            g.pose().popMatrix();
        }
    }

    /**
     * Freeze timestamp-driven word reveals at their completed state when animation is disabled.
     * Keep the active line identity intact so the selected layout remains visible.
     */
    private static LyricsTimeline settledTimeline(LyricsTimeline timeline) {
        if (timeline == null || timeline.active() == null) return timeline;
        return new LyricsTimeline(timeline.activeIndex(), timeline.previous(), timeline.active(),
                timeline.next(), timeline.active().endMs(), timeline.untilNextLineMs(),
                1f, timeline.synchronizedLyrics(), timeline.hasLyrics());
    }

    private static float anchorX(LyricsStyleSettings.Position position, int width) {
        return switch (position) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> width * 0.28f;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> width * 0.72f;
            default -> width * 0.5f;
        };
    }

    private static float anchorY(LyricsStyleSettings.Position position, int height) {
        return switch (position) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> height * 0.24f;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> height * 0.5f;
            default -> height * 0.76f;
        };
    }

    private static int withAlpha(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF)
                * Math.max(0f, Math.min(1f, opacity)))));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
