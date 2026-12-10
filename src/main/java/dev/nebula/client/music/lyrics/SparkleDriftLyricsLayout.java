package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Render-independent SparkleDrift layout adapted from LyricsZymu's SparkleDriftLyrics.
 *
 * The source renderer places up to three lyric lines in alternating camera-relative slots,
 * reveals characters progressively, and emits a bounded pool of drifting star/plus particles.
 * This class exposes the same timing and visual data without depending on LyricsZymu globals,
 * Minecraft renderer internals, or per-frame random allocation.
 */
public final class SparkleDriftLyricsLayout {
    private static final int MAX_PARTICLES = 32;
    private static final int ULTRA_PARTICLES = 3;
    private static final long REVEAL_MS = 115L;
    private static final float EXIT_SECONDS = 0.92f;
    private static final float[] SLOT_RIGHT = {0.96f, -1.0f, 1.0f, -0.96f};
    private static final float[] SLOT_UP = {-0.48f, 0.56f, 0.52f, -0.52f};
    private static final float[] SLOT_DEPTH = {0.0f, 0.14f, -0.08f, 0.1f};
    private static final float[] SLOT_ROLL_DEGREES = {-2.2f, 2.5f, -1.8f, 2.3f};
    private static final float[] SLOT_INWARD_YAW_DEGREES = {-7.5f, 7.5f, -7.0f, 7.0f};

    private SparkleDriftLyricsLayout() {}

    /**
     * Samples one line and its short-lived sparkle trail.
     *
     * @param timeline timestamped playback timeline
     * @param scale lyric scale multiplier
     * @param accentColor RGB/ARGB accent used by most source particles
     * @param exiting whether the line is transitioning out
     * @param exitElapsedSeconds elapsed exit animation time
     * @param ultraPerf use the source renderer's reduced particle budget
     */
    public static Frame build(
            LyricsTimeline timeline,
            float scale,
            int accentColor,
            boolean exiting,
            float exitElapsedSeconds,
            boolean ultraPerf
    ) {
        return build(timeline, scale, accentColor, exiting, exitElapsedSeconds, ultraPerf, 1f);
    }

    public static Frame build(
            LyricsTimeline timeline,
            float scale,
            int accentColor,
            boolean exiting,
            float exitElapsedSeconds,
            boolean ultraPerf,
            float transitionSpeed
    ) {
        if (timeline == null || timeline.active() == null) return Frame.empty();

        LyricsLine line = timeline.active();
        List<WordTiming> words = wordsFor(line);
        if (words.isEmpty()) return Frame.empty();

        float safeScale = clamp(scale, 0.5f, 2.2f);
        float speed = clamp(transitionSpeed, 0.1f, 4f);
        float exit = exiting ? clamp(exitElapsedSeconds * speed / EXIT_SECONDS, 0f, 1f) : 0f;
        float exitOpacity = exiting ? 1f - easeInOut(exit) : 1f;
        float driftY = exiting ? 0.44f * easeOutCubic(exit) : 0f;
        int slot = Math.floorMod(line.index(), 4);
        float revealSpan = Math.max(0.4f, safeScale);
        ArrayList<WordFrame> wordFrames = new ArrayList<>(words.size());

        float cursorX = -line.text().codePointCount(0, line.text().length()) * 0.027f * safeScale;
        for (int i = 0; i < words.size(); i++) {
            WordTiming word = words.get(i);
            float reveal = clamp((timeline.positionMs() - word.startMs()) * speed / (float) REVEAL_MS, 0f, 1f);
            float pop = easeOutCubic(reveal);
            float effectivePosition = word.startMs() + (timeline.positionMs() - word.startMs()) * speed;
            float wordProgress = timeline.positionMs() <= word.startMs() ? 0f
                    : effectivePosition >= word.endMs() ? 1f
                    : clamp((float) (effectivePosition - word.startMs())
                    / (float) Math.max(1L, word.endMs() - word.startMs()), 0f, 1f);
            float wordWidth = Math.max(0.035f,
                    word.text().codePointCount(0, word.text().length()) * 0.052f) * safeScale;
            float stagger = i * 0.012f * ((line.index() & 1) == 0 ? -1f : 1f);
            boolean wordHighlighted = timeline.positionMs() >= word.startMs()
                    && timeline.positionMs() <= word.endMs() + 110L;
            float activePulse = wordHighlighted ? 1.06f : 1f;
            float wordExitScale = exiting ? 1f - 0.06f * exit : 1f;
            wordFrames.add(new WordFrame(word.text(), i, cursorX + wordWidth * 0.5f + stagger,
                    driftY, wordWidth, safeScale * (0.72f + 0.28f * pop) * activePulse
                    * wordExitScale, pop * exitOpacity, wordProgress, wordHighlighted));
            cursorX += wordWidth + 0.025f * safeScale;
        }

        int particleLimit = ultraPerf ? ULTRA_PARTICLES : MAX_PARTICLES;
        ArrayList<ParticleFrame> particles = new ArrayList<>(particleLimit);
        for (int i = 0; i < words.size() && particles.size() < particleLimit; i++) {
            WordTiming word = words.get(i);
            long ageMs = Math.round((timeline.positionMs() - word.startMs()) * speed);
            if (ageMs < 0L || ageMs >= 860L) continue;

            // Source emits a small burst as each word's characters become visible.
            int burst = i == 0 ? 4 : 5;
            if (ultraPerf) burst = Math.min(3, burst);
            float age = ageMs / 1000f;
            for (int p = 0; p < burst && particles.size() < particleLimit; p++) {
                float seedA = hash01(line.index(), i, p, 1);
                float seedB = hash01(line.index(), i, p, 2);
                float seedC = hash01(line.index(), i, p, 3);
                float life = 0.48f + seedA * 0.38f;
                if (age >= life) continue;
                float vx = (seedB - 0.3f) * 0.14f;
                float vy = 0.16f + seedC * 0.24f;
                float vz = (hash01(line.index(), i, p, 4) - 0.5f) * 0.08f;
                float damping = (float) Math.exp(-2.6f * age);
                float x = wordFrames.get(i).x() + vx * age * damping;
                float y = wordFrames.get(i).y() + vy * age + 0.04f * age * age;
                float z = SLOT_DEPTH[slot] + vz * age * damping;
                float lifeProgress = clamp(age / life, 0f, 1f);
                float fade = (float) Math.sin(lifeProgress * Math.PI) * exitOpacity;
                float twinkle = 0.72f + 0.34f * (float) Math.sin(age * 13f + seedC * 6.2831855f);
                int color = seedA < 0.62f ? accentColor : 0xFFFFFFFF;
                particles.add(new ParticleFrame(x, y, z, vx, vy, vz, lifeProgress,
                        fade, 0.72f + seedB * 0.56f, twinkle,
                        seedC < 0.42f, color,
                        (seedA - 0.5f) * 2.8f * age));
            }
        }

        float opacity = exitOpacity;
        return new Frame(line.index(), slot, SLOT_RIGHT[slot], SLOT_UP[slot], SLOT_DEPTH[slot],
                SLOT_ROLL_DEGREES[slot], SLOT_INWARD_YAW_DEGREES[slot],
                driftY, revealSpan, opacity, exiting, wordFrames, particles);
    }

