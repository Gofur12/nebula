package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Render-independent adaptation of LyricsZymu's StickerPulseLyrics layout and animation.
 * Preserves its balanced two-row wrapping, alternating light/dark sticker treatment,
 * per-word reveal, elastic horizontal stretch, vertical bounce, and short exit shrink/fade.
 */
public final class StickerPulseLyricsLayout {
    private static final float STRETCH_SECONDS = 0.22f;
    private static final float EXIT_SECONDS = 0.16f;
    private static final float EXIT_MIN_SCALE = 0.86f;
    private static final float MAX_LINE_WIDTH_RATIO = 0.60f;
    private static final float WORLD_METER_PER_PIXEL = 0.022f;

    private StickerPulseLyricsLayout() {}

    public static Frame build(LyricsTimeline timeline, float availableWidth,
                              float scale, float opacity, float revealAgeSeconds,
                              boolean exiting, float exitAgeSeconds,
                              boolean world3d, boolean ultraPerf) {
        return build(timeline, availableWidth, scale, opacity, revealAgeSeconds,
                exiting, exitAgeSeconds, world3d, ultraPerf, 1f);
    }

    public static Frame build(LyricsTimeline timeline, float availableWidth,
                              float scale, float opacity, float revealAgeSeconds,
                              boolean exiting, float exitAgeSeconds,
                              boolean world3d, boolean ultraPerf, float transitionSpeed) {
        if (timeline == null || timeline.active() == null) return Frame.empty();
        LyricsLine line = timeline.active();
        List<Token> tokens = tokenize(line);
        if (tokens.isEmpty()) return Frame.empty();

        float speed = clamp(transitionSpeed, 0.1f, 4f);
        float baseScale = clamp(scale, 0.65f, 1.85f) * 1.32f;
        float safeWidth = Float.isFinite(availableWidth)
                ? Math.max(120f, Math.min(16384f, availableWidth)) : 640f;
        float maxWidth = world3d ? 220f : Math.max(120f, safeWidth * MAX_LINE_WIDTH_RATIO);
        float spaceWidth = 9f;
        float[] widths = new float[tokens.size()];
        float totalWidth = 0f;
        for (int i = 0; i < tokens.size(); i++) {
            widths[i] = Math.max(4f, codePointCount(tokens.get(i).text()) * 5.2f);
            totalWidth += widths[i] + (i == tokens.size() - 1 ? 0f : spaceWidth);
        }

        int split = -1;
        float firstWidth = totalWidth;
        float secondWidth = 0f;
        float fitScale = baseScale;
        if (tokens.size() > 1 && totalWidth * baseScale > maxWidth) {
            float best = Float.MAX_VALUE;
            for (int candidate = 1; candidate < tokens.size(); candidate++) {
                float a = rangeWidth(widths, candidate, spaceWidth);
                float b = rangeWidth(widths, candidate, tokens.size(), spaceWidth);
                float widest = Math.max(a, b);
                if (widest < best) {
                    best = widest;
                    split = candidate;
                    firstWidth = a;
                    secondWidth = b;
                }
            }
            float unscaled = Math.max(firstWidth, secondWidth);
            if (unscaled * baseScale > maxWidth && unscaled > 1f) {
                fitScale *= maxWidth / (unscaled * baseScale);
            }
        }

        float exit = exiting ? clamp(exitAgeSeconds * speed / EXIT_SECONDS, 0f, 1f) : 0f;
        float exitEase = easeInOut(exit);
        float exitOpacity = clamp(opacity, 0f, 1f) * (exiting ? 1f - exitEase : 1f);
        float exitScale = exiting ? 1f - (1f - EXIT_MIN_SCALE) * exitEase : 1f;
        ArrayList<WordFrame> frames = new ArrayList<>(tokens.size());

        if (split < 0) {
            appendRow(frames, tokens, widths, 0, tokens.size(), totalWidth,
                    0f, fitScale, baseScale, timeline.positionMs(), revealAgeSeconds,
                    line.index(), exitOpacity, exitScale, ultraPerf, speed);
        } else {
            float rowGap = 15f * fitScale;
            appendRow(frames, tokens, widths, 0, split, firstWidth,
                    -rowGap * 0.5f, fitScale, baseScale, timeline.positionMs(),
                    revealAgeSeconds, line.index(), exitOpacity, exitScale, ultraPerf, speed);
            appendRow(frames, tokens, widths, split, tokens.size(), secondWidth,
                    rowGap * 0.5f, fitScale, baseScale, timeline.positionMs(),
                    revealAgeSeconds, line.index(), exitOpacity, exitScale, ultraPerf, speed);
        }

        float anchorDistance = clamp(3.6f, 2.4f, 6.2f);
        int parity = Math.floorMod(line.index(), 2);
        float randomSide = parity == 0 ? -1f : 1f;
        float deterministicX = hash01(line.index(), 17);
        float deterministicY = hash01(line.index(), 29);
        float hudJitterX = randomSide * (0.08f + 0.1f * deterministicX);
        float hudJitterY = (deterministicY - 0.5f) * 0.055f;
        float worldJitterX = ultraPerf ? 0f : randomSide * (0.42f + 0.52f * deterministicX);
        float worldJitterY = ultraPerf ? 0f : (deterministicY - 0.5f) * 0.28f;

        return new Frame(line.index(), split >= 0, split, maxWidth, fitScale,
                exitOpacity, exitScale, exiting, exit, anchorDistance,
                hudJitterX, hudJitterY, worldJitterX, worldJitterY,
                WORLD_METER_PER_PIXEL, List.copyOf(frames));
    }

