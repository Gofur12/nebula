package dev.nebula.client.music;

import Dev.lyricszymu.lyrics.Lyrics;
import Dev.lyricszymu.lyrics.LyricsFetcher;
import Dev.lyricszymu.media.NativeAudioPlayer;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.music.model.NowPlaying;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Runtime adapter for the already-migrated LyricsZymu NativeAudioPlayer.
 *
 * <p>This adapter never creates an audio engine. All playback commands and
 * snapshots are delegated to NativeAudioPlayer.get(), preserving one player
 * for YouTube Music, local files, queue, and playlists.</p>
 */
public final class LyricsZymuNativePlayerBackend implements MusicSubsystem.Backend {
    private final NativeAudioPlayer player = NativeAudioPlayer.get();
    private volatile boolean initialized;
    private String currentTrackKey = "";
    private Lyrics currentLyrics;
    private List<NowPlaying.Line> currentLines = List.of();
    private CompletableFuture<Lyrics> lyricsRequest;
    private boolean lyricsResolved;
    private int lyricsAttempts;
    private long nextLyricsRetryAtMs;
    private long artworkSequence = Long.MIN_VALUE;

    @Override
    public synchronized void initialize() {
        initialized = true;
    }

    /** Called once per client tick; network lyric lookup always runs off-thread. */
    public void tick() {
        if (!initialized) {
            return;
        }

        NativeAudioPlayer.NativeTrack track = player.activeTrack();
        if (track == null || !player.isActive()) {
            currentTrackKey = "";
            currentLyrics = null;
            currentLines = List.of();
            lyricsRequest = null;
            lyricsResolved = false;
            lyricsAttempts = 0;
            nextLyricsRetryAtMs = 0L;
            NebulaClient.publishMusicSnapshot(NowPlaying.EMPTY);
            publishArtwork(-1L, new byte[0]);
            return;
        }

        String key = track.key() + "|" + track.id;
        if (!key.equals(currentTrackKey)) {
            currentTrackKey = key;
            currentLyrics = LyricsFetcher.getPairedLyrics(
                    track.id, track.artist, track.title, track.durationMs);
            currentLines = copyLines(currentLyrics);
            lyricsRequest = null;
            lyricsResolved = currentLyrics != null;
            lyricsAttempts = 0;
            nextLyricsRetryAtMs = 0L;
        }

        long nowMs = System.currentTimeMillis();
        if (currentLyrics == null && !lyricsResolved && lyricsRequest == null
                && nowMs >= nextLyricsRetryAtMs) {
            String id = track.id;
            String artist = track.artist;
            String title = track.title;
            String album = track.album;
            long duration = track.durationMs;
            lyricsAttempts++;
            lyricsRequest = CompletableFuture.supplyAsync(
                    () -> LyricsFetcher.fetchUnified(id, artist, title, album, duration));
        }
        if (currentLyrics == null && lyricsRequest != null && lyricsRequest.isDone()) {
            try {
                currentLyrics = lyricsRequest.getNow(null);
            } catch (RuntimeException failure) {
                NebulaClient.LOGGER.debug("LyricsZymu native lyric lookup failed", failure);
            }
            lyricsRequest = null;
            currentLines = copyLines(currentLyrics);
            lyricsResolved = currentLyrics != null;
            if (!lyricsResolved) {
                // A transient provider/network miss must not permanently disable lyrics for this track.
                long retryDelay = Math.min(60_000L, 5_000L << Math.min(4, Math.max(0, lyricsAttempts - 1)));
                nextLyricsRetryAtMs = System.currentTimeMillis() + retryDelay;
            }
        }

        List<NowPlaying.Line> lines = currentLines;
        NowPlaying.LyricsState lyricsState = currentLyrics != null && currentLyrics.synced
                ? NowPlaying.LyricsState.SYNCED
                : lyricsRequest != null || (currentLyrics == null && !lyricsResolved && lyricsAttempts > 0)
                    ? NowPlaying.LyricsState.LOADING
                : currentLyrics == null ? NowPlaying.LyricsState.NOT_FOUND
                : NowPlaying.LyricsState.NONE;

        long duration = track.durationMs > 0L ? track.durationMs : player.estimatedTotalMs();
        NebulaClient.publishMusicSnapshot(new NowPlaying(
                track.id.isBlank() ? key : track.id,
                track.title,
                track.artist,
                track.album,
                track.platform,
                Math.max(0L, duration),
                player.isPlaying(),
                player.currentPositionMs(),
                System.currentTimeMillis(),
                lines,
                lyricsState));
        publishArtwork(track.key().hashCode(), player.coverBytes());
    }

    @Override
    public synchronized void shutdown() {
        if (!initialized) {
            return;
        }
        initialized = false;
        player.stop();
        currentTrackKey = "";
        currentLyrics = null;
        currentLines = List.of();
        lyricsRequest = null;
        lyricsResolved = false;
        lyricsAttempts = 0;
        nextLyricsRetryAtMs = 0L;
        artworkSequence = Long.MIN_VALUE;
        NebulaClient.publishMusicSnapshot(NowPlaying.EMPTY);
        NebulaClient.publishMusicArtwork(-1L, new byte[0]);
    }

    public boolean playPause() {
        if (!initialized) return false;
        player.playPause();
        return true;
    }

    public boolean next() {
        if (!initialized) return false;
        player.next();
        return true;
    }

    public boolean previous() {
        if (!initialized) return false;
        player.previous();
        return true;
    }

    public boolean seek(long positionMs) {
        if (!initialized || !player.isActive()) return false;
        player.seek(Math.max(0L, positionMs));
        return true;
    }

    private void publishArtwork(long sequence, byte[] source) {
        byte[] bytes = source == null ? new byte[0] : source;
        long nextSequence = sequence * 31L + Arrays.hashCode(bytes);
        if (nextSequence == artworkSequence) {
            return;
        }
        NebulaClient.publishMusicArtwork(nextSequence, bytes);
        artworkSequence = nextSequence;
    }

    private static List<NowPlaying.Line> copyLines(Lyrics lyrics) {
        if (lyrics == null || lyrics.lines == null || lyrics.lines.isEmpty()) {
            return List.of();
        }
        List<NowPlaying.Line> result = new ArrayList<>(lyrics.lines.size());
        for (Lyrics.Line line : lyrics.lines) {
            if (line == null) continue;
            List<Lyrics.Word> sourceWords = line.words;
            String[] words = new String[sourceWords == null ? 0 : sourceWords.size()];
            long[] starts = new long[words.length];
            long[] ends = new long[words.length];
            for (int i = 0; i < words.length; i++) {
                Lyrics.Word word = sourceWords.get(i);
                words[i] = word.text;
                starts[i] = word.start;
                ends[i] = word.end;
            }
            result.add(new NowPlaying.Line(line.start, line.end, line.text, words,
                    words.length == 0 ? null : starts, words.length == 0 ? null : ends));
        }
        return List.copyOf(result);
    }
}
