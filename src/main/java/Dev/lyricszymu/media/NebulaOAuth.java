package Dev.lyricszymu.media;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/** Shared loopback callback and PKCE configuration for Nebula music providers. */
public final class NebulaOAuth {
    public static final String SPOTIFY_CLIENT_ID = "5a3fcde6624d47f0802e3b968de132e4";
    public static final String YOUTUBE_CLIENT_ID = "678251784551-jlrau62gpeg0s8qu5fubb4r3rmcavnh1.apps.googleusercontent.com";
    public static final String SPOTIFY_REDIRECT_URI = "http://127.0.0.1:8789/callback";
    public static final int YOUTUBE_CALLBACK_PORT = 8790;
    public static final String YOUTUBE_REDIRECT_URI = "http://127.0.0.1:8790/callback";
    private static final SecureRandom RANDOM = new SecureRandom();

    private NebulaOAuth() {}

    public static String newVerifier() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String newState() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String challengeS256(String verifier) {
        if (verifier == null || verifier.isBlank()) throw new IllegalArgumentException("PKCE verifier is required");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public static String youtubeAuthorizationUrl(String clientId, String verifier, String state) {
        if (clientId == null || clientId.isBlank()) throw new IllegalArgumentException("Google OAuth Client ID is required");
        if (state == null || state.isBlank()) throw new IllegalArgumentException("OAuth state is required");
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
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (query.length() > 0) query.append('&');
            query.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            query.append('=').append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        return "https://accounts.google.com/o/oauth2/v2/auth?" + query;
    }
}
