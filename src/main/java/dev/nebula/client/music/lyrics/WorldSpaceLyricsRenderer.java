package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.music.model.NowPlaying;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.LinkedHashMap;
import java.util.Map;
import org.joml.Quaternionf;

/**
 * Nebula-owned world-space lyrics pass for WORLD_3D.
 * Uses the shared immutable playback snapshot; it never owns playback state.
 */
public final class WorldSpaceLyricsRenderer {
    private static boolean initialized;
    private static String cachedTrackId;
    private static final Map<Integer, Placement> placements = new LinkedHashMap<>();

    private record Placement(double x, double y, double z, float fixedYaw) {}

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
        var lyrics = config.lyricsZymu;
        if (lyrics == null || !lyrics.enabled || !lyrics.lyricsShown()
                || LyricsStyleSettings.Style.fromSourceName(config.lyricsStyle)
                != LyricsStyleSettings.Style.WORLD_3D) return;

        NowPlaying snapshot = NebulaClient.musicSnapshot();
        if (snapshot == null || !snapshot.hasTrack() || snapshot.lines.isEmpty()) return;

        if (!java.util.Objects.equals(cachedTrackId, snapshot.trackId)) {
            cachedTrackId = snapshot.trackId;
            placements.clear();
        }

        long progress = snapshot.progressNow(lyrics.lyricOffsetMs);
        int lineIndex = snapshot.lineIndex(progress);
        if (lineIndex < 0 || lineIndex >= snapshot.lines.size()) return;

        drawLine(context, mc, lyrics, snapshot, lineIndex, progress, 0.0f, 1.0f);

