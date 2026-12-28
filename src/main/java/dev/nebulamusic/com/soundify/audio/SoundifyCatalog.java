package dev.nebulamusicmusic.com.soundify.audio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** Read-only index of the bundled original Soundify definitions. */
public final class SoundifyCatalog {
    public record Entry(String id, String name, String category, String group) {}
    private SoundifyCatalog() {}

    public static List<Entry> load() {
        try (InputStream in = SoundifyCatalog.class.getResourceAsStream(
                "/assets/soundify-reborn/sounds.json")) {
            if (in == null) return List.of();
            JsonObject root = JsonParser.parseReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            List<Entry> entries = new ArrayList<>();
            for (var item : root.entrySet()) {
                if (!item.getValue().isJsonObject()) continue;
                JsonObject obj = item.getValue().getAsJsonObject();
                entries.add(new Entry(item.getKey(), string(obj, "name", item.getKey()),
                        string(obj, "category", "other"), string(obj, "group", "other")));
            }
            entries.sort((a, b) -> a.id().compareTo(b.id()));
            return Collections.unmodifiableList(entries);
        } catch (RuntimeException | java.io.IOException e) {
            return List.of();
        }
    }

    private static String string(JsonObject obj, String key, String fallback) {
        JsonElement value = obj.get(key);
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                ? value.getAsString() : fallback;
    }

    public static List<Entry> search(List<Entry> entries, String category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Entry> result = new ArrayList<>();
        for (Entry entry : entries) {
            if (category != null && !category.isBlank()
                    && !category.equalsIgnoreCase(entry.category())) continue;
            if (q.isEmpty() || (entry.id() + " " + entry.name() + " " + entry.group())
                    .toLowerCase(Locale.ROOT).contains(q)) result.add(entry);
        }
        return Collections.unmodifiableList(result);
    }
}
