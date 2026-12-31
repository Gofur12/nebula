package dev.nebula.client.streamruntime;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * Mapping-independent catalog boundary. The concrete Music Hub adapter belongs
 * in the client source set, not in the intermediary-mapped runtime source set.
 */
public final class StreamMusicCatalog<T> {
    private final Function<String, CompletableFuture<T>> resolver;

    public StreamMusicCatalog(Function<String, CompletableFuture<T>> resolver) {
        this.resolver = Objects.requireNonNull(resolver);
    }

    public CompletableFuture<T> resolve(QueueEntry entry) {
        if (entry == null || entry.query().isBlank())
            return CompletableFuture.completedFuture(null);
        try {
            CompletableFuture<T> result = resolver.apply(entry.query());
            return result == null ? CompletableFuture.completedFuture(null) : result;
        } catch (RuntimeException failure) {
            return CompletableFuture.failedFuture(failure);
        }
    }
}
