package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.CatalogSnapshot;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Builds a safe completion callback for provider APIs whose callback carries
 * no result value and whose catalog must be read separately after completion.
 *
 * <p>The provider callback may run on any worker thread. This bridge dispatches
 * the read, metadata copy, and publication together onto the configured client
 * thread. It does not invoke the provider operation or interpret provider status.</p>
 */
public final class CatalogRefreshBridge {
    private final ClientThreadDispatcher dispatcher;

    public CatalogRefreshBridge(ClientThreadDispatcher dispatcher) {
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
    }

    /**
     * Creates a no-argument completion callback for an already-started provider
     * operation. The supplier is evaluated only after client-thread dispatch.
     *
     * @param source supplier for the provider-owned collection
     * @param mapper metadata-only conversion to a Nebula catalog item
     * @param publish receives the immutable Nebula-owned snapshot
     * @param <S> provider source-entry type
     */
    public <S> Runnable wrapCompletion(
            Supplier<? extends Iterable<? extends S>> source,
            Function<? super S, ? extends CatalogItem> mapper,
            Consumer<List<CatalogItem>> publish
    ) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(mapper, "mapper");
        Objects.requireNonNull(publish, "publish");

        return dispatcher.wrap(() -> {
            List<CatalogItem> snapshot = CatalogSnapshot.copyOf(source.get(), mapper);
            publish.accept(snapshot);
        });
    }
}
