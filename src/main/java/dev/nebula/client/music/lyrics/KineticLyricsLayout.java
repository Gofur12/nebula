package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Render-independent layout model for the source KineticLyrics style.
 *
 * Mirrors the source renderer's two-line stack, previous-line exit, and timestamp-driven
 * word reveals. It deliberately does not issue draw calls or touch Minecraft render state;
 * a Nebula HUD adapter can consume these immutable frames on the render thread.
 */
public final class KineticLyricsLayout {
    private static final long WORD_REVEAL_MS = 180L;
    private static final long LINE_EXIT_MS = 420L;

    private KineticLyricsLayout() {
    }

    public static Frame sample(LyricsTimeline timeline, LyricsStyleSettings settings) {
        if (timeline == null || !timeline.hasLyrics()) {
            return new Frame(List.of(), false);
        }

        LyricsStyleSettings resolved = settings == null
                ? LyricsStyleSettings.defaults() : settings;
        float scale = resolved.scale();
        float transitionSpeed = resolved.transitionSpeed();
        float lineHeight = resolved.textSize() * scale * 1.32f;
        ArrayList<LineFrame> frames = new ArrayList<>(2);

        if (timeline.hasActiveLine()) {
            if (timeline.previous() != null) {
                frames.add(lineFrame(timeline.previous(), timeline.positionMs(),
                        -lineHeight, 0.92f * scale, 0.86f * resolved.opacity(), false, transitionSpeed));
            }
            frames.add(lineFrame(timeline.active(), timeline.positionMs(),
                    0f, scale, resolved.opacity(), true, transitionSpeed));
        } else if (timeline.previous() != null) {
            LyricsLine previous = timeline.previous();
            long sinceEnd = Math.max(0L, timeline.positionMs() - previous.endMs());
            float exit = clamp01((float) sinceEnd * transitionSpeed / LINE_EXIT_MS);
            float eased = easeOutCubic(exit);
            float alpha = (1f - eased) * resolved.opacity();
            if (alpha > 0.01f) {
                frames.add(lineFrame(previous, timeline.positionMs(),
                        -lineHeight * 0.25f * eased, scale * (1f - 0.08f * eased),
                        alpha, false, transitionSpeed));
            }
        }

        return new Frame(List.copyOf(frames), timeline.synchronizedLyrics());
    }

    private static LineFrame lineFrame(
            LyricsLine line, long positionMs, float yOffset, float scale,
            float opacity, boolean active, float transitionSpeed
    ) {
        List<WordFrame> words = wordFrames(line, positionMs, transitionSpeed);
        return new LineFrame(line, yOffset, scale, clamp01(opacity), active, words);
    }

    private static List<WordFrame> wordFrames(LyricsLine line, long positionMs, float transitionSpeed) {
        ArrayList<WordFrame> result = new ArrayList<>();
        if (line.hasWordTiming()) {
            for (int i = 0; i < line.words().size(); i++) {
                LyricsLine.WordTiming word = line.words().get(i);
                result.add(new WordFrame(word.text(), i,
                        reveal(positionMs, word.startMs() - 50L, transitionSpeed)));
            }
            return List.copyOf(result);
        }

        String trimmed = line.text().trim();
        if (trimmed.isEmpty()) return List.of();
        String[] tokens = trimmed.split("\\s+");
        long span = Math.max(tokens.length * 80L, line.endMs() - line.startMs());
        for (int i = 0; i < tokens.length; i++) {
            long start = safeAdd(line.startMs(), proportionalOffset(span, i, tokens.length));
            result.add(new WordFrame(tokens[i], i, reveal(positionMs, start - 50L, transitionSpeed)));
        }
        return List.copyOf(result);
    }

    private static long proportionalOffset(long span, int numerator, int denominator) {
        if (span <= 0L || numerator <= 0 || denominator <= 0) return 0L;
        return (long) Math.min(Long.MAX_VALUE, (double) span * numerator / denominator);
    }

    private static long safeAdd(long left, long right) {
        if (right > 0L && left > Long.MAX_VALUE - right) return Long.MAX_VALUE;
        return left + right;
    }

    private static float reveal(long positionMs, long revealAtMs, float transitionSpeed) {
        float speed = Float.isFinite(transitionSpeed)
                ? Math.max(0.1f, Math.min(4f, transitionSpeed)) : 1f;
        return easeOutCubic((float) ((double) positionMs - revealAtMs) * speed / WORD_REVEAL_MS);
    }

    private static float easeOutCubic(float value) {
        float t = clamp01(value);
        float inverse = 1f - t;
        return 1f - inverse * inverse * inverse;
    }

    private static float clamp01(float value) {
        if (!Float.isFinite(value)) return 0f;
        return Math.max(0f, Math.min(1f, value));
    }

    public record Frame(List<LineFrame> lines, boolean synchronizedLyrics) {
        public Frame {
            lines = lines == null ? List.of() : List.copyOf(lines);
        }

        public boolean isEmpty() {
            return lines.isEmpty();
        }
    }

    public record LineFrame(
            LyricsLine line,
            float yOffset,
            float scale,
            float opacity,
            boolean active,
            List<WordFrame> words
    ) {
        public LineFrame {
            words = words == null ? List.of() : List.copyOf(words);
            scale = Math.max(0.1f, Float.isFinite(scale) ? scale : 1f);
            opacity = clamp01(opacity);
        }
    }

    public record WordFrame(String text, int index, float revealProgress) {
        public WordFrame {
            text = text == null ? "" : text;
            revealProgress = clamp01(revealProgress);
        }
    }
}
