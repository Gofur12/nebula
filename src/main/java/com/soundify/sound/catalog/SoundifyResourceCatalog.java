package com.soundify.sound.catalog;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads the original Soundify sounds.json catalog, including per-variant metadata.
 * Supply the resource stream from Minecraft's resource manager so resource packs can override it.
 */
public final class SoundifyResourceCatalog {
    public record Event(String id, String name, String category, String group, List<JsonElement> sounds) {
        public Event {
            sounds = sounds.stream().map(JsonElement::deepCopy).toList();
        }
        @Override public List<JsonElement> sounds() {
            return sounds.stream().map(JsonElement::deepCopy).toList();
        }
    }

    private final Map<String, Event> events;

    private SoundifyResourceCatalog(Map<String, Event> events) {
        this.events = Collections.unmodifiableMap(new LinkedHashMap<>(events));
    }

    public static SoundifyResourceCatalog read(InputStream stream) throws IOException {
        if (stream == null) throw new IOException("Missing Soundify sounds.json");
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) throw new IOException("Expected Soundify catalog object");
            Map<String, Event> result = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> item : root.getAsJsonObject().entrySet()) {
                if (!item.getValue().isJsonObject()) continue;
                JsonObject obj = item.getValue().getAsJsonObject();
                JsonElement sounds = obj.get("sounds");
                if (sounds == null || !sounds.isJsonArray()) continue;
                List<JsonElement> variants = new ArrayList<>();
                for (JsonElement sound : sounds.getAsJsonArray()) {
                    if (sound.isJsonObject() || (sound.isJsonPrimitive() && sound.getAsJsonPrimitive().isString()))
                        variants.add(sound);
                }
                String id = item.getKey();
                result.put(id, new Event(id, string(obj, "name", id), string(obj, "category", ""),
                        string(obj, "group", ""), variants));
            }
            return new SoundifyResourceCatalog(result);
        } catch (RuntimeException e) {
            throw new IOException("Invalid Soundify catalog", e);
        }
    }

    private static String string(JsonObject obj, String key, String fallback) {
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? value.getAsString() : fallback;
    }

    public Map<String, Event> events() { return events; }
    public Event get(String id) { return events.get(id); }
}
