package dev.nebula.client.music.spotify;

import dev.nebula.client.music.net.HttpTransport;
import java.util.Map;

/** Android-compatible HTTP adapter for authenticated Spotify Web API calls. */
public final class SpotifyApiHttpTransport implements SpotifyApiClient.Transport {
    @Override
    public SpotifyApiClient.HttpResult request(String method, String url,
                                                Map<String, String> headers,
                                                String jsonBody) throws Exception {
        HttpTransport.Response response = HttpTransport.send(method, url, headers, jsonBody);
        return new SpotifyApiClient.HttpResult(response.code(), response.body());
    }
}
