package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Dependency-free checks for the source-owned playback queue snapshot. */
public final class QueueSnapshotContractTest {
    private QueueSnapshotContractTest() {
    }

    public static void main(String[] args) {
        preservesQueueOrderAndCurrentSelection();
        isolatesPublishedQueueFromSourceMutation();
        validatesQueueStateAndTrackTypes();
        System.out.println("Queue snapshot contract checks passed.");
    }

    private static void preservesQueueOrderAndCurrentSelection() {
        CatalogItem first = track("one", "First");
        CatalogItem second = track("two", "Second");
        QueueSnapshot snapshot = new QueueSnapshot(List.of(first, second), 1, 2, true);
        check(snapshot.tracks().size() == 2, "queue size");
        check(snapshot.tracks().get(0).equals(first), "queue order first");
        check(snapshot.currentTrack().equals(second), "current index selects source track");
        check(snapshot.repeatMode() == 2, "source repeat mode preserved without reinterpretation");
        check(snapshot.shuffle(), "shuffle state preserved");
    }

    private static void isolatesPublishedQueueFromSourceMutation() {
        List<CatalogItem> source = new ArrayList<>(List.of(track("one", "First")));
        QueueSnapshot snapshot = new QueueSnapshot(source, 0, 0, false);
        source.clear();
        check(snapshot.tracks().size() == 1, "snapshot independent from source list");
        try {
            snapshot.tracks().clear();
            throw new AssertionError("published queue must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
    }

    private static void validatesQueueStateAndTrackTypes() {
        expectIllegalArgument(() -> new QueueSnapshot(List.of(track("one", "One")), 1, 0, false));
        expectIllegalArgument(() -> new QueueSnapshot(List.of(), 0, 0, false));
        expectIllegalArgument(() -> new QueueSnapshot(List.of(track("one", "One")), 0, 3, false));
        expectIllegalArgument(() -> new QueueSnapshot(
                List.of(new CatalogItem("Spotify", "album", CatalogItem.Type.ALBUM,
                        "Album", "", 0L, "", "", "spotify:album:x", false)),
                0, 0, false));
        expectNullPointer(() -> new QueueSnapshot(null, -1, 0, false));
    }

    private static CatalogItem track(String id, String title) {
        return new CatalogItem("Spotify", id, CatalogItem.Type.TRACK,
                title, "", 10_000L, "", "", "spotify:track:" + id, false);
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
            throw new AssertionError("invalid queue state must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }

    private static void expectNullPointer(Runnable action) {
        try {
            action.run();
            throw new AssertionError("missing queue list must be rejected");
        } catch (NullPointerException expected) {
            // Expected.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
