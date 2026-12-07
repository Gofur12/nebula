package dev.nebula.client.visual.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.level.ClipContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

/**
 * Camera-facing lyric text submitted through Minecraft's 1.21.11 world render queue.
 * No direct OpenGL state or render-pass manipulation is used.
 */
public final class LyricsWorldRenderer {
    private static final int FULL_BRIGHT = 0x00F000F0;
    // Reuse immutable visual-order text across frames; cap entries to avoid
    // retaining an unbounded history of changing song lyrics.
    private static final Map<String, FormattedCharSequence> TEXT_CACHE =
            new LinkedHashMap<>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, FormattedCharSequence> eldest) {
                    return size() > 256;
                }
            };
    // Cache per-code-point glyph widths for outgoing cascade lines. The same
    // line is rendered over multiple frames, so measuring every glyph each
    // frame wastes CPU on mobile devices.
    private static final Map<String, GlyphLayout> CASCADE_LAYOUT_CACHE =
            new LinkedHashMap<>(128, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, GlyphLayout> eldest) {
                    return size() > 128;
                }
            };

    private record GlyphLayout(String[] glyphs, int[] widths, int totalWidth) {}
    private static long lastFrameNanos;
    private static long lastTrackSampleNanos = -1L;
    private static String lastTrackKey = "";
    private static float playbackFade;
    private static String lastRenderedLineKey = "";
    private static String outgoingLineText = "";
    private static String previousLineText = "";
    private static long lineTransitionStartedNanos;
    private static long lineTransitionDurationNanos = 180_000_000L;
    private static int worldGlowColor = 0xB69CFF;
    private static int worldGlowAlpha;
    private static float smoothedAnchorYaw;
    private static boolean anchorYawInitialized;
    private static String lastAnchorTrackKey = "";
    private static String lastPlaybackTrackKey = "";
    private static long lastPlaybackPositionMs = -1L;

    private LyricsWorldRenderer() {}

    public static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui
                || !NebulaFeatureRuntime.enabled("lyrics_hud")) return;

        NebulaConfig cfg = NebulaConfig.get();
        if (!"WORLD_3D".equalsIgnoreCase(cfg.lyricsStyle)) return;

        LyricsTrack track = NebulaClient.lyricsMobileBridge().latest();
        if (track == null || track.isEmpty()) return;
        LyricsLookupResult lookup = NebulaClient.lyricsLookup().latest();
        if (lookup == null || !track.identityKey().equals(lookup.trackKey())
                || lookup.document() == null) return;
        if (lookup.document().isEmpty()) {
            if (NebulaConfig.get().lyricsMusicNotes && track.playing()
                    && lookup.state() == LyricsFetchState.NOT_FOUND) renderMusicNotes(context, mc);
            return;
        }

        LyricsDocument document = lookup.document();
        long nowNanos = System.nanoTime();
        float deltaSeconds = lastFrameNanos == 0L ? 0.05f
                : Math.min(0.10f, Math.max(0.0f, (nowNanos - lastFrameNanos) / 1_000_000_000.0f));
        lastFrameNanos = nowNanos;
        String trackKey = track.identityKey();
        boolean trackChanged = !trackKey.equals(lastTrackKey);
        boolean sampleRewound = track.sampledAtNanos() < lastTrackSampleNanos;
        if (trackChanged || sampleRewound) {
            playbackFade = cfg.lyricsSongIntroFx ? 0.0f : 1.0f;
            lastTrackKey = trackKey;
        }
        if (trackChanged) {
            // Never carry a previous song's transition or reveal state into
            // the next track; the first line should enter cleanly.
            lastRenderedLineKey = "";
            outgoingLineText = "";
            previousLineText = "";
            lastPlaybackTrackKey = "";
            lastPlaybackPositionMs = -1L;
        }
        lastTrackSampleNanos = track.sampledAtNanos();
        float targetFade = track.playing() ? 1.0f : 0.0f;
        float fadeSpeed = track.playing() ? 3.8f : 1.25f;
        playbackFade = approach(playbackFade, targetFade, deltaSeconds * fadeSpeed);
        if (playbackFade < 0.015f) return;
        int songOffset = cfg.lyricsSongOffsets == null ? 0 : cfg.lyricsSongOffsets.getOrDefault(track.identityKey(), 0);
        long position = Math.max(0L, track.positionNowMs() + songOffset);
        // A backwards seek (or track repeat) can land inside the same lyric line,
        // so the ordinary line-index transition would otherwise leave the old
        // reveal state untouched. Re-arm the incoming line when playback jumps back.
        boolean samePlaybackTrack = trackKey.equals(lastPlaybackTrackKey);
        boolean seekedBackward = samePlaybackTrack && lastPlaybackPositionMs >= 0L
                && position + 650L < lastPlaybackPositionMs;
        boolean seekedForward = samePlaybackTrack && lastPlaybackPositionMs >= 0L
                && position > lastPlaybackPositionMs + 1_400L;
        if (seekedBackward) {
            lastRenderedLineKey = "";
            outgoingLineText = "";
            previousLineText = "";
            lineTransitionStartedNanos = nowNanos;
        }
        lastPlaybackTrackKey = trackKey;
        lastPlaybackPositionMs = position;
        int activeIndex;
        if (document.synchronizedLyrics()) {
            activeIndex = document.activeIndex(position);
        } else {
            // Plain-text providers have no timestamps. Spread lines across the reported
            // track duration, or use a conservative four-second cadence if unavailable.
            long duration = track.durationMs() > 0L ? track.durationMs()
                    : Math.max(1L, document.lines().size()) * 4_000L;
            long lineDuration = Math.max(1L, duration / Math.max(1, document.lines().size()));
            activeIndex = (int) Math.min(document.lines().size() - 1, position / lineDuration);
        }
        if (activeIndex < 0 || activeIndex >= document.lines().size()) return;
        LyricLine active = document.lines().get(activeIndex);
        String lineKey = trackKey + ":" + activeIndex;
        if (!lineKey.equals(lastRenderedLineKey)) {
            if (!seekedForward && !lastRenderedLineKey.isEmpty()
                    && lastRenderedLineKey.startsWith(track.identityKey() + ":")) {
                outgoingLineText = previousLineText;
            } else {
                // A large forward seek should not animate an obsolete line from
                // before the seek; settle directly on the line at the new position.
                outgoingLineText = "";
            }
            previousLineText = LyricsText.display(active.text());
            lastRenderedLineKey = lineKey;
            long transitionMs = 180L;
            if (document.synchronizedLyrics() && activeIndex > 0) {
                long intervalMs = Math.max(0L,
                        active.timeMs() - document.lines().get(activeIndex - 1).timeMs());
                // Short lyric intervals need a shorter exit/entry animation so
                // consecutive syllables do not visually pile up or lag behind.
                if (intervalMs > 0L && intervalMs < 720L) {
                    transitionMs = Math.max(70L, Math.min(180L, intervalMs / 4L));
                }
            }
            lineTransitionDurationNanos = seekedForward ? 1L : transitionMs * 1_000_000L;
            lineTransitionStartedNanos = seekedForward
                    ? nowNanos - lineTransitionDurationNanos : nowNanos;
        } else {
            previousLineText = active.text();
        }
        float transitionProgress = Math.min(1.0f,
                Math.max(0.0f, (nowNanos - lineTransitionStartedNanos)
                        / (float) Math.max(1L, lineTransitionDurationNanos)));
        // Smoothstep avoids a mechanical linear fade: lyrics ease in gently,
        // then settle without an abrupt visual stop at the end of the transition.
        float lineTransition = transitionProgress * transitionProgress
                * (3.0f - 2.0f * transitionProgress);
        if (transitionProgress >= 1.0f) outgoingLineText = "";

        Camera camera = mc.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) return;

        Vec3 cameraPos = camera.position();
        // LyricsZymu anchors each lyric in front of the player rather than pinning
        // it to the camera. This keeps the text in the world while the player moves.
        org.joml.Vector3f cameraLook = camera.rotation().transform(new org.joml.Vector3f(0.0f, 0.0f, 1.0f));
        float cameraYaw = (float) (Math.atan2(-cameraLook.x, cameraLook.z) * net.minecraft.util.Mth.RAD_TO_DEG);
        float targetAnchorYaw = "CAMERA".equalsIgnoreCase(cfg.lyricsWorldOrientation)
                ? cameraYaw : mc.player.getYRot();
        if (!anchorYawInitialized || !trackKey.equals(lastAnchorTrackKey)) {
            smoothedAnchorYaw = targetAnchorYaw;
            anchorYawInitialized = true;
            lastAnchorTrackKey = trackKey;
        } else {
            // Interpolate the shortest angular path so switching between PLAYER
            // and CAMERA orientation never snaps the world anchor across 360 degrees.
            float yawDelta = wrapDegrees(targetAnchorYaw - smoothedAnchorYaw);
            smoothedAnchorYaw += yawDelta * Math.min(1.0f, deltaSeconds * 8.0f);
        }
        float playerYaw = smoothedAnchorYaw * net.minecraft.util.Mth.DEG_TO_RAD;
        double distance = Math.max(2, Math.min(8, cfg.lyricsWorldDistance));
        Vec3 playerPos = mc.player.position();
        Vec3 anchor = new Vec3(
                playerPos.x - Math.sin(playerYaw) * distance,
                playerPos.y + mc.player.getEyeHeight() + 0.18,
                playerPos.z + Math.cos(playerYaw) * distance
        );

        // Match LyricsZymu's ray-clearance placement: stop the floating lyric
        // just before the first solid surface instead of drawing it through walls.
        Vec3 rayStart = mc.player.getEyePosition();
        Vec3 rayDelta = anchor.subtract(rayStart);
        double rayLength = rayDelta.length();
        if (rayLength > 0.001) {
            var obstruction = mc.level.clip(new ClipContext(
                    rayStart, anchor, ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, mc.player));
            if (obstruction.getType() == HitResult.Type.BLOCK) {
                double clearDistance = rayStart.distanceTo(obstruction.getLocation()) - 0.28;
                if (clearDistance < 1.0) return;
                anchor = rayStart.add(rayDelta.scale(Math.min(1.0, clearDistance / rayLength)));
            }
        }

        long lineStart = document.synchronizedLyrics() ? active.timeMs()
                : (long) activeIndex * Math.max(1L, (track.durationMs() > 0L
                ? track.durationMs() : document.lines().size() * 4_000L) / document.lines().size());
        long lineEnd = activeIndex + 1 < document.lines().size()
                ? (document.synchronizedLyrics() ? document.lines().get(activeIndex + 1).timeMs()
                : (long) (activeIndex + 1) * Math.max(1L, (track.durationMs() > 0L
                ? track.durationMs() : document.lines().size() * 4_000L) / document.lines().size()))
                : lineStart + 5_000L;
        float fadeIn = Math.min(1.0f, Math.max(0.0f, (position - lineStart) / 260.0f));
        float fadeOut = lineEnd > lineStart
                ? Math.min(1.0f, Math.max(0.0f, (lineEnd - position) / 240.0f)) : 1.0f;
        int opacity = Math.round(255.0f * Math.min(fadeIn, fadeOut) * playbackFade
                * (cfg.lyricsOpacity / 100.0f));
        float bob = cfg.lyricsStyleAnimation
                ? (float) Math.sin(System.currentTimeMillis() / 520.0) * 0.035f : 0.0f;
        // Use the song's detected beat grid instead of a fixed, arbitrary tempo.
        // The confidence-weighted pulse naturally stays subtle when timing is uncertain.
        float beat = cfg.lyricsBeatPulse ? document.beatPulse(position) : 0.0f;
        float colorDrift = cfg.lyricsStyleAnimation
                ? (float) (0.5 + 0.5 * Math.sin(nowNanos / 1_700_000_000.0)) : 0.0f;
        int baseAccent = cfg.lyricsAccentColor & 0xFFFFFF;
        int dynamicAccent = cfg.lyricsStyleAnimation
                ? blendRgb(baseAccent, 0xE58BFF, colorDrift * 0.34f) : baseAccent;
        if (cfg.lyricsBeatGlow && beat > 0.01f) {
            dynamicAccent = blendRgb(dynamicAccent, 0xFFFFFF, Math.min(0.35f, beat * 0.25f));
        }
        int accent = withAlpha(0xFF000000 | dynamicAccent, opacity);
        worldGlowColor = cfg.lyricsGlowColor == -1
                ? blendRgb(dynamicAccent, 0xF7C7FF, 0.35f) : cfg.lyricsGlowColor & 0xFFFFFF;
        if (cfg.lyricsBeatGlow && beat > 0.01f) {
            worldGlowColor = blendRgb(worldGlowColor, 0xFFFFFF, Math.min(0.30f, beat * 0.22f));
        }
        worldGlowAlpha = cfg.lyricsGlow
                ? Math.min(96, Math.round(opacity * (0.12f + beat * 0.18f)
                * (cfg.lyricsGlowStrength / 100.0f))) : 0;
        float scale = Math.max(0.6f, Math.min(1.6f, cfg.lyricsTextScale / 100.0f));

        var matrices = context.matrices();
        OrderedSubmitNodeCollector queue = context.commandQueue().order(0);
        matrices.pushPose();
        matrices.translate(anchor.x - cameraPos.x, anchor.y - cameraPos.y + bob,
                anchor.z - cameraPos.z);
        matrices.mulPose(camera.rotation());
        matrices.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0f));
        matrices.scale(-0.025f * scale, -0.025f * scale, 0.025f * scale);

        // Keep at most two lyric lines alive during a transition: the outgoing
        // line fades upward while the incoming line settles into the main position.
        if (!outgoingLineText.isEmpty() && lineTransition < 1.0f) {
            int outgoingWidth = glyphLayout(mc, outgoingLineText).totalWidth();
            matrices.pushPose();
            matrices.translate(-outgoingWidth / 2.0f, -5.0f, 0.0f);
            int outgoingOpacity = Math.round(opacity * (1.0f - lineTransition));
            if (cfg.lyricsCascadeExit) {
                drawCascadeFall(queue, matrices, mc, outgoingLineText, lineTransition, outgoingOpacity);
            } else {
                matrices.translate(0.0f, -lineTransition * 2.0f, 0.0f);
                submit(queue, matrices, mc, LyricsText.display(outgoingLineText),
                        withAlpha(0xFFBEB5D8, outgoingOpacity));
            }
            matrices.popPose();
        }

        int lineWidth = active.wordSynchronized() ? lineWidth(mc, active) : LyricsText.width(mc, active.text());
        matrices.pushPose();
        matrices.translate(-lineWidth / 2.0f, 8.0f - lineTransition * 3.0f, 0.0f);
        int incomingOpacity = Math.round(opacity * lineTransition);
        if (active.wordSynchronized()) drawLine(queue, matrices, mc, active, position, withAlpha(accent, lineTransition == 1.0f ? opacity : incomingOpacity), incomingOpacity);
        else {
            // Character cascade is Unicode code-point safe.
            drawCharacterReveal(queue, matrices, mc, LyricsText.display(active.text()), position - lineStart,
                    lineWidth, accent, incomingOpacity, track.playing());
        }
        matrices.popPose();

        String title = track.title();
        if (title.length() > 64) title = title.substring(0, 61) + "...";
        int titleWidth = LyricsText.width(mc, title);
        matrices.pushPose();
        matrices.translate(-titleWidth / 2.0f, -19.0f, 0.0f);
        // Keep the track title in sync with the lyric's pause/resume fade.
        // Previously it stayed fully opaque while the lyric body faded away.
        int titleOpacity = Math.round(opacity * (0.72f + 0.28f * playbackFade));
        submit(queue, matrices, mc, title, withAlpha(0xFFBFB4E8, titleOpacity));
        matrices.popPose();

        // Small orbiting light wisps echo LyricsZymu's fox-wisp ambience.
        // Keep the effect deterministic and text-queue based for Mobile GL compatibility.
        if (track.playing() && cfg.lyricsFoxWisps && cfg.lyricsStyleAnimation && opacity > 8) {
            drawFoxWisps(queue, matrices, mc, nowNanos, opacity, lineWidth);
        }

        matrices.popPose();
    }

    /** Floating musical-note ambience when a playing track has no available lyrics. */
    private static void renderMusicNotes(WorldRenderContext context, Minecraft mc) {
        Camera camera = mc.gameRenderer.getMainCamera();
        if (camera == null || !camera.isInitialized()) return;
        Vec3 cameraPos = camera.position();
        org.joml.Vector3f look = camera.rotation().transform(new org.joml.Vector3f(0.0f, 0.0f, 1.0f));
        Vec3 anchor = cameraPos.add(look.x * 3.4, look.y * 3.4 + 0.12, look.z * 3.4);
        float phase = System.nanoTime() / 1_000_000_000.0f;
        int alpha = Math.round(210.0f * (NebulaConfig.get().lyricsOpacity / 100.0f));
        int accent = NebulaConfig.get().lyricsAccentColor & 0xFFFFFF;
        String[] notes = {"♪", "♫", "♬"};
        var matrices = context.matrices();
        OrderedSubmitNodeCollector queue = context.commandQueue().order(0);
        matrices.pushPose();
        matrices.translate(anchor.x - cameraPos.x, anchor.y - cameraPos.y, anchor.z - cameraPos.z);
        matrices.mulPose(camera.rotation());
        matrices.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180.0f));
        matrices.scale(-0.035f, -0.035f, 0.035f);
        for (int i = 0; i < notes.length; i++) {
            float x = (float) Math.sin(phase * 0.75f + i * 2.1f) * (18.0f + i * 7.0f);
            float y = (float) Math.sin(phase * 1.25f + i * 1.8f) * 7.0f - i * 9.0f;
            int moteAlpha = Math.round(alpha * (0.62f + 0.30f * (float) (0.5 + 0.5 * Math.sin(phase * 2.0f + i))));
            matrices.pushPose();
            matrices.translate(x, y, 0.0f);
            matrices.scale(0.8f + i * 0.12f, 0.8f + i * 0.12f, 1.0f);
            submit(queue, matrices, mc, notes[i], withAlpha(accent, moteAlpha));
            matrices.popPose();
        }
        matrices.popPose();
    }
    private static void drawFoxWisps(OrderedSubmitNodeCollector queue,
                                     com.mojang.blaze3d.vertex.PoseStack matrices,
                                     Minecraft mc, long nowNanos, int opacity, int lineWidth) {
        // Four motes retain the orbiting ambience while reducing per-frame text submissions on mobile GPUs.
        final int moteCount = 4;
        float phase = nowNanos / 850_000_000.0f;
        float spread = Math.max(30.0f, Math.min(92.0f, lineWidth * 0.5f + 24.0f));
        for (int i = 0; i < moteCount; i++) {
            float angle = phase * (0.72f + i * 0.035f) + (float) (Math.PI * 2.0 * i / moteCount);
            float radius = spread * (0.72f + 0.18f * (float) Math.sin(phase * 1.35f + i));
            float x = (float) Math.cos(angle) * radius;
            float y = -3.0f + (float) Math.sin(angle * 1.17f) * (8.0f + (i % 3) * 3.0f);
            float twinkle = 0.45f + 0.55f * (float) Math.sin(phase * 2.1f + i * 1.7f);
            int alpha = Math.round(opacity * (0.18f + 0.34f * twinkle));
            int color = (i % 2 == 0) ? 0xFFE7C8FF : 0xFFB9A6FF;
            String glyph = (i % 3 == 0) ? "✧" : "·";
            matrices.pushPose();
            matrices.translate(x, y, 0.0f);
            matrices.scale(i % 3 == 0 ? 0.82f : 1.0f, i % 3 == 0 ? 0.82f : 1.0f, 1.0f);
            submit(queue, matrices, mc, glyph, withAlpha(color, alpha));
            matrices.popPose();
        }
    }

    private static GlyphLayout glyphLayout(Minecraft mc, String value) {
        String cacheKey = NebulaConfig.get().lyricsFontId + ":" + value;
        return CASCADE_LAYOUT_CACHE.computeIfAbsent(cacheKey, ignored -> {
            String text = value;
            int count = text.codePointCount(0, text.length());
            String[] glyphs = new String[count];
            int[] widths = new int[count];
            int totalWidth = 0;
            int offset = 0;
            for (int i = 0; i < count; i++) {
                int next = text.offsetByCodePoints(offset, 1);
                glyphs[i] = text.substring(offset, next);
                widths[i] = LyricsText.width(mc, glyphs[i]);
                totalWidth += widths[i];
                offset = next;
            }
            return new GlyphLayout(glyphs, widths, totalWidth);
        });
    }

    private static void drawCascadeFall(OrderedSubmitNodeCollector queue,
                                        com.mojang.blaze3d.vertex.PoseStack matrices,
                                        Minecraft mc, String value, float progress, int baseOpacity) {
        if (value == null || value.isEmpty() || baseOpacity <= 0) return;
        GlyphLayout layout = glyphLayout(mc, value);
        int count = layout.glyphs().length;
        int x = 0;
        for (int i = 0; i < count; i++) {
            String character = layout.glyphs()[i];
            // Each glyph starts falling a little after the previous one, producing
            // the source renderer's cascading exit rather than a rigid whole-line fade.
            float stagger = count <= 1 ? 0.0f : (float) i / count * 0.48f;
            float local = Math.max(0.0f, Math.min(1.0f,
                    (progress - stagger) / Math.max(0.001f, 1.0f - stagger)));
            if (local > 0.0f) {
                float drop = local * local * 8.0f;
                int alpha = Math.round(baseOpacity * (1.0f - local));
                matrices.pushPose();
                matrices.translate(x, drop, 0.0f);
                submit(queue, matrices, mc, character, withAlpha(0xFFBEB5D8, alpha));
                matrices.popPose();
            } else {
                matrices.pushPose();
                matrices.translate(x, 0.0f, 0.0f);
                submit(queue, matrices, mc, character, withAlpha(0xFFBEB5D8, baseOpacity));
                matrices.popPose();
            }
            x += layout.widths()[i];
        }
    }

    private static void drawCharacterReveal(OrderedSubmitNodeCollector queue,
                                             com.mojang.blaze3d.vertex.PoseStack matrices,
                                             Minecraft mc, String value, long elapsedMs,
                                             int totalWidth, int color, int opacity, boolean playing) {
        if (value == null || value.isEmpty() || elapsedMs <= 0L || opacity <= 0) return;
        GlyphLayout layout = glyphLayout(mc, value);
        int count = layout.glyphs().length;
        long duration = Math.max(75L, Math.min(200L, count * 12L));
        float progress = Math.min(1.0f, (float) elapsedMs / duration);
        float visibleCount = count * progress;
        int complete = Math.min(count, (int) visibleCount);
        float partial = visibleCount - complete;
        int visibleWidth = 0;
        for (int i = 0; i < complete; i++) visibleWidth += layout.widths()[i];
        if (complete < count && partial > 0.0f) visibleWidth += layout.widths()[complete];

        int x = Math.round((totalWidth - visibleWidth) * 0.5f);
        long characterDelayMs = Math.max(1L, duration / Math.max(1, count));
        for (int i = 0; i < complete; i++) {
            String glyph = layout.glyphs()[i];
            int glyphWidth = layout.widths()[i];
            long characterAgeMs = elapsedMs - i * characterDelayMs;
            float pulse = playing && characterAgeMs >= 0L && characterAgeMs < 70L
                    ? (float) Math.sin((characterAgeMs / 70.0f) * Math.PI) : 0.0f;
            float glyphScale = 1.0f + pulse * 0.12f;
            matrices.pushPose();
            // Pulse around the glyph center so the reveal animation never
            // changes the measured line width or shifts neighboring characters.
            matrices.translate(x + glyphWidth * 0.5f, -pulse * 1.2f, 0.0f);
            matrices.scale(glyphScale, glyphScale, 1.0f);
            matrices.translate(-glyphWidth * 0.5f, 0.0f, 0.0f);
            submit(queue, matrices, mc, glyph, color);
            matrices.popPose();
            x += glyphWidth;
        }
        if (complete < count && partial > 0.0f) {
            String glyph = layout.glyphs()[complete];
            int glyphWidth = layout.widths()[complete];
            float pop = 0.72f + 0.28f * partial;
            matrices.pushPose();
            matrices.translate(x + glyphWidth * (1.0f - pop) * 0.5f, -2.0f * (1.0f - partial), 0.0f);
            matrices.scale(pop, pop, 1.0f);
            submit(queue, matrices, mc, glyph, withAlpha(color, Math.round(opacity * (0.55f + 0.45f * partial))));
            matrices.popPose();
        }
    }

    private static int lineWidth(Minecraft mc, LyricLine line) {
        int width = 0;
        LyricWord previous = null;
        for (LyricWord word : line.words()) {
            if (previous != null && needsSpace(LyricsText.display(previous.text()), LyricsText.display(word.text()))) width += LyricsText.width(mc, " ");
            width += LyricsText.width(mc, word.text());
            previous = word;
        }
        return width;
    }

    private static void drawLine(OrderedSubmitNodeCollector queue,
                                 com.mojang.blaze3d.vertex.PoseStack matrices,
                                 Minecraft mc, LyricLine line, long position, int accent, int opacity) {
        int x = 0;
        int spaceWidth = LyricsText.width(mc, " ");
        LyricWord previous = null;
        for (LyricWord word : line.words()) {
            String value = LyricsText.display(word.text());
            if (previous != null && needsSpace(previous.text(), value)) x += spaceWidth;

            int wordWidth = LyricsText.width(mc, value);
            float wordProgress = word.endMs() > word.startMs()
                    ? Math.max(0.0f, Math.min(1.0f,
                    (float) (position - word.startMs()) / (float) (word.endMs() - word.startMs())))
                    : (position >= word.endMs() ? 1.0f : 0.0f);
            int count = value.codePointCount(0, value.length());
            int split = value.offsetByCodePoints(0, Math.min(count, Math.round(count * wordProgress)));
            String sung = value.substring(0, split);
            String pending = value.substring(split);
            // Reuse the measured word width at either endpoint; only measure a
            // substring while the karaoke fill is actually crossing the word.
            int sungWidth = split == 0 ? 0 : split == value.length()
                    ? wordWidth : LyricsText.width(mc, sung);

            // Give each word a brief onset pulse, then let it settle at its
            // normal size while karaoke highlighting continues across the word.
            float pulseProgress = Math.min(1.0f, wordProgress / 0.22f);
            float pulseEnvelope = wordProgress > 0.0f && wordProgress < 0.22f
                    ? (float) Math.sin(pulseProgress * Math.PI) * (1.0f - pulseProgress * 0.35f)
                    : 0.0f;
            float pop = 1.0f + pulseEnvelope * 0.085f;
            matrices.pushPose();
            matrices.translate(x + wordWidth * 0.5f, 0.0f, 0.0f);
            matrices.scale(pop, pop, 1.0f);
            matrices.translate(-wordWidth * 0.5f, 0.0f, 0.0f);
            submit(queue, matrices, mc, sung, accent);
            matrices.translate(sungWidth, 0.0f, 0.0f);
            submit(queue, matrices, mc, pending, withAlpha(0xFFE4E0F4, opacity));
            matrices.popPose();
            x += wordWidth;
            previous = word;
        }
    }

    private static void submit(OrderedSubmitNodeCollector queue,
                               com.mojang.blaze3d.vertex.PoseStack matrices,
                               Minecraft mc, String value, int color) {
        if (value == null || value.isEmpty()) return;
        String cacheKey = NebulaConfig.get().lyricsFontId + ":" + value;
        FormattedCharSequence orderedText = TEXT_CACHE.computeIfAbsent(
                cacheKey, ignored -> LyricsText.component(value).getVisualOrderText());
        // Two diagonal keyline passes preserve edge contrast at half the old
        // outline submission cost, which matters when rendering per-character karaoke.
        int codePointCount = value.codePointCount(0, value.length());
        int outlineAlpha = Math.min(150, Math.round(((color >>> 24) & 255) * 0.58f));
        // Per-character reveals and decorative motes are already tiny; omit
        // their two keyline nodes and keep outlines for readable multi-glyph text.
        if (outlineAlpha > 0 && codePointCount > 1) {
            int outline = withAlpha(0xFF171020, outlineAlpha);
            float edge = 0.72f;
            submitOffset(queue, matrices, orderedText, -edge, -edge, outline);
            submitOffset(queue, matrices, orderedText, edge, edge, outline);
        }
        // Skip halo submissions for single glyphs (character reveals and wisps);
        // keep it for words and full lyric strings where the glow is perceptible.
        if (worldGlowAlpha > 0 && codePointCount > 1) {
            submitOffset(queue, matrices, orderedText, 0.45f, 0.35f,
                    withAlpha(worldGlowColor, Math.min(worldGlowAlpha, 40)));
        }
        queue.submitText(matrices, 0.0f, 0.0f, orderedText, true,
                Font.DisplayMode.POLYGON_OFFSET, FULL_BRIGHT, color, 0, 0);
    }

    private static void submitOffset(OrderedSubmitNodeCollector queue,
                                     com.mojang.blaze3d.vertex.PoseStack matrices,
                                     net.minecraft.util.FormattedCharSequence text,
                                     float x, float y, int color) {
        matrices.pushPose();
        matrices.translate(x, y, 0.0f);
        queue.submitText(matrices, 0.0f, 0.0f, text, true,
                Font.DisplayMode.POLYGON_OFFSET, FULL_BRIGHT, color, 0, 0);
        matrices.popPose();
    }

    private static float wrapDegrees(float degrees) {
        float wrapped = degrees % 360.0f;
        if (wrapped >= 180.0f) wrapped -= 360.0f;
        if (wrapped < -180.0f) wrapped += 360.0f;
        return wrapped;
    }

    private static float approach(float value, float target, float amount) {
        if (value < target) return Math.min(target, value + amount);
        return Math.max(target, value - amount);
    }

    private static int blendRgb(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int r = Math.round(((from >> 16) & 255) * (1.0f - t) + ((to >> 16) & 255) * t);
        int g = Math.round(((from >> 8) & 255) * (1.0f - t) + ((to >> 8) & 255) * t);
        int b = Math.round((from & 255) * (1.0f - t) + (to & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    private static boolean needsSpace(String left, String right) {
        return !containsCjk(left) && !containsCjk(right);
    }

    private static boolean containsCjk(String value) {
        // Avoid creating an IntStream/lambda for every adjacent word pair.
        // Iterate by Unicode code point so supplementary characters remain safe.
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            if ((codePoint >= 0x4E00 && codePoint <= 0x9FFF)
                    || (codePoint >= 0xAC00 && codePoint <= 0xD7AF)
                    || (codePoint >= 0x3040 && codePoint <= 0x30FF)
                    || (codePoint >= 0xF900 && codePoint <= 0xFAFF)
                    || (codePoint >= 0x20000 && codePoint <= 0x2FA1F)) {
                return true;
            }
            offset += Character.charCount(codePoint);
        }
        return false;
    }
}
