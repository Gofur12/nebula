package dev.nebula.client.music;

import dev.nebula.client.music.model.CatalogItem;

import java.util.ArrayList;
import java.util.List;

public final class CatalogSnapshotStoreContractTest {
    public static void main(String[] args) {
        CatalogSnapshotStore store = new CatalogSnapshotStore();
        require(store.current().items().isEmpty(), "initial catalog must be empty");
        store.begin("  suzume  ");
        require(store.current().loading(), "begin marks search loading");
        require("suzume".equals(store.current().query()), "query is normalized by the backend caller");
        List<CatalogItem> mutable = new ArrayList<>();
        mutable.add(item("one"));
        store.publish("suzume", mutable, true, "2 results");
        mutable.clear();
        require(store.current().items().size() == 1, "published result list is defensive");
        require(store.current().hasMore(), "continuation state is retained");
        store.fail("broken", "network error");
        require(store.current().items().isEmpty() && !store.current().loading(),
                "failure clears stale results and loading state");
        store.clear();
        require(store.current().query().isEmpty() && store.current().items().isEmpty(),
                "clear returns to empty state");
    }

    private static CatalogItem item(String id) {
        return new CatalogItem("YT Music", id, CatalogItem.Type.TRACK, "Title", "Artist",
                1000L, "", "", id, false);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
