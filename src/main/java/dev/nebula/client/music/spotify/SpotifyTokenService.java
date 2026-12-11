package dev.nebula.client.music.spotify;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Spotify OAuth token exchange and refresh orchestration.
 *
 * <p>The service owns grant semantics but delegates HTTP and JSON decoding.
 * It never logs response bodies or credentials. Persistent credential policy
 * remains owned by the injected {@link SpotifyCredentialStore}.</p>
 */
public final class SpotifyTokenService {
    public static final String TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token";

    private final SpotifyCredentialStore credentialStore;
    private final Transport transport;
    private final TokenResponseDecoder decoder;

    public SpotifyTokenService(
            SpotifyCredentialStore credentialStore,
            Transport transport,
            TokenResponseDecoder decoder) {
        this.credentialStore = Objects.requireNonNull(credentialStore, "credentialStore");
        this.transport = Objects.requireNonNull(transport, "transport");
        this.decoder = Objects.requireNonNull(decoder, "decoder");
    }

    /** Returns a still-valid access token or refreshes it when possible. */
    public synchronized String accessToken(String clientId, long nowMillis) throws Exception {
        Result result = resolveAccessToken(clientId, nowMillis);
        return result.status() == Status.SUCCESS ? result.accessToken() : null;
    }

    /** Preserves the reason an access token could not be resolved. */
    public synchronized Result resolveAccessToken(String clientId, long nowMillis) throws Exception {
        SpotifyAuthState current = credentialStore.load();
        if (current.hasUsableAccessToken(nowMillis)) {
            return new Result(Status.SUCCESS, 200, current.accessToken());
        }
        return refresh(clientId, nowMillis);
    }

    /** Reports whether a refresh credential is present without exposing it. */
    public synchronized boolean hasRefreshCredential() {
        return credentialStore.load().isConnected();
    }

    /** Clears in-memory credentials and any persistence owned by the store. */
    public synchronized void disconnect() {
        credentialStore.clear();
    }

    /** Exchanges an authorization code using the source provider's PKCE form contract. */
    public synchronized Result exchangeAuthorizationCode(
            String code,
            String verifier,
            String redirectUri,
            String clientId,
            long nowMillis) throws Exception {
        requireText(code, "code");
        requireText(verifier, "verifier");
        requireText(redirectUri, "redirectUri");
        requireText(clientId, "clientId");

        Map<String, String> form = new LinkedHashMap<>();
        form.put("grant_type", "authorization_code");
        form.put("code", code);
        form.put("redirect_uri", redirectUri);
        form.put("client_id", clientId);
        form.put("code_verifier", verifier);

        HttpResult response = transport.postForm(TOKEN_ENDPOINT, form);
        if (response.statusCode() != 200) {
            return new Result(Status.HTTP_ERROR, response.statusCode(), null);
        }
        return applyTokenResponse(response.body(), nowMillis, false);
    }

    /** Validates a loopback callback and exchanges its code with this session's PKCE verifier. */
    public synchronized Result exchangeCallback(
            String callbackUrl,
            SpotifyOAuthFlow.Session session,
            String clientId,
            long nowMillis) throws Exception {
        SpotifyOAuthFlow.CallbackResult callback =
                new SpotifyOAuthFlow().acceptCallback(callbackUrl, session);
        if (callback.status() == SpotifyOAuthFlow.CallbackStatus.INVALID) {
            return new Result(Status.INVALID_CALLBACK, 0, null);
        }
        if (callback.status() == SpotifyOAuthFlow.CallbackStatus.DENIED) {
            return new Result(Status.AUTHORIZATION_DENIED, 0, null);
        }
        return exchangeAuthorizationCode(
                callback.code(), session.verifier(), SpotifyOAuthFlow.REDIRECT_URI, clientId, nowMillis);
    }

    /** Exchanges a callback already validated by the loopback listener. */
    public synchronized Result exchangeCallback(
            SpotifyOAuthFlow.CallbackResult callback,
            SpotifyOAuthFlow.Session session,
            String clientId,
            long nowMillis) throws Exception {
        Objects.requireNonNull(callback, "callback");
        Objects.requireNonNull(session, "session");
        if (callback.status() == SpotifyOAuthFlow.CallbackStatus.INVALID) {
            return new Result(Status.INVALID_CALLBACK, 0, null);
        }
        if (callback.status() == SpotifyOAuthFlow.CallbackStatus.DENIED) {
            return new Result(Status.AUTHORIZATION_DENIED, 0, null);
        }
        if (callback.code().isBlank()) {
            return new Result(Status.INVALID_CALLBACK, 0, null);
        }
        return exchangeAuthorizationCode(
                callback.code(), session.verifier(), SpotifyOAuthFlow.REDIRECT_URI, clientId, nowMillis);
    }

    /** Refreshes an expired access token, retaining an omitted refresh token. */
    public synchronized Result refresh(String clientId, long nowMillis) throws Exception {
        SpotifyAuthState current = credentialStore.load();
        if (!current.canRefresh(clientId)) {
            return new Result(Status.NOT_AUTHENTICATED, 0, null);
        }

        Map<String, String> form = new LinkedHashMap<>();
        form.put("grant_type", "refresh_token");
        form.put("refresh_token", current.refreshToken());
        form.put("client_id", clientId);

        HttpResult response = transport.postForm(TOKEN_ENDPOINT, form);
        if (response.statusCode() == 400 || response.statusCode() == 401) {
            credentialStore.clear();
            return new Result(Status.EXPIRED, response.statusCode(), null);
        }
        if (response.statusCode() != 200) {
            return new Result(Status.HTTP_ERROR, response.statusCode(), null);
        }
        return applyTokenResponse(response.body(), nowMillis, true);
    }

    private Result applyTokenResponse(String body, long nowMillis, boolean isRefresh) throws Exception {
        TokenResponse decoded = decoder.decode(body);
        if (decoded == null || decoded.accessToken() == null || decoded.accessToken().isBlank()) {
            return new Result(Status.INVALID_RESPONSE, 200, null);
        }

        SpotifyAuthState next = credentialStore.load().withTokenResponse(
                decoded.accessToken(),
                decoded.refreshToken(),
                decoded.refreshTokenPresent(),
                decoded.expiresInSeconds(),
                nowMillis);
        if (isRefresh && !next.isConnected()) {
            // A refresh response without a replacement token retains the old
            // one; reaching this branch means the existing credential was absent.
            return new Result(Status.NOT_AUTHENTICATED, 200, null);
        }
        credentialStore.save(next);
        return new Result(Status.SUCCESS, 200, next.accessToken());
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }

    public enum Status {
        SUCCESS,
        NOT_AUTHENTICATED,
        EXPIRED,
        HTTP_ERROR,
        INVALID_RESPONSE,
        INVALID_CALLBACK,
        AUTHORIZATION_DENIED
    }

    public record Result(Status status, int httpStatus, String accessToken) {
    }

    public record HttpResult(int statusCode, String body) {
    }

    public record TokenResponse(
            String accessToken,
            String refreshToken,
            boolean refreshTokenPresent,
            long expiresInSeconds) {
    }

    @FunctionalInterface
    public interface Transport {
        HttpResult postForm(String url, Map<String, String> form) throws Exception;
    }

    @FunctionalInterface
    public interface TokenResponseDecoder {
        TokenResponse decode(String responseBody) throws Exception;
    }
}
