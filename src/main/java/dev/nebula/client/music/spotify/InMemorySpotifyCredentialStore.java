package dev.nebula.client.music.spotify;

import java.util.Objects;

/**
 * Process-memory-only credential store.
 *
 * <p>This is a safe integration default, not persistent login storage.
 * Credentials disappear when the process exits.</p>
 */
public final class InMemorySpotifyCredentialStore implements SpotifyCredentialStore {
    private SpotifyAuthState state = SpotifyAuthState.empty();

    @Override
    public synchronized SpotifyAuthState load() {
        return state;
    }

    @Override
    public synchronized void save(SpotifyAuthState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    @Override
    public synchronized void clear() {
        state = SpotifyAuthState.empty();
    }
}
