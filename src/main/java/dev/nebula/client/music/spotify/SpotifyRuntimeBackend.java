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

    /** Returns Spotify operations only while Nebula owns an active music lifecycle. */
    public synchronized SpotifyWebApi webApi() {
        requireActive();
        return runtime.webApi();
    }

    /** Returns the OAuth coordinator only while Nebula owns an active music lifecycle. */
    public synchronized SpotifyOAuthCoordinator oauthCoordinator() {
        requireActive();
        return runtime.oauthCoordinator();
    }

    /** Returns token operations only while Nebula owns an active music lifecycle. */
    public synchronized SpotifyTokenService tokenService() {
        requireActive();
        return runtime.tokenService();
    }

    private void requireActive() {
        if (!initialized || closed || runtime.oauthCoordinator().isClosed()) {
            throw new IllegalStateException("Spotify runtime is not active");
        }
    }

    public synchronized boolean isInitialized() {
        return initialized && !closed && !runtime.oauthCoordinator().isClosed();
    }

    public synchronized boolean isClosed() {
        return closed || runtime.oauthCoordinator().isClosed();
    }
}
