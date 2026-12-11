package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.QueueSnapshot;

import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Contract checks for client-thread queue sampling and publication. */
public final class QueueSnapshotBridgeContractTest {
    private QueueSnapshotBridgeContractTest() { }

    public static void main(String[] args) {
        ArrayDeque<Runnable> pending = new ArrayDeque<>();
        AtomicBoolean clientThread = new AtomicBoolean(false);
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(
                pending::add, clientThread::get);
        List<CatalogItem> source = new java.util.ArrayList<>(List.of(track("a"), track("b")));
        AtomicReference<QueueSnapshot> published = new AtomicReference<>();
        AtomicBoolean sourceReadOnClient = new AtomicBoolean(false);

        Runnable completion = new QueueSnapshotBridge(dispatcher).wrapRefresh(
                () -> {
                    sourceReadOnClient.set(clientThread.get());
                    return source;
                },
                item -> item,
                () -> clientThread.get() ? 1 : -1,
                () -> 2,
                () -> true,
                published::set);

        completion.run();
        check(published.get() == null, "worker completion must defer publication");
        check(pending.size() == 1, "one client task is queued");
        clientThread.set(true);
        pending.remove().run();

        QueueSnapshot snapshot = published.get();
        check(sourceReadOnClient.get(), "source queue is read on client thread");
        check(snapshot != null && snapshot.tracks().size() == 2, "ordered queue is published");
        check(snapshot.currentIndex() == 1 && snapshot.currentTrack().id().equals("b"),
                "selection is sampled in the same client task");
        check(snapshot.repeatMode() == 2 && snapshot.shuffle(), "repeat and shuffle are preserved");
        source.clear();
        check(snapshot.tracks().size() == 2, "published queue is independent of source mutation");
        try {
            snapshot.tracks().clear();
            throw new AssertionError("published tracks must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected.
        }
        System.out.println("Queue snapshot bridge contract checks passed.");
    }

    private static CatalogItem track(String id) {
        return new CatalogItem("test", id, CatalogItem.Type.TRACK, id, "", 1, "", "", "", false);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
