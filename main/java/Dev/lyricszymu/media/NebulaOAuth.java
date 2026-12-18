package Dev.lyricszymu.media;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shared OAuth settings and PKCE helpers for Nebula's music providers.
 *
 * Spotify currently owns port 8789. Google/YouTube uses a separate loopback
 * callback so the two login listeners never compete for the same socket.
 * No client secret is embedded in the client: native apps use PKCE.
 */
public final class NebulaOAuth {
    public static final String SPOTIFY_REDIRECT_URI = "http://127.0.0.1:8789/callback";
    public static final int YOUTUBE_CALLBACK_PORT = 8790;
    public static final String YOUTUBE_REDIRECT_URI =
            "http://127.0.0.1:" + YOUTUBE_CALLBACK_PORT + "/callback";

    private static final SecureRandom RANDOM = new SecureRandom();

    private NebulaOAuth() {}

    /** Creates a high-entropy PKCE verifier suitable for S256. */
    public static String newVerifier() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** Creates an unpredictable OAuth state value for CSRF protection. */
    public static String newState() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String challengeS256(String verifier) {
        if (verifier == null || verifier.isBlank()) {
            throw new IllegalArgumentException("PKCE verifier is required");
        }
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }

    /**
     * Builds Google's installed-app authorization URL. The caller must open
     * this URL in the system browser and validate the returned state before
     * exchanging the authorization code at Google's token endpoint.
     */
    public static String youtubeAuthorizationUrl(
            String clientId, String verifier, String state) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Google OAuth Client ID is required");
        }
        if (state == null || state.isBlank()) {
            throw new IllegalArgumentException("OAuth state is required");
        }

        Map<String, String> params = new LinkedHashMap<>();
        params.put("client_id", clientId.trim());
        params.put("redirect_uri", YOUTUBE_REDIRECT_URI);
        params.put("response_type", "code");
        params.put("scope", "https://www.googleapis.com/auth/youtube.readonly openid email");
        params.put("access_type", "offline");
        params.put("prompt", "consent");
        params.put("code_challenge", challengeS256(verifier));
        params.put("code_challenge_method", "S256");
        params.put("state", state);
        return "https://accounts.google.com/o/oauth2/v2/auth?" + encode(params);
    }

    private static String encode(Map<String, String> params) {
        StringBuilder result = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (result.length() > 0) result.append('&');
            result.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            result.append('=');
            result.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return result.toString();
    }
}
