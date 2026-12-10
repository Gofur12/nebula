package dev.nebula.client.music.lyrics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * World-space adapters for the LyricsZymu WorldLyrics, World3DLyrics and AirLyrics layouts.
 * All sampling and text submission happens on the world render thread.
 */
public final class WorldLyricsWorldRenderer {
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final float WORLD_TEXT_UNIT = 0.025f;
    private static final World3DLyricsLayout WORLD_3D_LAYOUT = new World3DLyricsLayout();
    private static final WorldLyricsLayout WORLD_LAYOUT = new WorldLyricsLayout();
    private static final AirLyricsLayout AIR_LAYOUT = new AirLyricsLayout();
    // World3D anchors are captured once per lyric line, as in LyricsZymu's SpatialLine.
    private static final Map<Long, World3DLyricsPlacement.Placement> WORLD_3D_PLACEMENTS = new HashMap<>();
    private static String lastPlaybackTrackKey = "";
    private static net.minecraft.world.level.Level lastWorld;

    private WorldLyricsWorldRenderer() {}

    /** Register once from NebulaClient's existing client initializer. */
    public static void initialize() {
        WorldRenderEvents.END_MAIN.register(WorldLyricsWorldRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || context.consumers() == null) {
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            AIR_LAYOUT.clear();
            return;
        }
        if (lastWorld != client.level) {
            // Placement caches contain world-space coordinates and collision results.
            // Never reuse them after a dimension/world transition, even if the same
            // track and nearly identical camera coordinates are still active.
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            AIR_LAYOUT.clear();
            lastWorld = client.level;
        }
        var hub = dev.nebula.client.music.MusicHubController.get();
        var playback = hub.playbackClock().snapshot();
        String trackKey = playback.provider().name() + ":" + playback.trackKey();
        if (!trackKey.equals(lastPlaybackTrackKey)) {
            // Line indices and timestamps restart for every track. Clear spatial anchors
            // as one transaction so a new song can never inherit the previous song's
            // world position, sky chunks, or exit animation.
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            AIR_LAYOUT.clear();
            lastPlaybackTrackKey = trackKey;
        }
        LyricsStyleSettings settings = hub.lyricsStyle();
        if (settings == null) {
            AIR_LAYOUT.clear();
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            return;
        }
        LyricsTimeline timeline = hub.lyricsTimeline();
        if (timeline == null || !timeline.hasLyrics()) {
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            AIR_LAYOUT.clear();
            return;
        }
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) return;
        if (settings.style() == LyricsStyleSettings.Style.WORLD_3D) {
            AIR_LAYOUT.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            renderWorld3D(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else if (settings.style() == LyricsStyleSettings.Style.AIR) {
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
            renderAir(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else if (settings.style() == LyricsStyleSettings.Style.WALL) {
            AIR_LAYOUT.clear();
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            renderWall(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else if (settings.style() == LyricsStyleSettings.Style.WORLD) {
            AIR_LAYOUT.clear();
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            renderWorld(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else {
            AIR_LAYOUT.clear();
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsFloatingPlacement.clear();
            WorldLyricsWallPlacement.clear();
        }
    }

    private static void renderWorld(WorldRenderContext context, Minecraft client, Camera camera,
                                    Font font, MultiBufferSource buffers, LyricsTimeline timeline,
                                    LyricsStyleSettings settings) {
        WorldLyricsLayout.Frame frame = WORLD_LAYOUT.sample(timeline, settings,
                client.player.getYRot(), client.player.getXRot());
        if (frame.isEmpty()) return;
        Vec3 cameraPos = camera.position();
        for (WorldLyricsLayout.ChunkFrame chunk : frame.chunks()) {
            double yaw = Math.toRadians(chunk.yawOffsetDegrees());
            double pitch = Math.toRadians(chunk.pitchOffsetDegrees());
            double horizontal = Math.cos(pitch);
            double distance = chunk.distance();
            double x = cameraPos.x - Math.sin(yaw) * horizontal * distance;
            double y = cameraPos.y - Math.sin(pitch) * distance
                    + chunk.verticalDrift() * settings.textSize() * 0.012;
            double z = cameraPos.z + Math.cos(yaw) * horizontal * distance;
            Vec3 anchor = new Vec3(x, y, z);
            float worldScale = WORLD_TEXT_UNIT * settings.scale() * chunk.scale();
            long placementKey = (((long) chunk.text().hashCode()) << 32)
                    ^ (chunk.ordinal() * 0x9E3779B9L)
                    ^ (Float.floatToIntBits(chunk.yawOffsetDegrees()) * 31L)
                    ^ Float.floatToIntBits(chunk.pitchOffsetDegrees());
            anchor = WorldLyricsFloatingPlacement.resolve(client.level, cameraPos, anchor,
                    new Quaternionf(camera.rotation()), font.width(styled(settings, chunk.text())) * worldScale,
                    9.0f * worldScale, client.level.getGameTime(), placementKey);
            PoseStack pose = context.matrices();
            pose.pushPose();
            pose.translate(anchor.x - cameraPos.x, anchor.y - cameraPos.y, anchor.z - cameraPos.z);
            pose.mulPose(new Quaternionf(camera.rotation()));
            float scale = worldScale;
            pose.scale(-scale, -scale, scale);
            int color = withAlpha(settings.activeColor(), chunk.opacity() * settings.opacity());
            float xOffset = -font.width(styled(settings, chunk.text())) / 2f;
            font.drawInBatch(styled(settings, chunk.text()), xOffset, 0f, color, settings.glow() > 0.05f,
                    pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
            pose.popPose();
        }
    }

    private static void renderWorld3D(WorldRenderContext context, Minecraft client, Camera camera,
                                      Font font, MultiBufferSource buffers, LyricsTimeline timeline,
                                      LyricsStyleSettings settings) {
        World3DLyricsLayout.Frame frame = WORLD_3D_LAYOUT.sample(
                timeline, settings, settings.transitionSpeed(), settings.extraEffects());
        if (frame.isEmpty()) {
            WORLD_3D_PLACEMENTS.clear();
            return;
        }
        Vec3 cameraPos = camera.position();
        Set<Long> visibleLineKeys = new HashSet<>();
        for (World3DLyricsLayout.LineFrame line : frame.lines()) {
            long lineKey = (((long) line.line().index()) << 32) ^ line.line().startMs();
            visibleLineKeys.add(lineKey);
            // Keep each lyric line at its captured world anchor while it animates out.
            World3DLyricsPlacement.Placement placement = WORLD_3D_PLACEMENTS.computeIfAbsent(
                    lineKey, ignored -> World3DLyricsPlacement.compute(
                            client.player.getX(), client.player.getY(), client.player.getZ(),
                            client.player.getYRot(), 1f, settings.extraEffects(),
                            world3dRayClearance(client), line.line().index(),
                            stableSongSequence(dev.nebula.client.music.MusicHubController.get()
                                    .playbackClock().snapshot().trackKey())));
            World3DLyricsPlacement.Billboard billboard = World3DLyricsPlacement.billboard(
                    placement, cameraPos.x, cameraPos.y, cameraPos.z, true);
            if (!placement.visible() || !billboard.visible()) continue;

            List<LyricsLine.WordTiming> words = line.line().words();
            if (words.isEmpty()) {
                drawWorld3DFallback(context, camera, buffers, font, line, settings,
                        placement, cameraPos);
                continue;
            }

            // LyricsZymu's default spatial composition gives the lead word a larger
            // "hero" treatment, then distributes the remaining words over compact rows.
            final float heroScale = 1.9f;
            final float regularScale = 1.0f;
            final float maxRowWidth = 240f;
            final float gap = Math.max(3f, font.width(styled(settings, " ")));
            float em = Math.max(1f, font.lineHeight);
            List<List<Integer>> rows = new java.util.ArrayList<>();
            rows.add(new java.util.ArrayList<>());
            float rowWidth = 0f;
            for (int i = 1; i < words.size(); i++) {
                float width = font.width(styled(settings, words.get(i).text())) * regularScale;
                float nextWidth = rowWidth + (rows.get(rows.size() - 1).isEmpty() ? 0f : gap) + width;
                if (nextWidth > maxRowWidth && !rows.get(rows.size() - 1).isEmpty()) {
                    rows.add(new java.util.ArrayList<>());
                    rowWidth = 0f;
                }
                List<Integer> row = rows.get(rows.size() - 1);
                if (!row.isEmpty()) rowWidth += gap;
                row.add(i);
                rowWidth += width;
            }

            PoseStack pose = context.matrices();
            pose.pushPose();
            pose.translate(placement.x() - cameraPos.x, placement.y() - cameraPos.y,
                    placement.z() - cameraPos.z);
            pose.mulPose(new Quaternionf(camera.rotation()));
            float baseScale = WORLD_TEXT_UNIT * line.scale();
            pose.scale(-baseScale, -baseScale, baseScale);
            long now = timeline.positionMs();
            float revealDuration = Math.max(75f, Math.min(200f,
                    Math.max(260L, line.line().endMs() - line.line().startMs()) * 0.36f))
                    / Math.max(0.3f, settings.transitionSpeed());

            for (int i = 0; i < words.size(); i++) {
                LyricsLine.WordTiming word = words.get(i);
                float wordScale = i == 0 ? heroScale : regularScale;
                float x;
                float y;
                if (i == 0) {
                    x = -font.width(styled(settings, word.text())) * heroScale * 0.5f;
                    y = em * 0.62f;
                } else {
                    int rowIndex = 0;
                    int itemIndex = 0;
                    for (int r = 0; r < rows.size(); r++) {
                        int found = rows.get(r).indexOf(i);
                        if (found >= 0) { rowIndex = r; itemIndex = found; break; }
                    }
                    List<Integer> row = rows.get(rowIndex);
                    float width = 0f;
                    for (int index : row) width += font.width(styled(settings, words.get(index).text()));
                    width += Math.max(0, row.size() - 1) * gap;
                    float cursor = -width * 0.5f;
                    for (int j = 0; j < itemIndex; j++)
                        cursor += font.width(styled(settings, words.get(row.get(j)).text())) + gap;
                    x = cursor;
                    y = (-0.5f - rowIndex * 0.96f) * em;
                }

                float reveal = Math.max(0f, Math.min(1f,
                        (now - word.startMs()) / Math.max(1f, revealDuration)));
                if (reveal <= 0f) continue;
                float eased = 1f - (float)Math.pow(1f - reveal, 3);
                float pop = 0.42f + 0.58f * eased;
                float alpha = line.opacity() * eased;
                if (alpha <= 0.01f) continue;
                boolean active = now >= word.startMs() && now <= word.endMs() + 80L;
                int color = withAlpha(active ? settings.activeColor() : settings.inactiveColor(), alpha);
                pose.pushPose();
                pose.translate(x, y + (1f - eased) * 2.2f, 0f);
                pose.scale(wordScale * pop, wordScale * pop, wordScale * pop);
                font.drawInBatch(styled(settings, word.text()), 0f, 0f, color,
                        settings.glow() > 0.05f, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
                pose.popPose();
            }
            pose.popPose();
        }
        WORLD_3D_PLACEMENTS.keySet().retainAll(visibleLineKeys);
    }

    private static void drawWorld3DFallback(WorldRenderContext context, Camera camera,
                                             MultiBufferSource buffers, Font font,
                                             World3DLyricsLayout.LineFrame line,
                                             LyricsStyleSettings settings,
                                             World3DLyricsPlacement.Placement placement,
                                             Vec3 cameraPos) {
        PoseStack pose = context.matrices();
        pose.pushPose();
        pose.translate(placement.x() - cameraPos.x, placement.y() - cameraPos.y,
                placement.z() - cameraPos.z);
        pose.mulPose(new Quaternionf(camera.rotation()));
        float scale = WORLD_TEXT_UNIT * line.scale();
        pose.scale(-scale, -scale, scale);
        String text = line.line().text();
        int color = withAlpha(settings.activeColor(), line.opacity());
        font.drawInBatch(styled(settings, text), -font.width(styled(settings, text)) / 2f, line.verticalOffset(), color,
                settings.glow() > 0.05f, pose.last().pose(), buffers,
                Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
        pose.popPose();
    }


    /**
     * LyricsZymu seeds spatial variation with its playback song sequence.
     * Nebula providers expose stable track IDs instead, so hash the current ID
     * into a deterministic 64-bit per-track seed.
     */
    private static long stableSongSequence(String trackKey) {
        if (trackKey == null || trackKey.isBlank()) return 0L;
        long hash = 0xcbf29ce484222325L;
        for (int i = 0; i < trackKey.length(); i++) {
            hash ^= trackKey.charAt(i);
            hash *= 0x100000001b3L;
        }
        return hash;
    }

    /**
     * Match LyricsZymu's horizontal block-clearance ray before fixing a World3D
     * line's anchor. The ray is evaluated only once per line, not every frame.
     */
    private static double world3dRayClearance(Minecraft client) {
        Vec3 eye = client.player.getEyePosition();
        double yaw = Math.toRadians(client.player.getYRot());
        double forwardX = -Math.sin(yaw);
        double forwardZ = Math.cos(yaw);
        double maxDistance = 5.5;
        Vec3 end = new Vec3(eye.x + forwardX * maxDistance, eye.y,
                eye.z + forwardZ * maxDistance);
        try {
            var hit = client.level.clip(new ClipContext(eye, end,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, client.player));
            if (hit.getType() == HitResult.Type.BLOCK) {
                return Math.sqrt(hit.getLocation().distanceToSqr(eye));
            }
        } catch (RuntimeException ignored) {
            // A failed raycast must not hide lyrics; use the unobstructed fallback.
        }
        return maxDistance;
    }

    private static void renderWall(WorldRenderContext context, Minecraft client, Camera camera,
                                   Font font, MultiBufferSource buffers, LyricsTimeline timeline,
                                   LyricsStyleSettings settings) {
        LyricsLine active = timeline.active();
        if (active == null) return;
        Vec3 cameraPos = camera.position();
        List<LyricsLine.WordTiming> words = active.words();
        String fullText = active.text();
        float baseScale = WORLD_TEXT_UNIT * settings.scale();
        int spaceWidth = font.width(styled(settings, " "));
        float renderedTextWidth = measureWallTextWidth(font, fullText, words, spaceWidth, settings);
        float fullWidth = renderedTextWidth * baseScale;
        long key = (((long) fullText.hashCode()) << 32) ^ active.index();
        WorldLyricsWallPlacement.Placement placement = WorldLyricsWallPlacement.resolve(
                client.level, cameraPos, client.player.getYRot(), client.player.getXRot(),
                fullWidth, 9.0f * baseScale, client.level.getGameTime(), key);

        PoseStack pose = context.matrices();
        pose.pushPose();
        Vec3 anchor = placement.position();
        pose.translate(anchor.x - cameraPos.x, anchor.y - cameraPos.y, anchor.z - cameraPos.z);
        pose.mulPose(placement.facing());
        float fitScale = baseScale * placement.fit();
        pose.scale(-fitScale, -fitScale, fitScale);

        if (words.isEmpty()) {
            int color = withAlpha(settings.activeColor(), settings.opacity());
            font.drawInBatch(styled(settings, fullText), -font.width(styled(settings, fullText)) / 2f, 0f, color,
                    settings.glow() > 0.05f, pose.last().pose(), buffers,
                    Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
        } else {
            // LyricsZymu fits and animates each timed word independently. Keep the
            // source word sequence and timestamp boundaries instead of flattening it
            // into one static line; use MC font metrics as the native font adapter.
            float[] widths = new float[words.size()];
            float totalWidth = 0f;
            for (int i = 0; i < words.size(); i++) {
                widths[i] = font.width(styled(settings, words.get(i).text()));
                totalWidth += widths[i];
                if (i + 1 < words.size()) totalWidth += spaceWidth;
            }
            float cursor = -totalWidth * 0.5f;
            for (int i = 0; i < words.size(); i++) {
                LyricsLine.WordTiming word = words.get(i);
                float progress = timeline.wordProgress(i);
                boolean wordActive = timeline.positionMs() >= word.startMs()
                        && timeline.positionMs() <= word.endMs() + 80L;
                float reveal = Math.max(0f, Math.min(1f,
                        (timeline.positionMs() - word.startMs()) / (float)Math.max(1L, word.endMs() - word.startMs())));
                float enter = settings.animated()
                        ? easeOutWall(Math.max(0f, Math.min(1f,
                        (timeline.positionMs() - word.startMs() + 110L) / 260f))) : 1f;
                float rise = settings.animated() ? (1f - enter) * 2.2f : 0f;
                float pulse = settings.animated() && wordActive
                        ? 1f + 0.035f * (float)Math.sin(progress * Math.PI) : 1f;
                int baseColor = wordActive ? settings.activeColor() : settings.inactiveColor();
                float opacity = settings.opacity() * (0.62f + 0.38f * reveal) * enter;
                int color = withAlpha(baseColor, opacity);
                if (!word.text().isEmpty() && opacity > 0.01f) {
                    pose.pushPose();
                    pose.translate(cursor, rise, 0f);
                    pose.scale(pulse, pulse, 1f);
                    font.drawInBatch(styled(settings, word.text()), 0f, 0f, color,
                            settings.glow() > 0.05f, pose.last().pose(), buffers,
                            Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
                    pose.popPose();
                }
                cursor += widths[i] + spaceWidth;
            }
        }
        pose.popPose();
    }

    private static float measureWallTextWidth(Font font, String fullText,
                                                List<LyricsLine.WordTiming> words,
                                                int spaceWidth, LyricsStyleSettings settings) {
        if (words.isEmpty()) return font.width(styled(settings, fullText));
        float width = 0f;
        for (int i = 0; i < words.size(); i++) {
            width += font.width(styled(settings, words.get(i).text()));
            if (i + 1 < words.size()) width += spaceWidth;
        }
        return width;
    }

    private static float easeOutWall(float value) {
        float t = Math.max(0f, Math.min(1f, value));
        return 1f - (float)Math.pow(1f - t, 3);
    }

    private static void renderAir(WorldRenderContext context, Minecraft client, Camera camera,
                                  Font font, MultiBufferSource buffers, LyricsTimeline timeline,
                                  LyricsStyleSettings settings) {
        Vec3 cameraPos = camera.position();
        boolean skyOpen = client.level.canSeeSky(client.player.blockPosition());
        LyricsLine active = timeline.active();
        long lineChangedAtMs = active == null ? timeline.positionMs() : active.startMs();
        AirLyricsLayout.Frame frame = AIR_LAYOUT.sample(
                timeline, lineChangedAtMs, timeline.positionMs(),
                client.player.getYRot(), client.player.getXRot(), skyOpen, false,
                settings.transitionSpeed());
        if (frame.isEmpty()) return;
        for (AirLyricsLayout.ChunkFrame chunk : frame.chunks()) {
            double yaw = Math.toRadians(chunk.yawOffsetDegrees());
            double pitch = Math.toRadians(chunk.pitchOffsetDegrees());
            double horizontal = Math.cos(pitch);
            double distance = chunk.distance();
            double x = cameraPos.x - Math.sin(yaw) * horizontal * distance;
            double y = cameraPos.y - Math.sin(pitch) * distance;
            double z = cameraPos.z + Math.cos(yaw) * horizontal * distance;
            PoseStack pose = context.matrices();
            pose.pushPose();
            pose.translate(x - cameraPos.x, y - cameraPos.y, z - cameraPos.z);
            pose.mulPose(new Quaternionf(camera.rotation()));
            float scale = WORLD_TEXT_UNIT * settings.scale() * chunk.scale();
            pose.scale(-scale, -scale, scale);
            int color = withAlpha(settings.accentColor(), chunk.opacity() * settings.opacity());
            float xOffset = -font.width(styled(settings, chunk.text())) / 2f;
            font.drawInBatch(styled(settings, chunk.text()), xOffset, 0f, color, settings.glow() > 0.05f,
                    pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
            pose.popPose();
        }
    }

    /** Apply the selected Nebula font family to world-space lyric text. */
    private static Component styled(LyricsStyleSettings settings, String text) {
        return FontManager.styled(text, NebulaFont.byId(settings.font()));
    }

    private static int withAlpha(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF)
                * Math.max(0f, Math.min(1f, opacity)))));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
