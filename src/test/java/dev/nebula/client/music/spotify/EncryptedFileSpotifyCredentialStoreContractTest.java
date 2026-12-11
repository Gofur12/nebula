package dev.nebula.client.music.spotify;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

/** Contract checks for the encrypted file-backed Spotify credential store. */
public final class EncryptedFileSpotifyCredentialStoreContractTest {
    private EncryptedFileSpotifyCredentialStoreContractTest() {
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("nebula-spotify-store-test");
        Path vault = directory.resolve("spotify.credentials");
        SecretKey key = testKey();
        SpotifyCredentialKeyProvider provider = () -> key;
        EncryptedFileSpotifyCredentialStore store =
                new EncryptedFileSpotifyCredentialStore(vault, provider);

        try {
            missingVaultLoadsEmptyWithoutCreatingFile(store, vault);
            savePersistsOnlyCiphertextAndReloads(store, vault);
            wrongKeyFailsClosed(vault);
            tamperedVaultFailsClosed(vault, key);
            unavailableKeyFailsClosed(vault);
            clearRemovesVault(store, vault);
        } finally {
            deleteTree(directory);
        }
        System.out.println("Encrypted Spotify credential-store contract checks passed.");
    }

    private static void missingVaultLoadsEmptyWithoutCreatingFile(
            EncryptedFileSpotifyCredentialStore store, Path vault) {
        check(!store.load().isConnected(), "missing vault loads empty");
        check(!Files.exists(vault), "loading missing vault does not create file");
    }

    private static void savePersistsOnlyCiphertextAndReloads(
            EncryptedFileSpotifyCredentialStore store, Path vault) throws Exception {
        SpotifyAuthState expected = new SpotifyAuthState(
                "visible-access-secret", "visible-refresh-secret", 123456L);
        store.save(expected);
        byte[] bytes = Files.readAllBytes(vault);
        String contents = new String(bytes, java.nio.charset.StandardCharsets.ISO_8859_1);
        check(!contents.contains("visible-access-secret"), "access token is not plaintext");
        check(!contents.contains("visible-refresh-secret"), "refresh token is not plaintext");
        SpotifyAuthState actual = store.load();
        check("visible-access-secret".equals(actual.accessToken()), "access token survives reload");
        check("visible-refresh-secret".equals(actual.refreshToken()), "refresh token survives reload");
        check(actual.accessExpiresAtMillis() == 123456L, "expiry survives reload");
        Arrays.fill(bytes, (byte) 0);
    }

    private static void wrongKeyFailsClosed(Path vault) throws Exception {
        EncryptedFileSpotifyCredentialStore wrongKeyStore =
                new EncryptedFileSpotifyCredentialStore(vault, () -> new SecretKeySpec(new byte[32], "AES"));
        expectFailure(wrongKeyStore::load);
    }

    private static void tamperedVaultFailsClosed(Path vault, SecretKey key) throws Exception {
        byte[] bytes = Files.readAllBytes(vault);
        bytes[bytes.length - 1] ^= 0x40;
        Files.write(vault, bytes);
        Arrays.fill(bytes, (byte) 0);
        EncryptedFileSpotifyCredentialStore store =
                new EncryptedFileSpotifyCredentialStore(vault, () -> key);
        expectFailure(store::load);
    }

    private static void unavailableKeyFailsClosed(Path vault) {
        AtomicBoolean called = new AtomicBoolean();
        EncryptedFileSpotifyCredentialStore store = new EncryptedFileSpotifyCredentialStore(
                vault, () -> {
                    called.set(true);
                    throw new IllegalStateException("simulated secure key provider failure");
                });
        expectFailure(store::load);
        check(called.get(), "key provider is consulted for existing vault");
    }

    private static void clearRemovesVault(
            EncryptedFileSpotifyCredentialStore store, Path vault) {
        store.clear();
        check(!Files.exists(vault), "clear deletes encrypted vault");
        check(!store.load().isConnected(), "cleared vault loads empty");
    }

    private static SecretKey testKey() {
        byte[] bytes = new byte[32];
        Arrays.fill(bytes, (byte) 0x5A);
        return new SecretKeySpec(bytes, "AES");
    }

    private static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected secure-store operation to fail closed");
        } catch (IllegalStateException expected) {
            // Expected: do not silently fall back to plaintext or an empty credential state.
        }
    }

    private static void deleteTree(Path directory) throws Exception {
        if (Files.exists(directory)) {
            try (var paths = Files.walk(directory)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (Exception ignored) {
                        // Test cleanup only.
                    }
                });
            }
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
