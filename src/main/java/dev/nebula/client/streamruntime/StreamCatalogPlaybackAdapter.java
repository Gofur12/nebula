package dev.nebula.client.streamruntime;

import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import java.util.function.Function;
import java.util.concurrent.CompletableFuture;

/** Mapping-independent adapter. Client integration supplies catalog and audio callbacks. */
public final class StreamCatalogPlaybackAdapter<T> implements StreamPlaybackDriver.Adapter<T> {
    private final StreamMusicCatalog<T> catalog;
    private final Function<T, String> title;
    private final ToLongFunction<T> duration;
    private final Predicate<T> play;
    private final Runnable stop;

    public StreamCatalogPlaybackAdapter(StreamMusicCatalog<T> catalog, Function<T, String> title,
            ToLongFunction<T> duration, Predicate<T> play, Runnable stop) {
        this.catalog = Objects.requireNonNull(catalog);
        this.title = Objects.requireNonNull(title);
        this.duration = Objects.requireNonNull(duration);
        this.play = Objects.requireNonNull(play);
        this.stop = Objects.requireNonNull(stop);
    }

    @Override public CompletableFuture<T> resolve(QueueEntry entry) { return catalog.resolve(entry); }
    @Override public String title(T track) {
        String value = track == null ? null : title.apply(track);
        return value == null ? "" : value;
    }
    @Override public long durationMs(T track) {
        return track == null ? 0L : Math.max(0L, duration.applyAsLong(track));
    }
    @Override public boolean play(T track) { return track != null && play.test(track); }
    @Override public void stop() { stop.run(); }
}
