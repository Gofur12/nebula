package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.QueueSnapshot;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Samples the source-owned playback queue as one client-thread snapshot.
 *
 * <p>All source reads, metadata conversion and publication happen inside the
 * same dispatched task. This class never owns or mutates the source queue.</p>
 */
public final class QueueSnapshotBridge {
    private final ClientThreadDispatcher dispatcher;

    public QueueSnapshotBridge(ClientThreadDispatcher dispatcher) {
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
    }

    public <S> Runnable wrapRefresh(
            Supplier<? extends Iterable<? extends S>> sourceQueue,
            Function<? super S, ? extends CatalogItem> mapper,
            IntSupplier currentIndex,
            IntSupplier repeatMode,
            BooleanSupplier shuffle,
            Consumer<QueueSnapshot> publish
    ) {
        Objects.requireNonNull(sourceQueue, "sourceQueue");
        Objects.requireNonNull(mapper, "mapper");
        Objects.requireNonNull(currentIndex, "currentIndex");
        Objects.requireNonNull(repeatMode, "repeatMode");
        Objects.requireNonNull(shuffle, "shuffle");
        Objects.requireNonNull(publish, "publish");

        return dispatcher.wrap(() -> {
            List<CatalogItem> tracks = dev.nebula.client.music.model.CatalogSnapshot
                    .copyOf(sourceQueue.get(), mapper);
            QueueSnapshot snapshot = new QueueSnapshot(
                    tracks, currentIndex.getAsInt(), repeatMode.getAsInt(), shuffle.getAsBoolean());
            publish.accept(snapshot);
        });
    }
}
