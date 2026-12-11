package dev.nebula.client.music.spotify;

/**
 * Portable Spotify response models copied from the Lyrics-nebula provider contract.
 *
 * <p>These models intentionally contain no HTTP, JSON, Minecraft, Fabric, UI,
 * or playback dependencies. The provider adapter can map API responses into
 * them without coupling the UI to Spotify's transport implementation.</p>
 */
public final class SpotifyModels {
    private SpotifyModels() {
    }

    /** A Spotify Connect playback device. */
    public static final class Device {
        public final String id;
        public final String name;
        public final String type;
        public final boolean active;
        public final int volumePercent;

        public Device(String id, String name, String type, boolean active, int volumePercent) {
            this.id = id == null ? "" : id;
            this.name = name == null ? "Unknown" : name;
            this.type = type == null ? "" : type;
            this.active = active;
            this.volumePercent = volumePercent;
        }
    }

    /** A Spotify result item. */
    public static final class Item {
        public final String type;
        public final String uri;
        public final String id;
        public final String title;
        public final String subtitle;
        public final long durationMs;

        public Item(String type, String uri, String id, String title, String subtitle, long durationMs) {
            this.type = type == null ? "track" : type;
            this.uri = uri == null ? "" : uri;
            this.id = id == null ? "" : id;
            this.title = title == null ? "" : title;
            this.subtitle = subtitle == null ? "" : subtitle;
            this.durationMs = Math.max(0L, durationMs);
        }

        /** Context items (albums/playlists) are played as a collection, not queued as a track. */
        public boolean isContext() {
            return "playlist".equals(type) || "album".equals(type);
        }
    }

    /** Basic account information returned by GET /v1/me. */
    public record Account(String id, String displayName, String email, String country, String product) {
        public Account {
            id = safe(id);
            displayName = safe(displayName);
            email = safe(email);
            country = safe(country);
            product = safe(product);
        }
    }

    /** Current Spotify player snapshot; null track means nothing is currently available. */
    public record PlayerState(
            boolean playing,
            long progressMs,
            long durationMs,
            boolean shuffle,
            String repeat,
            String deviceId,
            String deviceName,
            int volumePercent,
            Item item,
            String album,
            String coverUrl
    ) {
        public PlayerState {
            progressMs = Math.max(0L, progressMs);
            durationMs = Math.max(0L, durationMs);
            repeat = safe(repeat);
            deviceId = safe(deviceId);
            deviceName = safe(deviceName);
            album = safe(album);
            coverUrl = safe(coverUrl);
        }

        public static PlayerState empty() {
            return new PlayerState(false, 0L, 0L, false, "off",
                    "", "", -1, null, "", "");
        }
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
