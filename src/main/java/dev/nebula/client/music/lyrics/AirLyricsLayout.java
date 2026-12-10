package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.List;

/**
 * Render-independent layout model adapted from LyricsZymu's AirLyrics renderer.
 *
 * The source places short lyric chunks at changing angular positions in the open sky,
 * keeps neighboring chunks away from the same slot, and lets each chunk fade in according
 * to lyric timing. World queries and billboard drawing remain the responsibility of a
 * future Minecraft render adapter.
 */
public final class AirLyricsLayout {
    private static final float[][] SOURCE_SKY_SLOTS = {
            {-22f, 7f}, {20f, -4f}, {-6f, -12f}, {16f, 12f},
            {-26f, -8f}, {8f, 4f}, {-14f, 14f}, {26f, 6f},
            {2f, -16f}, {-18f, 0f}, {12f, -10f}, {-8f, 9f}
    };
    private static final long REVEAL_MS = 450L;
    private static final long EXIT_MS = 520L;
    private static final int MAX_VISIBLE_CHUNKS = 12;

    private final ArrayList<ExitingFrame> exiting = new ArrayList<>(1);
    private List<ChunkFrame> lastActive = List.of();
    private long lastLineKey = Long.MIN_VALUE;
    private long lastPositionMs = -1L;

    public void clear() {
        exiting.clear();
        lastActive = List.of();
        lastLineKey = Long.MIN_VALUE;
        lastPositionMs = -1L;
    }

    /**
     * Samples the current line into sky-anchored chunks. When skyOpen is false the source
     * renderer suppresses sky placement unless underground display is explicitly enabled.
     */
    public Frame sample(LyricsTimeline timeline, long lineChangedAtMs,
                               long nowMs, float cameraYaw, float cameraPitch,
                               boolean skyOpen, boolean showUnderground) {
        return sample(timeline, lineChangedAtMs, nowMs, cameraYaw, cameraPitch,
                skyOpen, showUnderground, 1f);
    }

    /** Source-compatible animation speed control; higher values shorten reveal and exit. */
    public Frame sample(LyricsTimeline timeline, long lineChangedAtMs,
                               long nowMs, float cameraYaw, float cameraPitch,
                               boolean skyOpen, boolean showUnderground, float transitionSpeed) {
        float speed = Float.isFinite(transitionSpeed)
                ? clamp(transitionSpeed, 0.3f, 4f) : 1f;
        if (timeline == null || !timeline.hasLyrics()) {
            clear();
            return Frame.empty();
        }
        long position = timeline.positionMs();
        // A backward seek must restart reveal state even when it is shorter than 1.5 s.
        // Without this reset, chunks already revealed at the old position can linger.
        if (lastPositionMs >= 0L && position < lastPositionMs - 250L) clear();

        // A timestamp gap is not the same as lyrics becoming unavailable. Retire the
        // previous sky chunks and let their exit animation finish instead of clearing
        // them on the first frame between two lyric lines.
        if (timeline.active() == null) {
            if (lastLineKey != Long.MIN_VALUE && !lastActive.isEmpty()) {
                exiting.clear();
                exiting.add(new ExitingFrame(lastActive, nowMs));
                lastActive = List.of();
                lastLineKey = Long.MIN_VALUE;
            }
            lastPositionMs = position;
            return !skyOpen && !showUnderground
                    ? Frame.empty() : frameWithExiting(nowMs, speed, !skyOpen);
        }
        if (!skyOpen && !showUnderground) {
            // Do not retain sky chunks while placement is suppressed; otherwise stale
            // exit frames can briefly reappear when the player returns above ground.
            exiting.clear();
            lastActive = List.of();
            lastLineKey = Long.MIN_VALUE;
            lastPositionMs = position;
            return Frame.empty();
        }

        LyricsLine line = timeline.active();
        long lineKey = (((long) line.index()) << 32) ^ line.startMs();
        if (lastLineKey != Long.MIN_VALUE && lineKey != lastLineKey && !lastActive.isEmpty()) {
            exiting.clear();
            exiting.add(new ExitingFrame(lastActive, nowMs));
        }
        lastLineKey = lineKey;
        lastPositionMs = position;
        List<Chunk> chunks = chunks(line);
        if (chunks.isEmpty()) {
            lastActive = List.of();
            return Frame.empty();
        }

        int activeChunk = activeChunkIndex(chunks, timeline.positionMs());
        ArrayList<ChunkFrame> frames = new ArrayList<>();
        int count = Math.min(MAX_VISIBLE_CHUNKS, chunks.size());
        int first = Math.max(0, Math.min(chunks.size() - count, activeChunk - count + 1));
        for (int i = first; i < Math.min(chunks.size(), first + count); i++) {
            Chunk chunk = chunks.get(i);
            long revealAt = chunk.startMs();
            float alpha = easeOutCubic((float) (timeline.positionMs() - revealAt) * speed / REVEAL_MS);
            if (alpha <= 0.005f) continue;

            int slot = stableSlot(line.index(), i);
            float[] offset = SOURCE_SKY_SLOTS[slot];
            float yaw = wrapDegrees(cameraYaw + offset[0]);
            float pitch = clamp(cameraPitch + offset[1] + 12f, -80f, 80f);
            float distance = 6.5f + unitHash(line.index(), i, 3) * 8.5f;
            float size = 0.82f + unitHash(line.index(), i, 7) * 0.5f;
            frames.add(new ChunkFrame(chunk.text(), i, slot, yaw, pitch, distance,
                    size, alpha, chunk.startMs(), chunk.endMs()));
        }
        lastActive = List.copyOf(frames);
        ArrayList<ChunkFrame> combined = new ArrayList<>(frames);
        combined.addAll(exitingFrames(nowMs, speed));
        return new Frame(combined, true, !skyOpen);
    }

