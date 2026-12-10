package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Render-independent animation model adapted from LyricsZymu's World3DLyrics.
 *
 * The source renderer keeps at most two spatial lyric lines, gives newly revealed
 * characters a short pop-in, and can retire old lines with a staggered cascade fall.
 * This class owns only timeline-derived animation state; camera placement, billboarding,
 * text drawing, and Minecraft render buffers belong to a separate render-thread adapter.
 */
public final class World3DLyricsLayout {
    private static final int MAX_ACTIVE_LINES = 2;
    private static final long DEFAULT_EXIT_DELAY_MS = 280L;
    private static final float MIN_ANIMATION_SPEED = 0.3f;

    private final ArrayList<TrackedLine> active = new ArrayList<>(MAX_ACTIVE_LINES);
    private int lastLineIndex = Integer.MIN_VALUE;
    private long lastPositionMs = -1L;
    private long lastLineStartMs = -1L;

    /** Reset on track change, stop, or an explicit renderer reset. */
    public void clear() {
        active.clear();
        lastLineIndex = Integer.MIN_VALUE;
        lastPositionMs = -1L;
        lastLineStartMs = -1L;
    }

    /**
     * Advances the source-inspired two-line world lyric state and returns an immutable frame.
     *
     * @param timeline current shared-clock lyric timeline
     * @param settings shared style settings
     * @param animationSpeed source-equivalent animation speed (clamped to at least 0.3)
     * @param cascadeFall true for the source's per-character cascade exit; false for fade
     */
    public Frame sample(
            LyricsTimeline timeline,
            LyricsStyleSettings settings,
            float animationSpeed,
            boolean cascadeFall
    ) {
        if (timeline == null || !timeline.hasLyrics()) {
            clear();
            return new Frame(List.of(), false);
        }

        LyricsStyleSettings resolved = settings == null
                ? LyricsStyleSettings.defaults() : settings;
        long position = timeline.positionMs();
        float speed = Math.max(MIN_ANIMATION_SPEED,
                Float.isFinite(animationSpeed) ? animationSpeed : 1f);

        // A backward seek is a discontinuity: discard spatial history instead of
        // animating stale lines from the old playback position.
        if (lastPositionMs >= 0L && position < lastPositionMs - 1500L) {
            active.clear();
            lastLineIndex = Integer.MIN_VALUE;
            lastLineStartMs = -1L;
        }
        lastPositionMs = position;

        LyricsLine current = timeline.active();
        if (current != null && (current.index() != lastLineIndex
                || current.startMs() != lastLineStartMs)) {
            for (TrackedLine tracked : active) {
                if (tracked.exitAtMs < 0L) tracked.exitAtMs = position;
            }
            active.add(new TrackedLine(current, position));
            while (active.size() > MAX_ACTIVE_LINES) active.remove(0);
            lastLineIndex = current.index();
            lastLineStartMs = current.startMs();
        }

        long exitDelay = cascadeFall ? 0L : DEFAULT_EXIT_DELAY_MS;
        for (TrackedLine tracked : active) {
            if (tracked.exitAtMs < 0L && position > tracked.line.endMs() + exitDelay) {
                tracked.exitAtMs = position;
            }
        }

        Iterator<TrackedLine> iterator = active.iterator();
        while (iterator.hasNext()) {
            TrackedLine tracked = iterator.next();
            float exitDuration = exitDurationMs(tracked.characters.size(), speed, cascadeFall);
            if (tracked.exitAtMs >= 0L
                    && position > tracked.exitAtMs + (long) exitDuration + 30L) {
                iterator.remove();
            }
        }

        ArrayList<LineFrame> frames = new ArrayList<>(active.size());
        for (TrackedLine tracked : active) {
            frames.add(buildFrame(tracked, position, resolved, speed, cascadeFall));
        }
        return new Frame(List.copyOf(frames), timeline.synchronizedLyrics());
    }