        // Keep the previous line alive briefly after the next one begins. The
        // source renderer supports two simultaneous spatial lines; this gives
        // Nebula the same overlap instead of hard-cutting every lyric change.
        if (lineIndex > 0) {
            long previousEnd = snapshot.lineEnd(lineIndex - 1);
            long exitAge = progress - previousEnd;
            if (exitAge >= 0L && exitAge <= 300L) {
                float fade = 1.0f - (exitAge / 300.0f);
                float verticalOffset = lyrics.world3dLayout
                        == Dev.lyricszymu.config.LZConfig.WorldLyricLayout.SINGLE_LINE ? 0.0f : 0.62f;
                drawLine(context, mc, lyrics, snapshot, lineIndex - 1, progress,
                        verticalOffset, fade * 0.72f);
            }
        }
    }

    private static void drawLine(WorldRenderContext context, Minecraft mc,
                                  Dev.lyricszymu.config.LZConfig lyrics, NowPlaying snapshot,
                                  int lineIndex, long progress, float verticalOffset,
                                  float alphaMultiplier) {
        String text = snapshot.lines.get(lineIndex).text().trim();
        if (lyrics.allCaps) text = text.toUpperCase(java.util.Locale.ROOT);
        if (text.isEmpty() || alphaMultiplier <= 0.01f) return;

        Font font = mc.font;
        float scale = Math.max(0.5f, Math.min(2.0f, lyrics.lyricsScale));
        float heightOffset = Math.max(-1.0f, Math.min(3.0f, lyrics.floatHeight));
        Vec3 cameraPosition = mc.gameRenderer.getMainCamera().position();
        Placement placement = placement(mc, lyrics, snapshot, lineIndex);
        double worldX = placement.x();
        double worldY = placement.y() + heightOffset + verticalOffset;
        double worldZ = placement.z();

        var pose = context.matrices();
        pose.pushPose();
        pose.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);
        pose.translate(worldX, worldY, worldZ);
        if (lyrics.world3dFollowCamera) {
            pose.mulPose(mc.gameRenderer.getMainCamera().rotation());
        } else {
            pose.mulPose(new Quaternionf().rotateY(placement.fixedYaw()));
        }
        float worldScale = 0.025f * scale * (verticalOffset == 0.0f ? 1.0f : 0.72f);
        pose.scale(-worldScale, -worldScale, worldScale);

        int color = resolveColor(lyrics);
        int alpha = Math.max(0, Math.min(255,
                Math.round(lyrics.textOpacity * 255.0f * alphaMultiplier)));
        color = (alpha << 24) | (color & 0x00FFFFFF);
        int background = lyrics.showUnderground ? 0 : ((alpha / 3) << 24) | 0x00080012;
        Font.DisplayMode displayMode = lyrics.showUnderground
                ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL;
        font.drawInBatch(text, -font.width(text) / 2.0f, 0.0f, color, true,
                pose.last().pose(), context.consumers(), displayMode, background, 0xF000F0);
        pose.popPose();
    }

    private static Placement placement(Minecraft mc, Dev.lyricszymu.config.LZConfig lyrics,
                                       NowPlaying snapshot, int lineIndex) {
        Placement cached = placements.get(lineIndex);
        if (cached != null) return cached;

        long seed = ((long) lineIndex * 7919L)
                + (snapshot.trackId == null ? 0L : snapshot.trackId.hashCode() * 104729L);
        double distance = 3.5 + unitHash(seed * 31L + 7L) * 1.5;
        distance *= Math.max(0.75f, Math.min(1.35f, lyrics.lyricsDistance));
        distance = Math.max(3.5, Math.min(5.0, distance));
        float playerYaw = (float) Math.toRadians(mc.player.getYRot());
        double forwardX = -Math.sin(playerYaw);
        double forwardZ = Math.cos(playerYaw);
        double lateral = lyrics.randomPosition ? (unitHash(seed * 31L + 29L) - 0.5) * 0.55 : 0.0;
        Vec3 player = mc.player.position();
        double x = player.x + forwardX * distance + Math.cos(playerYaw) * lateral;
        double z = player.z + forwardZ * distance + Math.sin(playerYaw) * lateral;
        double y = player.y + mc.player.getBbHeight() * 0.5 + 0.95
                + (lyrics.randomPosition ? unitHash(seed * 31L + 13L) * 0.6 : 0.3);

        // Match LyricsZymu's spawn-time clearance check. Raycasting once per line
        // avoids a per-frame world query and keeps the line's anchor stable.
        Vec3 start = new Vec3(player.x, y, player.z);
        Vec3 direction = new Vec3(forwardX, 0.0, forwardZ);
        Vec3 end = start.add(direction.scale(distance + 0.5));
        BlockHitResult hit = mc.level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() == HitResult.Type.BLOCK) {
            double clear = Math.sqrt(hit.getLocation().distanceToSqr(start));
            if (clear < distance + 0.25) {
                distance = Math.max(2.0, clear - 0.45);
                x = player.x + forwardX * distance + Math.cos(playerYaw) * lateral;
                z = player.z + forwardZ * distance + Math.sin(playerYaw) * lateral;
            }
        }

        float fixedYaw = (float) Math.atan2(player.x - x, player.z - z);
        Placement created = new Placement(x, y, z, fixedYaw);
        placements.put(lineIndex, created);
        while (placements.size() > 2) {
            Integer oldest = placements.keySet().iterator().next();
            placements.remove(oldest);
        }
        return created;
    }

    private static double unitHash(long value) {
        long mixed = value;
        mixed ^= mixed >>> 33;
        mixed *= 0xff51afd7ed558ccdL;
        mixed ^= mixed >>> 33;
        mixed *= 0xc4ceb9fe1a85ec53L;
        mixed ^= mixed >>> 33;
        return (mixed & 0x1fffffffffffffL) / (double) 0x20000000000000L;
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
            case RAINBOW -> rainbowColor((System.currentTimeMillis() % 6000L) / 6000.0f);
            case NEON_BLINK -> (System.currentTimeMillis() / 350L & 1L) == 0L
                    ? neon.argb : 0xFFBE83FF;
            case NEON_PULSE -> {
                float pulse = (float) ((Math.sin(System.currentTimeMillis() / 240.0) + 1.0) * 0.5);
                int base = neon.argb;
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
