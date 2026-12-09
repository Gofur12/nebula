package dev.nebula.client.music.lyrics;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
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
        var hub = dev.nebula.client.music.MusicHubController.get();
        LyricsStyleSettings settings = hub.lyricsStyle();
        if (settings == null) { AIR_LAYOUT.clear(); WORLD_3D_LAYOUT.clear(); WORLD_3D_PLACEMENTS.clear(); return; }
        LyricsTimeline timeline = hub.lyricsTimeline();
        if (timeline == null || !timeline.hasLyrics()) {
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            WorldLyricsWallPlacement.clear();
            AIR_LAYOUT.clear();
            return;
        }
        Camera camera = client.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) return;
        if (settings.style() == LyricsStyleSettings.Style.WORLD_3D) {
            AIR_LAYOUT.clear();
            WORLD_LAYOUT.clear();
            renderWorld3D(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else if (settings.style() == LyricsStyleSettings.Style.AIR) {
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
            renderAir(context, client, camera, client.font, context.consumers(), timeline, settings);
        } else if (settings.style() == LyricsStyleSettings.Style.WALL) {
            AIR_LAYOUT.clear();
            WORLD_3D_LAYOUT.clear();
            WORLD_3D_PLACEMENTS.clear();
            WORLD_LAYOUT.clear();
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
                    new Quaternionf(camera.rotation()), font.width(chunk.text()) * worldScale,
                    9.0f * worldScale, client.level.getGameTime(), placementKey);
            PoseStack pose = context.matrices();
            pose.pushPose();
            pose.translate(anchor.x - cameraPos.x, anchor.y - cameraPos.y, anchor.z - cameraPos.z);
            pose.mulPose(new Quaternionf(camera.rotation()));
            float scale = worldScale;
            pose.scale(-scale, -scale, scale);
            int color = withAlpha(settings.activeColor(), chunk.opacity() * settings.opacity());
            float xOffset = -font.width(chunk.text()) / 2f;
            font.drawInBatch(chunk.text(), xOffset, 0f, color, settings.glow() > 0.05f,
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
            // Capture the anchor at line creation and retain it while the line exits.
            // Recomputing from the live player position every frame made World3D text
            // slide through the world instead of occupying a stable spatial position.
            World3DLyricsPlacement.Placement placement = WORLD_3D_PLACEMENTS.computeIfAbsent(
                    lineKey, ignored -> World3DLyricsPlacement.compute(
                            client.player.getX(), client.player.getY(), client.player.getZ(),
                            client.player.getYRot(), 1f, settings.extraEffects(),
                            world3dRayClearance(client), line.line().index(), 0L));
            World3DLyricsPlacement.Billboard billboard = World3DLyricsPlacement.billboard(
                    placement, cameraPos.x, cameraPos.y, cameraPos.z, true);
            if (!placement.visible() || !billboard.visible()) continue;
            PoseStack pose = context.matrices();
            pose.pushPose();
            pose.translate(placement.x() - cameraPos.x, placement.y() - cameraPos.y,
                    placement.z() - cameraPos.z);
            pose.mulPose(new Quaternionf(camera.rotation()));
            float scale = WORLD_TEXT_UNIT * settings.scale() * line.scale();
            pose.scale(-scale, -scale, scale);
            float totalWidth = 0f;
            for (World3DLyricsLayout.CharacterFrame character : line.characters())
                totalWidth += font.width(character.text());
            float x = -totalWidth / 2f;
            for (World3DLyricsLayout.CharacterFrame character : line.characters()) {
                String glyph = character.text();
                if (!glyph.isEmpty() && character.opacity() > 0.01f) {
                    int color = withAlpha(settings.activeColor(), character.opacity());
                    font.drawInBatch(glyph, x, line.verticalOffset() + character.verticalOffset(),
                            color, settings.glow() > 0.05f, pose.last().pose(), buffers,
                            Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
                }
                x += font.width(glyph);
            }
            pose.popPose();
        }
        WORLD_3D_PLACEMENTS.keySet().retainAll(visibleLineKeys);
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
        int spaceWidth = font.width(" ");
        float renderedTextWidth = measureWallTextWidth(font, fullText, words, spaceWidth);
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
            font.drawInBatch(fullText, -font.width(fullText) / 2f, 0f, color,
                    settings.glow() > 0.05f, pose.last().pose(), buffers,
                    Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
        } else {
            // LyricsZymu fits and animates each timed word independently. Keep the
            // source word sequence and timestamp boundaries instead of flattening it
            // into one static line; use MC font metrics as the native font adapter.
            float[] widths = new float[words.size()];
            float totalWidth = 0f;
            for (int i = 0; i < words.size(); i++) {
                widths[i] = font.width(words.get(i).text());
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
                    font.drawInBatch(word.text(), 0f, 0f, color,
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
                                                int spaceWidth) {
        if (words.isEmpty()) return font.width(fullText);
        float width = 0f;
        for (int i = 0; i < words.size(); i++) {
            width += font.width(words.get(i).text());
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
        AirLyricsLayout.Frame frame = AIR_LAYOUT.sample(
                timeline, timeline.active().startMs(), timeline.positionMs(),
                client.player.getYRot(), client.player.getXRot(), skyOpen, false);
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
            float xOffset = -font.width(chunk.text()) / 2f;
            font.drawInBatch(chunk.text(), xOffset, 0f, color, settings.glow() > 0.05f,
                    pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, FULL_BRIGHT);
            pose.popPose();
        }
    }

    private static int withAlpha(int argb, float opacity) {
        int alpha = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF)
                * Math.max(0f, Math.min(1f, opacity)))));
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
