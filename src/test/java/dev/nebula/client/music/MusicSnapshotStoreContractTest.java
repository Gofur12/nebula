package dev.nebula.client.music;

import dev.nebula.client.music.model.NowPlaying;

import java.util.List;

/** Contract checks for atomic music snapshot publication. */
public final class MusicSnapshotStoreContractTest {
    private MusicSnapshotStoreContractTest() {
    }

    public static void main(String[] args) {
        MusicSnapshotStore store = new MusicSnapshotStore();
        check(store.current() == NowPlaying.EMPTY, "store starts empty");

        NowPlaying snapshot = new NowPlaying(
                "track-1", "Example Song", "Example Artist",
                180_000L, true, 12_000L, System.currentTimeMillis(),
                List.of(new NowPlaying.Line(0L, "Hello", new String[]{"Hel", "lo"},
                        new long[]{0L, 400L})),
                NowPlaying.LyricsState.SYNCED
        );
        store.publish(snapshot);
        check(store.current() == snapshot, "published immutable snapshot is visible");
        check("Example Song".equals(store.current().title), "track metadata is retained");
        check(store.current().lines.size() == 1, "timed lyric lines are retained");

        try {
            store.publish(null);
            throw new AssertionError("null snapshots must be rejected");
        } catch (NullPointerException expected) {
            check("snapshot".equals(expected.getMessage()), "null rejection is explicit");
        }
        check(store.current() == snapshot, "invalid publication does not erase last state");

        NowPlaying enriched = new NowPlaying(
                "track-2", "Nebula Song", "Nebula Artist", "Nebula Album", "YT Music",
                210_000L, true, 42_000L, System.currentTimeMillis(),
                List.of(), NowPlaying.LyricsState.LOADING
        );
        check("Nebula Album".equals(enriched.album), "album metadata is retained");
        check("YT Music".equals(enriched.sourceApp), "source application metadata is retained");
        NowPlaying enrichedWithLyrics = enriched.withLyrics(
                List.of(new NowPlaying.Line(1_000L, "Synced lyric", new String[0])),
                NowPlaying.LyricsState.SYNCED
        );
        check("Nebula Album".equals(enrichedWithLyrics.album), "lyrics updates preserve album metadata");
        check("YT Music".equals(enrichedWithLyrics.sourceApp), "lyrics updates preserve source metadata");

        store.clear();
        check(store.current() == NowPlaying.EMPTY, "clear resets to empty snapshot");
        System.out.println("Music snapshot store contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
