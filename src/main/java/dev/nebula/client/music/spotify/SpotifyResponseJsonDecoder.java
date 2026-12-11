package dev.nebula.client.music.spotify;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

/**
 * Decodes Spotify Web API payloads into portable Nebula provider models.
 * Missing optional fields are normalized; malformed root payloads fail closed.
 */
public final class SpotifyResponseJsonDecoder {
    public SpotifyModels.Account decodeAccount(String body) {
        JsonObject root = parseObject(body);
        return new SpotifyModels.Account(
                string(root, "id"),
                string(root, "display_name"),
                string(root, "email"),
                string(root, "country"),
                string(root, "product"));
    }

    /** Search response: tracks.items followed by playlists.items, matching the source provider. */
    public List<SpotifyModels.Item> decodeSearch(String body) {
        JsonObject root = parseObject(body);
        List<SpotifyModels.Item> result = new ArrayList<>();
        JsonObject tracks = object(root, "tracks");
        addItems(result, array(tracks, "items"), "track");
        JsonObject playlists = object(root, "playlists");
        addItems(result, array(playlists, "items"), "playlist");
        return List.copyOf(result);
    }

    /** Saved-tracks response wraps each track in an item object. */
    public List<SpotifyModels.Item> decodeLikedTracks(String body) {
        JsonObject root = parseObject(body);
        List<SpotifyModels.Item> result = new ArrayList<>();
        for (JsonElement entry : array(root, "items")) {
            JsonObject wrapper = asObject(entry);
            addItem(result, object(wrapper, "track"), "track");
        }
        return List.copyOf(result);
    }

    public List<SpotifyModels.Item> decodePlaylists(String body) {
        JsonObject root = parseObject(body);
        List<SpotifyModels.Item> result = new ArrayList<>();
        addItems(result, array(root, "items"), "playlist");
        return List.copyOf(result);
    }

    /** Recently-played response wraps each track in an item object. */
    public List<SpotifyModels.Item> decodeRecentlyPlayed(String body) {
        JsonObject root = parseObject(body);
        List<SpotifyModels.Item> result = new ArrayList<>();
        for (JsonElement entry : array(root, "items")) {
            JsonObject wrapper = asObject(entry);
            addItem(result, object(wrapper, "track"), "track");
        }
        return List.copyOf(result);
    }

    public List<SpotifyModels.Device> decodeDevices(String body) {
        JsonObject root = parseObject(body);
        List<SpotifyModels.Device> result = new ArrayList<>();
        for (JsonElement entry : array(root, "devices")) {
            JsonObject device = asObject(entry);
            if (device == null || bool(device, "is_restricted", false)) {
                continue;
            }
            result.add(new SpotifyModels.Device(
                    string(device, "id"),
                    string(device, "name"),
                    string(device, "type"),
                    bool(device, "is_active", false),
                    integer(device, "volume_percent", -1)));
        }
        return List.copyOf(result);
    }

    /** Empty 204/no-content responses represent an idle player. */
    public SpotifyModels.PlayerState decodePlayerState(String body) {
        if (body == null || body.isBlank()) {
            return SpotifyModels.PlayerState.empty();
        }
        JsonObject root = parseObject(body);
        JsonObject device = object(root, "device");
        JsonObject rawItem = object(root, "item");
        SpotifyModels.Item item = parseItem(rawItem,
                "episode".equals(string(rawItem, "type")) ? "episode" : "track");
        String artist = "";
        String album = "";
        String cover = "";
        if (rawItem != null) {
            JsonArray artists = array(rawItem, "artists");
            if (artists.size() > 0) {
                artist = string(asObject(artists.get(0)), "name");
            } else {
                artist = string(object(rawItem, "show"), "name");
            }
            JsonObject albumObject = object(rawItem, "album");
            album = string(albumObject, "name");
            JsonArray images = array(albumObject, "images");
            if (images.size() > 0) {
                cover = string(asObject(images.get(0)), "url");
            }
        }
        if (item != null && !artist.isEmpty()) {
            item = new SpotifyModels.Item(item.type, item.uri, item.id,
                    item.title, artist, item.durationMs);
        }
        return new SpotifyModels.PlayerState(
                bool(root, "is_playing", false),
                number(root, "progress_ms", 0L),
                item == null ? 0L : item.durationMs,
                bool(root, "shuffle_state", false),
                string(root, "repeat_state"),
                string(device, "id"),
                string(device, "name"),
                integer(device, "volume_percent", -1),
                item,
                album,
                cover);
    }

