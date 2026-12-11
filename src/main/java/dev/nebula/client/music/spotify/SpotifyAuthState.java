package dev.nebula.client.music.spotify;

/**
 * In-memory Spotify credential state.
 *
 * <p>This type deliberately does not serialize credentials. Refresh-token
 * persistence must be handled by a dedicated secret-storage decision, never
 * by Nebula profile export or the general client settings JSON.</p>
 */
public final class SpotifyAuthState {
    private static final long EXPIRY_SAFETY_MARGIN_MS = 60_000L;

    private final String accessToken;
    private final String refreshToken;
    private final long accessExpiresAtMillis;

    public SpotifyAuthState(String accessToken, String refreshToken, long accessExpiresAtMillis) {
        this.accessToken = normalize(accessToken);
        this.refreshToken = normalize(refreshToken);
        this.accessExpiresAtMillis = Math.max(0L, accessExpiresAtMillis);
    }

    public static SpotifyAuthState empty() {
        return new SpotifyAuthState("", "", 0L);
    }

    /**
     * Applies a successful token response. When the response omits a refresh
     * token, the previously stored refresh token is retained, matching the
     * source provider's rotation behavior.
     */
    public SpotifyAuthState withTokenResponse(
            String newAccessToken,
            String newRefreshToken,
            boolean refreshTokenPresent,
            long expiresInSeconds,
            long nowMillis) {
        long nonNegativeSeconds = Math.max(0L, expiresInSeconds);
        long lifetimeMillis = nonNegativeSeconds > Long.MAX_VALUE / 1_000L
                ? Long.MAX_VALUE
                : nonNegativeSeconds * 1_000L;
        long safeLifetime = Math.max(0L, lifetimeMillis - EXPIRY_SAFETY_MARGIN_MS);
        long expiry = nowMillis > Long.MAX_VALUE - safeLifetime
                ? Long.MAX_VALUE
                : nowMillis + safeLifetime;
        String nextRefresh = refreshTokenPresent ? normalize(newRefreshToken) : refreshToken;
        return new SpotifyAuthState(newAccessToken, nextRefresh, expiry);
    }

    public boolean hasUsableAccessToken(long nowMillis) {
        return !accessToken.isEmpty() && nowMillis < accessExpiresAtMillis;
    }

    public boolean canRefresh(String clientId) {
        return !refreshToken.isEmpty() && clientId != null && !clientId.isBlank();
    }

    public boolean isConnected() {
        return !refreshToken.isEmpty();
    }

    public String accessToken() {
        return accessToken;
    }

    public String refreshToken() {
        return refreshToken;
    }

    public long accessExpiresAtMillis() {
        return accessExpiresAtMillis;
    }

    private static String normalize(String value) {
        return value == null ? "" : value;
    }
}
