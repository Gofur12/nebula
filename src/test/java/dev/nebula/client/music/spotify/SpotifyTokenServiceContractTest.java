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
        SpotifyTokenService service = new SpotifyTokenService(store, transport, body -> {
            String[] parts = body.split("\\|", -1);
            return new SpotifyTokenService.TokenResponse(
                    parts[0], parts[1].isEmpty() ? null : parts[1],
                    Boolean.parseBoolean(parts[2]), Long.parseLong(parts[3]));
        });

        transport.next = new SpotifyTokenService.HttpResult(200, "access-code|refresh-1|true|3600");
        SpotifyTokenService.Result exchange = service.exchangeAuthorizationCode(
                "auth-code", "pkce-verifier", "http://127.0.0.1:8789/callback", "client-id", 1_000L);
        check(exchange.status() == SpotifyTokenService.Status.SUCCESS, "authorization code exchange succeeds");
        check("access-code".equals(store.load().accessToken()), "access token saved");
        check("refresh-1".equals(store.load().refreshToken()), "refresh token saved");
        check("authorization_code".equals(transport.lastForm.get("grant_type")), "authorization grant selected");
        check("pkce-verifier".equals(transport.lastForm.get("code_verifier")), "PKCE verifier forwarded");

        transport.next = new SpotifyTokenService.HttpResult(200, "access-refresh||false|3600");
        SpotifyTokenService.Result refreshed = service.refresh("client-id", 2_000L);
        check(refreshed.status() == SpotifyTokenService.Status.SUCCESS, "refresh succeeds");
        check("refresh-1".equals(store.load().refreshToken()), "omitted rotated token retains old refresh token");
        check("refresh-1".equals(transport.lastForm.get("refresh_token")), "refresh grant uses stored token");

        transport.next = new SpotifyTokenService.HttpResult(503, "provider unavailable");
        SpotifyTokenService.Result unavailable = service.refresh("client-id", 3_000L);
        check(unavailable.status() == SpotifyTokenService.Status.HTTP_ERROR,
                "transient provider errors are reported without disconnecting");
        check(store.load().isConnected(), "transient errors preserve stored credentials");

        check("access-refresh".equals(service.accessToken("client-id", 4_000L)),
                "valid access token is reused without another request");
        check(transport.calls == 3, "valid access token avoids network request");

        transport.next = new SpotifyTokenService.HttpResult(401, "sensitive provider body");
        SpotifyTokenService.Result expired = service.refresh("client-id", 5_000L);
        check(expired.status() == SpotifyTokenService.Status.EXPIRED, "401 marks credentials expired");
        check(!store.load().isConnected(), "401 clears stored credentials");

        SpotifyTokenService.Result noCredentials = service.refresh("client-id", 6_000L);
        check(noCredentials.status() == SpotifyTokenService.Status.NOT_AUTHENTICATED,
                "missing credentials prevent refresh request");

        boolean blankRejected = false;
        try {
            service.exchangeAuthorizationCode("", "v", "redirect", "client", 0L);
        } catch (IllegalArgumentException expected) {
            blankRejected = true;
        }
        check(blankRejected, "blank authorization code rejected");

        SpotifyOAuthFlow flow = new SpotifyOAuthFlow();
        SpotifyOAuthFlow.Session session = flow.begin("client-id");
        int callsBeforeCallback = transport.calls;
        SpotifyTokenService.Result rejectedCallback = service.exchangeCallback(
                SpotifyOAuthFlow.REDIRECT_URI + "?code=bad&state=wrong", session, "client-id", 7_000L);
        check(rejectedCallback.status() == SpotifyTokenService.Status.INVALID_CALLBACK,
                "callback with mismatched state rejected");
        check(transport.calls == callsBeforeCallback, "invalid callback never reaches token endpoint");

        SpotifyTokenService.Result deniedCallback = service.exchangeCallback(
                SpotifyOAuthFlow.REDIRECT_URI + "?error=access_denied&state=" + session.state(),
                session, "client-id", 8_000L);
        check(deniedCallback.status() == SpotifyTokenService.Status.AUTHORIZATION_DENIED,
                "provider cancellation is distinguished");

        transport.next = new SpotifyTokenService.HttpResult(200, "callback-access|callback-refresh|true|3600");
        SpotifyTokenService.Result callbackExchange = service.exchangeCallback(
                SpotifyOAuthFlow.REDIRECT_URI + "?code=callback-code&state=" + session.state(),
                session, "client-id", 9_000L);
        check(callbackExchange.status() == SpotifyTokenService.Status.SUCCESS,
                "validated callback exchanges authorization code");
        check("callback-code".equals(transport.lastForm.get("code")), "callback code forwarded");
        check(session.verifier().equals(transport.lastForm.get("code_verifier")),
                "matching session verifier forwarded");
        check(SpotifyOAuthFlow.REDIRECT_URI.equals(transport.lastForm.get("redirect_uri")),
                "fixed redirect URI forwarded");

        transport.next = new SpotifyTokenService.HttpResult(200, "listener-access|listener-refresh|true|3600");
        SpotifyOAuthFlow.CallbackResult listenerResult = new SpotifyOAuthFlow.CallbackResult(
                SpotifyOAuthFlow.CallbackStatus.AUTHORIZED, "listener-code", "");
        SpotifyTokenService.Result listenerExchange = service.exchangeCallback(
                listenerResult, session, "client-id", 10_000L);
        check(listenerExchange.status() == SpotifyTokenService.Status.SUCCESS,
                "loopback listener result exchanges successfully");
        check("listener-code".equals(transport.lastForm.get("code")),
                "loopback listener code forwarded to token endpoint");
        check(session.verifier().equals(transport.lastForm.get("code_verifier")),
                "loopback listener uses matching PKCE verifier");

        int callsBeforeInvalidResult = transport.calls;
        SpotifyTokenService.Result invalidListenerResult = service.exchangeCallback(
                new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.INVALID, "", ""),
                session, "client-id", 11_000L);
        check(invalidListenerResult.status() == SpotifyTokenService.Status.INVALID_CALLBACK,
                "invalid loopback result rejected");
        check(transport.calls == callsBeforeInvalidResult,
                "invalid loopback result never reaches token endpoint");

        SpotifyTokenService.Result deniedListenerResult = service.exchangeCallback(
                new SpotifyOAuthFlow.CallbackResult(SpotifyOAuthFlow.CallbackStatus.DENIED, "", "access_denied"),
                session, "client-id", 12_000L);
        check(deniedListenerResult.status() == SpotifyTokenService.Status.AUTHORIZATION_DENIED,
                "denied loopback result is preserved");

        System.out.println("Spotify token service contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class FakeTransport implements SpotifyTokenService.Transport {
        private SpotifyTokenService.HttpResult next = new SpotifyTokenService.HttpResult(500, "unset");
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
