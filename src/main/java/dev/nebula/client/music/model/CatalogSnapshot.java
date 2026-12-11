package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Creates an immutable Nebula-owned catalog snapshot from a provider-owned
 * collection.
 *
 * <p>Call this only after the provider callback has been dispatched to the
 * client thread. The returned list and its {@link CatalogItem} values do not
 * retain the source collection or source item objects.</p>
 */
public final class CatalogSnapshot {
    private CatalogSnapshot() {
    }

    /**
     * Copies source entries in iteration order through a metadata-only mapper.
     *
     * @param source provider-owned entries, read only at the caller's chosen
     *               synchronization boundary
     * @param mapper converts one source entry to an immutable catalog item
     * @param <S> provider source-entry type
     * @return an unmodifiable snapshot preserving source iteration order
     * @throws NullPointerException if the source, mapper, or any mapped item is null
     */
    public static <S> List<CatalogItem> copyOf(
            Iterable<? extends S> source,
            Function<? super S, ? extends CatalogItem> mapper
    ) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(mapper, "mapper");

        List<CatalogItem> snapshot = new ArrayList<>();
        for (S entry : source) {
            CatalogItem item = Objects.requireNonNull(
                    mapper.apply(entry), "mapper returned null catalog item");
            snapshot.add(item);
        }
        return List.copyOf(snapshot);
    }
}
