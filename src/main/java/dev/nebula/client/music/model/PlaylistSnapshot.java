package dev.nebula.client.music.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable display snapshot of one source-owned playlist.
 *
 * <p>Playlist persistence and mutations remain owned by the source
 * PlaylistManager; this model contains metadata only.</p>
 */
public record PlaylistSnapshot(
        String id,
        String name,
        long createdAt,
        List<CatalogItem> tracks
) {
    public PlaylistSnapshot {
        id = id == null ? "" : id.trim();
        name = name == null ? "" : name.trim();
        createdAt = Math.max(0L, createdAt);
        tracks = List.copyOf(Objects.requireNonNull(tracks, "tracks"));
        for (CatalogItem track : tracks) {
            Objects.requireNonNull(track, "playlist track");
            if (!track.isPlayableTrack()) {
                throw new IllegalArgumentException("playlist entries must be playable tracks");
            }
        }
    }
}
