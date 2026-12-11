package dev.nebula.client.music;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** Contract checks for worker-to-client callback dispatch. */
public final class ClientThreadDispatcherContractTest {
    private ClientThreadDispatcherContractTest() {
    }

    public static void main(String[] args) {
        Queue<Runnable> pending = new ArrayDeque<>();
        AtomicBoolean onClientThread = new AtomicBoolean(true);
        ClientThreadDispatcher dispatcher = new ClientThreadDispatcher(
                pending::add, onClientThread::get);

        AtomicInteger inlineCalls = new AtomicInteger();
        dispatcher.execute(inlineCalls::incrementAndGet);
        check(inlineCalls.get() == 1, "client-thread callbacks execute inline");
        check(pending.isEmpty(), "inline callbacks are not redundantly queued");

        onClientThread.set(false);
        AtomicInteger workerCalls = new AtomicInteger();
        dispatcher.execute(workerCalls::incrementAndGet);
        check(workerCalls.get() == 0, "worker callbacks wait for client executor");
        check(pending.size() == 1, "worker callback is queued exactly once");

        onClientThread.set(true);
        Runnable queued = pending.remove();
        queued.run();
        check(workerCalls.get() == 1, "queued callback executes when drained");
        check(pending.isEmpty(), "draining leaves no duplicate callback");

        AtomicInteger wrappedCalls = new AtomicInteger();
        Runnable wrapped = dispatcher.wrap(wrappedCalls::incrementAndGet);
        onClientThread.set(false);
        wrapped.run();
        check(wrappedCalls.get() == 0, "wrapped worker callback is deferred");
        check(pending.size() == 1, "wrapped callback is queued exactly once");
        onClientThread.set(true);
        pending.remove().run();
        check(wrappedCalls.get() == 1, "wrapped callback executes on client drain");
        check(pending.isEmpty(), "wrapped callback leaves no duplicate task");

        AtomicInteger sourceSnapshotReads = new AtomicInteger();
        Runnable sourceSearchCompletion = dispatcher.wrap(() -> {
            check(onClientThread.get(), "source search completion reads state on client thread");
            sourceSnapshotReads.incrementAndGet();
        });
        onClientThread.set(false);
        sourceSearchCompletion.run();
        check(sourceSnapshotReads.get() == 0, "source completion does not read provider state on worker");
        check(pending.size() == 1, "source completion is queued exactly once");
        onClientThread.set(true);
        pending.remove().run();
        check(sourceSnapshotReads.get() == 1, "source provider state is read after client handoff");
        check(pending.isEmpty(), "source completion leaves no duplicate task");

        AtomicInteger wrappedInlineCalls = new AtomicInteger();
        Runnable wrappedInline = dispatcher.wrap(wrappedInlineCalls::incrementAndGet);
        wrappedInline.run();
        check(wrappedInlineCalls.get() == 1, "wrapped client callback executes inline");
        check(pending.isEmpty(), "wrapped inline callback is not queued");

        AtomicInteger receivedValue = new AtomicInteger(-1);
        java.util.function.Consumer<Integer> valueCallback =
                dispatcher.wrapValue(receivedValue::set);
        onClientThread.set(false);
        valueCallback.accept(42);
        check(receivedValue.get() == -1, "value callback from worker is deferred");
        check(pending.size() == 1, "value callback is queued exactly once");
        onClientThread.set(true);
        pending.remove().run();
        check(receivedValue.get() == 42, "value reaches callback unchanged on client drain");
        check(pending.isEmpty(), "value callback leaves no duplicate task");

        AtomicInteger inlineValue = new AtomicInteger(-1);
        dispatcher.wrapValue(inlineValue::set).accept(73);
        check(inlineValue.get() == 73, "value callback executes inline on client thread");
        check(pending.isEmpty(), "inline value callback is not queued");

        AtomicBoolean receivedNull = new AtomicBoolean();
        dispatcher.wrapValue((String value) -> receivedNull.set(value == null)).accept(null);
        check(receivedNull.get(), "null provider values are delivered unchanged");

        AtomicBoolean queuedNull = new AtomicBoolean();
        onClientThread.set(false);
        dispatcher.wrapValue((String value) -> queuedNull.set(value == null)).accept(null);
        check(!queuedNull.get(), "worker null values remain deferred");
        check(pending.size() == 1, "worker null value is queued exactly once");
        onClientThread.set(true);
        pending.remove().run();
        check(queuedNull.get(), "queued null provider value is delivered unchanged");
        check(pending.isEmpty(), "queued null value leaves no duplicate task");

        ClientThreadDispatcher rejecting = new ClientThreadDispatcher(
                command -> { throw new RejectedExecutionException("client is stopping"); },
                () -> false);
        try {
            rejecting.execute(() -> { });
            throw new AssertionError("executor rejection must propagate");
        } catch (RejectedExecutionException expected) {
            check("client is stopping".equals(expected.getMessage()),
                    "executor rejection remains observable");
        }

        try {
            rejecting.wrapValue((Integer ignored) -> { }).accept(1);
            throw new AssertionError("value callback executor rejection must propagate");
        } catch (RejectedExecutionException expected) {
            check("client is stopping".equals(expected.getMessage()),
                    "value callback preserves executor rejection");
        }

        try {
            dispatcher.execute(null);
            throw new AssertionError("null callbacks must be rejected");
        } catch (NullPointerException expected) {
            // Expected.
        }
        try {
            dispatcher.wrap(null);
            throw new AssertionError("null wrapped callbacks must be rejected");
        } catch (NullPointerException expected) {
            // Expected.
        }

        try {
            dispatcher.wrapValue(null);
            throw new AssertionError("null value callbacks must be rejected");
        } catch (NullPointerException expected) {
            // Expected.
        }

        System.out.println("Client-thread dispatcher contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}

