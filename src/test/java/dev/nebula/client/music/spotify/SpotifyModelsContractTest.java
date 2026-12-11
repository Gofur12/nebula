package dev.nebula.client.music.spotify;

/** Dependency-free contract checks for the portable Spotify response models. */
public final class SpotifyModelsContractTest {
    private SpotifyModelsContractTest() {
    }

    public static void main(String[] args) {
        SpotifyModels.Device device = new SpotifyModels.Device(null, null, null, true, -1);
        check("".equals(device.id), "device id null normalization");
        check("Unknown".equals(device.name), "device name null normalization");
        check("".equals(device.type), "device type null normalization");
        check(device.active, "device active flag");
        check(device.volumePercent == -1, "device volume passthrough");

        SpotifyModels.Item defaults = new SpotifyModels.Item(null, null, null, null, null, -10L);
        check("track".equals(defaults.type), "default item type");
        check("".equals(defaults.uri), "item URI null normalization");
        check("".equals(defaults.id), "item ID null normalization");
        check("".equals(defaults.title), "item title null normalization");
        check("".equals(defaults.subtitle), "item subtitle null normalization");
        check(defaults.durationMs == 0L, "negative duration clamp");
        check(!defaults.isContext(), "track is not a context");

        SpotifyModels.Item playlist = new SpotifyModels.Item("playlist", "spotify:playlist:x", "x",
                "Playlist", "Owner", 123L);
        check(playlist.isContext(), "playlist context discriminator");
        check(playlist.durationMs == 123L, "positive duration retained");

        SpotifyModels.Item album = new SpotifyModels.Item("album", "spotify:album:y", "y",
                "Album", "Artist", 0L);
        check(album.isContext(), "album context discriminator");

        System.out.println("SpotifyModels contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
