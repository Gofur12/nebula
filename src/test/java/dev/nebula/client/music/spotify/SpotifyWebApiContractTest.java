package dev.nebula.client.music.spotify;

import java.util.LinkedHashMap;
import java.util.Map;

/** Dependency-free checks for source Spotify operation endpoint mapping. */
public final class SpotifyWebApiContractTest {
    private SpotifyWebApiContractTest() {
    }

    public static void main(String[] args) {
        InMemorySpotifyCredentialStore store = new InMemorySpotifyCredentialStore();
        store.save(SpotifyAuthState.empty().withTokenResponse(
                "api-token", "refresh-token", true, 3600L, 1_000L));
        SpotifyTokenService tokenService = new SpotifyTokenService(store,
                (url, form) -> new SpotifyTokenService.HttpResult(500, ""),
                body -> null);
        RecordingTransport transport = new RecordingTransport();
        SpotifyApiClient client = new SpotifyApiClient(tokenService, transport);
        SpotifyWebApi web = new SpotifyWebApi(client, "client-id", () -> 2_000L);

        web.currentUser();
        check("GET".equals(transport.method) && "/v1/me".equals(transport.endpoint), "current profile endpoint");

        web.search("a b & c");
        check(transport.endpoint.contains("/v1/search?q=a%20b%20%26%20c&type=track%2Cplaylist&limit=50&offset=0"),
                "default search page is URL encoded and preserves source filters");
        web.search("next page", 25, 50);
        check("/v1/search?q=next%20page&type=track%2Cplaylist&limit=25&offset=50".equals(transport.endpoint),
                "search exposes bounded pagination");
        int pageCalls = transport.calls;
        web.search("invalid", 51, 0);
        web.search("invalid", 25, -1);
        check(transport.calls == pageCalls, "invalid search pages are rejected before transport");

        web.likedTracks();
        check("/v1/me/tracks?limit=50&offset=0".equals(transport.endpoint), "liked tracks default page");
        web.likedTracks(20, 40);
        check("/v1/me/tracks?limit=20&offset=40".equals(transport.endpoint), "liked tracks pagination");
        web.playlists();
        check("/v1/me/playlists?limit=50&offset=0".equals(transport.endpoint), "playlists default page");
        web.playlists(10, 10);
        check("/v1/me/playlists?limit=10&offset=10".equals(transport.endpoint), "playlist pagination");
        web.recentlyPlayed();
        check("/v1/me/player/recently-played?limit=50".equals(transport.endpoint), "recent history default page");
        web.recentlyPlayed(15);
        check("/v1/me/player/recently-played?limit=15".equals(transport.endpoint),
                "recent history limit");
        web.recentlyPlayedAfter(20, 1_700_000_000_000L);
        check("/v1/me/player/recently-played?limit=20&after=1700000000000".equals(transport.endpoint),
                "recent history after cursor uses milliseconds");
        web.recentlyPlayedBefore(20, 1_700_000_000_000L);
        check("/v1/me/player/recently-played?limit=20&before=1700000000000".equals(transport.endpoint),
                "recent history before cursor uses milliseconds");
        web.devices();
        check("/v1/me/player/devices".equals(transport.endpoint), "devices endpoint");

        web.transferDevice("dev\"ice");
        check("PUT".equals(transport.method) && "/v1/me/player".equals(transport.endpoint),
                "device transfer method and endpoint");
        check("{\"device_ids\":[\"dev\\\"ice\"],\"play\":true}".equals(transport.body),
                "device transfer JSON escaping");

        SpotifyModels.Item track = new SpotifyModels.Item("track", "spotify:track:abc", "abc", "Song", "Artist", 10);
        web.play(track, "device 1");
        check("/v1/me/player/play?device_id=device%201".equals(transport.endpoint),
                "play endpoint and encoded device");
        check(transport.body.contains("\"uris\":[\"spotify:track:abc\"]"), "track playback body");

        SpotifyModels.Item album = new SpotifyModels.Item("album", "spotify:album:xyz", "xyz", "Album", "Artist", 0);
        web.play(album, null);
        check(transport.body.contains("\"context_uri\":\"spotify:album:xyz\""), "context playback body");
        web.enqueue(track, "device/2");
        check("POST".equals(transport.method)
                && "/v1/me/player/queue?uri=spotify%3Atrack%3Aabc&device_id=device%2F2".equals(transport.endpoint),
                "queue endpoint and query encoding");
        int calls = transport.calls;
        web.enqueue(album, null);
        check(transport.calls == calls, "context items cannot be queued as tracks");
        web.enqueue(null, null);
        check(transport.calls == calls, "null item rejected");

        web.pause(null);
        check("/v1/me/player/pause".equals(transport.endpoint), "pause endpoint");
        web.resume("device");
        check("/v1/me/player/play?device_id=device".equals(transport.endpoint), "resume endpoint");
        web.next(null);
        check("POST".equals(transport.method) && "/v1/me/player/next".equals(transport.endpoint), "next endpoint");
        web.previous(null);
        check("/v1/me/player/previous".equals(transport.endpoint), "previous endpoint");
        web.repeat(2, null);
        check("/v1/me/player/repeat?state=context".equals(transport.endpoint), "repeat context endpoint");
        web.shuffle(true, null);
        check("/v1/me/player/shuffle?state=true".equals(transport.endpoint), "shuffle endpoint");
        web.volume(70, "device");
        check("/v1/me/player/volume?volume_percent=70&device_id=device".equals(transport.endpoint),
                "volume endpoint");
        calls = transport.calls;
        web.volume(101, null);
        check(transport.calls == calls, "volume bounds enforced");
        web.playerState();
        check("/v1/me/player".equals(transport.endpoint), "player state endpoint");

        System.out.println("Spotify Web API contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static final class RecordingTransport implements SpotifyApiClient.Transport {
        private String method;
        private String endpoint;
        private String body;
        private int calls;

        @Override
        public SpotifyApiClient.HttpResult request(String method, String url,
                                                   Map<String, String> headers,
                                                   String jsonBody) {
            this.method = method;
            this.endpoint = url.substring("https://api.spotify.com".length());
            this.body = jsonBody;
            calls++;
            check("Bearer api-token".equals(headers.get("Authorization")), "authorization passed to transport");
            return new SpotifyApiClient.HttpResult(200, "{}");
        }
    }
}
