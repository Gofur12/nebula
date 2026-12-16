package dev.nebula.client.music.lyrics;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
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
import java.util.HashSet;
import java.util.Set;
import org.joml.Quaternionf;

/**
 * Nebula-owned world-space lyrics pass for WORLD_3D.
 * Uses the shared immutable playback snapshot; it never owns playback state.
 */
public final class WorldSpaceLyricsRenderer {
    private static boolean initialized;
    private static String cachedTrackId;
    private static long lastProgressMs = -1L;
    private static final Map<Long, Placement> placements = new LinkedHashMap<>();
    private static final Map<Long, SkyOrientation> skyOrientations = new LinkedHashMap<>();
    private static long lastSkyFrameNs;
    private static final KineticParticle[] kineticParticles = new KineticParticle[42];
    private static int kineticParticleCursor;
    private static final Set<Long> kineticRevealParticles = new HashSet<>();
    private static final Set<Long> kineticExitParticles = new HashSet<>();
    private static long lastKineticParticleEmitMs;
    private static long lastKineticParticleUpdateNs;
    private static boolean kineticAnchorInitialized;
    private static double kineticAnchorX, kineticAnchorY, kineticAnchorZ;
    private static long lastKineticAnchorNs;
    private static final class KineticParticle {
        boolean active;
        float x, y, vx, vy, age, life, size;
        boolean star;
        int color;
    }


    private record Placement(double x, double y, double z, float fixedYaw) {}
    private record SkyChunk(int from, int to, float size, float offsetX, float offsetY,
                            float yawTilt, float roll) {}
    private static final class SkyOrientation {
        double yaw;
        double elevation;
        SkyOrientation(double yaw, double elevation) { this.yaw = yaw; this.elevation = elevation; }
    }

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
        LyricsStyleSettings.Style style = LyricsStyleSettings.Style.fromSourceName(config.lyricsStyle);
        boolean kineticWorld = style == LyricsStyleSettings.Style.KINETIC
                && lyrics != null
                && lyrics.kineticDimension == Dev.lyricszymu.config.LZConfig.KineticDimension.MODE_3D;
        if (lyrics == null || !lyrics.enabled || !lyrics.lyricsShown()
                || (style != LyricsStyleSettings.Style.WORLD_3D
                && style != LyricsStyleSettings.Style.SKY
                && style != LyricsStyleSettings.Style.FLOATING
                && !kineticWorld)) return;

        NowPlaying snapshot = NebulaClient.musicSnapshot();
        if (snapshot == null || !snapshot.hasTrack() || snapshot.lines.isEmpty()) {
            // A stopped or not-yet-loaded track ends the previous spatial
            // lifecycle. Do not carry its cached anchors into a later resume.
            cachedTrackId = null;
            lastProgressMs = -1L;
            placements.clear();
            skyOrientations.clear();
            clearKineticParticles();
            lastSkyFrameNs = 0L;
            resetKineticAnchor();
            return;
        }

        if (!java.util.Objects.equals(cachedTrackId, snapshot.trackId)) {
            cachedTrackId = snapshot.trackId;
            lastProgressMs = -1L;
            placements.clear();
            // AirLyrics.clear() resets the active SKY line on every song change.
            // Drop its camera-follow state too, so a new track never inherits
            // the previous track's smoothed azimuth/elevation.
            skyOrientations.clear();
            lastSkyFrameNs = 0L;
            clearKineticParticles();
            resetKineticAnchor();
        }

        long progress = snapshot.progressNow(lyrics.lyricOffsetMs);
        // Match the source renderer's seek-reset behavior: a backward seek
        // starts a fresh spatial-line lifecycle instead of reusing anchors
        // created for lines from the abandoned playback position.
        if (lastProgressMs >= 0L && progress < lastProgressMs - 1500L) {
            placements.clear();
            skyOrientations.clear();
            clearKineticParticles();
            lastSkyFrameNs = 0L;
            resetKineticAnchor();
        }
        lastProgressMs = progress;
        // AirLyrics evaluates SKY line selection and word timing 60 ms ahead
        // of the media clock; other spatial styles keep the unshifted clock.
        long renderProgress = style == LyricsStyleSettings.Style.SKY
                ? progress + 60L : progress;
        int lineIndex = snapshot.lineIndex(renderProgress);
        if (lineIndex < 0 || lineIndex >= snapshot.lines.size()) return;

        // LyricsZymu retires a line either when the next line starts or
        // 280 ms after its own end, then applies the selected exit animation.
        long nextStart = lineIndex + 1 < snapshot.lines.size()
                ? snapshot.lines.get(lineIndex + 1).timeMs() : Long.MAX_VALUE;
        long naturalExitAt = snapshot.lineEnd(lineIndex)
                + (style == LyricsStyleSettings.Style.SKY ? 400L
                : (kineticWorld ? 420L : (lyrics.world3dExitMode
                == Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.CASCADE_FALL ? 0L : 280L)));
        long currentExitAt = nextStart <= renderProgress ? nextStart
                : (renderProgress > naturalExitAt ? naturalExitAt : -1L);
        if (currentExitAt < 0L) {
            drawLine(context, mc, lyrics, snapshot, lineIndex, renderProgress,
                    0.0f, 1.0f, -1L);
        } else {
            long exitAge = renderProgress - currentExitAt;
            long exitDuration = exitDurationMs(lyrics,
                    snapshot.lines.get(lineIndex).text());
            if (exitAge <= exitDuration) {
                drawLine(context, mc, lyrics, snapshot, lineIndex, renderProgress,
                        0.0f, 1.0f, exitAge);
            }
        }

