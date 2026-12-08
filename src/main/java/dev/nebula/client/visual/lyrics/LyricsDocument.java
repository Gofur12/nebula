package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Immutable, time-ordered lyric document shared by HUD and world renderers. */
public final class LyricsDocument {
    private final List<LyricLine> lines;
    private final String source;
    private final boolean synchronizedLyrics;
    private final double beatMs;
    private final double beatPhase;
    private final float beatConfidence;

    public LyricsDocument(List<LyricLine> lines, String source, boolean synchronizedLyrics) {
        List<LyricLine> copy = new ArrayList<>(lines == null ? List.of() : lines);
        copy.removeIf(line -> line == null || line.text().isBlank());
        copy.sort(Comparator.comparingLong(LyricLine::timeMs));
        BeatData beat = synchronizedLyrics ? detectBeat(copy) : BeatData.NONE;
        if (synchronizedLyrics) inferWordTimings(copy, beat);
        this.beatMs = beat.confidence() > 0.0f ? beat.periodMs() : 0.0;
        this.beatPhase = beat.phaseMs();
        this.beatConfidence = beat.confidence();
        this.lines = List.copyOf(copy);
        this.source = source == null ? "" : source;
        this.synchronizedLyrics = synchronizedLyrics;
    }

    /**
     * LyricsZymu-style fallback timing: estimate word onsets from syllable weight
     * when a provider only supplies line-level LRC timestamps.
     */
    private record BeatData(double periodMs, double phaseMs, float confidence) {
        private static final BeatData NONE = new BeatData(0.0, 0.0, 0.0f);
    }

    /** Detect a stable beat grid from line onsets, matching LyricsZymu's phase search. */
    private static BeatData detectBeat(List<LyricLine> lines) {
        List<Long> starts = new ArrayList<>();
        for (LyricLine line : lines) {
            if (!line.text().isBlank()) starts.add(line.timeMs());
        }
        if (starts.size() < 6) return BeatData.NONE;

        double bestPeriod = 0.0;
        double bestPhase = 0.0;
        float bestScore = 0.0f;
        for (double bpm = 60.0; bpm <= 180.0; bpm += 0.25) {
            double period = 60_000.0 / bpm;
            double sx = 0.0;
            double sy = 0.0;
            for (long time : starts) {
                double angle = (Math.PI * 2.0) * (time % period) / period;
                sx += Math.cos(angle);
                sy += Math.sin(angle);
            }
            float coherence = (float) (Math.sqrt(sx * sx + sy * sy) / starts.size());
            float preference = bpm >= 80.0 && bpm <= 150.0 ? 1.0f : 0.93f;
            if (coherence * preference > bestScore) {
                bestScore = coherence * preference;
                bestPeriod = period;
                double angle = Math.atan2(sy, sx);
                if (angle < 0.0) angle += Math.PI * 2.0;
                bestPhase = angle / (Math.PI * 2.0) * period;
            }
        }
        return bestScore >= 0.45f && bestPeriod > 0.0
                ? new BeatData(bestPeriod, bestPhase, Math.min(1.0f, bestScore))
                : BeatData.NONE;
    }

    private static void inferWordTimings(List<LyricLine> lines, BeatData beat) {
        List<Float> rates = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            LyricLine line = lines.get(i);
            String[] tokens = line.text().trim().split("\\s+");
            long gap = nextLineGap(lines, i);
            if (line.words().isEmpty() && tokens.length >= 3 && gap >= 900L && gap <= 9000L) {
                float total = 0.0f;
                for (String token : tokens) total += wordWeight(token);
                rates.add(total / (gap * 0.85f / 1000.0f));
            }
        }
        float syllablesPerSecond = 4.0f;
        if (!rates.isEmpty()) {
            rates.sort(Float::compare);
            syllablesPerSecond = rates.get(rates.size() / 2);
        }
        syllablesPerSecond = Math.max(2.2f, Math.min(8.0f, syllablesPerSecond));

