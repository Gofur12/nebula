package dev.nebula.client.music.spotify;

import dev.nebula.client.music.net.HttpTransport;
import java.util.Map;

/** Production form-encoded transport adapter for Spotify OAuth token requests. */
public final class SpotifyHttpTokenTransport implements SpotifyTokenService.Transport {
    @Override
    public SpotifyTokenService.HttpResult postForm(String url, Map<String, String> form) throws Exception {
        HttpTransport.Response response = HttpTransport.send(
                "POST",
                url,
                Map.of("Content-Type", "application/x-www-form-urlencoded"),
                HttpTransport.query(form));
        return new SpotifyTokenService.HttpResult(response.code(), response.body());
    }
}
