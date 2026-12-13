package dev.nebula.client.music.spotify;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Source-compatible Spotify Web API operations used by the music provider.
 *
 * <p>This class deliberately returns raw successful JSON for a later decoder;
 * it does not own UI state, polling threads, callbacks, or Fabric lifecycle.</p>
 */
public final class SpotifyWebApi {
    private final SpotifyApiClient api;
    private final String clientId;
    private final Clock clock;

    public SpotifyWebApi(SpotifyApiClient api, String clientId) {
        this(api, clientId, System::currentTimeMillis);
    }

    public SpotifyWebApi(SpotifyApiClient api, String clientId, Clock clock) {
        this.api = Objects.requireNonNull(api, "api");
        this.clientId = clientId == null ? "" : clientId;
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public SpotifyApiClient.Result currentUser() {
        return get("/v1/me");
    }

    public SpotifyApiClient.Result search(String query) {
        return search(query, 50, 0);
    }

    /** Search one page of tracks and playlists; Spotify accepts limits up to 50. */
    public SpotifyApiClient.Result search(String query, int limit, int offset) {
        if (query == null || query.isBlank() || !validPage(limit, offset)) {
            return invalid();
        }
        return get("/v1/search?q=" + encode(query.trim())
                + "&type=track%2Cplaylist&limit=" + limit + "&offset=" + offset);
    }

    public SpotifyApiClient.Result likedTracks() {
        return likedTracks(50, 0);
    }

    public SpotifyApiClient.Result likedTracks(int limit, int offset) {
        return validPage(limit, offset)
                ? get("/v1/me/tracks?limit=" + limit + "&offset=" + offset) : invalid();
    }

    public SpotifyApiClient.Result playlists() {
        return playlists(50, 0);
    }

    public SpotifyApiClient.Result playlists(int limit, int offset) {
        return validPage(limit, offset)
                ? get("/v1/me/playlists?limit=" + limit + "&offset=" + offset) : invalid();
    }

    public SpotifyApiClient.Result recentlyPlayed() {
        return recentlyPlayed(50);
    }

    public SpotifyApiClient.Result recentlyPlayed(int limit) {
        return validPage(limit, 0)
                ? get("/v1/me/player/recently-played?limit=" + limit) : invalid();
    }

    /** Spotify's recently-played cursor is a Unix timestamp in milliseconds, not an offset. */
    public SpotifyApiClient.Result recentlyPlayedAfter(int limit, long afterMs) {
        if (!validPage(limit, 0) || afterMs < 0L) return invalid();
        return get("/v1/me/player/recently-played?limit=" + limit + "&after=" + afterMs);
    }

    public SpotifyApiClient.Result recentlyPlayedBefore(int limit, long beforeMs) {
        if (!validPage(limit, 0) || beforeMs < 0L) return invalid();
        return get("/v1/me/player/recently-played?limit=" + limit + "&before=" + beforeMs);
    }

    public SpotifyApiClient.Result devices() {
        return get("/v1/me/player/devices");
    }

    public SpotifyApiClient.Result transferDevice(String deviceId) {
        if (deviceId == null || deviceId.isBlank()) {
            return invalid();
        }
        String body = "{\"device_ids\":[\"" + jsonEscape(deviceId) + "\"],\"play\":true}";
        return put("/v1/me/player", body);
    }

    public SpotifyApiClient.Result play(SpotifyModels.Item item, String deviceId) {
        if (item == null || item.uri.isBlank()) {
            return invalid();
        }
        String body = item.isContext()
                ? "{\"context_uri\":\"" + jsonEscape(item.uri) + "\"}"
                : "{\"uris\":[\"" + jsonEscape(item.uri) + "\"]}";
        return put(withDevice("/v1/me/player/play", deviceId), body);
    }

    public SpotifyApiClient.Result enqueue(SpotifyModels.Item item, String deviceId) {
        if (item == null || item.uri.isBlank() || item.isContext()) {
            return invalid();
        }
        return post(withQuery("/v1/me/player/queue", "uri", item.uri, deviceId), null);
    }

    public SpotifyApiClient.Result pause(String deviceId) {
        return put(withDevice("/v1/me/player/pause", deviceId), null);
    }

    public SpotifyApiClient.Result resume(String deviceId) {
        return put(withDevice("/v1/me/player/play", deviceId), null);
    }

    public SpotifyApiClient.Result next(String deviceId) {
        return post(withDevice("/v1/me/player/next", deviceId), null);
    }

    public SpotifyApiClient.Result previous(String deviceId) {
        return post(withDevice("/v1/me/player/previous", deviceId), null);
    }

    public SpotifyApiClient.Result repeat(int mode, String deviceId) {
        String state = mode == 1 ? "track" : mode == 2 ? "context" : "off";
        return put(withQuery("/v1/me/player/repeat", "state", state, deviceId), null);
    }

    public SpotifyApiClient.Result shuffle(boolean enabled, String deviceId) {
        return put(withQuery("/v1/me/player/shuffle", "state",
                Boolean.toString(enabled), deviceId), null);
    }

    public SpotifyApiClient.Result volume(int percent, String deviceId) {
        if (percent < 0 || percent > 100) {
            return invalid();
        }
        return put(withQuery("/v1/me/player/volume", "volume_percent",
                Integer.toString(percent), deviceId), null);
    }

    public SpotifyApiClient.Result playerState() {
        return get("/v1/me/player");
    }

    private SpotifyApiClient.Result get(String endpoint) {
        return request("GET", endpoint, null);
    }

    private SpotifyApiClient.Result put(String endpoint, String body) {
        return request("PUT", endpoint, body);
    }

    private SpotifyApiClient.Result post(String endpoint, String body) {
        return request("POST", endpoint, body);
    }

    private SpotifyApiClient.Result request(String method, String endpoint, String body) {
        return api.request(method, endpoint, body, clientId, clock.nowMillis());
    }

    private static boolean validPage(int limit, int offset) {
        return limit >= 1 && limit <= 50 && offset >= 0;
    }

    private static SpotifyApiClient.Result invalid() {
        return new SpotifyApiClient.Result(SpotifyApiClient.Status.INVALID_REQUEST, 0, "");
    }

    private static String withDevice(String path, String deviceId) {
        return deviceId == null || deviceId.isBlank()
                ? path : path + "?device_id=" + encode(deviceId);
    }

    private static String withQuery(String path, String key, String value, String deviceId) {
        String result = path + "?" + key + "=" + encode(value);
        if (deviceId != null && !deviceId.isBlank()) {
            result += "&device_id=" + encode(deviceId);
        }
        return result;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    private static String jsonEscape(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> escaped.append("\\\"");
                case '\\' -> escaped.append("\\\\");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) ch));
                    } else {
                        escaped.append(ch);
                    }
                }
            }
        }
        return escaped.toString();
    }

    @FunctionalInterface
    public interface Clock {
        long nowMillis();
    }
}
