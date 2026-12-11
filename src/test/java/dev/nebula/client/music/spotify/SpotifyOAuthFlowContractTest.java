package dev.nebula.client.music.spotify;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/** Dependency-free checks for Spotify PKCE request generation and callback validation. */
public final class SpotifyOAuthFlowContractTest {
    private SpotifyOAuthFlowContractTest() {
    }

    public static void main(String[] args) throws Exception {
        SpotifyOAuthFlow flow = new SpotifyOAuthFlow();
        SpotifyOAuthFlow.Session session = flow.begin("client id/+&");
        check(session.verifier().length() == 64, "PKCE verifier length");
        check(session.state().length() == 22, "OAuth state entropy");
        check(session.challenge().equals(Base64.getUrlEncoder().withoutPadding().encodeToString(
                MessageDigest.getInstance("SHA-256").digest(
                        session.verifier().getBytes(StandardCharsets.US_ASCII)))), "S256 challenge derivation");

        URI authorization = session.authorizationUri();
        check("https".equals(authorization.getScheme())
                && "accounts.spotify.com".equals(authorization.getHost()), "Spotify authorization origin");
        check(authorization.getRawQuery().contains("code_challenge_method=S256"), "PKCE S256 method");
        check(authorization.getRawQuery().contains("client_id=client%20id%2F%2B%26"), "client ID query encoding");
        check(authorization.getRawQuery().contains("redirect_uri=http%3A%2F%2F127.0.0.1%3A8789%2Fcallback"),
                "loopback redirect URI encoding");
        check(authorization.getRawQuery().contains("state=" + session.state()), "state included in authorization URL");

        String callback = SpotifyOAuthFlow.REDIRECT_URI + "?code=auth-code%2Bvalue&state=" + session.state();
        SpotifyOAuthFlow.CallbackResult accepted = flow.acceptCallback(callback, session);
        check(accepted.status() == SpotifyOAuthFlow.CallbackStatus.AUTHORIZED, "valid callback accepted");
        check("auth-code+value".equals(accepted.code()), "callback code decoded once");

        SpotifyOAuthFlow.CallbackResult denied = flow.acceptCallback(
                SpotifyOAuthFlow.REDIRECT_URI + "?error=access_denied&state=" + session.state(), session);
        check(denied.status() == SpotifyOAuthFlow.CallbackStatus.DENIED
                && "access_denied".equals(denied.error()), "provider denial recognized");

        checkInvalid(flow, session, SpotifyOAuthFlow.REDIRECT_URI + "?code=x&state=wrong");
        checkInvalid(flow, session, "http://localhost:8789/callback?code=x&state=" + session.state());
        checkInvalid(flow, session, "http://127.0.0.1:8788/callback?code=x&state=" + session.state());
        checkInvalid(flow, session, "http://127.0.0.1:8789/other?code=x&state=" + session.state());
        checkInvalid(flow, session, SpotifyOAuthFlow.REDIRECT_URI + "?code=x&state=" + session.state() + "&state=again");
        checkInvalid(flow, session, SpotifyOAuthFlow.REDIRECT_URI + "?code=x");
        checkInvalid(flow, session, SpotifyOAuthFlow.REDIRECT_URI + "?state=" + session.state());
        checkInvalid(flow, session, SpotifyOAuthFlow.REDIRECT_URI + "?code=x&state=" + session.state() + "#fragment");
        checkInvalid(flow, session, "http://attacker@127.0.0.1:8789/callback?code=x&state=" + session.state());
        checkInvalid(flow, session, "https://127.0.0.1:8789/callback?code=x&state=" + session.state());

        try {
            flow.begin(" ");
            throw new AssertionError("blank client ID must be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }

        System.out.println("Spotify OAuth flow contract checks passed.");
    }

    private static void checkInvalid(SpotifyOAuthFlow flow, SpotifyOAuthFlow.Session session, String url) {
        check(flow.acceptCallback(url, session).status() == SpotifyOAuthFlow.CallbackStatus.INVALID,
                "invalid callback rejected: " + url);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
