package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.NativeMusicHub;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Staged Music Hub adapter; not registered with the live stream bridge yet. */
public final class StreamNativeAudioAdapter
        implements StreamPlaybackDriver.Adapter<NativeAudioPlayer.NativeTrack> {
    private final StreamMusicCatalog<NativeAudioPlayer.NativeTrack> catalog;
    private long ownedGeneration = -1L;

    public StreamNativeAudioAdapter(Supplier<String> preferredProvider) {
        catalog = StreamMusicHubCatalog.create(Objects.requireNonNull(preferredProvider));
    }

    @Override
    public CompletableFuture<NativeAudioPlayer.NativeTrack> resolve(QueueEntry entry) {
        return catalog.resolve(entry);
    }

    @Override
    public String title(NativeAudioPlayer.NativeTrack track) {
        return StreamMusicHubCatalog.title(track);
    }

    @Override
    public String artist(NativeAudioPlayer.NativeTrack track) {
        return track == null || track.artist == null ? "" : track.artist;
    }

    @Override
    public long durationMs(NativeAudioPlayer.NativeTrack track) {
        return StreamMusicHubCatalog.durationMs(track);
    }

    /** Client thread only. Acceptance means loading was requested, not audio started. */
    @Override
    public boolean play(NativeAudioPlayer.NativeTrack track) {
        if (track == null) return false;
        NativeMusicHub.playRequestTrack(track);
        NativeAudioPlayer player = NativeAudioPlayer.get();
        if (player.activeTrack() != track || !player.isActive()) return false;
        ownedGeneration = player.currentGenerationId();
        return true;
    }

    /** Check ownership before stopping; do not intentionally stop unrelated music. */
    @Override
    public void stop() {
        NativeAudioPlayer player = NativeAudioPlayer.get();
        long generation = ownedGeneration;
        ownedGeneration = -1L;
        player.stopIfGeneration(generation);
    }

    @Override
    public StreamPlaybackDriver.PlaybackState poll() {
        StreamPlaybackMonitor.Result result = new StreamPlaybackMonitor(this).poll();
        if (result != StreamPlaybackMonitor.Result.WAITING) ownedGeneration = -1L;
        return switch (result) {
            case WAITING -> StreamPlaybackDriver.PlaybackState.WAITING;
            case FINISHED -> StreamPlaybackDriver.PlaybackState.FINISHED;
            case FAILED -> StreamPlaybackDriver.PlaybackState.FAILED;
            case INTERRUPTED -> StreamPlaybackDriver.PlaybackState.INTERRUPTED;
        };
    }

    /** For future client-thread completion monitoring. */
    public boolean ownsActivePlayback() {
        NativeAudioPlayer player = NativeAudioPlayer.get();
        return ownedGeneration > 0L && player.isActive() && player.currentGenerationId() == ownedGeneration;
    }

    public long ownedGeneration() { return ownedGeneration; }
}
