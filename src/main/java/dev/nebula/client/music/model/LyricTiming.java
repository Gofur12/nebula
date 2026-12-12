package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Derived word-level timing and beat-grid data for a lyric snapshot.
 *
 * <p>The calculation is portable and preserves the source timing algorithm;
 * rendering code can consume these values without owning the calculation.</p>
 */
public final class LyricTiming {
    private final long[][] wordStart;
    private final long[][] wordEnd;
    public final double beatMs;
    public final double beatPhase;
    public final float confidence;
    public final float sylPerSec;

    private static final Map<List<NowPlaying.Line>, LyricTiming> CACHE =
            Collections.synchronizedMap(new IdentityHashMap<>());

    private LyricTiming(long[][] wordStarts, long[][] wordEnds, double beatMs, double beatPhase,
                        float confidence, float syllablesPerSecond) {
        this.wordStart = wordStarts;
        this.wordEnd = wordEnds;
        this.beatMs = beatMs;
        this.beatPhase = beatPhase;
        this.confidence = confidence;
        this.sylPerSec = syllablesPerSecond;
    }

    public static LyricTiming of(List<NowPlaying.Line> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }

        LyricTiming timing = CACHE.get(lines);
        if (timing == null) {
            timing = build(lines);
            if (CACHE.size() > 20) {
                CACHE.clear();
            }
            CACHE.put(lines, timing);
        }
        return timing;
    }

    static float weight(String word) {
        if (word == null || word.isEmpty()) {
            return 1.0F;
        }
        float syllables = NowPlaying.syllables(word);
        char last = word.charAt(word.length() - 1);
        if (last == ',' || last == '.' || last == '!' || last == '?' || last == ')') {
            syllables += 0.6F;
        }
        return syllables;
    }

    private static long nextStart(List<NowPlaying.Line> lines, int index) {
        return index + 1 < lines.size()
                ? lines.get(index + 1).timeMs()
                : lines.get(index).timeMs() + 5_000L;
    }

    private static LyricTiming build(List<NowPlaying.Line> lines) {
        int count = lines.size();
        List<Float> rates = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            NowPlaying.Line line = lines.get(i);
            if (line.words().length >= 3) {
                long gap = nextStart(lines, i) - line.timeMs();
                if (gap >= 900L && gap <= 9_000L) {
                    float syllables = 0.0F;
                    for (String word : line.words()) {
                        syllables += weight(word);
                    }
                    rates.add(syllables / (gap * 0.85F / 1_000.0F));
                }
            }
        }

        float syllablesPerSecond = 4.0F;
        if (!rates.isEmpty()) {
            Collections.sort(rates);
            syllablesPerSecond = rates.get(rates.size() / 2);
        }
        syllablesPerSecond = Math.max(2.2F, Math.min(8.0F, syllablesPerSecond));

        List<Long> starts = new ArrayList<>();
        for (NowPlaying.Line line : lines) {
            if (!line.text().isBlank()) {
                starts.add(line.timeMs());
            }
        }

        double bestBeat = 0.0;
        double bestPhase = 0.0;
        float bestScore = 0.0F;
        if (starts.size() >= 6) {
            for (double bpm = 60.0; bpm <= 180.0; bpm += 0.25) {
                double period = 60_000.0 / bpm;
                double sumX = 0.0;
                double sumY = 0.0;
                for (long time : starts) {
                    double angle = Math.PI * 2.0 * (time % period) / period;
                    sumX += Math.cos(angle);
                    sumY += Math.sin(angle);
                }

                float score = (float) (Math.sqrt(sumX * sumX + sumY * sumY) / starts.size());
                float preference = bpm >= 80.0 && bpm <= 150.0 ? 1.0F : 0.93F;
                if (score * preference > bestScore) {
                    bestScore = score * preference;
                    bestBeat = period;
                    double angle = Math.atan2(sumY, sumX);
                    if (angle < 0.0) {
                        angle += Math.PI * 2.0;
                    }
                    bestPhase = angle / (Math.PI * 2.0) * period;
                }
            }
        }

        boolean useGrid = bestScore >= 0.45F && bestBeat > 0.0;
        long[][] wordStarts = new long[count][];
        long[][] wordEnds = new long[count][];

        for (int lineIndex = 0; lineIndex < count; lineIndex++) {
            NowPlaying.Line line = lines.get(lineIndex);
            String[] words = line.words();
            wordStarts[lineIndex] = new long[words.length];
            wordEnds[lineIndex] = new long[words.length];
            long[] exactEnds = line.wordEnds();
            if (exactEnds != null && exactEnds.length == words.length) {
                for (int wordIndex = 0; wordIndex < words.length; wordIndex++) {
                    wordEnds[lineIndex][wordIndex] = exactEnds[wordIndex] > 0L
                            ? exactEnds[wordIndex] : -1L;
                }
            } else {
                Arrays.fill(wordEnds[lineIndex], -1L);
            }
            if (words.length == 0) {
                continue;
            }

            if (line.wordTimes() != null && line.wordTimes().length == words.length) {
                wordStarts[lineIndex] = line.wordTimes().clone();
                continue;
            }

            long start = line.timeMs();
            long gap = Math.min(nextStart(lines, lineIndex) - start, 7_000L);
            float totalWeight = 0.0F;
            for (String word : words) {
                totalWeight += weight(word);
            }

            double duration = Math.min(gap * 0.92, Math.max(300.0, totalWeight / syllablesPerSecond * 1_000.0));
            double accumulatedWeight = 0.0;
            double grid = 0.0;
            if (useGrid) {
                double perWord = duration / words.length;
                grid = perWord < bestBeat / 2.0 * 0.75 ? bestBeat / 4.0 : bestBeat / 2.0;
            }

            long previous = start - 1L;
            for (int wordIndex = 0; wordIndex < words.length; wordIndex++) {
                double time = start + accumulatedWeight / totalWeight * duration;
                if (wordIndex == 0) {
                    time = start;
                } else if (grid > 0.0) {
                    double relative = time - bestPhase;
                    double snapped = bestPhase + Math.round(relative / grid) * grid;
                    if (Math.abs(snapped - time) < grid * 0.6) {
                        time = snapped;
                    }
                }

                long timestamp = Math.max(previous + 40L, Math.round(time));
                timestamp = Math.min(timestamp, start + (long) (gap * 0.97));
                wordStarts[lineIndex][wordIndex] = timestamp;
                previous = timestamp;
                accumulatedWeight += weight(words[wordIndex]);
            }
        }

        return new LyricTiming(
                wordStarts,
                wordEnds,
                useGrid ? bestBeat : 0.0,
                bestPhase,
                useGrid ? Math.min(1.0F, bestScore) : 0.0F,
                syllablesPerSecond
        );
    }

    /** Returns a deep copy of the derived word-start timestamps. */
    public long[][] wordStarts() {
        long[][] copy = new long[this.wordStart.length][];
        for (int i = 0; i < this.wordStart.length; i++) {
            copy[i] = this.wordStart[i].clone();
        }
        return copy;
    }

    public float wordPosition(int line, long progress, long lineEnd) {
        if (line < 0 || line >= this.wordStart.length) {
            return -1.0F;
        }

        long[] starts = this.wordStart[line];
        if (starts.length == 0) {
            return -1.0F;
        }

        int index = Arrays.binarySearch(starts, progress);
        if (index < 0) {
            index = -index - 2;
        }
        if (index < 0) {
            return 0.0F;
        }
        long exactEnd = this.wordEnd[line][index];
        if (exactEnd > starts[index]) {
            float fraction = (float) (progress - starts[index]) / (float) (exactEnd - starts[index]);
            return index + Math.max(0.0F, Math.min(0.999F, fraction));
        }
        if (index >= starts.length - 1) {
            long end = Math.max(starts[starts.length - 1] + 200L,
                    Math.min(lineEnd, starts[starts.length - 1] + 900L));
            return starts.length - 1
                    + Math.min(0.999F, (float) (progress - starts[starts.length - 1])
                    / (float) (end - starts[starts.length - 1]));
        }
        return index + (float) (progress - starts[index])
                / (float) Math.max(1L, starts[index + 1] - starts[index]);
    }

    public float beatPulse(long progress) {
        if (this.beatMs <= 0.0) {
            return 0.0F;
        }
        double phase = ((progress - this.beatPhase) % this.beatMs + this.beatMs) % this.beatMs;
        return (float) Math.exp(-phase / (this.beatMs * 0.18)) * this.confidence;
    }
}
