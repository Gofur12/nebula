package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;

/**
 * Bounded, render-independent adaptation of LyricsZymu WorldLyrics' visible-word lifecycle.
 * It schedules timestamped word chunks, retains exiting chunks briefly, and resets on track
 * changes/backward seeks. Placement candidates are deterministic and intentionally cheap;
 * world raycast/occlusion work is kept out of this model and the render callback.
 */
public final class WorldLyricsLayout {
    private static final int MAX_VISIBLE_CHUNKS = 8;
    private static final int MAX_SHOWN_WORD_KEYS = 512;
    private static final long SEEK_RESET_MS = 1500L;
    private static final long EXIT_MS = 650L;

    private final ArrayList<PlacedChunk> visible = new ArrayList<>(MAX_VISIBLE_CHUNKS);
    private final Set<WordKey> shownWords = new LinkedHashSet<>();
    private int lastLine = Integer.MIN_VALUE;
    private long lastStart = -1L;
    private long lastPosition = -1L;

    public void clear() {
        visible.clear();
        shownWords.clear();
        lastLine = Integer.MIN_VALUE;
        lastStart = -1L;
        lastPosition = -1L;
    }

    public Frame sample(LyricsTimeline timeline, LyricsStyleSettings settings,
                        float yawDegrees, float pitchDegrees) {
        if (timeline == null || !timeline.hasLyrics()) {
            clear();
            return new Frame(List.of());
        }
        long now = timeline.positionMs();
        if (lastPosition >= 0L && now < lastPosition - SEEK_RESET_MS) clear();
        lastPosition = now;

        LyricsLine line = timeline.active();
        if (line != null && (line.index() != lastLine || line.startMs() != lastStart)) {
            for (PlacedChunk old : visible) {
                if (old.exitAt < 0L) old.exitAt = Math.min(now, line.startMs());
            }
            lastLine = line.index();
            lastStart = line.startMs();
        }
        if (line != null) addLine(line, now, yawDegrees, pitchDegrees);

        // A source line can remain visible after its timestamp window ends. Retire it
        // after the final word plus the source's 650ms exit animation.
        for (PlacedChunk chunk : visible) {
            if (chunk.exitAt < 0L && now > chunk.endMs + 120L) chunk.exitAt = chunk.endMs + 120L;
        }
        Iterator<PlacedChunk> iterator = visible.iterator();
        while (iterator.hasNext()) {
            PlacedChunk chunk = iterator.next();
            if (chunk.exitAt >= 0L && now > chunk.exitAt + EXIT_MS) iterator.remove();
        }

        ArrayList<ChunkFrame> frames = new ArrayList<>(visible.size());
        LyricsStyleSettings resolved = settings == null
                ? LyricsStyleSettings.defaults() : settings;
        float speed = Math.max(0.3f, resolved.transitionSpeed());
        float styleOpacity = resolved.opacity();
        float styleScale = resolved.scale();
        for (PlacedChunk chunk : visible) {
            long elapsed = now - (chunk.startMs - 40L);
            if (elapsed <= 0L) continue;
            float enter = clamp01(elapsed / (300f / speed));
            float opacity = easeOutCubic(enter);
            float scale = 0.82f + 0.18f * easeOutBack(enter);
            float drift = 0f;
            if (chunk.exitAt >= 0L) {
                float exit = clamp01((now - chunk.exitAt - chunk.ordinal * 55L) / (EXIT_MS / speed));
                opacity *= 1f - easeInCubic(exit);
                drift = -0.35f * easeInCubic(exit);
                scale *= 1f + 0.08f * exit;
            }
            // Match source wordAnim's reveal fraction when actual word timing exists.
            float reveal = chunk.endMs <= chunk.startMs ? 1f
                    : clamp01((now - chunk.startMs) / (float)(chunk.endMs - chunk.startMs));
            opacity *= (0.72f + 0.28f * reveal) * styleOpacity;
            scale *= styleScale;
            if (opacity > 0.015f) {
                frames.add(new ChunkFrame(chunk.text, chunk.yawOffset, chunk.pitchOffset,
                        chunk.distance, opacity, scale, drift, chunk.ordinal));
            }
        }
        return new Frame(List.copyOf(frames));
    }

