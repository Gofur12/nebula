package dev.nebula.client.music.model;

import java.util.ArrayList;
import java.util.List;

/** Dependency-free checks for copying provider-owned lists into UI-safe snapshots. */
public final class CatalogSnapshotContractTest {
    private CatalogSnapshotContractTest() {
    }

    public static void main(String[] args) {
        copiesInProviderOrderWithoutRetainingSourceCollection();
        returnsAnUnmodifiableSnapshot();
        rejectsMissingInputsAndMappedValues();
        System.out.println("Catalog snapshot contract checks passed.");
    }

    private static void copiesInProviderOrderWithoutRetainingSourceCollection() {
        List<SourceEntry> providerList = new ArrayList<>(List.of(
                new SourceEntry("id-1", "First"),
                new SourceEntry("id-2", "Second")));

        List<CatalogItem> snapshot = CatalogSnapshot.copyOf(providerList,
                entry -> new CatalogItem("YT Music", entry.id(),
                        CatalogItem.Type.TRACK, entry.title(), "", 0L,
                        "", "", entry.id(), false));

        providerList.clear();
        providerList.add(new SourceEntry("id-3", "Third"));

        check(snapshot.size() == 2, "snapshot size is independent from later source mutations");
        check("First".equals(snapshot.get(0).title()), "source iteration order is preserved");
        check("Second".equals(snapshot.get(1).title()), "all source entries are copied");
        check("id-2".equals(snapshot.get(1).id()), "provider identity is copied");
    }

    private static void returnsAnUnmodifiableSnapshot() {
        List<CatalogItem> snapshot = CatalogSnapshot.copyOf(
                List.of(new SourceEntry("id", "Song")),
                entry -> new CatalogItem("Spotify", entry.id(),
                        CatalogItem.Type.TRACK, entry.title(), "", 1L,
                        "", "", "spotify:track:" + entry.id(), false));

        try {
            snapshot.add(new CatalogItem("Spotify", "other", CatalogItem.Type.TRACK,
                    "Other", "", 1L, "", "", "", false));
            throw new AssertionError("snapshot list must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // Expected: consumers cannot mutate a published catalog snapshot.
        }
    }

    private static void rejectsMissingInputsAndMappedValues() {
        expectNullPointer(() -> CatalogSnapshot.copyOf(null, entry -> null),
                "null source is rejected");
        expectNullPointer(() -> CatalogSnapshot.copyOf(List.of(), null),
                "null mapper is rejected");
        expectNullPointer(() -> CatalogSnapshot.copyOf(List.of("bad"), entry -> null),
                "null mapped item is rejected");
    }

    private static void expectNullPointer(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (NullPointerException expected) {
            // Expected fail-fast contract.
        }
    }

    private record SourceEntry(String id, String title) {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
