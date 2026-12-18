package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Thread-safe in-memory queue model. It contains no audio-engine dependency so UI and
 * playback adapters can share queue state without coupling the model to a decoder.
 */
public final class MusicQueue {
    public enum RepeatMode { OFF, ALL, ONE }

    private final Object lock = new Object();
    private final ArrayList<MusicTrack> tracks = new ArrayList<>();
    private int currentIndex = -1;
    private RepeatMode repeatMode = RepeatMode.OFF;
    private boolean shuffle;

    public void replaceAll(List<MusicTrack> items, int startIndex) {
        synchronized (lock) {
            tracks.clear();
            if (items != null) {
                for (MusicTrack item : items) if (item != null && !item.isEmpty()) tracks.add(item);
            }
            currentIndex = tracks.isEmpty() ? -1 : Math.max(0, Math.min(startIndex, tracks.size() - 1));
        }
    }

    public void add(MusicTrack track) {
        if (track == null || track.isEmpty()) return;
        synchronized (lock) { tracks.add(track); if (currentIndex < 0) currentIndex = 0; }
    }

    public boolean addNext(MusicTrack track) {
        if (track == null || track.isEmpty()) return false;
        synchronized (lock) {
            int insertion = currentIndex < 0 ? 0 : currentIndex + 1;
            tracks.add(insertion, track);
            if (currentIndex < 0) currentIndex = 0;
            return true;
        }
    }

    public MusicTrack removeAt(int index) {
        synchronized (lock) {
            if (index < 0 || index >= tracks.size()) return null;
            MusicTrack removed = tracks.remove(index);
            if (tracks.isEmpty()) currentIndex = -1;
            else if (index < currentIndex) currentIndex--;
            else if (currentIndex >= tracks.size()) currentIndex = tracks.size() - 1;
            return removed;
        }
    }

    public boolean move(int from, int to) {
        synchronized (lock) {
            if (from < 0 || from >= tracks.size() || to < 0 || to >= tracks.size() || from == to) return false;
            MusicTrack moving = tracks.remove(from);
            tracks.add(to, moving);
            if (currentIndex == from) currentIndex = to;
            else if (from < currentIndex && to >= currentIndex) currentIndex--;
            else if (from > currentIndex && to <= currentIndex) currentIndex++;
            return true;
        }
    }

    public MusicTrack current() {
        synchronized (lock) { return currentIndex < 0 ? null : tracks.get(currentIndex); }
    }

    public MusicTrack next() {
        synchronized (lock) {
            if (tracks.isEmpty()) return null;
            if (repeatMode == RepeatMode.ONE && currentIndex >= 0) return tracks.get(currentIndex);
            int next = currentIndex + 1;
            if (next >= tracks.size()) {
                if (repeatMode != RepeatMode.ALL) return null;
                next = 0;
            }
            currentIndex = next;
            return tracks.get(currentIndex);
        }
    }

    public MusicTrack previous() {
        synchronized (lock) {
            if (tracks.isEmpty()) return null;
            int previous = currentIndex - 1;
            if (previous < 0) {
                if (repeatMode != RepeatMode.ALL) return currentIndex < 0 ? null : tracks.get(currentIndex);
                previous = tracks.size() - 1;
            }
            currentIndex = previous;
            return tracks.get(currentIndex);
        }
    }

    public void select(int index) {
        synchronized (lock) { currentIndex = index < 0 || index >= tracks.size() ? -1 : index; }
    }

    public void clear() {
        synchronized (lock) { tracks.clear(); currentIndex = -1; }
    }

    public List<MusicTrack> snapshot() {
        synchronized (lock) { return List.copyOf(tracks); }
    }

    public int currentIndex() { synchronized (lock) { return currentIndex; } }
    public int size() { synchronized (lock) { return tracks.size(); } }
    public boolean isEmpty() { synchronized (lock) { return tracks.isEmpty(); } }
    public RepeatMode repeatMode() { synchronized (lock) { return repeatMode; } }
    public void setRepeatMode(RepeatMode mode) { synchronized (lock) { repeatMode = Objects.requireNonNullElse(mode, RepeatMode.OFF); } }
    public boolean shuffle() { synchronized (lock) { return shuffle; } }
    public void setShuffle(boolean enabled) { synchronized (lock) { shuffle = enabled; } }
}
