package dev.nebula.client.music.spotify;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * Encrypted file-backed credential store. It requires an explicitly supplied
 * platform key provider and never writes plaintext credentials or key material.
 *
 * <p>Do not construct this store with a key provider backed by a config file,
 * profile export, hard-coded key, or the same directory as the vault.</p>
 */
public final class EncryptedFileSpotifyCredentialStore implements SpotifyCredentialStore {
    private static final long MAX_RECORD_BYTES = 16 * 1024L;

    private final Path vaultPath;
    private final SpotifyCredentialKeyProvider keyProvider;

    public EncryptedFileSpotifyCredentialStore(
            Path vaultPath, SpotifyCredentialKeyProvider keyProvider) {
        this.vaultPath = Objects.requireNonNull(vaultPath, "vaultPath")
                .toAbsolutePath().normalize();
        this.keyProvider = Objects.requireNonNull(keyProvider, "keyProvider");
    }

    @Override
    public synchronized SpotifyAuthState load() {
        if (!Files.exists(vaultPath)) {
            return SpotifyAuthState.empty();
        }
        try {
            long size = Files.size(vaultPath);
            if (size <= 0L || size > MAX_RECORD_BYTES) {
                throw new IOException("Invalid credential vault size");
            }
            byte[] record = Files.readAllBytes(vaultPath);
            try {
                return SpotifyCredentialVault.open(record, requireKey());
            } finally {
                java.util.Arrays.fill(record, (byte) 0);
            }
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to load encrypted Spotify credentials; secure storage is unavailable or invalid");
        }
    }

    @Override
    public synchronized void save(SpotifyAuthState state) {
        Objects.requireNonNull(state, "state");
        Path parent = vaultPath.getParent();
        if (parent == null) {
            throw new IllegalStateException("Credential vault path has no parent directory");
        }

        Path temporary = null;
        byte[] record = null;
        try {
            SecretKey key = requireKey();
            record = SpotifyCredentialVault.seal(state, key);
            Files.createDirectories(parent);
            temporary = Files.createTempFile(parent, ".spotify-vault-", ".tmp");
            restrictPermissions(temporary);
            Files.write(temporary, record, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING);
            try {
                Files.move(temporary, vaultPath,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, vaultPath, StandardCopyOption.REPLACE_EXISTING);
            }
            temporary = null;
            restrictPermissions(vaultPath);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to save encrypted Spotify credentials; secure storage is unavailable");
        } finally {
            if (record != null) {
                java.util.Arrays.fill(record, (byte) 0);
            }
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                    // Best-effort cleanup; the temporary file contains ciphertext only.
                }
            }
        }
    }

    @Override
    public synchronized void clear() {
        try {
            Files.deleteIfExists(vaultPath);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to clear encrypted Spotify credentials");
        }
    }

    private SecretKey requireKey() throws Exception {
        SecretKey key = keyProvider.loadOrCreateKey();
        if (key == null || !"AES".equalsIgnoreCase(key.getAlgorithm())) {
            throw new GeneralSecurityExceptionBridge();
        }
        return key;
    }

    private static void restrictPermissions(Path path) {
        try {
            Set<PosixFilePermission> permissions = EnumSet.of(
                    PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);
            Files.setPosixFilePermissions(path, permissions);
        } catch (UnsupportedOperationException | IOException ignored) {
            // Some Android and desktop filesystems do not expose POSIX permissions.
            // The file contains authenticated ciphertext, never raw credentials.
        }
    }

    private static final class GeneralSecurityExceptionBridge extends Exception {
        private GeneralSecurityExceptionBridge() {
            super("Secure key provider did not return an AES key");
        }
    }
}