    private void addLine(LyricsLine line, long now, float yaw, float pitch) {
        List<LyricsLine.WordTiming> words = line.words();
        if (words.isEmpty()) {
            WordKey key = new WordKey(line.index(), line.startMs(), -1);
            if (shownWords.add(key)) {
                add(line.text(), line.startMs(), line.endMs(), 0,
                        line.index(), line.startMs(), yaw, pitch);
                trimShownWordKeys();
            }
            return;
        }
        for (int i = 0; i < words.size(); i++) {
            LyricsLine.WordTiming word = words.get(i);
            if (now < word.startMs() - 80L || now > word.endMs() + 1200L) continue;
            WordKey key = new WordKey(line.index(), line.startMs(), i);
            if (!shownWords.add(key)) continue;
            String text = word.text().trim();
            if (!text.isEmpty()) add(text, word.startMs(), word.endMs(), i,
                    line.index(), line.startMs(), yaw, pitch);
            trimShownWordKeys();
        }
    }

    private void trimShownWordKeys() {
        while (shownWords.size() > MAX_SHOWN_WORD_KEYS) {
            var oldest = shownWords.iterator();
            if (!oldest.hasNext()) return;
            oldest.next();
            oldest.remove();
        }
    }

    private void add(String text, long start, long end, int ordinal, int lineIndex,
                     long lineStart, float yaw, float pitch) {
        long seed = lineIndex * 7919L + lineStart * 104729L + ordinal * 613L;
        float spread = ((hash(seed) * 2f) - 1f) * 16f;
        float vertical = ((hash(seed + 17L) * 2f) - 1f) * 8f;
        float distance = 5.0f + hash(seed + 31L) * 1.8f;
        visible.add(new PlacedChunk(text, Math.max(0L, start), Math.max(start, end),
                lineIndex, ordinal, yaw + spread, clamp(pitch * 0.35f + vertical - 5f, -28f, 18f),
                distance));
        while (visible.size() > MAX_VISIBLE_CHUNKS) visible.remove(0);
    }

    private static float hash(long seed) {
        long x = seed ^ (seed >>> 33);
        x *= 0xff51afd7ed558ccdL;
        x ^= x >>> 33;
        x *= 0xc4ceb9fe1a85ec53L;
        x ^= x >>> 33;
        return (x & 0xFFFFFFL) / 16777215f;
    }
    private static float clamp(float v, float min, float max) { return Math.max(min, Math.min(max, v)); }
    private static float clamp01(float v) { return clamp(v, 0f, 1f); }
    private static float easeOutCubic(float t) { return 1f - (float)Math.pow(1f - t, 3); }
    private static float easeInCubic(float t) { return t * t * t; }
    private static float easeOutBack(float t) {
        float c = 1.70158f;
        return 1f + (c + 1f) * (float)Math.pow(t - 1f, 3) + c * (float)Math.pow(t - 1f, 2);
    }

    private record WordKey(int lineIndex, long lineStartMs, int wordIndex) {}

    private static final class PlacedChunk {
        final String text;
        final long startMs, endMs;
        final int lineIndex, ordinal;
        final float yawOffset, pitchOffset, distance;
        long exitAt = -1L;
        PlacedChunk(String text, long startMs, long endMs, int lineIndex, int ordinal,
                    float yawOffset, float pitchOffset, float distance) {
            this.text = text; this.startMs = startMs; this.endMs = endMs;
            this.lineIndex = lineIndex; this.ordinal = ordinal;
            this.yawOffset = yawOffset; this.pitchOffset = pitchOffset; this.distance = distance;
        }
    }

    public record ChunkFrame(String text, float yawOffsetDegrees, float pitchOffsetDegrees,
                             float distance, float opacity, float scale, float verticalDrift,
                             int ordinal) {}
    public record Frame(List<ChunkFrame> chunks) {
        public Frame { chunks = chunks == null ? List.of() : List.copyOf(chunks); }
        public boolean isEmpty() { return chunks.isEmpty(); }
    }
}
