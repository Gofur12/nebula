package dev.nebula.client.streamruntime;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Immutable request blacklist, independent of the legacy player and config. */
public final class StreamRequestBlacklist {
    private record Entry(String display, String search) {}
    private final List<Entry> entries;

    public StreamRequestBlacklist(List<String> keywords) {
        List<Entry> result = new ArrayList<>();
        if (keywords != null) for (String keyword : keywords) {
            String display = normalize(keyword);
            String search = display.toLowerCase(Locale.ROOT);
            if (!search.isEmpty() && result.stream().noneMatch(e -> e.search().equals(search)))
                result.add(new Entry(display, search));
        }
        entries = List.copyOf(result);
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ");
    }

    public List<String> keywords() {
        return entries.stream().map(Entry::display).toList();
    }

    public String match(String text) {
        String search = normalize(text).toLowerCase(Locale.ROOT);
        if (search.isEmpty()) return null;
        for (Entry entry : entries) if (search.contains(entry.search())) return entry.display();
        return null;
    }

    /** Check the query and resolved metadata without depending on a music provider. */
    public String matchTrack(String query, String title, String artist) {
        String match = match(query);
        if (match != null) return match;
        String t = normalize(title), a = normalize(artist);
        for (String value : new String[]{t, a, t + " " + a, a + " " + t, a + " - " + t}) {
            match = match(value);
            if (match != null) return match;
        }
        return null;
    }
}
