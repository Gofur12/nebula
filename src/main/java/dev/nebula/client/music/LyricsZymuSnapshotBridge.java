package dev.nebula.client.music;

import dev.nebula.client.music.model.LyricsZymuSnapshotAdapter;
import dev.nebula.client.music.model.NowPlaying;

import java.util.Objects;

/**
 * Client-thread bridge from the existing Lyrics Zymu MediaManager to Nebula's
 * read-only music snapshot store. It never starts/stops playback or owns a worker.
 *
 * <p>Call {@link #refresh()} from the host client tick after the source manager
 * has completed its own poll. Source objects are copied immediately and never
 * escape into Nebula's UI/render code.</p>
 */
public final class LyricsZymuSnapshotBridge<T, L, W> implements AutoCloseable {
    private final Source<T, L, W> source;
    private final LyricsZymuSnapshotAdapter<T, L, W> adapter;
    private final MusicSnapshotStore snapshots;
    private boolean closed;

    public LyricsZymuSnapshotBridge(
            Source<T, L, W> source,
            LyricsZymuSnapshotAdapter.Access<T, L, W> access,
            MusicSnapshotStore snapshots
    ) {
        this.source = Objects.requireNonNull(source, "source");
        this.adapter = new LyricsZymuSnapshotAdapter<>(access);
        this.snapshots = Objects.requireNonNull(snapshots, "snapshots");
    }

    /**
     * Samples one coherent source state and publishes its immutable copy.
     * Must be invoked by the source/host integration on the Minecraft client thread.
     */
    public synchronized NowPlaying refresh() {
        if (closed) {
            return NowPlaying.EMPTY;
        }

        T track = source.track();
        if (track == null) {
            snapshots.clear();
            return NowPlaying.EMPTY;
        }

        NowPlaying snapshot = adapter.copy(
                track,
                source.lyricLines(),
                source.adjustedPositionMs(),
                source.sampledAtMs(),
                source.playing(),
                mapLyricsState(source.lyricsState())
        );
        snapshots.publish(snapshot);
        return snapshot;
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        snapshots.clear();
    }

    private static NowPlaying.LyricsState mapLyricsState(SourceLyricsState state) {
        if (state == null) {
            return NowPlaying.LyricsState.NONE;
        }
        return switch (state) {
            case SEARCHING -> NowPlaying.LyricsState.LOADING;
            case FOUND -> NowPlaying.LyricsState.SYNCED;
            case NOT_FOUND -> NowPlaying.LyricsState.NOT_FOUND;
            case NONE -> NowPlaying.LyricsState.NONE;
        };
    }

    /** Narrow read-only view implemented by the existing Lyrics Zymu manager. */
    public interface Source<T, L, W> {
        T track();
        Iterable<? extends L> lyricLines();
        long adjustedPositionMs();
        long sampledAtMs();
        boolean playing();
        SourceLyricsState lyricsState();
    }

    public enum SourceLyricsState {
        NONE,
        SEARCHING,
        FOUND,
        NOT_FOUND
    }
}