        // Keep the outgoing line alive while the incoming line starts. Its
        // exit clock begins at the incoming line's timestamp (not the previous
        // line's end), matching the source renderer's active-line lifecycle.
        if (lineIndex > 0) {
            long previousExitAt = snapshot.lines.get(lineIndex).timeMs();
            long exitAge = renderProgress - previousExitAt;
            String previousText = snapshot.lines.get(lineIndex - 1).text();
            long exitDuration = exitDurationMs(lyrics, previousText);
            if (exitAge >= 0L && exitAge <= exitDuration) {
                float verticalOffset = lyrics.world3dLayout
                        == Dev.lyricszymu.config.LZConfig.WorldLyricLayout.SINGLE_LINE ? 0.0f : 0.62f;
                drawLine(context, mc, lyrics, snapshot, lineIndex - 1, renderProgress,
                        verticalOffset, 0.72f, exitAge);
            }
        }
    }

    private static long exitDurationMs(Dev.lyricszymu.config.LZConfig lyrics, String text) {
        if (LyricsStyleSettings.Style.fromSourceName(NebulaConfig.get().lyricsStyle)
                == LyricsStyleSettings.Style.KINETIC
                && lyrics.kineticDimension == Dev.lyricszymu.config.LZConfig.KineticDimension.MODE_3D) {
            int words = Math.max(1, text.trim().split("\\s+").length);
            return (words - 1L) * 36L + 580L;
        }
        // AirLyrics (the source SKY renderer) holds outgoing sky lines for 520 ms.
        // Its visible fade/slide is 480 ms; retain that source lifecycle here.
        if (LyricsStyleSettings.Style.fromSourceName(NebulaConfig.get().lyricsStyle)
                == LyricsStyleSettings.Style.SKY) return 480L;
        boolean cascade = lyrics.world3dExitMode
                == Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.CASCADE_FALL;
        if (!cascade) return Math.round(300.0f / Math.max(0.3f, lyrics.animSpeed));
        int glyphs = Math.max(1, text.codePointCount(0, text.length()));
        float speed = Math.max(0.3f, lyrics.animSpeed);
        long stagger = Math.round(Math.min(20.0f, 175.0f / Math.max(1, glyphs - 1)) / speed);
        long fall = Math.round(210.0f / speed);
        return stagger * Math.max(0, glyphs - 1) + fall + 30L;
    }

    private static void drawLine(WorldRenderContext context, Minecraft mc,
                                  Dev.lyricszymu.config.LZConfig lyrics, NowPlaying snapshot,
                                  int lineIndex, long progress, float verticalOffset,
                                  float alphaMultiplier, long exitAgeMs) {
        NowPlaying.Line line = snapshot.lines.get(lineIndex);
        String text = line.text().trim();
        if (lyrics.allCaps) text = text.toUpperCase(java.util.Locale.ROOT);
        if (text.isEmpty() || alphaMultiplier <= 0.01f) return;

        Font font = mc.font;
        float scale = Math.max(0.5f, Math.min(2.0f, lyrics.lyricsScale));
        LyricsStyleSettings.Style style = LyricsStyleSettings.Style.fromSourceName(
                NebulaConfig.get().lyricsStyle);
        float heightOffset = Math.max(-6.0f, Math.min(12.0f, lyrics.floatHeight));
        if (style == LyricsStyleSettings.Style.SKY) heightOffset = 0.0f;
        if (style == LyricsStyleSettings.Style.SKY && exitAgeMs >= 0L) {
            // AirLyrics fades SKY lines with its own 480 ms cubic-out lifecycle;
            // it does not inherit the generic WORLD_3D drift and scale exit.
            float exitProgress = Math.max(0.0f, Math.min(1.0f, exitAgeMs / 480.0f));
            float remaining = 1.0f - exitProgress;
            alphaMultiplier *= remaining * remaining * remaining;
        } else if (exitAgeMs >= 0L
                && lyrics.world3dExitMode != Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.CASCADE_FALL) {
            float exitDuration = Math.max(1.0f, 300.0f / Math.max(0.3f, lyrics.animSpeed));
            float exitProgress = Math.max(0.0f, Math.min(1.0f, exitAgeMs / exitDuration));
            float eased = exitProgress * exitProgress * (3.0f - 2.0f * exitProgress);
            float easeOut = 1.0f - (float) Math.pow(1.0f - exitProgress, 3.0);
            alphaMultiplier *= 1.0f - eased;
            heightOffset += 0.22f * scale * easeOut;
            scale *= 1.0f - 0.14f * exitProgress * exitProgress;
        }
        Vec3 cameraPosition = mc.gameRenderer.getMainCamera().position();
        Placement placement = placement(mc, lyrics, snapshot, lineIndex, style, exitAgeMs >= 0L);
        double worldX = placement.x();
        double worldY = placement.y() + heightOffset + verticalOffset;
        double worldZ = placement.z();

        var pose = context.matrices();
        pose.pushPose();
        pose.translate(-cameraPosition.x, -cameraPosition.y, -cameraPosition.z);
        pose.translate(worldX, worldY, worldZ);
        Vec3 toCamera = cameraPosition.subtract(worldX, worldY, worldZ);
        double horizontalDistance = Math.sqrt(toCamera.x * toCamera.x + toCamera.z * toCamera.z);
        float billboardYaw;
        float billboardPitch;
        if (style == LyricsStyleSettings.Style.KINETIC || lyrics.world3dFollowCamera
                || (style == LyricsStyleSettings.Style.SKY && !lyrics.viewLock)) {
            billboardYaw = horizontalDistance < 1.0E-4
                    ? placement.fixedYaw() : (float) Math.atan2(toCamera.x, toCamera.z);
            billboardPitch = horizontalDistance < 1.0E-4
                    ? 0.0f : (float) Math.atan2(-toCamera.y, horizontalDistance);
            billboardPitch = Math.max(-0.85f, Math.min(0.85f, billboardPitch));
        } else {
            double facing = Math.sin(placement.fixedYaw()) * toCamera.x
                    + Math.cos(placement.fixedYaw()) * toCamera.z;
            billboardYaw = facing < 0.0
                    ? placement.fixedYaw() + (float) Math.PI : placement.fixedYaw();
            billboardPitch = 0.0f;
        }
        pose.mulPose(new Quaternionf().rotationYXZ(billboardYaw, billboardPitch, 0.0f));
        float worldScale = (style == LyricsStyleSettings.Style.KINETIC ? 0.021f : 0.025f)
                * (style == LyricsStyleSettings.Style.KINETIC
                ? Math.max(0.55f, Math.min(2.25f, lyrics.lyricsScale)) * 1.32f : scale)
                * (verticalOffset == 0.0f ? 1.0f : 0.72f);
        pose.scale(-worldScale, -worldScale, worldScale);

        int color = style == LyricsStyleSettings.Style.KINETIC
                ? resolveKineticColor(lyrics) : resolveColor(lyrics);
        int alpha = Math.max(0, Math.min(255,
                Math.round(lyrics.textOpacity * 255.0f * alphaMultiplier)));
        int background = lyrics.showUnderground ? 0 : ((alpha / 3) << 24) | 0x00080012;
        Font.DisplayMode displayMode = lyrics.showUnderground
                ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL;

        // Draw individual Unicode code points, retaining source word timestamps.
        // Each glyph gets the same short pop-in window as the original source renderer.
        String[] words = line.words();
        if (words.length == 0) words = text.split(" ", -1);
        long[] wordStarts = line.wordTimes();
        long[] wordEnds = line.wordEnds();
        long lineEnd = snapshot.lineEnd(lineIndex);
        long lineDuration = Math.max(260L, lineEnd - line.timeMs());
        float emScale = Math.max(0.55f, Math.min(1.8f, lyrics.lyricsScale));
        NebulaFont fontFamily = NebulaFont.byId(lyrics.font);
        float glyphHeight = font.lineHeight;
        int wordCount = words.length;
        float[] wordWidths = new float[wordCount];
        float[] wordScales = new float[wordCount];
        float[] wordX = new float[wordCount];
        float[] wordY = new float[wordCount];
        boolean singleLine = style == LyricsStyleSettings.Style.KINETIC
                || lyrics.world3dLayout == Dev.lyricszymu.config.LZConfig.WorldLyricLayout.SINGLE_LINE
                || (style == LyricsStyleSettings.Style.SKY && lyrics.skyWords);
        float spaceWidth = Math.max(1.0f, font.width(FontManager.styled(" ", fontFamily)));
        float totalWidth = 0.0f;
        for (int w = 0; w < wordCount; w++) {
            wordWidths[w] = font.width(FontManager.styled(words[w] == null ? "" : words[w], fontFamily));
            // AirLyrics SKY chunks use a uniform font scale per chunk;
            // the enlarged first-word treatment belongs to the generic multi-line
            // world layout, not to SKY's independently centered word groups.
            wordScales[w] = singleLine || style == LyricsStyleSettings.Style.SKY
                    ? 1.0f : (w == 0 ? 1.9f : 1.0f);
            totalWidth += wordWidths[w] * wordScales[w];
            if (w > 0) totalWidth += spaceWidth;
        }

        if (singleLine) {
            float maxWidth = style == LyricsStyleSettings.Style.KINETIC ? 185.0f : 240.0f;
            float fit = totalWidth > maxWidth ? Math.max(0.32f, maxWidth / totalWidth) : 1.0f;
            totalWidth = 0.0f;
            for (int w = 0; w < wordCount; w++) {
                wordScales[w] *= fit;
                totalWidth += wordWidths[w] * wordScales[w];
                if (w > 0) totalWidth += spaceWidth * fit;
            }
            float x = -totalWidth * 0.5f;
            for (int w = 0; w < wordCount; w++) {
                float width = wordWidths[w] * wordScales[w];
                wordX[w] = x + width * 0.5f;
                wordY[w] = 0.0f;
                x += width + spaceWidth * wordScales[w];
            }
        } else if (wordCount == 1) {
            wordX[0] = 0.0f;
            wordY[0] = 0.0f;
        } else {
            wordX[0] = 0.0f;
            wordY[0] = 0.62f * glyphHeight;
            float maxRowWidth = 7.6f * glyphHeight;
            java.util.ArrayList<int[]> rows = new java.util.ArrayList<>();
            int rowStart = 1;
            float rowWidth = 0.0f;
            for (int w = 1; w < wordCount; w++) {
                float add = wordWidths[w] * wordScales[w] + (w > rowStart ? spaceWidth : 0.0f);
                if (w > rowStart && rowWidth + add > maxRowWidth) {
                    rows.add(new int[]{rowStart, w});
                    rowStart = w;
                    rowWidth = wordWidths[w];
                } else {
                    rowWidth += add;
                }
            }
            rows.add(new int[]{rowStart, wordCount});
            for (int row = 0; row < rows.size(); row++) {
                int from = rows.get(row)[0], to = rows.get(row)[1];
                float rowWidthTotal = 0.0f;
                for (int w = from; w < to; w++) {
                    rowWidthTotal += wordWidths[w] * wordScales[w];
                    if (w > from) rowWidthTotal += spaceWidth;
                }
                float x = -rowWidthTotal * 0.5f;
                float y = rows.size() == 1 ? -0.62f * glyphHeight
                        : (-0.5f - row * 0.96f) * glyphHeight;
                for (int w = from; w < to; w++) {
                    float width = wordWidths[w] * wordScales[w];
                    wordX[w] = x + width * 0.5f;
                    wordY[w] = y;
                    x += width + spaceWidth;
                }
            }
        }

        SkyChunk[] skyChunks = style == LyricsStyleSettings.Style.SKY
                ? buildSkyChunks(words, wordWidths, spaceWidth, line.timeMs(), glyphHeight,
                        mc, lyrics, placement, worldScale)
                : new SkyChunk[0];
        int[] skyChunkForWord = new int[wordCount];
        java.util.Arrays.fill(skyChunkForWord, -1);
        for (int chunkIndex = 0; chunkIndex < skyChunks.length; chunkIndex++) {
            SkyChunk chunk = skyChunks[chunkIndex];
            for (int word = chunk.from(); word < chunk.to() && word < wordCount; word++) {
                skyChunkForWord[word] = chunkIndex;
            }
        }
        if (skyChunks.length > 0) {
            // AirLyrics centers each chunk independently; do not retain the
            // full-line X offsets from the generic SKY word layout.
            for (SkyChunk chunk : skyChunks) {
                float chunkWidth = 0.0f;
                for (int word = chunk.from(); word < chunk.to() && word < wordCount; word++) {
                    chunkWidth += wordWidths[word] * wordScales[word]
                            + (word > chunk.from() ? spaceWidth * wordScales[word] : 0.0f);
                }
                float localX = -chunkWidth * 0.5f;
                for (int word = chunk.from(); word < chunk.to() && word < wordCount; word++) {
                    float scaledWidth = wordWidths[word] * wordScales[word];
                    wordX[word] = localX + scaledWidth * 0.5f;
                    wordY[word] = 0.0f;
                    localX += scaledWidth + spaceWidth * wordScales[word];
                }
            }
        }

        int glyphIndex = 0;
        int totalGlyphs = Math.max(1, text.codePointCount(0, text.length()));
        for (int wordIndex = 0; wordIndex < wordCount; wordIndex++) {
            String word = words[wordIndex] == null ? "" : words[wordIndex];
            if (word.isEmpty()) continue;
            long revealAt = wordStarts != null && wordIndex < wordStarts.length
                    && wordStarts[wordIndex] >= line.timeMs()
                    ? wordStarts[wordIndex]
                    : line.timeMs() + (lineDuration * 8L / 10L) * wordIndex / Math.max(1, wordCount);
            long wordEnd = wordEnds != null && wordIndex < wordEnds.length
                    && wordEnds[wordIndex] > revealAt
                    ? wordEnds[wordIndex]
                    : Math.min(lineEnd, revealAt + Math.max(180L, lineDuration / Math.max(1, wordCount)));
            long particleKey = line.timeMs() * 65_536L + wordIndex;
            if (style == LyricsStyleSettings.Style.KINETIC && exitAgeMs < 0L
                    && progress >= revealAt && kineticRevealParticles.add(particleKey)) {
                double seed = unitHash(particleKey + 0x51EDL);
                spawnKineticParticle(wordX[wordIndex], wordY[wordIndex],
                        seed > 0.55, particleColor(lyrics, seed), seed);
            }
            if (style == LyricsStyleSettings.Style.KINETIC && exitAgeMs >= wordIndex * 36L
                    && (wordIndex & 1) == 0 && kineticExitParticles.add(particleKey)) {
                double seed = unitHash(particleKey + 0xD057L);
                spawnKineticParticle(wordX[wordIndex], wordY[wordIndex],
                        false, particleColor(lyrics, seed), seed);
            }
            float glyphCursor = wordX[wordIndex] - wordWidths[wordIndex] * wordScales[wordIndex] * 0.5f;
            int offset = 0;
            while (offset < word.length()) {
                int codePoint = word.codePointAt(offset);
                String glyph = new String(Character.toChars(codePoint));
                int glyphWidth = font.width(FontManager.styled(glyph, fontFamily));
                float localAge = progress - revealAt;
                boolean kinetic = style == LyricsStyleSettings.Style.KINETIC;
                boolean sky = style == LyricsStyleSettings.Style.SKY;
                float popDuration = kinetic ? 400.0f : sky ? 450.0f
                        : Math.max(75.0f, Math.min(200.0f, (wordEnd - revealAt) * 0.36f));
                boolean kineticExit = kinetic && exitAgeMs >= 0L;
                float pop = kineticExit ? 1.0f : Math.max(0.0f, Math.min(1.0f, localAge / popDuration));
                if (pop > 0.0f) {
                    float eased = 1.0f - (float) Math.pow(1.0f - pop, 3.0);
                    float back = kinetic || sky ? 1.0f : (float) (0.42 + 0.58 * easeOutBack(pop));
                    float revealLift = sky && !kineticExit ? (1.0f - eased) * 3.0f : 0.0f;
                    if (kinetic && !kineticExit) {
                        float revealSeconds = Math.max(0.0f, localAge) / 1000.0f;
                        float bounce = -(float) Math.sin(revealSeconds * 13.5f)
                                * (float) Math.exp(-5.4f * revealSeconds) * 5.2f;
                        float wobble = (float) Math.sin(System.currentTimeMillis() / 1000.0 * 3.0
                                - wordIndex * 0.62 + (line.timeMs() & 1L) * 1.4) * 1.35f;
                        revealLift = (1.0f - eased) * 8.5f + bounce + wobble;
                        if (progress >= revealAt && progress <= wordEnd + 90L) {
                            float pulse = Math.max(0.0f, Math.min(1.0f, localAge / 220.0f));
                            back *= 1.0f + 0.075f * (float) Math.sin(pulse * Math.PI * 0.5);
                        }
                    }
                    float glyphAlpha = alpha * eased;
                    float fall = revealLift;
                    float scatterX = 0.0f;
                    if (kineticExit) {
                        float exitProgress = Math.max(0.0f, Math.min(1.0f,
                                (exitAgeMs - wordIndex * 36.0f) / 580.0f));
                        float seedX = (float) (unitHash(line.timeMs() * 31L + wordIndex * 97L + 11L) - 0.5);
                        float seedY = (float) unitHash(line.timeMs() * 31L + wordIndex * 97L + 23L);
                        float easedExit = exitProgress * exitProgress;
                        scatterX = seedX * 34.0f * exitProgress * 0.65f;
                        fall = -((18.0f + seedY * 24.0f) * exitProgress * 0.65f)
                                - 10.0f * easedExit;
                        glyphAlpha *= 1.0f - easedExit;
                        back *= 1.0f - 0.1f * exitProgress;
                    }
                    if (exitAgeMs >= 0L
                            && style != LyricsStyleSettings.Style.KINETIC
                            && lyrics.world3dExitMode == Dev.lyricszymu.config.LZConfig.WorldLyricExitMode.CASCADE_FALL) {
                        float stagger = totalGlyphs <= 1 ? 0.0f
                                : Math.min(20.0f, 175.0f / (totalGlyphs - 1));
                        float fallProgress = Math.max(0.0f, Math.min(1.0f,
                                (exitAgeMs - glyphIndex * stagger) / 210.0f));
                        if (fallProgress >= 1.0f) {
                            glyphCursor += glyphWidth * wordScales[wordIndex];
                            glyphIndex++;
                            offset += Character.charCount(codePoint);
                            continue;
                        }
                        glyphAlpha *= 1.0f - fallProgress * fallProgress * fallProgress;
                        fall = 1.15f * glyphHeight * fallProgress * fallProgress;
                        back *= 1.0f - 0.12f * fallProgress;
                    }
                    if (glyphAlpha >= 4.0f) {
                        pose.pushPose();
                        int chunkIndex = skyChunkForWord[wordIndex];
                        if (chunkIndex >= 0) {
                            SkyChunk chunk = skyChunks[chunkIndex];
                            pose.translate(chunk.offsetX(), chunk.offsetY(), 0.0f);
                            pose.mulPose(new Quaternionf().rotationYXZ(
                                    chunk.yawTilt(), 0.0f, chunk.roll()));
                        }
                        pose.translate(glyphCursor + scatterX, wordY[wordIndex] + fall, 0.0f);
                        float glyphScale = emScale * wordScales[wordIndex] * back
                                * (chunkIndex >= 0 ? skyChunks[chunkIndex].size() : 1.0f);
                        pose.scale(glyphScale, glyphScale, glyphScale);
                        int glyphColor = ((int) glyphAlpha << 24) | (color & 0x00FFFFFF);
                        // Match LyricsZymu's configurable world-text shadow: mode 1
                        // draws one offset pass; mode 2 draws two progressively offset
                        // passes. A configured shadowColor overrides the source fallback.
                        int shadowMode = Math.max(0, Math.min(2, lyrics.textShadow));
                        int shadowRgb = lyrics.shadowColor != 0
                                ? lyrics.shadowColor & 0x00FFFFFF
                                : (lyrics.textStyle == Dev.lyricszymu.config.LZConfig.TextStyle.CLEAN
                                ? 0x00161A26 : darkenRgb(color, 0.75f));
                        float shadowUnit = font.lineHeight * 0.055f;
                        if (shadowMode == 1) {
                            pose.pushPose();
                            pose.translate(shadowUnit * 0.6f, shadowUnit, 0.01f);
                            font.drawInBatch(FontManager.styled(glyph, fontFamily), 0.0f, 0.0f,
                                    ((int) glyphAlpha << 24) | shadowRgb, false, pose.last().pose(),
                                    context.consumers(), displayMode, background, 0xF000F0);
                            pose.popPose();
                        } else if (shadowMode == 2) {
                            pose.pushPose();
                            pose.translate(shadowUnit * 1.3f, shadowUnit * 2.0f, 0.01f);
                            font.drawInBatch(FontManager.styled(glyph, fontFamily), 0.0f, 0.0f,
                                    ((int) glyphAlpha << 24) | shadowRgb, false, pose.last().pose(),
                                    context.consumers(), displayMode, background, 0xF000F0);
                            pose.popPose();
                            pose.pushPose();
                            pose.translate(shadowUnit * 0.7f, shadowUnit * 1.1f, 0.01f);
                            font.drawInBatch(FontManager.styled(glyph, fontFamily), 0.0f, 0.0f,
                                    ((int) glyphAlpha << 24) | shadowRgb, false, pose.last().pose(),
                                    context.consumers(), displayMode, background, 0xF000F0);
                            pose.popPose();
                        }
                        font.drawInBatch(FontManager.styled(glyph, fontFamily), 0.0f, 0.0f, glyphColor, false,
                                pose.last().pose(), context.consumers(), displayMode, background, 0xF000F0);
                        pose.popPose();
                    }
                }
                glyphCursor += glyphWidth * wordScales[wordIndex];
                glyphIndex++;
                offset += Character.charCount(codePoint);
            }
        }


        if (style == LyricsStyleSettings.Style.KINETIC && exitAgeMs < 0L) {
            renderKineticWorldParticles(lyrics, line, text, words, wordStarts,
                    progress, alpha, font, fontFamily, pose, context, displayMode, background);
        }

        // Floating/Air note particles share the lyric line lifecycle and snapshot clock.
        // Their deterministic orbit avoids per-frame allocation of random particle state.
        if (style == LyricsStyleSettings.Style.FLOATING
                && lyrics.musicNotes) {
            long now = System.currentTimeMillis();
            for (int i = 0; i < 4; i++) {
                double phase = now / 620.0 + i * 1.57 + unitHash(line.timeMs() + i * 97L) * 2.0;
                float noteX = (i - 1.5f) * glyphHeight * 1.45f;
                float noteY = (float) Math.sin(phase) * glyphHeight * 0.9f
                        + (float) Math.cos(phase * 0.7) * glyphHeight * 0.25f;
                float noteAlpha = alpha * (0.28f + 0.22f
                        * (float) ((Math.sin(phase) + 1.0) * 0.5));
                if (noteAlpha < 5.0f) continue;
                pose.pushPose();
                pose.translate(noteX, noteY, 0.12f);
                pose.scale(0.72f, 0.72f, 0.72f);
                int noteColor = ((int) noteAlpha << 24) | (color & 0x00FFFFFF);
                font.drawInBatch(FontManager.styled(i % 2 == 0 ? "♪" : "♫", fontFamily),
                        0.0f, 0.0f, noteColor, true, pose.last().pose(),
                        context.consumers(), displayMode, background, 0xF000F0);
                pose.popPose();
            }
        }
        pose.popPose();
    }


    private static void clearKineticParticles() {
        for (KineticParticle particle : kineticParticles) {
            if (particle != null) particle.active = false;
        }
        lastKineticParticleEmitMs = 0L;
        lastKineticParticleUpdateNs = 0L;
        kineticRevealParticles.clear();
        kineticExitParticles.clear();
    }

    private static void renderKineticWorldParticles(Dev.lyricszymu.config.LZConfig lyrics,
            NowPlaying.Line line, String text, String[] words, long[] wordStarts,
            long progress, float alpha,
            Font font, NebulaFont fontFamily, com.mojang.blaze3d.vertex.PoseStack pose,
            WorldRenderContext context, Font.DisplayMode displayMode, int background) {
        long lineTime = line.timeMs();

        long nowNs = System.nanoTime();
        float delta = lastKineticParticleUpdateNs == 0L ? 0.016f
                : Math.max(0.0f, Math.min(0.05f,
                (nowNs - lastKineticParticleUpdateNs) / 1_000_000_000.0f));
        lastKineticParticleUpdateNs = nowNs;
        for (KineticParticle particle : kineticParticles) {
            if (particle == null || !particle.active) continue;
            particle.age += delta;
            if (particle.age >= particle.life) {
                particle.active = false;
                continue;
            }
            particle.x += particle.vx * delta;
            particle.y += particle.vy * delta;
            particle.vx *= 0.985f;
        }

        long nowMs = System.currentTimeMillis();
        if (nowMs - lastKineticParticleEmitMs >= 145L && words.length > 0) {
            int revealedCount = 0;
            for (int i = 0; i < words.length; i++) {
                long revealAt = wordStarts != null && i < wordStarts.length ? wordStarts[i] : lineTime;
                if (progress >= revealAt) revealedCount++;
            }
            if (revealedCount > 0) {
                double seed = unitHash(lineTime * 31L + nowMs / 145L * 97L);
                int selection = Math.min(revealedCount - 1, (int)(seed * revealedCount));
                int chosen = 0;
                for (int i = 0; i < words.length; i++) {
                    long revealAt = wordStarts != null && i < wordStarts.length ? wordStarts[i] : lineTime;
                    if (progress >= revealAt && selection-- == 0) { chosen = i; break; }
                }
                String word = words[chosen];
                float space = font.width(FontManager.styled(" ", fontFamily));
                float x = -font.width(FontManager.styled(text, fontFamily)) * 0.5f;
                for (int i = 0; i < chosen; i++) {
                    x += font.width(FontManager.styled(words[i], fontFamily)) + space;
                }
                float wordWidth = font.width(FontManager.styled(word, fontFamily));
                x += wordWidth * 0.5f;
                spawnKineticParticle(x + (float)((unitHash(lineTime + nowMs / 145L * 17L) - 0.5) * Math.max(2, wordWidth)),
                        (float)((unitHash(lineTime + nowMs / 145L * 13L) - 0.5) * 8.0),
                        seed > 0.55, particleColor(lyrics, seed), seed);
                lastKineticParticleEmitMs = nowMs;
            }
        }

        for (KineticParticle particle : kineticParticles) {
            if (particle == null || !particle.active) continue;
            float life = particle.age / particle.life;
            float fade = (float)Math.sin(life * Math.PI) * alpha / 255.0f;
            int particleAlpha = Math.max(0, Math.min(255, Math.round(fade * 255.0f)));
            if (particleAlpha < 12) continue;
            float scale = particle.size * (particle.star ? 0.72f : 0.55f);
            pose.pushPose();
            pose.translate(particle.x, particle.y, -0.02f);
            pose.scale(scale, scale, scale);
            int particleColor = (particleAlpha << 24) | (particle.color & 0x00FFFFFF);
            font.drawInBatch(FontManager.styled(particle.star ? "✦" : "·", fontFamily),
                    -2.0f, -4.0f, particleColor, false, pose.last().pose(),
                    context.consumers(), displayMode, background, 0xF000F0);
            pose.popPose();
        }
    }

    private static void spawnKineticParticle(float x, float y,
                                               boolean star, int baseColor, double seed) {
        int slot = kineticParticleCursor++ % kineticParticles.length;
        KineticParticle particle = kineticParticles[slot];
        if (particle == null) kineticParticles[slot] = particle = new KineticParticle();
        particle.active = true;
        particle.x = x;
        particle.y = y;
        long tickSeed = System.currentTimeMillis() / 145L;
        particle.vx = (float)((unitHash(tickSeed + slot * 19L + 5L) - 0.5) * 8.0);
        particle.vy = (float)(-7.0 - unitHash(tickSeed + slot * 23L + 11L) * 11.0);
        particle.age = 0.0f;
        particle.life = 0.9f + (float)(seed * 0.65);
        particle.size = 0.65f + (float)(unitHash(tickSeed + slot * 29L) * 0.45);
        particle.star = star;
        particle.color = baseColor & 0x00FFFFFF;
    }


    private static int particleColor(Dev.lyricszymu.config.LZConfig lyrics, double seed) {
        var mode = lyrics.kineticColorMode == null
                ? Dev.lyricszymu.config.LZConfig.KineticColorMode.PASTEL : lyrics.kineticColorMode;
        var neon = lyrics.kineticNeonColor == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.CYAN : lyrics.kineticNeonColor;
        return switch (mode) {
            case TERMINAL -> seed < 0.3 ? 0xFF21C8D2 : 0xFF21E59A;
            case RAINBOW -> rainbowColor((float) seed);
            case NEON_BLINK, NEON_PULSE -> seed < 0.25 ? 0xFFFFFFFF
                    : blendColor(neon.argb, 0xFFFFFFFF, 0.25f);
            case PASTEL -> seed < 0.25 ? 0xFFFFFFFF
                    : (seed < 0.625 ? 0xFFB4D7FF : 0xFFFFD6EA);
        };
    }

    private static int blendColor(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int r = Math.round(((from >> 16) & 255) * (1.0f - t) + ((to >> 16) & 255) * t);
        int g = Math.round(((from >> 8) & 255) * (1.0f - t) + ((to >> 8) & 255) * t);
        int b = Math.round((from & 255) * (1.0f - t) + (to & 255) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private static double skyElevation(Minecraft mc, Dev.lyricszymu.config.LZConfig lyrics) {
        double elevation = -mc.player.getXRot() + 3.0;
        boolean skyOpen = mc.level == null
                || mc.level.getBlockState(mc.player.blockPosition().above()).isAir();
        return lyrics.showUnderground && !skyOpen
                ? elevation : Math.max(-6.0, Math.min(60.0, elevation));
    }

    private static Placement placement(Minecraft mc, Dev.lyricszymu.config.LZConfig lyrics,
                                       NowPlaying snapshot, int lineIndex,
                                       LyricsStyleSettings.Style style, boolean skyExiting) {
        NowPlaying.Line line = snapshot.lines.get(lineIndex);
        long lineKey = line.timeMs();
        long seed = lineKey * 7919L
                + (snapshot.trackId == null ? 0L : snapshot.trackId.hashCode() * 104729L);
        Placement cached = placements.get(lineKey);
        boolean sky = style == LyricsStyleSettings.Style.SKY;
        boolean kinetic = style == LyricsStyleSettings.Style.KINETIC;
        boolean floating = style == LyricsStyleSettings.Style.FLOATING;

        // KineticLyrics.updateWorldAnchor() continuously eases one shared 3D
        // anchor toward the player's view instead of freezing each lyric line
        // at the camera position where that line first appeared.
        if (kinetic) {
            Vec3 eye = mc.player.getEyePosition();
            double distance = Math.max(2.5, Math.min(6.0, 3.6 * lyrics.lyricsDistance));
            double yaw = Math.toRadians(mc.player.getYRot());
            double pitch = Math.toRadians(mc.player.getXRot()) * 0.55;
            double targetX = eye.x - Math.sin(yaw) * Math.cos(pitch) * distance;
            double targetY = eye.y - Math.sin(pitch) * distance
                    + 0.25 + lyrics.floatHeight * 0.35;
            double targetZ = eye.z + Math.cos(yaw) * Math.cos(pitch) * distance;
            long nowNs = System.nanoTime();
            float deltaSeconds = lastKineticAnchorNs == 0L ? 0.016f
                    : Math.max(0.0f, Math.min(0.1f,
                    (nowNs - lastKineticAnchorNs) / 1_000_000_000.0f));
            lastKineticAnchorNs = nowNs;
            if (!kineticAnchorInitialized) {
                kineticAnchorX = targetX;
                kineticAnchorY = targetY;
                kineticAnchorZ = targetZ;
                kineticAnchorInitialized = true;
            } else {
                double dx = targetX - kineticAnchorX;
                double dy = targetY - kineticAnchorY;
                double dz = targetZ - kineticAnchorZ;
                if (dx * dx + dy * dy + dz * dz > 144.0) {
                    kineticAnchorX = targetX;
                    kineticAnchorY = targetY;
                    kineticAnchorZ = targetZ;
                } else {
                    double alpha = 1.0 - Math.exp(-8.5 * deltaSeconds);
                    kineticAnchorX += dx * alpha;
                    kineticAnchorY += dy * alpha;
                    kineticAnchorZ += dz * alpha;
                }
            }
            return new Placement(kineticAnchorX, kineticAnchorY, kineticAnchorZ,
                    (float) Math.atan2(eye.x - kineticAnchorX, eye.z - kineticAnchorZ));
        }

        // LyricsZymu's SKY renderer uses viewLock as the anchor switch: unlocked lines
        // track the live view, while locked lines retain the initial world anchor.
        if (sky && !lyrics.viewLock) {
            Vec3 eye = mc.player.getEyePosition();
            SkyOrientation orientation = skyOrientations.get(lineKey);
            double targetYaw = mc.player.getYRot();
            double targetElevation = skyElevation(mc, lyrics);
            if (orientation == null) {
                orientation = new SkyOrientation(targetYaw, targetElevation);
                skyOrientations.put(lineKey, orientation);
                while (skyOrientations.size() > 3) {
                    skyOrientations.remove(skyOrientations.keySet().iterator().next());
                }
            } else if (!skyExiting) {
                long nowNs = System.nanoTime();
                float deltaSeconds = lastSkyFrameNs == 0L ? 0.016f
                        : Math.max(0.0f, Math.min(0.1f, (nowNs - lastSkyFrameNs) / 1_000_000_000.0f));
                double yawDifference = wrapDegrees(targetYaw - orientation.yaw);
                if (Math.abs(yawDifference) > 26.0) {
                    double yawAlpha = 1.0 - Math.exp(-3.0 * deltaSeconds);
                    orientation.yaw += (yawDifference - Math.signum(yawDifference) * 26.0) * yawAlpha;
                }
                double elevationDifference = targetElevation - orientation.elevation;
                double elevationRate = Math.abs(elevationDifference) > 6.0 ? 4.0 : 1.5;
                double elevationAlpha = 1.0 - Math.exp(-elevationRate * deltaSeconds);
                orientation.elevation += elevationDifference * elevationAlpha;
            }
            if (!skyExiting) lastSkyFrameNs = System.nanoTime();
            double yawRadians = Math.toRadians(orientation.yaw);
            double elevationRadians = Math.toRadians(orientation.elevation);
            double distance = skyDistance(mc, lyrics);
            double horizontal = Math.cos(elevationRadians) * distance;
            double x = eye.x - Math.sin(yawRadians) * horizontal;
            double y = eye.y + Math.sin(elevationRadians) * distance;
            double z = eye.z + Math.cos(yawRadians) * horizontal;
            return new Placement(x, y, z, (float) Math.atan2(eye.x - x, eye.z - z));
        }
        if (cached != null) return cached;

        Vec3 eye = mc.player.getEyePosition();
        double distance;
        double forwardX;
        double forwardY;
        double forwardZ;
        double floatingYawRadians = 0.0;
        if (floating) {
            // Port LyricsZymu's FLOATING placement angles: choose a stable
            // off-centre yaw/pitch, then anchor the line at its configured range.
            double randomYaw = lyrics.randomPosition ? unitHash(seed * 31L + 29L) * 2.0 - 1.0 : 0.0;
            double randomPitch = lyrics.randomPosition ? unitHash(seed * 31L + 13L) : 0.5;
            double randomDistance = lyrics.randomPosition ? unitHash(seed * 31L + 7L) : 0.5;
            double playerYaw = mc.player.getYRot();
            double playerPitch = mc.player.getXRot();
            double yawDegrees = !lyrics.followView && !lyrics.viewLock
                    ? playerYaw + Math.copySign(8.0 + Math.abs(randomYaw) * 26.0,
                            randomYaw == 0.0 ? 1.0 : randomYaw)
                    : (lyrics.viewLock ? 0.0 : playerYaw) + randomYaw * 13.0;
            double pitchDegrees = Math.max(-40.0, Math.min(28.0,
                    (lyrics.viewLock ? 0.0 : playerPitch * 0.6)
                            + (randomPitch - 0.5) * 26.0 - 9.0));
            if (lyrics.viewLock) {
                yawDegrees += playerYaw;
                pitchDegrees += playerPitch;
            }
            double yawRadians = Math.toRadians(yawDegrees);
            floatingYawRadians = yawRadians;
            double pitchRadians = Math.toRadians(pitchDegrees);
            double distanceScale = Float.isFinite(lyrics.lyricsDistance)
                    ? Math.max(0.4, Math.min(2.0, lyrics.lyricsDistance)) : 1.0;
            distance = (5.0 + randomDistance * 2.5) * distanceScale;
            forwardX = -Math.sin(yawRadians) * Math.cos(pitchRadians);
            forwardY = -Math.sin(pitchRadians);
            forwardZ = Math.cos(yawRadians) * Math.cos(pitchRadians);
        } else {
            float yaw = (float) Math.toRadians(mc.player.getYRot());
            float pitch = sky ? (float) Math.toRadians(skyElevation(mc, lyrics))
                    : (kinetic ? (float) Math.toRadians(mc.player.getXRot()) * 0.55f : 0.0F);
            forwardX = -Math.sin(yaw) * Math.cos(pitch);
            forwardY = -Math.sin(pitch);
            forwardZ = Math.cos(yaw) * Math.cos(pitch);
            if (sky) {
                distance = skyDistance(mc, lyrics);
            } else if (kinetic) {
                distance = Math.max(2.5, Math.min(6.0, 3.6 * lyrics.lyricsDistance));
            } else {
                float distanceScale = Float.isFinite(lyrics.lyricsDistance)
                        ? Math.max(0.75f, Math.min(1.35f, lyrics.lyricsDistance)) : 1.0f;
                distance = (3.5 + unitHash(seed * 31L + 7L) * 1.5) * distanceScale;
                distance = Math.max(2.6, Math.min(6.75, distance));
            }
        }

        double x = eye.x + forwardX * distance;
        double y = eye.y + forwardY * distance
                + (kinetic ? 0.25 + lyrics.floatHeight * 0.35 : (floating ? lyrics.floatHeight : 0.0));
        double z = eye.z + forwardZ * distance;

        // Nearby world lyrics are clipped against solid blocks; sky text remains unobstructed.
        if (!sky) {
            BlockHitResult hit = mc.level.clip(new ClipContext(eye, new Vec3(x, y, z),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
            if (hit.getType() == HitResult.Type.BLOCK) {
                double clear = Math.sqrt(hit.getLocation().distanceToSqr(eye));
                if (clear < distance) {
                    double safe = Math.max(1.8, clear - 0.8);
                    x = eye.x + forwardX * safe;
                    y = eye.y + forwardY * safe + (floating ? lyrics.floatHeight : 0.0);
                    z = eye.z + forwardZ * safe;
                }
            }
        }

        // Source FLOATING checks the full text plane against nearby block
        // collision shapes, then pulls the line toward the player until clear.
        // Three horizontal probes provide a lightweight mobile-friendly
        // approximation without scanning every glyph/block pair each frame.
        if (floating) {
            double sideX = Math.cos(floatingYawRadians);
            double sideZ = Math.sin(floatingYawRadians);
            double halfWidth = Math.min(3.5,
                    mc.font.width(line.text()) * 0.025
                            * Math.max(0.5, Math.min(2.0, lyrics.lyricsScale)) * 0.5);
            double currentDistance = Math.sqrt(
                    (x - eye.x) * (x - eye.x)
                            + (y - eye.y - lyrics.floatHeight) * (y - eye.y - lyrics.floatHeight)
                            + (z - eye.z) * (z - eye.z));
            double safeDistance = currentDistance;
            for (double candidate = currentDistance; candidate >= 1.8; candidate -= 0.4) {
                boolean clear = true;
                for (int probe = -1; probe <= 1; probe++) {
                    double offset = halfWidth * probe;
                    Vec3 target = new Vec3(
                            eye.x + forwardX * candidate + sideX * offset,
                            eye.y + forwardY * candidate + lyrics.floatHeight,
                            eye.z + forwardZ * candidate + sideZ * offset);
                    BlockHitResult probeHit = mc.level.clip(new ClipContext(eye, target,
                            ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
                    if (probeHit.getType() == HitResult.Type.BLOCK
                            && probeHit.getLocation().distanceToSqr(eye)
                            < candidate * candidate - 0.35 * 0.35) {
                        clear = false;
                        break;
                    }
                }
                if (clear) {
                    safeDistance = candidate;
                    break;
                }
            }
            if (safeDistance < currentDistance) {
                x = eye.x + forwardX * safeDistance;
                y = eye.y + forwardY * safeDistance + lyrics.floatHeight;
                z = eye.z + forwardZ * safeDistance;
            }
        }

        Placement created = new Placement(x, y, z, (float) Math.atan2(eye.x - x, eye.z - z));
        placements.put(lineKey, created);
        while (placements.size() > 2) placements.remove(placements.keySet().iterator().next());
        return created;
    }

    /**
     * Recreates AirLyrics.SkyLine's compact word chunks and staggered sky rows.
     * The source uses per-line random placement; a stable line seed keeps the
     * same composition across frames and devices in Nebula.
     */
    private static SkyChunk[] buildSkyChunks(String[] words, float[] widths, float spaceWidth,
                                              long lineTime, float glyphHeight, Minecraft mc,
                                              Dev.lyricszymu.config.LZConfig lyrics,
                                              Placement placement, float worldScale) {
        if (words.length == 0) return new SkyChunk[0];
        java.util.ArrayList<int[]> ranges = new java.util.ArrayList<>();
        int from = 0;
        while (from < words.length) {
            String cleaned = cleanSkyWord(words[from]);
            if (cleaned.isEmpty()) {
                if (ranges.isEmpty()) ranges.add(new int[]{from, from + 1});
                else ranges.get(ranges.size() - 1)[1] = from + 1;
                from++;
                continue;
            }
            int to = from + 1;
            String nextCleaned = to < words.length ? cleanSkyWord(words[to]) : "";
            if (cleaned.length() <= 3 && !nextCleaned.isEmpty()) to++;
            ranges.add(new int[]{from, to});
            from = to;
        }
        int count = ranges.size();
        long seed = lineTime ^ 0x6A09E667F3BCC909L;
        int rows = count <= 2 ? 1 : (count >= 6 && unitHash(seed + 3L) < 0.35 ? 3 : 2);
        if (count == 3 && unitHash(seed + 7L) < 0.35) rows = 1;
        rows = Math.min(rows, count);
        java.util.ArrayList<int[]> groups = new java.util.ArrayList<>();
        int cursor = 0;
        for (int row = 0; row < rows; row++) {
            int remaining = count - cursor;
            int rowsLeft = rows - row;
            int take = rowsLeft == 1 ? remaining
                    : Math.max(1, Math.min(remaining - (rowsLeft - 1),
                    Math.round((float) remaining / rowsLeft
                            + (float) ((unitHash(seed + row * 13L) - 0.5) * 1.2))));
            groups.add(new int[]{cursor, cursor + take});
            cursor += take;
        }
        int standout = Math.min(count - 1, (int) (unitHash(seed + 19L) * count));
        double scale = Math.max(0.5, Math.min(2.0, lyrics.lyricsScale));
        double gap = spaceWidth * 2.4 * scale;
        double rowStep = 17.0 * Math.max(0.1, glyphHeight / 9.25 * scale);
        double side = (unitHash(seed + 29L) * 2.0 - 1.0) * 20.0;
        double rowSlope = (unitHash(seed + 31L) < 0.5 ? -1.0 : 1.0)
                * (5.0 + unitHash(seed + 37L) * 8.0);
        double degPerUnit = Math.toDegrees(1.6 * scale
                / (Math.max(1, mc.getWindow().getHeight()) / 2.0 / Math.tan(Math.toRadians(35.0))));
        double angularPixels = Math.toRadians(degPerUnit) * skyDistance(mc, lyrics)
                / Math.max(0.001, worldScale);
        java.util.ArrayList<SkyChunk> result = new java.util.ArrayList<>();
        for (int row = 0; row < groups.size(); row++) {
            int[] group = groups.get(row);
            double rowWidth = 0.0;
            for (int index = group[0]; index < group[1]; index++) {
                int[] range = ranges.get(index);
                double width = 0.0;
                for (int word = range[0]; word < range[1]; word++) {
                    width += widths[word] + (word > range[0] ? spaceWidth : 0.0);
                }
                double chunkSize = (index == standout ? 1.22 : 0.86)
                        + unitHash(seed + index * 41L) * 0.2;
                rowWidth += width * scale * chunkSize + gap;
            }
            double maxWidth = 58.0 * glyphHeight / 9.25;
            double fit = rowWidth > maxWidth ? maxWidth / rowWidth : 1.0;
            rowWidth = Math.min(rowWidth, maxWidth);
            double rowCenter = side + row * rowSlope
                    + (unitHash(seed + row * 53L) - 0.5) * 4.0;
            rowCenter = Math.max(-Math.max(0.0, 46.0 - rowWidth / 2.0),
                    Math.min(Math.max(0.0, 46.0 - rowWidth / 2.0), rowCenter));
            double elevation = 2.5 + (groups.size() - 1 - row) * rowStep
                    + (unitHash(seed + row * 67L) - 0.5) * rowStep * 0.15;
            double x = rowCenter - rowWidth / 2.0;
            for (int index = group[0]; index < group[1]; index++) {
                int[] range = ranges.get(index);
                double width = 0.0;
                for (int word = range[0]; word < range[1]; word++) {
                    width += widths[word] + (word > range[0] ? spaceWidth : 0.0);
                }
                float size = (float) (((index == standout ? 1.22 : 0.86)
                        + unitHash(seed + index * 41L) * 0.2) * fit);
                double chunkWidth = width * scale * size;
                double centerAz = x + chunkWidth / 2.0;
                double centerEl = elevation + ((index - group[0]) % 2 == 0 ? 0.8 : -0.6)
                        + (unitHash(seed + index * 71L) - 0.5) * 0.8;
                float yawTilt = (float) Math.toRadians((unitHash(seed + index * 79L) < 0.5 ? -1 : 1)
                        * (5.0 + unitHash(seed + index * 83L) * 14.0));
                float roll = (float) Math.toRadians((unitHash(seed + index * 89L) - 0.5) * 9.0);
                result.add(new SkyChunk(range[0], range[1], size,
                        (float) (centerAz * angularPixels), (float) (centerEl * angularPixels),
                        yawTilt, roll));
                x += chunkWidth + gap;
            }
        }
        return result.toArray(new SkyChunk[0]);
    }

    private static String cleanSkyWord(String value) {
        if (value == null || value.isEmpty()) return "";
        int start = 0;
        int end = value.length();
        while (start < end && !keepSkyCharacter(value.charAt(start))) start++;
        while (end > start && !keepSkyCharacter(value.charAt(end - 1))) end--;
        return value.substring(start, end);
    }

    private static boolean keepSkyCharacter(char value) {
        return Character.isLetterOrDigit(value) || value == '*' || value == '\\'';
    }

    private static void resetKineticAnchor() {
        kineticAnchorInitialized = false;
        lastKineticAnchorNs = 0L;
    }

    private static double wrapDegrees(double degrees) {
        return (degrees % 360.0 + 540.0) % 360.0 - 180.0;
    }

    private static double skyDistance(Minecraft mc, Dev.lyricszymu.config.LZConfig lyrics) {
        double configured = Float.isFinite(lyrics.skyDistance)
                ? Math.max(20.0, Math.min(300.0, lyrics.skyDistance)) : 150.0;
        // Match LyricsZymu: keep Sky lyrics inside the active client render horizon.
        int renderDistanceChunks = mc.options.renderDistance().get();
        double renderHorizon = Math.max(20.0, renderDistanceChunks * 16.0 * 0.85);
        return Math.min(configured, renderHorizon);
    }

    private static float easeOutBack(float value) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float x = value - 1.0f;
        return 1.0f + c3 * x * x * x + c1 * x * x;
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

    private static int resolveKineticColor(Dev.lyricszymu.config.LZConfig config) {
        var mode = config.kineticColorMode == null
                ? Dev.lyricszymu.config.LZConfig.KineticColorMode.PASTEL : config.kineticColorMode;
        var neon = config.kineticNeonColor == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.CYAN : config.kineticNeonColor;
        long now = System.currentTimeMillis();
        return switch (mode) {
            case PASTEL -> resolveColor(config);
            case RAINBOW -> rainbowColor((now % 6000L) / 6000.0f);
            case NEON_BLINK -> (now / 350L & 1L) == 0L ? neon.argb : 0xFFBE83FF;
            case NEON_PULSE -> {
                float pulse = (float) ((Math.sin(now / 240.0) + 1.0) * 0.5);
                int base = neon.argb;
                int red = Math.min(255, ((base >> 16) & 255) + Math.round(70 * pulse));
                int green = Math.min(255, ((base >> 8) & 255) + Math.round(45 * pulse));
                int blue = Math.min(255, (base & 255) + Math.round(90 * pulse));
                yield 0xFF000000 | red << 16 | green << 8 | blue;
            }
            case TERMINAL -> 0xFF43E59A;
        };
    }

    private static int darkenRgb(int color, float factor) {
        int red = Math.max(0, Math.min(255, Math.round(((color >>> 16) & 255) * factor)));
        int green = Math.max(0, Math.min(255, Math.round(((color >>> 8) & 255) * factor)));
        int blue = Math.max(0, Math.min(255, Math.round((color & 255) * factor)));
        return red << 16 | green << 8 | blue;
    }

    private static int resolveColor(Dev.lyricszymu.config.LZConfig config) {
        var mode = config.world3dColorMode == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricColorMode.THEME_SYNC
                : config.world3dColorMode;
        var neon = config.world3dNeonColor == null
                ? Dev.lyricszymu.config.LZConfig.WorldLyricNeonColor.CYAN
                : config.world3dNeonColor;
        return switch (mode) {
            case THEME_SYNC -> config.singleColor != 0 ? config.singleColor
                    : (config.customTheme ? config.customMain
                    : Dev.lyricszymu.render.Themes.byId(config.theme).main());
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
