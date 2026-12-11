package dev.nebula.client.music.spotify;

import javax.crypto.SecretKey;

/**
 * Supplies an encryption key from a platform-owned secure facility.
 *
 * <p>Implementations must keep key material outside Nebula settings, profile
 * exports, and the encrypted credential file. No insecure default provider is
 * supplied: callers must explicitly select a platform implementation.</p>
 */
@FunctionalInterface
public interface SpotifyCredentialKeyProvider {
    /** Loads or creates the device-bound key, or fails closed if unavailable. */
    SecretKey loadOrCreateKey() throws Exception;
}
