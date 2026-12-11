package dev.nebula.client.music.spotify;

/** Dependency-free contract checks for Spotify's in-memory auth state. */
public final class SpotifyAuthStateContractTest {
    private SpotifyAuthStateContractTest() {
    }

    public static void main(String[] args) {
        SpotifyAuthState empty = SpotifyAuthState.empty();
        check(!empty.isConnected(), "empty state is disconnected");
        check(!empty.canRefresh("client"), "empty state cannot refresh");
        check(!empty.hasUsableAccessToken(0L), "empty state has no access token");

        SpotifyAuthState first = empty.withTokenResponse("access-1", "refresh-1", true, 3600L, 1000L);
        check(first.isConnected(), "refresh token marks connected");
        check(first.canRefresh("client"), "client id and refresh token permit refresh");
        check(first.hasUsableAccessToken(1_000L), "access token usable before expiry");
        check(!first.hasUsableAccessToken(3_541_000L), "60 second safety margin applied");
        check(first.accessExpiresAtMillis() == 3_541_000L, "source expiry margin retained");

        SpotifyAuthState rotated = first.withTokenResponse("access-2", null, false, 3600L, 10_000L);
        check("refresh-1".equals(rotated.refreshToken()), "omitted refresh token retains prior token");
        check("access-2".equals(rotated.accessToken()), "access token replaced");

        SpotifyAuthState explicitlyCleared = first.withTokenResponse("access-3", "", true, 3600L, 10_000L);
        check(!explicitlyCleared.isConnected(), "present empty refresh token replaces old token");

        SpotifyAuthState shortLived = empty.withTokenResponse("short", null, false, 30L, 5_000L);
        check(shortLived.accessExpiresAtMillis() == 5_000L, "short expiry is immediately treated as expired");
        check(!shortLived.hasUsableAccessToken(5_000L), "expiry comparison is exclusive");

        SpotifyAuthState overflow = empty.withTokenResponse("a", null, false, 120L, Long.MAX_VALUE - 10L);
        check(overflow.accessExpiresAtMillis() == Long.MAX_VALUE, "expiry arithmetic saturates");

        System.out.println("SpotifyAuthState contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
