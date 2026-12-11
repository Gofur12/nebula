package dev.nebula.client.music.spotify;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dependency-free contract checks for Spotify OAuth grant and refresh behavior. */
public final class SpotifyTokenServiceContractTest {
    private SpotifyTokenServiceContractTest() {
    }

    public static void main(String[] args) throws Exception {
        InMemorySpotifyCredentialStore store = new InMemorySpotifyCredentialStore();
        FakeTransport transport = new FakeTransport();
        SpotifyTokenService service = new SpotifyTokenService(store, transport,
                body -> (SpotifyTokenService.TokenResponse) body);

        transport.next = new SpotifyTokenService.HttpResult(200,
                new SpotifyTokenService.TokenResponse("access-code", "refresh-1", true, 3600L));
        SpotifyTokenService.Result exchange = service.exchangeAuthorizationCode(
                "auth-code", "pkce-verifier", "http://127.0.0.1:8789/callback", "client-id", 1_000L);
        check(exchange.status() == SpotifyTokenService.Status.SUCCESS, "authorization code exchange succeeds");
        check("access-code".equals(store.load().accessToken()), "access token saved");
        check("refresh-1".equals(store.load().refreshToken()), "refresh token saved");
        check("authorization_code".equals(transport.lastForm.get("grant_type")), "authorization grant selected");
        check("pkce-verifier".equals(transport.lastForm.get("code_verifier")), "PKCE verifier forwarded");

        transport.next = new SpotifyTokenService.HttpResult(200,
                new SpotifyTokenService.TokenResponse("access-refresh", null, false, 3600L));
        SpotifyTokenService.Result refreshed = service.refresh("client-id", 2_000L);
        check(refreshed.status() == SpotifyTokenService.Status.SUCCESS, "refresh succeeds");
        check("refresh-1".equals(store.load().refreshToken()), "omitted rotated token retains old refresh token");
        check("refresh-1".equals(transport.lastForm.get("refresh_token")), "refresh grant uses stored token");

        check("access-refresh".equals(service.accessToken("client-id", 3_000L)),
                "valid access token is reused without another request");
        check(transport.calls == 2, "valid access token avoids network request");

        transport.next = new SpotifyTokenService.HttpResult(401, "sensitive provider body");
        SpotifyTokenService.Result expired = service.refresh("client-id", 4_000L);
        check(expired.status() == SpotifyTokenService.Status.EXPIRED, "401 marks credentials expired");
        check(!store.load().isConnected(), "401 clears stored credentials");

        transport.next = new SpotifyTokenService.HttpResult(503, "provider unavailable");
        SpotifyTokenService.Result unavailable = service.refresh("client-id", 5_000L);
        check(unavailable.status() == SpotifyTokenService.Status.NOT_AUTHENTICATED,
                "missing credentials prevent refresh request");

        boolean blankRejected = false;
        try {
            service.exchangeAuthorizationCode("", "v", "redirect", "client", 0L);
        } catch (IllegalArgumentException expected) {
            blankRejected = true;
        }
        check(blankRejected, "blank authorization code rejected");

        System.out.println("Spotify token service contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class FakeTransport implements SpotifyTokenService.Transport {
        private SpotifyTokenService.HttpResult next;
        private Map<String, String> lastForm = Map.of();
        private int calls;

        @Override
        public SpotifyTokenService.HttpResult postForm(String url, Map<String, String> form) {
            check(SpotifyTokenService.TOKEN_ENDPOINT.equals(url), "Spotify token endpoint used");
            lastForm = new LinkedHashMap<>(form);
            calls++;
            return next;
        }
    }
}