    private static void appendRow(List<WordFrame> out, List<Token> tokens, float[] widths,
                                  int from, int to, float rowWidth, float rowY,
                                  float fitScale, float baseScale, long positionMs,
                                  float revealAgeSeconds, int lineIndex, float opacity,
                                  float exitScale, boolean ultraPerf, float transitionSpeed) {
        float cursor = -rowWidth * 0.5f * fitScale;
        for (int i = from; i < to; i++) {
            Token token = tokens.get(i);
            float wordWidth = widths[i] * fitScale;
            float revealAge = token.revealMs() <= positionMs
                    ? Math.max(0f, (positionMs - token.revealMs()) * transitionSpeed / 1000f)
                    : -1f;
            if (revealAgeSeconds >= 0f && token.revealMs() <= positionMs) {
                revealAge = Math.max(revealAge, revealAgeSeconds * transitionSpeed);
            }
            float reveal = revealAge < 0f ? 0f : clamp(revealAge / STRETCH_SECONDS, 0f, 1f);
            float scaleX = evalStretchScaleX(reveal);
            float scaleY = evalBounceScaleY(reveal);
            float revealFade = clamp(reveal / 0.24f, 0f, 1f);
            float alpha = opacity * revealFade;
            boolean inverted = ((lineIndex + i) & 1) == 1;
            out.add(new WordFrame(token.text(), i, cursor + wordWidth * 0.5f,
                    rowY, wordWidth, baseScale * fitScale * scaleX * exitScale,
                    baseScale * fitScale * scaleY * exitScale, alpha, reveal,
                    inverted, inverted ? 0x00100F16 : 0x00FFFFFF,
                    inverted ? 0x00F5F2FF : 0x00100F16, token.revealMs()));
            cursor += wordWidth + (i < to - 1 ? 9f * fitScale : 0f);
        }
    }

    private static List<Token> tokenize(LyricsLine line) {
        ArrayList<Token> tokens = new ArrayList<>();
        if (!line.words().isEmpty()) {
            long previous = line.startMs() - 40L;
            for (LyricsLine.WordTiming word : line.words()) {
                String value = word.text() == null ? "" : word.text().trim();
                if (value.isEmpty()) continue;
                long reveal = word.startMs();
                if (reveal <= previous) reveal = previous + 45L;
                previous = reveal;
                tokens.add(new Token(value, reveal));
            }
        } else {
            String text = line.text() == null ? "" : line.text().trim();
            if (text.isEmpty()) return List.of();
            String[] split = text.split("\\s+");
            long span = Math.max(300L, line.endMs() - line.startMs());
            long previous = line.startMs() - 40L;
            for (int i = 0; i < split.length; i++) {
                long reveal = line.startMs() + span * i / split.length;
                if (reveal <= previous) reveal = previous + 45L;
                previous = reveal;
                tokens.add(new Token(split[i], reveal));
            }
        }
        return List.copyOf(tokens);
    }

    private static float rangeWidth(float[] widths, int end, float space) {
        return rangeWidth(widths, 0, end, space);
    }

    private static float rangeWidth(float[] widths, int start, int end, float space) {
        float total = 0f;
        for (int i = start; i < end; i++) total += widths[i] + (i == end - 1 ? 0f : space);
        return total;
    }

    private static float evalStretchScaleX(float t) {
        if (t >= 1f) return 1f;
        if (t < 0.56f) {
            float x = t / 0.56f;
            float eased = 1f - (1f - x) * (1f - x) * (1f - x);
            return 1.45f - 0.51f * eased;
        }
        float x = (t - 0.56f) / 0.44f;
        float eased = 1f - (1f - x) * (1f - x);
        return 0.94f + 0.06f * eased;
    }

    private static float evalBounceScaleY(float t) {
        if (t >= 1f) return 1f;
        if (t < 0.56f) {
            float x = t / 0.56f;
            float eased = 1f - (1f - x) * (1f - x) * (1f - x);
            return 0.78f + 0.28f * eased;
        }
        float x = (t - 0.56f) / 0.44f;
        float eased = 1f - (1f - x) * (1f - x);
        return 1.06f - 0.06f * eased;
    }

    private static int codePointCount(String value) {
        return value.codePointCount(0, value.length());
    }

    private static float hash01(int a, int b) {
        int value = a * 0x9E3779B9 ^ b * 0x85EBCA6B;
        value ^= value >>> 16;
        value *= 0x7FEB352D;
        value ^= value >>> 15;
        return (value & 0x7fffffff) / (float) Integer.MAX_VALUE;
    }

    private static float easeInOut(float value) {
        float t = clamp(value, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    private record Token(String text, long revealMs) {}

    public record WordFrame(String text, int wordIndex, float x, float y, float width,
                            float scaleX, float scaleY, float opacity, float revealProgress,
                            boolean invertedSticker, int fillRgb, int outlineRgb,
                            long revealMs) {}

    public record Frame(int lineIndex, boolean twoRows, int splitIndex, float maxWidth,
                        float layoutScale, float opacity, float exitScale, boolean exiting,
                        float exitProgress, float worldAnchorDistance, float hudJitterX,
                        float hudJitterY, float worldJitterX, float worldJitterY,
                        float worldMeterPerPixel, List<WordFrame> words) {
        public Frame { words = words == null ? List.of() : List.copyOf(words); }
        public static Frame empty() {
            return new Frame(-1, false, -1, 0f, 1f, 0f, 1f, false, 0f,
                    3.6f, 0f, 0f, 0f, 0f, WORLD_METER_PER_PIXEL, List.of());
        }
        public boolean isEmpty() { return words.isEmpty(); }
    }
}
