package dev.nebula.client.music.spotify;

import java.util.List;

/** Fixture-based contract checks for Spotify Web API JSON decoding. */
public final class SpotifyResponseJsonDecoderContractTest {
    private SpotifyResponseJsonDecoderContractTest() {
    }

    public static void main(String[] args) {
        SpotifyResponseJsonDecoder decoder = new SpotifyResponseJsonDecoder();

        SpotifyModels.Account account = decoder.decodeAccount("""
                {"id":"user-1","display_name":"Nebula User","email":"n@example.test",
                 "country":"ID","product":"premium"}
                """);
        check("user-1".equals(account.id()), "account id");
        check("Nebula User".equals(account.displayName()), "display name");
        check("premium".equals(account.product()), "account product");

        List<SpotifyModels.Item> search = decoder.decodeSearch("""
                {"tracks":{"items":[{"type":"track","uri":"spotify:track:t1","id":"t1",
                  "name":"Song","artists":[{"name":"Artist A"},{"name":"Artist B"}],
                  "duration_ms":12345}]},"playlists":{"items":[{"uri":"spotify:playlist:p1",
                  "id":"p1","name":"Mix","owner":{"display_name":"Owner"},
                  "tracks":{"total":12}}]}}
                """);
        check(search.size() == 2, "search combines tracks and playlists");
        check("Artist A, Artist B".equals(search.get(0).subtitle()), "track artist mapping");
        check(search.get(0).durationMs == 12345L, "track duration mapping");
        check(search.get(1).isContext(), "playlist remains a context item");
        check("Playlist · Owner (12)".equals(search.get(1).subtitle()), "playlist subtitle mapping");

        List<SpotifyModels.Item> liked = decoder.decodeLikedTracks("""
                {"items":[{"added_at":"2026-01-01T00:00:00Z","track":{
                  "uri":"spotify:track:liked","id":"liked","name":"Liked",
                  "artists":[{"name":"Singer"}],"duration_ms":50}}]}
                """);
        check(liked.size() == 1 && "liked".equals(liked.get(0).id), "liked-track wrapper mapping");

        List<SpotifyModels.Item> playlists = decoder.decodePlaylists("""
                {"items":[{"uri":"spotify:playlist:own","id":"own","name":"My List"}]}
                """);
        check(playlists.size() == 1 && playlists.get(0).isContext(), "playlist collection mapping");

        List<SpotifyModels.Item> recent = decoder.decodeRecentlyPlayed("""
                {"items":[{"played_at":"2026-01-01T00:00:00Z","track":{
                  "uri":"spotify:track:recent","id":"recent","name":"Recent",
                  "artists":[{"name":"Recent Artist"}]}}]}
                """);
        check(recent.size() == 1 && "Recent".equals(recent.get(0).title()), "recent wrapper mapping");

        List<SpotifyModels.Device> devices = decoder.decodeDevices("""
                {"devices":[
                  {"id":"phone","name":"Phone","type":"Smartphone","is_active":true,"volume_percent":55},
                  {"id":"blocked","name":"Restricted","is_restricted":true},
                  {"id":"unknown","name":"Unknown","volume_percent":null}
                ]}
                """);
        check(devices.size() == 2, "restricted devices are excluded");
        check(devices.get(0).active && devices.get(0).volumePercent == 55, "device state mapping");
        check(devices.get(1).volumePercent == -1, "missing device volume default");

        SpotifyModels.PlayerState player = decoder.decodePlayerState("""
                {"is_playing":true,"progress_ms":7000,"shuffle_state":true,
                 "repeat_state":"context","device":{"id":"phone","name":"Phone","volume_percent":80},
                 "item":{"type":"track","uri":"spotify:track:now","id":"now","name":"Now",
                   "duration_ms":9000,"artists":[{"name":"Current Artist"}],
                   "album":{"name":"Album","images":[{"url":"https://img.test/cover.jpg"}]}}}
                """);
        check(player.playing() && player.progressMs() == 7000L, "player playback position");
        check(player.shuffle() && "context".equals(player.repeat()), "player shuffle/repeat");
        check("phone".equals(player.deviceId()) && player.volumePercent() == 80, "player device mapping");
        check("Current Artist".equals(player.item().subtitle()), "player artist mapping");
        check("Album".equals(player.album()) && player.coverUrl().endsWith("cover.jpg"), "album artwork mapping");

        SpotifyModels.PlayerState empty = decoder.decodePlayerState("");
        check(empty.item() == null && !empty.playing(), "empty player response");
        check(decoder.decodeDevices("{\"devices\":[]}").isEmpty(), "empty device list");
        check(decoder.decodeSearch("{\"tracks\":{},\"playlists\":{}}").isEmpty(), "missing arrays tolerated");
        expectInvalid(() -> decoder.decodeAccount("[]"));
        expectInvalid(() -> decoder.decodeAccount("{bad json"));

        System.out.println("Spotify response decoder contract checks passed.");
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
            throw new AssertionError("invalid JSON should be rejected");
        } catch (IllegalArgumentException expected) {
            // Expected: malformed/non-object response is rejected.
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
