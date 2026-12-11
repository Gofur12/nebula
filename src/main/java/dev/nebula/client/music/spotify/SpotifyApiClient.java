package dev.nebula.client.music.spotify;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Authenticated Spotify Web API boundary.
 *
 * <p>Only HTTPS requests to api.spotify.com under /v1 are accepted. Provider
 * error bodies are deliberately not surfaced to UI or logs.</p>
 */
public final class SpotifyApiClient {
    private static final String API_ORIGIN = "https://api.spotify.com";
    private final SpotifyTokenService tokenService;
    private final Transport transport;

    public SpotifyApiClient(SpotifyTokenService tokenService, Transport transport) {
        this.tokenService = Objects.requireNonNull(tokenService, "tokenService");
        this.transport = Objects.requireNonNull(transport, "transport");
    }

    public Result request(String method, String endpoint, String jsonBody,
                          String clientId, long nowMillis) {
        String normalizedMethod = method == null ? "" : method.toUpperCase(Locale.ROOT);
        if (!("GET".equals(normalizedMethod) || "POST".equals(normalizedMethod)
                || "PUT".equals(normalizedMethod) || "DELETE".equals(normalizedMethod))) {
            return new Result(Status.INVALID_REQUEST, 0, "");
        }

        String url = resolveEndpoint(endpoint);
        if (url == null) {
            return new Result(Status.INVALID_REQUEST, 0, "");
        }
        if (("GET".equals(normalizedMethod) || "DELETE".equals(normalizedMethod))
                && jsonBody != null) {
            return new Result(Status.INVALID_REQUEST, 0, "");
        }

        final SpotifyTokenService.Result token;
        try {
            token = tokenService.resolveAccessToken(clientId, nowMillis);
        } catch (Exception ignored) {
            return new Result(Status.TOKEN_ERROR, 0, "");
        }
        if (token.status() != SpotifyTokenService.Status.SUCCESS
                || token.accessToken() == null || token.accessToken().isBlank()) {
            return new Result(
                    token.status() == SpotifyTokenService.Status.NOT_AUTHENTICATED
                            || token.status() == SpotifyTokenService.Status.EXPIRED
                            ? Status.AUTH_REQUIRED : Status.TOKEN_ERROR,
                    token.httpStatus(), "");
        }

        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("Authorization", "Bearer " + token.accessToken());
        if (jsonBody != null) {
            headers.put("Content-Type", "application/json");
        }

        try {
            HttpResult response = transport.request(normalizedMethod, url, headers, jsonBody);
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return new Result(Status.SUCCESS, response.statusCode(),
                        response.body() == null ? "" : response.body());
            }
            return new Result(Status.HTTP_ERROR, response.statusCode(), "");
        } catch (Exception ignored) {
            return new Result(Status.TRANSPORT_ERROR, 0, "");
        }
    }

    private static String resolveEndpoint(String endpoint) {
        if (endpoint == null || endpoint.isBlank()) {
            return null;
        }
        try {
            URI relative = URI.create(endpoint);
            String rawPath = relative.getRawPath();
            String decodedPath = relative.getPath();
            if (relative.isAbsolute() || relative.getRawAuthority() != null
                    || relative.getRawUserInfo() != null
                    || relative.getFragment() != null
                    || rawPath == null || !rawPath.startsWith("/v1/")
                    // Spotify endpoint paths use literal path segments. Reject encoded
                    // paths as well so proxies cannot decode traversal after validation.
                    || rawPath.indexOf('%') >= 0
                    || decodedPath.indexOf('\\') >= 0
                    || hasDotSegment(decodedPath)) {
                return null;
            }
            URI resolved = URI.create(API_ORIGIN).resolve(relative);
            if (!"https".equalsIgnoreCase(resolved.getScheme())
                    || !"api.spotify.com".equalsIgnoreCase(resolved.getHost())
                    || resolved.getPort() != -1
                    || resolved.getRawUserInfo() != null
                    || !resolved.getPath().startsWith("/v1/")) {
                return null;
            }
            return resolved.toASCIIString();
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static boolean hasDotSegment(String path) {
        for (String segment : path.split("/", -1)) {
            if (".".equals(segment) || "..".equals(segment)) {
                return true;
            }
        }
        return false;
    }

    public enum Status {
        SUCCESS,
        AUTH_REQUIRED,
        TOKEN_ERROR,
        HTTP_ERROR,
        TRANSPORT_ERROR,
        INVALID_REQUEST
    }

    public record Result(Status status, int httpStatus, String body) {
    }

    public record HttpResult(int statusCode, String body) {
    }

    @FunctionalInterface
    public interface Transport {
        HttpResult request(String method, String url, Map<String, String> headers,
                           String jsonBody) throws Exception;
    }
}