    private static LineFrame buildFrame(
            TrackedLine tracked,
            long position,
            LyricsStyleSettings settings,
            float speed,
            boolean cascadeFall
    ) {
        LyricsLine line = tracked.line;
        long duration = Math.max(260L, line.endMs() - line.startMs());
        float popDuration = Math.max(75f, Math.min(200f, duration * 0.36f)) / speed;
        float entrance = easeOutBack(clamp01((float) (position - tracked.createdAtMs) / popDuration));
        float opacity = settings.opacity();
        float verticalOffset = 0f;
        float scale = settings.scale() * (0.42f + 0.58f * entrance);

        int count = tracked.characters.size();
        float stagger = cascadeStaggerMs(count, speed);
        float fallDuration = cascadeFallMs(speed);
        long exitElapsed = tracked.exitAtMs < 0L ? 0L : Math.max(0L, position - tracked.exitAtMs);
        ArrayList<CharacterFrame> characters = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            CharacterSeed seed = tracked.characters.get(i);
            float reveal = easeOutBack(clamp01(
                    (float) (position - seed.revealAtMs) / popDuration));
            float characterOpacity = opacity * reveal;
            float characterY = 0f;
            float characterScale = 1f;
            if (tracked.exitAtMs >= 0L) {
                if (cascadeFall) {
                    float fall = clamp01((exitElapsed - i * stagger) / fallDuration);
                    characterOpacity *= 1f - easeInCubic(fall);
                    characterY = -1.15f * settings.textSize() * fall * fall;
                    characterScale *= 1f - 0.12f * fall;
                } else {
                    float fade = easeInOut(clamp01(exitElapsed / (300f / speed)));
                    characterOpacity *= 1f - fade;
                    characterY = -0.22f * settings.textSize() * easeOutCubic(fade);
                    characterScale *= 1f - 0.14f * easeInCubic(fade);
                }
            }
            characters.add(new CharacterFrame(
                    seed.text, i,
                    clamp01(characterOpacity), characterY,
                    Math.max(0.1f, characterScale)));
        }

        if (tracked.exitAtMs >= 0L && !cascadeFall) {
            float fade = easeInOut(clamp01(exitElapsed / (300f / speed)));
            opacity *= 1f - fade;
            verticalOffset = -0.22f * settings.textSize() * easeOutCubic(fade);
            scale *= 1f - 0.14f * easeInCubic(fade);
        } else if (tracked.exitAtMs >= 0L) {
            // The world renderer draws timed words rather than CharacterFrames.
            // Fade its whole line over the cascade lifetime as well, so timed
            // lyrics do not remain fully opaque after their character exit starts.
            float cascadeProgress = clamp01(exitElapsed
                    / Math.max(1f, exitDurationMs(count, speed, true)));
            opacity *= 1f - easeInCubic(cascadeProgress);
        }

