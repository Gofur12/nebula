package dev.nebula.client.visual.lyrics;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Song-relative lyric cue clock. It accepts timestamps from any provider and
 * keeps playback timing independent from rendering and provider integrations.
 */
public final class LyricsTimeline {
    private List<Cue> cues = List.of();
    private long anchorPositionMillis;
    private long anchorNanos;
    private boolean playing;

    public synchronized void setTimeline(List<Cue> source, long positionMillis, boolean isPlaying) {
        ArrayList<Cue> copy = new ArrayList<>(source == null ? List.of() : source);
        copy.removeIf(cue -> cue == null || cue.text() == null || cue.text().isBlank()
                || cue.startMillis() < 0);
        copy.sort(Comparator.comparingLong(Cue::startMillis));
        cues = List.copyOf(copy);
        anchorPositionMillis = Math.max(0L, positionMillis);
        anchorNanos = System.nanoTime();
        playing = isPlaying;
    }

    public synchronized void updatePlaybackPosition(long positionMillis, boolean isPlaying) {
        anchorPositionMillis = Math.max(0L, positionMillis);
        anchorNanos = System.nanoTime();
        playing = isPlaying;
    }

    public synchronized long positionMillis() {
        if (!playing) return anchorPositionMillis;
        long elapsed = Math.max(0L, (System.nanoTime() - anchorNanos) / 1_000_000L);
        return anchorPositionMillis + elapsed;
    }

    public synchronized Lines currentLines() {
        if (cues.isEmpty()) return null;
        long position = positionMillis();
        int active = -1;
        for (int i = 0; i < cues.size(); i++) {
            if (cues.get(i).startMillis() > position) break;
            active = i;
        }
        if (active < 0) return new Lines("", cues.getFirst().text());
        String next = active + 1 < cues.size() ? cues.get(active + 1).text() : "";
        return new Lines(cues.get(active).text(), next);
    }

    public record Cue(long startMillis, String text) {}
    public record Lines(String current, String next) {}
}
