package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.music.model.NowPlaying;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Camera-facing, world-space lyrics pass for the WORLD_3D preset.
 * It reads the same immutable NowPlaying snapshot as the HUD and never owns playback state.
 */
public final class WorldSpaceLyricsRenderer {
    private static boolean initialized;

    private WorldSpaceLyricsRenderer() {}

    public static void initialize() {
        if (initialized) return;
        initialized = true;
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(WorldSpaceLyricsRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        NebulaConfig config = NebulaConfig.get();
        if (config.lyricsZymu == null || !config.lyricsZymu.enabled
                || !config.lyricsZymu.lyricsShown()
                || LyricsStyleSettings.Style.fromSourceName(config.lyricsStyle)
                != LyricsStyleSettings.Style.WORLD_3D) return;

        NowPlaying snapshot = NebulaClient.musicSnapshot();
        if (snapshot == null || !snapshot.hasTrack() || snapshot.lines.isEmpty()) return;

        long progress = snapshot.progressNow(config.lyricsZymu.lyricOffsetMs);
        int lineIndex = snapshot.lineIndex(progress);
        if (lineIndex < 0 || lineIndex >= snapshot.lines.size()) return;

        String text = snapshot.lines.get(lineIndex).text().trim();
        if (config.lyricsZymu.allCaps) text = text.toUpperCase(java.util.Locale.ROOT);
        if (text.isEmpty()) return;

        Font font = mc.font;
        float scale = Math.max(0.5f, Math.min(2.0f, config.lyricsZymu.lyricsScale));
        float heightOffset = Math.max(-1.0f, Math.min(3.0f, config.lyricsZymu.floatHeight));
        Vec3 cameraPosition = mc.gameRenderer.getMainCamera().position();
        Vec3 playerPosition = mc.player.position();

        var pose = context.matrices();
        pose.pushPose();
        pose.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);
        pose.translate(playerPosition.x, playerPosition.y + mc.player.getBbHeight() + 0.35 + heightOffset,
                playerPosition.z);
        if (config.lyricsZymu.world3dFollowCamera) {
            pose.mulPose(mc.gameRenderer.getMainCamera().rotation());
        } else {
            pose.mulPose(new Quaternionf().rotateY((float) Math.toRadians(-mc.player.getYRot())));
        }
        float worldScale = 0.025f * scale;
        pose.scale(-worldScale, -worldScale, worldScale);

        int color = resolveColor(config.lyricsZymu);
        int alpha = Math.max(0, Math.min(255, Math.round(config.lyricsZymu.textOpacity * 255.0f)));
        color = (alpha << 24) | (color & 0x00FFFFFF);
        int background = config.lyricsZymu.showUnderground ? 0 : 0x66080012;
        Font.DisplayMode displayMode = config.lyricsZymu.showUnderground
                ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL;
        font.drawInBatch(text, -font.width(text) / 2.0f, 0.0f, color, true,
                pose.last().pose(), context.consumers(), displayMode, background, 0xF000F0);
        pose.popPose();
    }

    private static int resolveColor(Dev.lyricszymu.config.LZConfig config) {
        var mode = config.world3dColorMode == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricColorMode.THEME_SYNC
                : config.world3dColorMode;
        var neon = config.world3dNeonColor == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.CYAN
                : config.world3dNeonColor;
        return switch (mode) {
            case THEME_SYNC -> config.customTheme ? config.customMain : 0xFFBE83FF;
            case RAINBOW -> {
                float hue = (System.currentTimeMillis() % 6000L) / 6000.0f;
                yield rainbowColor(hue);
            }
            case NEON_BLINK -> (System.currentTimeMillis() / 350L & 1L) == 0L
                    ? config.world3dNeonColor.argb : 0xFFBE83FF;
            case NEON_PULSE -> {
                float pulse = (float) ((Math.sin(System.currentTimeMillis() / 240.0) + 1.0) * 0.5);
                int base = config.world3dNeonColor.argb;
                int red = Math.min(255, ((base >> 16) & 255) + Math.round(70 * pulse));
                int green = Math.min(255, ((base >> 8) & 255) + Math.round(45 * pulse));
                int blue = Math.min(255, (base & 255) + Math.round(90 * pulse));
                yield 0xFF000000 | red << 16 | green << 8 | blue;
            }
        };
    }
    private static int rainbowColor(float hue) {
        float h = (hue - (float) Math.floor(hue)) * 6.0f;
        float c = 0.72f;
        float x = c * (1.0f - Math.abs(h % 2.0f - 1.0f));
        float m = 0.28f;
        float r = 0.0f, g = 0.0f, b = 0.0f;
        if (h < 1.0f) { r = c; g = x; }
        else if (h < 2.0f) { r = x; g = c; }
        else if (h < 3.0f) { g = c; b = x; }
        else if (h < 4.0f) { g = x; b = c; }
        else if (h < 5.0f) { r = x; b = c; }
        else { r = c; b = x; }
        int red = Math.round((r + m) * 255.0f);
        int green = Math.round((g + m) * 255.0f);
        int blue = Math.round((b + m) * 255.0f);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

}
