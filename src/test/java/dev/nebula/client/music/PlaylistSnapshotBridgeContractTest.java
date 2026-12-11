package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.PlaylistSnapshot;

import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Contract checks for client-thread playlist snapshot publication. */
public final class PlaylistSnapshotBridgeContractTest {
    private PlaylistSnapshotBridgeContractTest() { }

    public static void main(String[] args) {
        ArrayDeque<Runnable> pending = new ArrayDeque<>();
        AtomicBoolean clientThread = new AtomicBoolean(false);
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(
                pending::add, clientThread::get);
        List<String> source = new java.util.ArrayList<>(List.of("mix", "focus"));
        AtomicBoolean sourceReadOnClient = new AtomicBoolean(false);
        AtomicReference<List<PlaylistSnapshot>> published = new AtomicReference<>();

        Runnable completion = new PlaylistSnapshotBridge(dispatcher).wrapRefresh(
                () -> {
                    sourceReadOnClient.set(clientThread.get());
                    return source;
                },
                id -> new PlaylistSnapshot(id, id, 10L, List.of(track(id))),
                published::set);

        completion.run();
        check(published.get() == null, "worker completion must defer publication");
        clientThread.set(true);
        check(pending.size() == 1, "one client task is queued");
        pending.remove().run();

        List<PlaylistSnapshot> snapshots = published.get();
        check(sourceReadOnClient.get(), "source playlists are read on client thread");
        check(snapshots.size() == 2, "all playlists are copied");
        check(snapshots.get(0).id().equals("mix") && snapshots.get(1).id().equals("focus"),
                "playlist order is preserved");
        source.clear();
        check(snapshots.size() == 2, "published list is independent of source mutation");
        try {
            snapshots.clear();
            throw new AssertionError("published playlists must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
        System.out.println("Playlist snapshot bridge contract checks passed.");
    }

    private static CatalogItem track(String id) {
        return new CatalogItem("test", id, CatalogItem.Type.TRACK, id, "", 1, "", "", "", false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
