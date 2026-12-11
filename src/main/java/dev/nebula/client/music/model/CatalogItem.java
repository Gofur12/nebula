package dev.nebula.client.music.model;

import java.util.Locale;

/**
 * Immutable, UI-safe view of a provider catalog entry.
 *
 * <p>This is deliberately distinct from {@link Track}, which represents the
 * currently playing clock snapshot. It carries provider identity and display
 * metadata only; resolved stream URLs and local filesystem paths belong to
 * the playback implementation and are never part of this model.</p>
 */
public record CatalogItem(
        String platform,
        String id,
        Type type,
        String title,
        String subtitle,
        long durationMs,
        String artworkUri,
        String externalUri,
        String providerUri,
        boolean preview
) {
    public CatalogItem {
        platform = safe(platform);
        id = safe(id);
        // Fail closed: an absent/unrecognized provider type is not playable.
        type = type == null ? Type.OTHER : type;
        title = safe(title);
        subtitle = safe(subtitle);
        durationMs = Math.max(0L, durationMs);
        artworkUri = safe(artworkUri);
        externalUri = safe(externalUri);
        providerUri = safe(providerUri);
    }

    /** Stable identity within a provider; title text is not used as an ID. */
    public String key() {
        String identity = this.id.isEmpty()
                ? this.title + "\u0000" + this.subtitle
                : this.id;
        // Provider IDs (notably Spotify's base-62 IDs) are case-sensitive.
        // Normalize only the human-readable provider/type namespace.
        return (this.platform.toLowerCase(Locale.ROOT) + "\u0000"
                + this.type.name().toLowerCase(Locale.ROOT) + "\u0000" + identity);
    }

    /** Only explicitly identified tracks can be sent to single-track playback. */
    public boolean isPlayableTrack() {
        return this.type == Type.TRACK;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public enum Type {
        TRACK,
        ALBUM,
        PLAYLIST,
        OTHER
    }
}
