package dev.nebula.client.music.youtube;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Thread-safe playback queue for YouTube Music catalog tracks.
 *
 * This class owns queue navigation only; it does not pretend catalog metadata is an audio stream
 * and does not start playback. The eventual player can observe the current track and consume
 * navigation changes without coupling UI code to the network search worker.
 */
public final class YouTubeMusicQueue {
    private final ArrayList<YouTubeMusicSearch.Track> tracks = new ArrayList<>();
    private int currentIndex = -1;

    /** Adds one track. Duplicate video IDs are ignored to avoid repeated pagination entries. */
    public synchronized boolean add(YouTubeMusicSearch.Track track) {
        if (!valid(track) || contains(track.videoId())) return false;
        tracks.add(track);
        if (currentIndex < 0) currentIndex = 0;
        return true;
    }

    /** Adds tracks in source order, ignoring invalid and already queued video IDs. */
    public synchronized int addAll(List<YouTubeMusicSearch.Track> additions) {
        if (additions == null || additions.isEmpty()) return 0;
        int added = 0;
        for (YouTubeMusicSearch.Track track : additions) {
            if (add(track)) added++;
        }
        return added;
    }

    /** Selects a queue entry by index, returning null when the index is invalid. */
    public synchronized YouTubeMusicSearch.Track select(int index) {
        if (index < 0 || index >= tracks.size()) return null;
        currentIndex = index;
        return tracks.get(currentIndex);
    }

    /** Advances without wrapping; null means the queue has reached its end. */
    public synchronized YouTubeMusicSearch.Track next() {
        if (currentIndex < 0 || currentIndex + 1 >= tracks.size()) return null;
        return tracks.get(++currentIndex);
    }

    /** Moves backward without wrapping; null means there is no previous entry. */
    public synchronized YouTubeMusicSearch.Track previous() {
        if (currentIndex <= 0 || tracks.isEmpty()) return null;
        return tracks.get(--currentIndex);
    }

    public synchronized YouTubeMusicSearch.Track current() {
        return currentIndex >= 0 && currentIndex < tracks.size() ? tracks.get(currentIndex) : null;
    }

    public synchronized boolean remove(int index) {
        if (index < 0 || index >= tracks.size()) return false;
        tracks.remove(index);
        if (tracks.isEmpty()) {
            currentIndex = -1;
        } else if (index < currentIndex) {
            currentIndex--;
        } else if (index == currentIndex && currentIndex >= tracks.size()) {
            currentIndex = tracks.size() - 1;
        }
        return true;
    }

    public synchronized void clear() {
        tracks.clear();
        currentIndex = -1;
    }

    /** Immutable snapshot safe for rendering outside the queue lock. */
    public synchronized List<YouTubeMusicSearch.Track> snapshot() {
        return Collections.unmodifiableList(new ArrayList<>(tracks));
    }

    public synchronized int currentIndex() {
        return currentIndex;
    }

    public synchronized int size() {
        return tracks.size();
    }

    public synchronized boolean isEmpty() {
        return tracks.isEmpty();
    }

    private boolean contains(String videoId) {
        for (YouTubeMusicSearch.Track track : tracks) {
            if (Objects.equals(track.videoId(), videoId)) return true;
        }
        return false;
    }

    private static boolean valid(YouTubeMusicSearch.Track track) {
        return track != null && track.videoId() != null && !track.videoId().isBlank()
                && track.title() != null && !track.title().isBlank();
    }
}