        for (int i = 0; i < lines.size(); i++) {
            LyricLine line = lines.get(i);
            if (!line.words().isEmpty()) continue;
            String trimmed = line.text().trim();
            if (trimmed.isEmpty()) continue;
            String[] tokens = trimmed.split("\\s+");
            if (tokens.length < 2) continue;

            long start = line.timeMs();
            long gap = Math.max(200L, Math.min(nextLineGap(lines, i), 7000L));
            float total = 0.0f;
            float[] weights = new float[tokens.length];
            for (int j = 0; j < tokens.length; j++) {
                weights[j] = wordWeight(tokens[j]);
                total += weights[j];
            }
            long duration = Math.max(300L, Math.round(total / syllablesPerSecond * 1000.0));
            duration = Math.min(Math.round(gap * 0.92), duration);
            List<LyricWord> words = new ArrayList<>(tokens.length);
            double grid = 0.0;
            if (beat.confidence() > 0.0f) {
                double perWord = (double) duration / tokens.length;
                grid = perWord < beat.periodMs() * 0.5 * 0.75
                        ? beat.periodMs() / 4.0 : beat.periodMs() / 2.0;
            }
            double accumulated = 0.0;
            long previous = start - 1L;
            for (int j = 0; j < tokens.length; j++) {
                double estimated = start + accumulated / total * duration;
                if (j == 0) estimated = start;
                else if (grid > 0.0) {
                    double relative = estimated - beat.phaseMs();
                    double snapped = beat.phaseMs() + Math.round(relative / grid) * grid;
                    if (Math.abs(snapped - estimated) < grid * 0.6) estimated = snapped;
                }
                long wordStart = j == 0 ? start
                        : Math.max(previous + 40L, Math.round(estimated));
                wordStart = Math.min(wordStart, start + Math.round(gap * 0.97));
                long wordEnd = j + 1 < tokens.length
                        ? Math.max(wordStart, start + Math.round((accumulated + weights[j]) / total * duration))
                        : Math.max(wordStart + 200L, Math.min(start + gap, wordStart + 900L));
                words.add(new LyricWord(wordStart, wordEnd, tokens[j]));
                previous = wordStart;
                accumulated += weights[j];
            }
            lines.set(i, new LyricLine(line.timeMs(), line.text(), words));
        }
    }

    private static long nextLineGap(List<LyricLine> lines, int index) {
        long start = lines.get(index).timeMs();
        long end = index + 1 < lines.size() ? lines.get(index + 1).timeMs() : start + 5000L;
        return Math.max(1L, end - start);
    }

    private static float wordWeight(String word) {
        int syllables = 0;
        boolean previousVowel = false;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            boolean vowel = "aeiouyäöüáàâãåæéèêëíìîïóòôõøœúùûüýÿıİAEIOUYÄÖÜÁÀÂÃÅÆÉÈÊËÍÌÎÏÓÒÔÕØŒÚÙÛÝŸ".indexOf(ch) >= 0;
            if (vowel && !previousVowel) syllables++;
            previousVowel = vowel;
        }
        float weight = Math.max(1, syllables);
        if (!word.isEmpty() && ",.!?;:)…".indexOf(word.charAt(word.length() - 1)) >= 0) weight += 0.6f;
        return weight;
    }

    public List<LyricLine> lines() {
        return lines;
    }

    public String source() {
        return source;
    }

    public boolean synchronizedLyrics() {
        return synchronizedLyrics;
    }

    /** Returns the index of the current line, or -1 before the first timestamp. */
    public int activeIndex(long positionMs) {
        int low = 0;
        int high = lines.size() - 1;
        int result = -1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (lines.get(mid).timeMs() <= positionMs) {
                result = mid;
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }

    public LyricLine activeLine(long positionMs) {
        int index = activeIndex(positionMs);
        return index < 0 ? null : lines.get(index);
    }

    public List<LyricLine> window(long positionMs, int before, int after) {
        int active = activeIndex(positionMs);
        if (active < 0) active = 0;
        int start = Math.max(0, active - Math.max(0, before));
        int end = Math.min(lines.size(), active + Math.max(0, after) + 1);
        return lines.subList(start, end);
    }

    /** Decaying pulse immediately after the detected beat; zero when no reliable grid exists. */
    public float beatPulse(long positionMs) {
        if (beatMs <= 0.0 || beatConfidence <= 0.0f) return 0.0f;
        double phase = ((positionMs - beatPhase) % beatMs + beatMs) % beatMs;
        return (float) Math.exp(-phase / (beatMs * 0.18)) * beatConfidence;
    }

    public double beatPeriodMs() {
        return beatMs;
    }

    public float beatConfidence() {
        return beatConfidence;
    }

    public boolean wordSynchronized() {
        return lines.stream().anyMatch(LyricLine::wordSynchronized);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }
}
