package dev.nebula.client.music;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Stable collision-resistant identifiers for music resources derived from strings. */
public final class MusicStableId {
    private MusicStableId() {
    }

    /** Returns the lowercase SHA-256 digest of the supplied UTF-8 value. */
    public static String sha256(String value) {
        if (value == null) {
            throw new NullPointerException("value");
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }
}
