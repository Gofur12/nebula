package dev.nebula.client.music.spotify;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/** Contract tests for the one-shot Spotify loopback callback listener. */
public final class LoopbackSpotifyOAuthCallbackServerContractTest {
    public static void main(String[] args) throws Exception {
        acceptsMatchingStateAndCodeOnce();
        rejectsMismatchedState();
        preservesAuthorizationDenial();
        rejectsDuplicateQueryParameters();
        closeIsIdempotent();
        System.out.println("Loopback Spotify OAuth callback contract checks passed.");
    }

    private static void acceptsMatchingStateAndCodeOnce() throws Exception {
        SpotifyOAuthFlow flow = new SpotifyOAuthFlow();
        SpotifyOAuthFlow.Session session = flow.begin("contract-client");
        try (LoopbackSpotifyOAuthCallbackServer server =
                     new LoopbackSpotifyOAuthCallbackServer(session,
                             "http://127.0.0.1:0/callback", 5_000)) {
            String query = "code=contract-code&state=" + enc(session.state());
            int status = request(server.redirectUri() + "?" + query);
            SpotifyOAuthFlow.CallbackResult result = server.result().get(2, TimeUnit.SECONDS);
            check(status == 200, "valid callback should return HTTP 200");
            check(result.status() == SpotifyOAuthFlow.CallbackStatus.AUTHORIZED,
                    "matching state should authorize");
            check("contract-code".equals(result.code()), "authorization code should be returned");
        }
    }

    private static void rejectsMismatchedState() throws Exception {
        SpotifyOAuthFlow.Session session = new SpotifyOAuthFlow().begin("contract-client");
        try (LoopbackSpotifyOAuthCallbackServer server =
                     new LoopbackSpotifyOAuthCallbackServer(session,
                             "http://127.0.0.1:0/callback", 5_000)) {
            int status = request(server.redirectUri() + "?code=bad&state=wrong");
            SpotifyOAuthFlow.CallbackResult result = server.result().get(2, TimeUnit.SECONDS);
            check(status == 400, "invalid state should return HTTP 400");
            check(result.status() == SpotifyOAuthFlow.CallbackStatus.INVALID,
                    "mismatched state must be rejected");
        }
    }


    private static void preservesAuthorizationDenial() throws Exception {
        SpotifyOAuthFlow.Session session = new SpotifyOAuthFlow().begin("contract-client");
        try (LoopbackSpotifyOAuthCallbackServer server =
                     new LoopbackSpotifyOAuthCallbackServer(session,
                             "http://127.0.0.1:0/callback", 5_000)) {
            int status = request(server.redirectUri() + "?error=access_denied&state=" + enc(session.state()));
            SpotifyOAuthFlow.CallbackResult result = server.result().get(2, TimeUnit.SECONDS);
            check(status == 200, "provider denial should return a handled callback response");
            check(result.status() == SpotifyOAuthFlow.CallbackStatus.DENIED,
                    "provider denial must remain distinguishable from malformed callback");
            check("access_denied".equals(result.error()), "provider denial reason should be preserved");
        }
    }

    private static void rejectsDuplicateQueryParameters() throws Exception {
        SpotifyOAuthFlow.Session session = new SpotifyOAuthFlow().begin("contract-client");
        try (LoopbackSpotifyOAuthCallbackServer server =
                     new LoopbackSpotifyOAuthCallbackServer(session,
                             "http://127.0.0.1:0/callback", 5_000)) {
            String state = enc(session.state());
            int status = request(server.redirectUri() + "?code=first&code=second&state=" + state);
            SpotifyOAuthFlow.CallbackResult result = server.result().get(2, TimeUnit.SECONDS);
            check(status == 400, "duplicate callback parameters should return HTTP 400");
            check(result.status() == SpotifyOAuthFlow.CallbackStatus.INVALID,
                    "duplicate callback parameters must be rejected");
        }
    }

    private static void closeIsIdempotent() throws Exception {
        SpotifyOAuthFlow.Session session = new SpotifyOAuthFlow().begin("contract-client");
        LoopbackSpotifyOAuthCallbackServer server = new LoopbackSpotifyOAuthCallbackServer(
                session, "http://127.0.0.1:0/callback", 5_000);
        server.close();
        server.close();
        check(server.result().isCompletedExceptionally(), "manual close should terminate pending result");
    }

    private static int request(String address) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(2_000);
        connection.setReadTimeout(2_000);
        try {
            int status = connection.getResponseCode();
            try (var stream = status >= 400 ? connection.getErrorStream() : connection.getInputStream()) {
                if (stream != null) stream.readAllBytes();
            }
            return status;
        } finally {
            connection.disconnect();
        }
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
