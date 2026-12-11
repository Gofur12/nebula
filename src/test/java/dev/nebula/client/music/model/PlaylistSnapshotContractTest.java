package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Dependency-free checks for source-owned playlist display snapshots. */
public final class PlaylistSnapshotContractTest {
    private PlaylistSnapshotContractTest() {
    }

    public static void main(String[] args) {
        preservesPlaylistIdentityAndTrackOrder();
        isolatesSnapshotFromSourceMutation();
        normalizesOptionalMetadataAndRejectsContextItems();
        System.out.println("Playlist snapshot contract checks passed.");
    }

    private static void preservesPlaylistIdentityAndTrackOrder() {
        CatalogItem first = track("one", "First");
        CatalogItem second = track("two", "Second");
        PlaylistSnapshot snapshot = new PlaylistSnapshot(
                " playlist-1 ", " Favorites ", 123L, List.of(first, second));
        check("playlist-1".equals(snapshot.id()), "playlist identity trimmed");
        check("Favorites".equals(snapshot.name()), "playlist name trimmed");
        check(snapshot.createdAt() == 123L, "creation timestamp preserved");
        check(snapshot.tracks().equals(List.of(first, second)), "playlist track order preserved");
    }

    private static void isolatesSnapshotFromSourceMutation() {
        List<CatalogItem> source = new ArrayList<>(List.of(track("one", "First")));
        PlaylistSnapshot snapshot = new PlaylistSnapshot("p", "P", 1L, source);
        source.clear();
        check(snapshot.tracks().size() == 1, "snapshot independent from source list");
        try {
            snapshot.tracks().clear();
            throw new AssertionError("playlist tracks must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
    }

    private static void normalizesOptionalMetadataAndRejectsContextItems() {
        PlaylistSnapshot empty = new PlaylistSnapshot(null, null, -1L, List.of());
        check(empty.id().isEmpty() && empty.name().isEmpty(), "nullable labels normalized");
        check(empty.createdAt() == 0L, "negative timestamp clamped");
        try {
            new PlaylistSnapshot("p", "P", 1L, List.of(
                    new CatalogItem("Spotify", "album", CatalogItem.Type.ALBUM,
                            "Album", "", 0L, "", "", "spotify:album:x", false)));
            throw new AssertionError("playlist entries must be tracks");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        try {
            new PlaylistSnapshot("p", "P", 1L, null);
            throw new AssertionError("null playlist tracks must be rejected");
        } catch (NullPointerException expected) {
            // Expected.
        }
    }

    private static CatalogItem track(String id, String title) {
        return new CatalogItem("Spotify", id, CatalogItem.Type.TRACK,
                title, "", 10_000L, "", "", "spotify:track:" + id, false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
