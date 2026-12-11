package dev.nebula.client.music.spotify;

import dev.nebula.client.music.MusicSubsystem;
import java.util.Objects;

/**
 * Adapts the composed Spotify runtime to Nebula's music lifecycle boundary.
 * Spotify resources remain lazy until the user starts an operation.
 */
public final class SpotifyRuntimeBackend implements MusicSubsystem.Backend {
    private final SpotifyAndroidRuntimeFactory.RuntimeComponents runtime;
    private boolean initialized;
    private boolean closed;

    public SpotifyRuntimeBackend(SpotifyAndroidRuntimeFactory.RuntimeComponents runtime) {
        this.runtime = Objects.requireNonNull(runtime, "runtime");
    }

    @Override
    public synchronized void initialize() {
        if (closed || runtime.oauthCoordinator().isClosed()) {
            throw new IllegalStateException("Spotify runtime is already closed");
        }
        initialized = true;
    }

    @Override
    public synchronized void shutdown() {
        if (closed) return;
        closed = true;
        initialized = false;
        runtime.close();
    }

    public synchronized boolean isInitialized() {
        return initialized && !closed;
    }

    public synchronized boolean isClosed() {
        return closed;
    }
}
