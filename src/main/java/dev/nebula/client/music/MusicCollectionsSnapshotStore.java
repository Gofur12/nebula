package dev.nebula.client.music;

import dev.nebula.client.music.model.PlaylistSnapshot;
import dev.nebula.client.music.model.QueueSnapshot;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Immutable read-side collection state; the LyricsZymu managers remain authoritative. */
public final class MusicCollectionsSnapshotStore {
    private static final Snapshot EMPTY = new Snapshot(
            new QueueSnapshot(List.of(), -1, 0, false), List.of(), "", "");
    private final AtomicReference<Snapshot> current = new AtomicReference<>(EMPTY);

    public void publish(QueueSnapshot queue, List<PlaylistSnapshot> playlists,
                        String selectedPlaylistId, String activePlaylistId) {
        current.set(new Snapshot(queue, playlists, selectedPlaylistId, activePlaylistId));
    }

    public Snapshot current() {
        return current.get();
    }

    public void clear() {
        current.set(EMPTY);
    }

    public record Snapshot(QueueSnapshot queue, List<PlaylistSnapshot> playlists,
                           String selectedPlaylistId, String activePlaylistId) {
        public Snapshot {
            queue = queue == null ? EMPTY.queue() : queue;
            playlists = playlists == null ? List.of() : List.copyOf(playlists);
            selectedPlaylistId = safe(selectedPlaylistId);
            activePlaylistId = safe(activePlaylistId);
        }

        private static String safe(String value) {
            return value == null ? "" : value;
        }
    }
}