    private static void addItems(List<SpotifyModels.Item> output, JsonArray entries, String type) {
        for (JsonElement entry : entries) {
            addItem(output, asObject(entry), type);
        }
    }

    private static void addItem(List<SpotifyModels.Item> output, JsonObject raw, String type) {
        SpotifyModels.Item item = parseItem(raw, type);
        if (item != null) {
            output.add(item);
        }
    }

    private static SpotifyModels.Item parseItem(JsonObject raw, String type) {
        if (raw == null) {
            return null;
        }
        String uri = string(raw, "uri");
        String id = string(raw, "id");
        String title = string(raw, "name");
        if (uri.isBlank() || title.isBlank()) {
            return null;
        }
        String subtitle;
        if ("playlist".equals(type)) {
            String owner = string(object(raw, "owner"), "display_name");
            int total = integer(object(raw, "tracks"), "total", 0);
            subtitle = "Playlist" + (owner.isBlank() ? "" : " · " + owner)
                    + (total > 0 ? " (" + total + ")" : "");
        } else if ("episode".equals(type)) {
            subtitle = string(object(raw, "show"), "name");
        } else {
            StringBuilder artists = new StringBuilder();
            for (JsonElement artistEntry : array(raw, "artists")) {
                String name = string(asObject(artistEntry), "name");
                if (!name.isBlank()) {
                    if (!artists.isEmpty()) {
                        artists.append(", ");
                    }
                    artists.append(name);
                }
            }
            subtitle = artists.toString();
        }
        return new SpotifyModels.Item(type, uri, id, title, subtitle,
                number(raw, "duration_ms", 0L));
    }

    private static JsonObject parseObject(String body) {
        try {
            JsonElement parsed = JsonParser.parseString(body == null ? "" : body);
            if (!parsed.isJsonObject()) {
                throw new IllegalArgumentException("Spotify response must be a JSON object");
            }
            return parsed.getAsJsonObject();
        } catch (RuntimeException exception) {
            if (exception instanceof IllegalArgumentException
                    && "Spotify response must be a JSON object".equals(exception.getMessage())) {
                throw exception;
            }
            throw new IllegalArgumentException("Invalid Spotify JSON response", exception);
        }
    }

    private static JsonObject object(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()
                || !parent.get(key).isJsonObject()) {
            return null;
        }
        return parent.getAsJsonObject(key);
    }

    private static JsonObject asObject(JsonElement value) {
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
    }

    private static JsonArray array(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()
                || !parent.get(key).isJsonArray()) {
            return new JsonArray();
        }
        return parent.getAsJsonArray(key);
    }

    private static String string(JsonObject parent, String key) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) {
            return "";
        }
        try {
            return parent.get(key).getAsString();
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    private static boolean bool(JsonObject parent, String key, boolean fallback) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) {
            return fallback;
        }
        try {
            return parent.get(key).getAsBoolean();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static int integer(JsonObject parent, String key, int fallback) {
        long value = number(parent, key, fallback);
        return value < Integer.MIN_VALUE || value > Integer.MAX_VALUE ? fallback : (int) value;
    }

    private static long number(JsonObject parent, String key, long fallback) {
        if (parent == null || !parent.has(key) || parent.get(key).isJsonNull()) {
            return fallback;
        }
        try {
            return parent.get(key).getAsLong();
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
