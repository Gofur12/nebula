package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/** Contract checks for no-argument provider completion to client catalog publication. */
public final class CatalogRefreshBridgeContractTest {
    private CatalogRefreshBridgeContractTest() {
    }

    public static void main(String[] args) {
        readsAndPublishesOnlyAfterClientThreadHandoff();
        runsInlineWhenCompletionIsAlreadyOnClientThread();
        rejectsNullDependencies();
        System.out.println("Catalog refresh bridge contract checks passed.");
    }

    private static void readsAndPublishesOnlyAfterClientThreadHandoff() {
        List<Runnable> queued = new ArrayList<>();
        AtomicBoolean clientThread = new AtomicBoolean(false);
        AtomicBoolean sourceReadOnClient = new AtomicBoolean(false);
        AtomicBoolean publishedOnClient = new AtomicBoolean(false);
        List<SourceEntry> providerEntries = new ArrayList<>(List.of(
                new SourceEntry("one", "First"), new SourceEntry("two", "Second")));
        List<List<CatalogItem>> published = new ArrayList<>();

        Executor executor = queued::add;
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(executor, clientThread::get);
        CatalogRefreshBridge bridge = new CatalogRefreshBridge(dispatcher);
        Runnable callback = bridge.wrapCompletion(
                () -> {
                    sourceReadOnClient.set(clientThread.get());
                    return providerEntries;
                },
                entry -> new CatalogItem("YT Music", entry.id(), CatalogItem.Type.TRACK,
                        entry.title(), "", 0L, "", "", entry.id(), false),
                snapshot -> {
                    publishedOnClient.set(clientThread.get());
                    published.add(snapshot);
                });

        callback.run();
        check(queued.size() == 1, "worker completion queues exactly one client task");
        check(!sourceReadOnClient.get(), "provider list is not read on worker thread");
        check(published.isEmpty(), "snapshot is not published before client task runs");

        clientThread.set(true);
        queued.remove(0).run();
        check(sourceReadOnClient.get(), "provider list is read on client thread");
        check(publishedOnClient.get(), "snapshot is published on client thread");
        check(published.size() == 1, "one completion publishes exactly once");
        check(published.get(0).size() == 2, "all provider entries are copied");
        check("First".equals(published.get(0).get(0).title()), "provider order is preserved");

        providerEntries.clear();
        check(published.get(0).size() == 2, "published snapshot is independent of source mutations");
        try {
            published.get(0).clear();
            throw new AssertionError("published snapshot must be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected immutable publication contract.
        }
    }

    private static void runsInlineWhenCompletionIsAlreadyOnClientThread() {
        AtomicBoolean clientThread = new AtomicBoolean(true);
        AtomicBoolean published = new AtomicBoolean(false);
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(
                task -> { throw new AssertionError("client-thread callback must not queue"); },
                clientThread::get);
        CatalogRefreshBridge bridge = new CatalogRefreshBridge(dispatcher);

        bridge.wrapCompletion(
                () -> List.of(new SourceEntry("id", "Song")),
                entry -> new CatalogItem("Spotify", entry.id(), CatalogItem.Type.TRACK,
                        entry.title(), "", 1L, "", "", entry.id(), false),
                snapshot -> published.set(snapshot.size() == 1)
        ).run();

        check(published.get(), "client-thread completion publishes inline");
    }

    private static void rejectsNullDependencies() {
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(Runnable::run, () -> true);
        CatalogRefreshBridge bridge = new CatalogRefreshBridge(dispatcher);
        expectNullPointer(() -> bridge.wrapCompletion(null, entry -> null, snapshot -> {}),
                "null source supplier rejected");
        expectNullPointer(() -> bridge.wrapCompletion(List::of, null, snapshot -> {}),
                "null mapper rejected");
        expectNullPointer(() -> bridge.wrapCompletion(List::of, entry -> null, null),
                "null publisher rejected");
        expectNullPointer(() -> new CatalogRefreshBridge(null),
                "null dispatcher rejected");
    }

    private static void expectNullPointer(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (NullPointerException expected) {
            // Expected fail-fast contract.
        }
    }

    private record SourceEntry(String id, String title) {
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
