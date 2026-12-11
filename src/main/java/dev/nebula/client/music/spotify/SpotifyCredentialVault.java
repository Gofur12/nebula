package dev.nebula.client.music.spotify;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Objects;

/**
 * Authenticated encryption codec for Spotify credentials.
 *
 * <p>This class does not persist data or manage keys. A platform adapter must
 * obtain its key through {@link SpotifyCredentialKeyProvider}. The nonce and
 * ciphertext may be stored together; the key must never be stored beside them.</p>
 */
public final class SpotifyCredentialVault {
    private static final byte[] MAGIC = {'N', 'B', 'S', 'V'};
    private static final int FORMAT_VERSION = 1;
    private static final int NONCE_LENGTH = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final int MAX_CIPHERTEXT_LENGTH = 16 * 1024;
    private static final SecureRandom RANDOM = new SecureRandom();

    private SpotifyCredentialVault() {
    }

    /** Encrypts one credential snapshot using AES-GCM and a fresh random nonce. */
    public static byte[] seal(SpotifyAuthState state, SecretKey key)
            throws GeneralSecurityException, IOException {
        Objects.requireNonNull(state, "state");
        Objects.requireNonNull(key, "key");

        byte[] plaintext = encode(state);
        byte[] nonce = new byte[NONCE_LENGTH];
        RANDOM.nextBytes(nonce);
        byte[] header = header();

        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            cipher.updateAAD(header);
            byte[] ciphertext = cipher.doFinal(plaintext);

            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (DataOutputStream output = new DataOutputStream(bytes)) {
                output.write(header);
                output.writeByte(nonce.length);
                output.write(nonce);
                output.writeInt(ciphertext.length);
                output.write(ciphertext);
            }
            return bytes.toByteArray();
        } finally {
            Arrays.fill(plaintext, (byte) 0);
            Arrays.fill(nonce, (byte) 0);
        }
    }

    /** Authenticates and decrypts a vault record; malformed or altered data fails closed. */
    public static SpotifyAuthState open(byte[] record, SecretKey key)
            throws GeneralSecurityException, IOException {
        Objects.requireNonNull(record, "record");
        Objects.requireNonNull(key, "key");
        if (record.length < MAGIC.length + 2 + NONCE_LENGTH + 4 + 16
                || record.length > MAX_CIPHERTEXT_LENGTH) {
            throw new IOException("Invalid credential vault record");
        }

        byte[] header = header();
        byte[] nonce;
        byte[] ciphertext;
        try (DataInputStream input = new DataInputStream(new ByteArrayInputStream(record))) {
            byte[] actualHeader = input.readNBytes(header.length);
            if (!Arrays.equals(header, actualHeader)) {
                throw new IOException("Unsupported credential vault format");
            }
            int nonceLength = input.readUnsignedByte();
            if (nonceLength != NONCE_LENGTH) {
                throw new IOException("Invalid credential vault nonce");
            }
            nonce = input.readNBytes(nonceLength);
            int ciphertextLength = input.readInt();
            if (ciphertextLength < 16 || ciphertextLength > MAX_CIPHERTEXT_LENGTH
                    || ciphertextLength != input.available()) {
                throw new IOException("Invalid credential vault payload");
            }
            ciphertext = input.readNBytes(ciphertextLength);
        }

        byte[] plaintext = null;
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            cipher.updateAAD(header);
            plaintext = cipher.doFinal(ciphertext);
            return decode(plaintext);
        } finally {
            Arrays.fill(nonce, (byte) 0);
            Arrays.fill(ciphertext, (byte) 0);
            if (plaintext != null) {
                Arrays.fill(plaintext, (byte) 0);
            }
        }
    }

    private static byte[] encode(SpotifyAuthState state) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream output = new DataOutputStream(bytes)) {
            output.writeInt(FORMAT_VERSION);
            output.writeUTF(state.accessToken());
            output.writeUTF(state.refreshToken());
            output.writeLong(state.accessExpiresAtMillis());
        }
        return bytes.toByteArray();
    }

    private static SpotifyAuthState decode(byte[] plaintext) throws IOException {
        try (DataInputStream input = new DataInputStream(new ByteArrayInputStream(plaintext))) {
            if (input.readInt() != FORMAT_VERSION) {
                throw new IOException("Unsupported credential payload");
            }
            String accessToken = input.readUTF();
            String refreshToken = input.readUTF();
            long expiresAt = input.readLong();
            if (input.available() != 0 || expiresAt < 0L) {
                throw new IOException("Invalid credential payload");
            }
            return new SpotifyAuthState(accessToken, refreshToken, expiresAt);
        } catch (RuntimeException exception) {
            throw new IOException("Invalid credential payload", exception);
        }
    }

    private static byte[] header() {
        return new byte[] {MAGIC[0], MAGIC[1], MAGIC[2], MAGIC[3], (byte) FORMAT_VERSION};
    }
}
