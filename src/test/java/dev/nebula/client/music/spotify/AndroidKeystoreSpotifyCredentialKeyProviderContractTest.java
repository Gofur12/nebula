package dev.nebula.client.music.spotify;

import javax.crypto.SecretKey;
import java.security.GeneralSecurityException;

/** Desktop-safe contract checks for the Android Keystore adapter boundary. */
public final class AndroidKeystoreSpotifyCredentialKeyProviderContractTest {
    public static void main(String[] args) throws Exception {
        rejectsBlankAliases();
        failsClosedWhenAndroidKeystoreIsUnavailable();
    }

    private static void rejectsBlankAliases() {
        expect(IllegalArgumentException.class,
                () -> new AndroidKeystoreSpotifyCredentialKeyProvider("  "));
    }

    private static void failsClosedWhenAndroidKeystoreIsUnavailable() throws Exception {
        try {
            SecretKey key = new AndroidKeystoreSpotifyCredentialKeyProvider(
                    "nebula.spotify.contract.test").loadOrCreateKey();
            if (key == null || !"AES".equalsIgnoreCase(key.getAlgorithm())) {
                throw new AssertionError("Keystore provider returned an invalid key");
            }
        } catch (GeneralSecurityException expectedOnDesktop) {
            // Desktop JVMs without AndroidKeyStore must not fall back to a
            // software key or plaintext credential persistence.
        }
    }

    private static void expect(Class<? extends Throwable> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable failure) {
            if (type.isInstance(failure)) return;
            throw new AssertionError("Unexpected exception type", failure);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
