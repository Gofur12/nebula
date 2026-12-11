package dev.nebula.client.music.spotify;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dependency-free checks for Spotify API authentication and endpoint boundaries. */
public final class SpotifyApiClientContractTest {
    private SpotifyApiClientContractTest() {
    }

    public static void main(String[] args) {
        InMemorySpotifyCredentialStore store = new InMemorySpotifyCredentialStore();
        SpotifyTokenService tokens = new SpotifyTokenService(store,
                (url, form) -> new SpotifyTokenService.HttpResult(500, ""),
                body -> null);
        FakeTransport transport = new FakeTransport();
        SpotifyApiClient api = new SpotifyApiClient(tokens, transport);

        SpotifyApiClient.Result noAuth = api.request("GET", "/v1/me", null, "client", 1_000L);
        check(noAuth.status() == SpotifyApiClient.Status.AUTH_REQUIRED, "missing credentials block API call");
        check(transport.calls == 0, "no request sent without credentials");

        store.save(SpotifyAuthState.empty().withTokenResponse(
                "access-token", "refresh-token", true, 3600L, 1_000L));
        transport.next = new SpotifyApiClient.HttpResult(200, "{\"id\":\"user\"}");
        SpotifyApiClient.Result success = api.request("GET", "/v1/me", null, "client", 2_000L);
        check(success.status() == SpotifyApiClient.Status.SUCCESS, "successful API response returned");
        check("{\"id\":\"user\"}".equals(success.body()), "success body preserved for provider decoder");
        check("Bearer access-token".equals(transport.lastHeaders.get("Authorization")),
                "bearer token attached");
        check("GET".equals(transport.lastMethod), "HTTP method normalized");

        transport.next = new SpotifyApiClient.HttpResult(401, "must not leak");
        SpotifyApiClient.Result unauthorized = api.request("GET", "/v1/me", null, "client", 2_001L);
        check(unauthorized.status() == SpotifyApiClient.Status.HTTP_ERROR, "API 401 surfaced as status");
        check(unauthorized.body().isEmpty(), "provider error body is not exposed");
        check(store.load().isConnected(), "API error does not erase refresh credentials");

        int beforeInvalid = transport.calls;
        SpotifyApiClient.Result external = api.request("GET", "https://evil.example/v1/me", null, "client", 2_002L);
        check(external.status() == SpotifyApiClient.Status.INVALID_REQUEST, "external endpoint rejected");
        SpotifyApiClient.Result traversal = api.request("GET", "/v1/../admin", null, "client", 2_003L);
        check(traversal.status() == SpotifyApiClient.Status.INVALID_REQUEST, "path traversal rejected");
        SpotifyApiClient.Result encodedTraversal = api.request(
                "GET", "/v1/%2e%2e/admin", null, "client", 2_003L);
        check(encodedTraversal.status() == SpotifyApiClient.Status.INVALID_REQUEST,
                "encoded path traversal rejected");
        SpotifyApiClient.Result doubleEncodedTraversal = api.request(
                "GET", "/v1/%252e%252e/admin", null, "client", 2_003L);
        check(doubleEncodedTraversal.status() == SpotifyApiClient.Status.INVALID_REQUEST,
                "double-encoded path traversal rejected");
        SpotifyApiClient.Result wrongBody = api.request("GET", "/v1/me", "{}", "client", 2_004L);
        check(wrongBody.status() == SpotifyApiClient.Status.INVALID_REQUEST, "GET JSON body rejected");
        check(transport.calls == beforeInvalid, "invalid requests never reach transport");

        transport.fail = true;
        SpotifyApiClient.Result network = api.request("GET", "/v1/me", null, "client", 2_005L);
        check(network.status() == SpotifyApiClient.Status.TRANSPORT_ERROR, "network exception mapped safely");

        tokens.disconnect();
        SpotifyApiClient.Result afterLogout = api.request("GET", "/v1/me", null, "client", 2_006L);
        check(afterLogout.status() == SpotifyApiClient.Status.AUTH_REQUIRED, "logout blocks subsequent API calls");

        System.out.println("Spotify API client contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class FakeTransport implements SpotifyApiClient.Transport {
        private SpotifyApiClient.HttpResult next = new SpotifyApiClient.HttpResult(200, "");
        private Map<String, String> lastHeaders = Map.of();
        private String lastMethod = "";
        private int calls;
        private boolean fail;

        @Override
        public SpotifyApiClient.HttpResult request(String method, String url,
                                                   Map<String, String> headers,
                                                   String jsonBody) throws Exception {
            calls++;
            lastMethod = method;
            lastHeaders = new LinkedHashMap<>(headers);
            check(url.startsWith("https://api.spotify.com/v1/"), "Spotify API host enforced");
            if (fail) {
                throw new Exception("simulated network failure");
            }
            return next;
        }
    }
}