    private Frame frameWithExiting(long nowMs, float speed, boolean undergroundFallback) {
        return new Frame(exitingFrames(nowMs, speed), true, undergroundFallback);
    }

    private List<ChunkFrame> exitingFrames(long nowMs, float speed) {
        ArrayList<ChunkFrame> frames = new ArrayList<>();
        for (int i = exiting.size() - 1; i >= 0; i--) {
            ExitingFrame old = exiting.get(i);
            float fade = 1f - easeOutCubic((float) (nowMs - old.exitAtMs) * speed / EXIT_MS);
            if (fade <= 0.005f) {
                exiting.remove(i);
                continue;
            }
            for (ChunkFrame chunk : old.chunks) {
                frames.add(new ChunkFrame(chunk.text(), chunk.chunkIndex(), chunk.slot(),
                        chunk.yawOffsetDegrees(), chunk.pitchOffsetDegrees(), chunk.distance(),
                        chunk.scale(), chunk.opacity() * fade, chunk.startMs(), chunk.endMs()));
            }
        }
        return List.copyOf(frames);
    }

    private static List<Chunk> chunks(LyricsLine line) {
        List<LyricsLine.WordTiming> words = line.words();
        if (words.isEmpty()) {
            String[] tokens = line.text().trim().split("\\s+");
            if (tokens.length == 0 || tokens[0].isEmpty()) return List.of();
            long span = Math.max(tokens.length * 100L, line.endMs() - line.startMs());
            ArrayList<Chunk> fallback = new ArrayList<>();
            for (int i = 0; i < tokens.length; i++) {
                long start = line.startMs() + span * i / tokens.length;
                long end = line.startMs() + span * (i + 1) / tokens.length;
                fallback.add(new Chunk(tokens[i], start, end));
            }
            return List.copyOf(fallback);
        }

        ArrayList<Chunk> result = new ArrayList<>();
        for (int i = 0; i < words.size();) {
            LyricsLine.WordTiming word = words.get(i);
            String text = clean(word.text());
            if (text.isEmpty()) { i++; continue; }
            long start = word.startMs(), end = word.endMs();
            if (text.length() <= 3 && i + 1 < words.size()) {
                String next = clean(words.get(i + 1).text());
                if (!next.isEmpty()) {
                    text += " " + next;
                    end = words.get(i + 1).endMs();
                    i++;
                }
            }
            result.add(new Chunk(text, start, Math.max(start, end)));
            i++;
        }
        return List.copyOf(result);
    }

    private static String clean(String value) {
        if (value == null || value.isBlank()) return "";
        int start = 0, end = value.length();
        while (start < end && !keep(value.charAt(start))) start++;
        while (end > start && !keep(value.charAt(end - 1))) end--;
        return value.substring(start, end);
    }

    private static boolean keep(char c) {
        return Character.isLetterOrDigit(c) || c == '*' || c == '\'';
    }

    private static int activeChunkIndex(List<Chunk> chunks, long positionMs) {
        int found = 0;
        for (int i = 0; i < chunks.size(); i++) {
            if (chunks.get(i).startMs() <= positionMs) found = i;
            else break;
        }
        return found;
    }

    private static int stableSlot(int line, int chunk) {
        int slot = Math.floorMod(line * 7 + chunk * 5 + 3, SOURCE_SKY_SLOTS.length);
        int previous = Math.floorMod(line * 7 + (chunk - 1) * 5 + 3, SOURCE_SKY_SLOTS.length);
        if (slot == previous) slot = (slot + 1) % SOURCE_SKY_SLOTS.length;
        return slot;
    }

    private static float unitHash(int line, int chunk, int salt) {
        int value = line * 0x45d9f3b + chunk * 0x119de1f3 + salt * 0x3449;
        value = (value ^ (value >>> 16)) * 0x45d9f3b;
        value ^= value >>> 16;
        return (value & 0x7fffffff) / (float) Integer.MAX_VALUE;
    }

    private static float wrapDegrees(float value) {
        return ((value % 360f) + 360f) % 360f;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float easeOutCubic(float value) {
        float t = clamp(value, 0f, 1f);
        float inverse = 1f - t;
        return 1f - inverse * inverse * inverse;
    }

    private record Chunk(String text, long startMs, long endMs) {}
    private record ExitingFrame(List<ChunkFrame> chunks, long exitAtMs) {
        private ExitingFrame { chunks = List.copyOf(chunks); }
    }

    public record ChunkFrame(String text, int chunkIndex, int slot,
                             float yawOffsetDegrees, float pitchOffsetDegrees,
                             float distance, float scale, float opacity,
                             long startMs, long endMs) {}

    public record Frame(List<ChunkFrame> chunks, boolean skyVisible, boolean undergroundFallback) {
        public Frame {
            chunks = chunks == null ? List.of() : List.copyOf(chunks);
        }
        public static Frame empty() { return new Frame(List.of(), false, false); }
        public boolean isEmpty() { return chunks.isEmpty(); }
    }
}
