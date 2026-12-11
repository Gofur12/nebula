package dev.nebula.client.music.spotify;

import dev.nebula.client.music.model.CatalogItem;
import dev.nebula.client.music.model.CatalogSnapshot;

import java.util.List;

import java.util.Locale;
import java.util.Objects;

/**
 * Maps the portable Spotify response item into Nebula's provider-neutral
 * catalog boundary. This class performs no network, UI, or playback work.
 */
public final class SpotifyCatalogMapper {
    private static final String PLATFORM = "Spotify";

    private SpotifyCatalogMapper() {
    }

    /**
     * Converts one Spotify response item.
     *
     * <p>Spotify URIs are retained as provider identifiers, not mislabeled as
     * browser URLs. The current response model has no artwork or preview field,
     * so those values remain empty/false rather than being guessed.</p>
     *
     * @throws NullPointerException when item is null
     */
    public static CatalogItem from(SpotifyModels.Item item) {
        Objects.requireNonNull(item, "item");
        return new CatalogItem(
                PLATFORM,
                item.id,
                mapType(item.type),
                item.title,
                item.subtitle,
                item.durationMs,
                "",
                "",
                item.uri,
                false
        );
    }

    /**
     * Copies a provider result collection into an immutable Nebula catalog
     * snapshot while preserving provider order. The caller must supply a
     * stable collection snapshot; this method performs no threading or I/O.
     */
    public static List<CatalogItem> snapshot(Iterable<? extends SpotifyModels.Item> items) {
        return CatalogSnapshot.copyOf(items, SpotifyCatalogMapper::from);
    }

    static CatalogItem.Type mapType(String providerType) {
        if (providerType == null) {
            return CatalogItem.Type.OTHER;
        }
        return switch (providerType.trim().toLowerCase(Locale.ROOT)) {
            case "track" -> CatalogItem.Type.TRACK;
            case "album" -> CatalogItem.Type.ALBUM;
            case "playlist" -> CatalogItem.Type.PLAYLIST;
            default -> CatalogItem.Type.OTHER;
        };
    }
}
