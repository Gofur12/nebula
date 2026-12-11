package dev.nebula.client.music.spotify;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;

/** Dependency-free contract checks for the encrypted Spotify credential codec. */
public final class SpotifyCredentialVaultContractTest {
    private SpotifyCredentialVaultContractTest() {
    }

    public static void main(String[] args) throws Exception {
        roundTripPreservesCredentialState();
        ciphertextDoesNotExposeTokens();
        eachSealUsesFreshNonce();
        wrongKeyFailsAuthentication();
        tamperingFailsAuthentication();
        malformedRecordsFailClosed();
        emptyStateRoundTrips();
    }

    private static void roundTripPreservesCredentialState() throws Exception {
        SpotifyAuthState expected = new SpotifyAuthState("access-secret", "refresh-secret", 123456789L);
        SpotifyAuthState actual = SpotifyCredentialVault.open(
                SpotifyCredentialVault.seal(expected, key(1)), key(1));
        check("access-secret".equals(actual.accessToken()), "access token round-trip");
        check("refresh-secret".equals(actual.refreshToken()), "refresh token round-trip");
        check(actual.accessExpiresAtMillis() == 123456789L, "expiry round-trip");
    }

    private static void ciphertextDoesNotExposeTokens() throws Exception {
        byte[] sealed = SpotifyCredentialVault.seal(
                new SpotifyAuthState("access-secret-visible?", "refresh-secret-visible?", 42L), key(2));
        String encoded = new String(sealed, StandardCharsets.ISO_8859_1);
        check(!encoded.contains("access-secret-visible?"), "access token must not appear in record");
        check(!encoded.contains("refresh-secret-visible?"), "refresh token must not appear in record");
    }

    private static void eachSealUsesFreshNonce() throws Exception {
        SpotifyAuthState state = new SpotifyAuthState("same-access", "same-refresh", 99L);
        byte[] first = SpotifyCredentialVault.seal(state, key(3));
        byte[] second = SpotifyCredentialVault.seal(state, key(3));
        check(!Arrays.equals(first, second), "fresh nonce should produce distinct records");
    }

    private static void wrongKeyFailsAuthentication() throws Exception {
        byte[] sealed = SpotifyCredentialVault.seal(
                new SpotifyAuthState("a", "r", 1L), key(4));
        expectFailure(() -> SpotifyCredentialVault.open(sealed, key(5)));
    }

    private static void tamperingFailsAuthentication() throws Exception {
        byte[] sealed = SpotifyCredentialVault.seal(
                new SpotifyAuthState("a", "r", 1L), key(6));
        sealed[sealed.length - 1] ^= 0x01;
        expectFailure(() -> SpotifyCredentialVault.open(sealed, key(6)));
    }

    private static void malformedRecordsFailClosed() throws Exception {
        expectFailure(() -> SpotifyCredentialVault.open(new byte[] {1, 2, 3}, key(7)));
        byte[] sealed = SpotifyCredentialVault.seal(
                new SpotifyAuthState("a", "r", 1L), key(8));
        sealed[0] = 'X';
        expectFailure(() -> SpotifyCredentialVault.open(sealed, key(8)));
    }

    private static void emptyStateRoundTrips() throws Exception {
        SpotifyAuthState actual = SpotifyCredentialVault.open(
                SpotifyCredentialVault.seal(SpotifyAuthState.empty(), key(9)), key(9));
        check(!actual.isConnected(), "empty state remains disconnected");
        check(actual.accessToken().isEmpty(), "empty access token");
    }

    private static SecretKey key(int seed) {
        byte[] material = new byte[32];
        Arrays.fill(material, (byte) seed);
        return new SecretKeySpec(material, "AES");
    }

    private static void expectFailure(ThrowingAction action) throws Exception {
        try {
            action.run();
            throw new AssertionError("Expected vault operation to fail");
        } catch (GeneralSecurityException | IOException expected) {
            // Expected: authentication, format, or framing failure.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }
}