    private static List<WordTiming> wordsFor(LyricsLine line) {
        ArrayList<WordTiming> result = new ArrayList<>();
        if (!line.words().isEmpty()) {
            for (LyricsLine.WordTiming word : line.words()) {
                String value = word.text().trim();
                if (!value.isEmpty()) result.add(new WordTiming(value, word.startMs(), word.endMs()));
            }
        } else {
            String text = line.text().trim();
            if (text.isEmpty()) return List.of();
            String[] tokens = text.split("\\s+");
            long span = Math.max(tokens.length * 120L, line.endMs() - line.startMs());
            for (int i = 0; i < tokens.length; i++) {
                long start = line.startMs() + span * i / tokens.length;
                long end = line.startMs() + span * (i + 1) / tokens.length;
                result.add(new WordTiming(tokens[i], start, end));
            }
        }
        return List.copyOf(result);
    }

    private static float hash01(int line, int word, int particle, int salt) {
        int value = line * 0x9E3779B9 ^ word * 0x85EBCA6B ^ particle * 0xC2B2AE35 ^ salt * 0x27D4EB2F;
        value ^= value >>> 16;
        value *= 0x7FEB352D;
        value ^= value >>> 15;
        return (value & 0x7fffffff) / (float) Integer.MAX_VALUE;
    }

    private static float easeOutCubic(float value) {
        float inverse = 1f - clamp(value, 0f, 1f);
        return 1f - inverse * inverse * inverse;
    }

    private static float easeInOut(float value) {
        float t = clamp(value, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return min;
        return Math.max(min, Math.min(max, value));
    }

    private record WordTiming(String text, long startMs, long endMs) {}

    public record WordFrame(String text, int wordIndex, float x, float y, float width,
                            float scale, float opacity, float progress, boolean highlighted) {}

    public record ParticleFrame(float x, float y, float z, float velocityX, float velocityY,
                                float velocityZ, float lifeProgress, float opacity, float size,
                                float twinkle, boolean plusGlyph, int color, float rotation) {}

    public record Frame(int lineIndex, int slot, float slotRight, float slotUp, float slotDepth,
                        float rollDegrees, float inwardYawDegrees, float driftY,
                        float revealDurationScale, float opacity, boolean exiting,
                        List<WordFrame> words, List<ParticleFrame> particles) {
        public Frame {
            words = words == null ? List.of() : List.copyOf(words);
            particles = particles == null ? List.of() : List.copyOf(particles);
        }
        public static Frame empty() {
            return new Frame(-1, 0, 0f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
                    false, List.of(), List.of());
        }
        public boolean isEmpty() { return words.isEmpty(); }
    }
}
