package dev.nebula.client.music;

import dev.nebula.client.music.model.PlaylistSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Copies source-owned playlists into Nebula display snapshots on the client thread.
 *
 * <p>Playlist persistence and mutations remain owned by the source manager.</p>
 */
public final class PlaylistSnapshotBridge {
    private final ClientThreadDispatcher dispatcher;

    public PlaylistSnapshotBridge(ClientThreadDispatcher dispatcher) {
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
    }

    public <S> Runnable wrapRefresh(
            Supplier<? extends Iterable<? extends S>> sourcePlaylists,
            Function<? super S, ? extends PlaylistSnapshot> mapper,
            Consumer<List<PlaylistSnapshot>> publish
    ) {
        Objects.requireNonNull(sourcePlaylists, "sourcePlaylists");
        Objects.requireNonNull(mapper, "mapper");
        Objects.requireNonNull(publish, "publish");

        return dispatcher.wrap(() -> {
            Iterable<? extends S> source = Objects.requireNonNull(
                    sourcePlaylists.get(), "source playlists");
            List<PlaylistSnapshot> snapshots = new ArrayList<>();
            for (S playlist : source) {
                snapshots.add(Objects.requireNonNull(mapper.apply(playlist), "mapped playlist"));
            }
            publish.accept(List.copyOf(snapshots));
        });
    }
}
