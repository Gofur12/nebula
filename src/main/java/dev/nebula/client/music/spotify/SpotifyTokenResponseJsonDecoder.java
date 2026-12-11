package dev.nebula.client.music.spotify;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Gson adapter for Spotify's OAuth token response JSON. */
public final class SpotifyTokenResponseJsonDecoder implements SpotifyTokenService.TokenResponseDecoder {
    @Override
    public SpotifyTokenService.TokenResponse decode(String responseBody) {
        JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
        String accessToken = json.has("access_token") && !json.get("access_token").isJsonNull()
                ? json.get("access_token").getAsString()
                : null;
        boolean refreshPresent = json.has("refresh_token");
        String refreshToken = refreshPresent && !json.get("refresh_token").isJsonNull()
                ? json.get("refresh_token").getAsString()
                : null;
        long expiresIn = json.has("expires_in") && !json.get("expires_in").isJsonNull()
                ? json.get("expires_in").getAsLong()
                : 3600L;
        return new SpotifyTokenService.TokenResponse(
                accessToken, refreshToken, refreshPresent, expiresIn);
    }
}
