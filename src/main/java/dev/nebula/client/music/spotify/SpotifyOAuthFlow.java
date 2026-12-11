package dev.nebula.client.music.spotify;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Pure Spotify Authorization Code + PKCE flow primitives.
 *
 * <p>This class creates authorization requests and validates callback URLs.
 * It deliberately does not open a browser, bind a local socket, access the
 * clipboard, or register Fabric callbacks; those platform actions belong to
 * one explicitly owned runtime adapter.</p>
 */
public final class SpotifyOAuthFlow {
    public static final String REDIRECT_URI = "http://127.0.0.1:8789/callback";
    public static final String AUTHORIZE_ENDPOINT = "https://accounts.spotify.com/authorize";
    public static final String DEFAULT_SCOPES = "user-read-playback-state user-read-currently-playing "
            + "user-modify-playback-state user-library-read playlist-read-private "
            + "user-read-recently-played";

    private static final SecureRandom RANDOM = new SecureRandom();

    public Session begin(String clientId) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Spotify client ID must not be blank");
        }
        String verifier = randomUrlToken(48);
        String state = randomUrlToken(16);
        String challenge = sha256UrlToken(verifier);
        String query = "client_id=" + encode(clientId)
                + "&response_type=code"
                + "&redirect_uri=" + encode(REDIRECT_URI)
                + "&scope=" + encode(DEFAULT_SCOPES)
                + "&code_challenge_method=S256"
                + "&code_challenge=" + encode(challenge)
                + "&state=" + encode(state);
        return new Session(verifier, state, challenge, URI.create(AUTHORIZE_ENDPOINT + "?" + query));
    }

    /**
     * Validates exact loopback callback origin/path and the one-time state.
     * Duplicate query parameters, fragments, user-info and unexpected hosts
     * are rejected to avoid ambiguous or attacker-controlled callbacks.
     */
    public CallbackResult acceptCallback(String callbackUrl, Session session) {
        Objects.requireNonNull(session, "session");
        if (callbackUrl == null || callbackUrl.isBlank()) {
            return CallbackResult.invalid();
        }
        try {
            URI uri = URI.create(callbackUrl.trim());
            if (!"http".equalsIgnoreCase(uri.getScheme())
                    || !"127.0.0.1".equals(uri.getHost())
                    || uri.getPort() != 8789
                    || !"/callback".equals(uri.getPath())
                    || uri.getUserInfo() != null
                    || uri.getFragment() != null
                    || uri.getRawQuery() == null) {
                return CallbackResult.invalid();
            }

            Map<String, String> query = parseQuery(uri.getRawQuery());
            String returnedState = query.get("state");
            if (returnedState == null || !constantTimeEquals(session.state(), returnedState)) {
                return CallbackResult.invalid();
            }
            String error = query.get("error");
            if (error != null && !error.isBlank()) {
                return new CallbackResult(CallbackStatus.DENIED, "", error);
            }
            String code = query.get("code");
            if (code == null || code.isBlank()) {
                return CallbackResult.invalid();
            }
            return new CallbackResult(CallbackStatus.AUTHORIZED, code, "");
        } catch (RuntimeException exception) {
            return CallbackResult.invalid();
        }
    }

    private static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : rawQuery.split("&", -1)) {
            if (pair.isEmpty()) {
                continue;
            }
            int separator = pair.indexOf('=');
            if (separator <= 0) {
                throw new IllegalArgumentException("Malformed callback query");
            }
            String key = decode(pair.substring(0, separator));
            String value = decode(pair.substring(separator + 1));
            if (key.isBlank() || values.putIfAbsent(key, value) != null) {
                throw new IllegalArgumentException("Duplicate callback parameter");
            }
        }
        return values;
    }

    private static String randomUrlToken(int bytes) {
        byte[] value = new byte[bytes];
        RANDOM.nextBytes(value);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value);
    }

    private static String sha256UrlToken(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private static boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    public record Session(String verifier, String state, String challenge, URI authorizationUri) {
        public Session {
            Objects.requireNonNull(verifier, "verifier");
            Objects.requireNonNull(state, "state");
            Objects.requireNonNull(challenge, "challenge");
            Objects.requireNonNull(authorizationUri, "authorizationUri");
        }
    }

    public enum CallbackStatus {
        AUTHORIZED,
        DENIED,
        INVALID
    }

    public record CallbackResult(CallbackStatus status, String code, String error) {
        public CallbackResult {
            code = code == null ? "" : code;
            error = error == null ? "" : error;
        }

        private static CallbackResult invalid() {
            return new CallbackResult(CallbackStatus.INVALID, "", "");
        }
    }
}