        return new LineFrame(line, List.copyOf(characters), verticalOffset,
                Math.max(0.1f, scale), clamp01(opacity), tracked.exitAtMs >= 0L);
    }

    /** Matches LyricsZymu World3DLyrics cascade timing. */
    private static float cascadeStaggerMs(int characters, float speed) {
        return characters <= 1 ? 0f : Math.min(20f, 175f / (characters - 1)) / speed;
    }

    /** Matches LyricsZymu World3DLyrics cascade fall duration. */
    private static float cascadeFallMs(float speed) {
        return 210f / speed;
    }

    private static float exitDurationMs(int characters, float speed, boolean cascade) {
        return cascade
                ? cascadeStaggerMs(characters, speed) * Math.max(0, characters - 1)
                    + cascadeFallMs(speed)
                : 300f / speed;
    }

    private static float easeOutBack(float value) {
        float t = clamp01(value) - 1f;
        return clamp01(1f + 2.70158f * t * t * t + 1.70158f * t * t);
    }

    private static float easeOutCubic(float value) {
        float t = clamp01(value);
        return 1f - (float) Math.pow(1f - t, 3);
    }

    private static float easeInCubic(float value) {
        float t = clamp01(value);
        return t * t * t;
    }

    private static float easeInOut(float value) {
        float t = clamp01(value);
        return t * t * (3f - 2f * t);
    }

    private static float clamp01(float value) {
        if (!Float.isFinite(value)) return 0f;
        return Math.max(0f, Math.min(1f, value));
    }

    private static final class TrackedLine {
        private final LyricsLine line;
        private final long createdAtMs;
        private final List<CharacterSeed> characters;
        private long exitAtMs = -1L;

        private TrackedLine(LyricsLine line, long createdAtMs) {
            this.line = line;
            this.createdAtMs = createdAtMs;
            this.characters = buildCharacterSeeds(line);
        }

        private static List<CharacterSeed> buildCharacterSeeds(LyricsLine line) {
            String text = line.text();
            if (text.isEmpty()) return List.of(new CharacterSeed("", line.startMs()));

            ArrayList<CharacterSeed> result = new ArrayList<>();
            List<LyricsLine.WordTiming> words = line.words();
            if (!words.isEmpty()) {
                int cursor = 0;
                for (LyricsLine.WordTiming word : words) {
                    String token = word.text();
                    int found = token.isEmpty() ? -1 : text.indexOf(token, cursor);
                    if (found < 0) continue;
                    while (cursor < found) {
                        int cp = text.codePointAt(cursor);
                        String glyph = new String(Character.toChars(cp));
                        result.add(new CharacterSeed(glyph, line.startMs()));
                        cursor += Character.charCount(cp);
                    }
                    int end = found + token.length();
                    for (int offset = found; offset < end;) {
                        int cp = text.codePointAt(offset);
                        String glyph = new String(Character.toChars(cp));
                        result.add(new CharacterSeed(glyph, word.startMs()));
                        offset += Character.charCount(cp);
                    }
                    cursor = end;
                }
                while (cursor < text.length()) {
                    int cp = text.codePointAt(cursor);
                    result.add(new CharacterSeed(new String(Character.toChars(cp)), line.startMs()));
                    cursor += Character.charCount(cp);
                }
                if (!result.isEmpty()) return List.copyOf(result);
            }

            // Source World3DLyrics spreads word entrances across 80% of the line,
            // with a minimum 120 ms reveal window. Keep all code points in a word
            // on the same reveal timestamp, matching its charRevealAt mapping.
            String[] tokens = text.split("(?<=\\\\s)|(?=\\\\s)");
            int tokenCount = Math.max(1, (int) java.util.Arrays.stream(tokens)
                    .filter(token -> !token.isBlank()).count());
            long span = Math.max(120L, (long) (Math.max(260L,
                    line.endMs() - line.startMs()) * 0.8f));
            int wordIndex = 0;
            for (String token : tokens) {
                long revealAt = line.startMs() + span * wordIndex / tokenCount;
                if (!token.isBlank()) wordIndex++;
                for (int offset = 0; offset < token.length();) {
                    int cp = token.codePointAt(offset);
                    result.add(new CharacterSeed(new String(Character.toChars(cp)), revealAt));
                    offset += Character.charCount(cp);
                }
            }
            return List.copyOf(result);
        }
    }

    private record CharacterSeed(String text, long revealAtMs) {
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
            List<CharacterFrame> characters,
            float verticalOffset,
            float scale,
            float opacity,
            boolean exiting
    ) {
        public LineFrame {
            characters = characters == null ? List.of() : List.copyOf(characters);
            scale = Math.max(0.1f, Float.isFinite(scale) ? scale : 1f);
            opacity = clamp01(opacity);
        }
    }

    public record CharacterFrame(
            String text,
            int index,
            float opacity,
            float verticalOffset,
            float scale
    ) {
        public CharacterFrame {
            text = text == null ? "" : text;
            opacity = clamp01(opacity);
            scale = Math.max(0.1f, Float.isFinite(scale) ? scale : 1f);
        }
    }
}
