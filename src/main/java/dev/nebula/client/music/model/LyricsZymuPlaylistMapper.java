package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Maps source-owned playlist metadata into an immutable Nebula display snapshot. */
public final class LyricsZymuPlaylistMapper<P, T> {
    private final Access<P, T> access;
    private final LyricsZymuTrackMapper<T> trackMapper;

    public LyricsZymuPlaylistMapper(Access<P, T> access, LyricsZymuTrackMapper<T> trackMapper) {
        this.access = Objects.requireNonNull(access, "access");
        this.trackMapper = Objects.requireNonNull(trackMapper, "trackMapper");
    }

    public PlaylistSnapshot map(P source) {
        Objects.requireNonNull(source, "source");
        Iterable<? extends T> sourceTracks = Objects.requireNonNull(
                access.tracks(source), "playlist tracks");
        List<CatalogItem> tracks = new ArrayList<>();
        for (T track : sourceTracks) {
            tracks.add(trackMapper.map(track));
        }
        return new PlaylistSnapshot(
                access.id(source), access.name(source), access.createdAt(source), tracks);
    }

    /** Playlist access is limited to display metadata and ordered source tracks. */
    public interface Access<P, T> {
        String id(P playlist);
        String name(P playlist);
        long createdAt(P playlist);
        Iterable<? extends T> tracks(P playlist);
    }
}
