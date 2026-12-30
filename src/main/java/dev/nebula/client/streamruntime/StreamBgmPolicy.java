package dev.nebula.client.streamruntime;

import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Selects a playable fallback without depending on a particular music provider. */
public final class StreamBgmPolicy {
    private StreamBgmPolicy() {}

    public static <T> T select(List<T> playlists, String preferredId, T selected,
                               Function<T, String> id, Predicate<T> playable) {
        if (playlists == null || playlists.isEmpty()) return null;
        if (preferredId != null && !preferredId.isBlank()) {
            String wanted = preferredId.trim();
            for (T item : playlists) {
                if (item != null && wanted.equals(id.apply(item)) && playable.test(item)) return item;
            }
        }
        if (selected != null && playable.test(selected)) return selected;
        for (T item : playlists) {
            if (item != null && playable.test(item)) return item;
        }
        return null;
    }

    public static int nextIndex(int cursor, int size) {
        return size <= 0 ? -1 : Math.floorMod(cursor, size);
    }
}
