package dev.nebula.client.music.spotify;

/**
 * Ownership boundary for Spotify credentials.
 *
 * <p>Implementations must never serialize credentials into NebulaConfig,
 * profile exports, logs, or crash messages. A persistent implementation must
 * be selected explicitly for each supported platform.</p>
 */
public interface SpotifyCredentialStore {
    /** Returns the currently stored credentials, or an empty state. */
    SpotifyAuthState load();

    /** Replaces the stored credentials. */
    void save(SpotifyAuthState state);

    /** Removes all stored credentials. */
    void clear();
}
