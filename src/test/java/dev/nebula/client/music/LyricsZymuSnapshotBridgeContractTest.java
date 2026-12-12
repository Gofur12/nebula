package dev.nebula.client.music;

import dev.nebula.client.music.model.LyricsZymuSnapshotAdapter;
import dev.nebula.client.music.model.NowPlaying;

import java.util.List;

/** End-to-end contract for client-tick sampling and immutable snapshot publication. */
public final class LyricsZymuSnapshotBridgeContractTest {
    private LyricsZymuSnapshotBridgeContractTest() {}

    public static void main(String[] args) {
        MusicSnapshotStore store = new MusicSnapshotStore();
        FakeSource source = new FakeSource();
        LyricsZymuSnapshotBridge<Track, Line, Word> bridge =
                new LyricsZymuSnapshotBridge<>(source, new LyricsZymuSnapshotAdapter.Access<>() {
                    public String trackId(Track t) { return t.artist + "\u0000" + t.title; }
                    public String title(Track t) { return t.title; }
                    public String artist(Track t) { return t.artist; }
                    public long durationMs(Track t) { return t.duration; }
                    public long lineStartMs(Line l) { return l.start; }
                    public String lineText(Line l) { return l.text; }
                    public Iterable<? extends Word> words(Line l) { return l.words; }
                    public long wordStartMs(Word w) { return w.start; }
                    public String wordText(Word w) { return w.text; }
                }, store);

        check(bridge.refresh() == NowPlaying.EMPTY, "empty source publishes empty snapshot");
        source.track = new Track("Song", "Artist", 90_000L);
        source.lines = List.of(new Line(1_200L, "hello", List.of(new Word("hello", 1_200L))));
        source.position = 1_450L;
        source.playing = true;
        source.state = LyricsZymuSnapshotBridge.SourceLyricsState.FOUND;

        NowPlaying published = bridge.refresh();
        check(store.current() == published, "published snapshot is visible from store");
        check("Song".equals(published.title), "track metadata copied");
        check(published.progressMs == 1_450L, "adjusted source position copied");
        check(published.playing, "playing state copied");
        check(published.lines.size() == 1, "lyrics copied");
        check(published.lyricsState == NowPlaying.LyricsState.SYNCED, "source lyric state mapped");

        source.track = null;
        check(bridge.refresh() == NowPlaying.EMPTY, "track stop clears snapshot");
        check(store.current() == NowPlaying.EMPTY, "store cleared after track stop");

        source.track = new Track("Again", "Artist", 30_000L);
        bridge.refresh();
        bridge.close();
        check(store.current() == NowPlaying.EMPTY, "close clears published snapshot");
        check(bridge.refresh() == NowPlaying.EMPTY, "closed bridge cannot republish");
        System.out.println("Lyrics Zymu snapshot bridge contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static final class FakeSource implements LyricsZymuSnapshotBridge.Source<Track, Line, Word> {
        Track track;
        List<Line> lines = List.of();
        long position;
        boolean playing;
        LyricsZymuSnapshotBridge.SourceLyricsState state = LyricsZymuSnapshotBridge.SourceLyricsState.NONE;

        public Track track() { return track; }
        public Iterable<? extends Line> lyricLines() { return lines; }
        public long adjustedPositionMs() { return position; }
        public long sampledAtMs() { return 5_000L; }
        public boolean playing() { return playing; }
        public LyricsZymuSnapshotBridge.SourceLyricsState lyricsState() { return state; }
    }

    private record Track(String title, String artist, long duration) {}
    private record Line(long start, String text, List<Word> words) {}
    private record Word(String text, long start) {}
}
