package dev.nebula.client.music.art;

import net.minecraft.resources.Identifier;

/**
 * Stable, row-independent artwork handle for Music Hub search, queue, and playlist views.
 *
 * The item key identifies the media item; the texture identifier is derived from its image URL.
 * UI rows must retain this value with the corresponding item instead of assigning textures by
 * list index, so asynchronous completion and list reordering cannot swap cover art.
 */
public record MusicArtworkRef(
        String itemKey,
        String imageUrl,
        Identifier textureId,
        boolean loaded
) {
    public MusicArtworkRef {
        itemKey = itemKey == null ? "" : itemKey;
        imageUrl = imageUrl == null ? "" : imageUrl;
    }

    /** True while the UI should draw its normal music-art placeholder. */
    public boolean showPlaceholder() {
        return imageUrl.isBlank() || !loaded;
    }

    /** Stable identity for provider rows, independent of their current list position. */
    public static String key(String provider, String mediaId, String fallback) {
        String source = provider == null ? "unknown" : provider.trim().toLowerCase(java.util.Locale.ROOT);
        String id = mediaId == null ? "" : mediaId.trim();
        if (id.isEmpty()) id = fallback == null ? "" : fallback.trim();
        return source + ":" + id;
    }

    /** Creates an empty placeholder handle for rows without artwork. */
    public static MusicArtworkRef empty(String itemKey) {
        return new MusicArtworkRef(itemKey, "", MusicTextureCache.identifier(""), false);
    }
}
