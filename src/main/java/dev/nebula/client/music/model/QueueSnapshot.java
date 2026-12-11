package dev.nebula.client.music.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable read-side view of the source player's current queue.
 *
 * <p>This value does not own playback or queue mutation. The source audio
 * player remains authoritative for queue order, current index, repeat and
 * shuffle state.</p>
 */
public record QueueSnapshot(
        List<CatalogItem> tracks,
        int currentIndex,
        int repeatMode,
        boolean shuffle
) {
    public QueueSnapshot {
        tracks = List.copyOf(Objects.requireNonNull(tracks, "tracks"));
        for (CatalogItem track : tracks) {
            Objects.requireNonNull(track, "queue track");
            if (!track.isPlayableTrack()) {
                throw new IllegalArgumentException("queue entries must be playable tracks");
            }
        }
        if (currentIndex < -1 || currentIndex >= tracks.size()) {
            throw new IllegalArgumentException("currentIndex is outside the queue");
        }
        if (repeatMode < 0 || repeatMode > 2) {
            throw new IllegalArgumentException("repeatMode must be in the source range 0..2");
        }
    }

    public CatalogItem currentTrack() {
        return currentIndex < 0 ? null : tracks.get(currentIndex);
    }
}
