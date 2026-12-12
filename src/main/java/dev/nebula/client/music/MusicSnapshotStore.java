package dev.nebula.client.music;

import dev.nebula.client.music.model.NowPlaying;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe publication point for immutable, client-thread-mapped music snapshots.
 *
 * <p>Provider adapters publish only after copying their source state into Nebula
 * models on the client thread. UI and render consumers read the last complete
 * snapshot without touching provider objects or audio resources.</p>
 */
public final class MusicSnapshotStore {
    private final AtomicReference<NowPlaying> current =
            new AtomicReference<>(NowPlaying.EMPTY);

    public void publish(NowPlaying snapshot) {
        current.set(Objects.requireNonNull(snapshot, "snapshot"));
    }

    public NowPlaying current() {
        return current.get();
    }

    public void clear() {
        current.set(NowPlaying.EMPTY);
    }
}
