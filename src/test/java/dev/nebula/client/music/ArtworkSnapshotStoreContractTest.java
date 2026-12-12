package dev.nebula.client.music;

import java.util.Arrays;

/** Contract checks for safe, sequence-aware cover-art publication. */
public final class ArtworkSnapshotStoreContractTest {
    private ArtworkSnapshotStoreContractTest() {
    }

    public static void main(String[] args) {
        ArtworkSnapshotStore store = new ArtworkSnapshotStore();
        check(!store.current().isPresent(), "artwork starts empty");

        byte[] source = new byte[]{1, 2, 3, 4};
        store.publish(7L, source);
        source[0] = 99;
        check(store.current().bytes()[0] == 1, "publication copies source-owned bytes");

        byte[] exposed = store.current().bytes();
        exposed[1] = 99;
        check(store.current().bytes()[1] == 2, "snapshot accessor returns defensive copy");

        byte[] original = store.current().bytes();
        store.publish(7L, new byte[]{8, 8});
        check(Arrays.equals(original, store.current().bytes()),
                "same sequence does not replace unchanged artwork");

        store.publish(8L, new byte[]{5, 6});
        check(store.current().sequence() == 8L, "new sequence replaces artwork");
        check(store.current().bytes()[0] == 5, "new artwork bytes are retained");

        store.publish(-1L, new byte[]{1});
        check(!store.current().isPresent(), "invalid sequence clears artwork");
        store.publish(9L, new byte[]{});
        check(!store.current().isPresent(), "empty artwork clears snapshot");

        store.publish(10L, new byte[]{7});
        store.clear();
        check(!store.current().isPresent(), "clear resets artwork");
        System.out.println("Artwork snapshot store contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
