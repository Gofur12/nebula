package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.media.NativeAudioPlayer;

/** Staged client-thread monitor. Does not advance or stop unrelated audio. */
public final class StreamPlaybackMonitor {
    public enum Result { WAITING, FINISHED, FAILED, INTERRUPTED }
    private final StreamNativeAudioAdapter adapter;

    public StreamPlaybackMonitor(StreamNativeAudioAdapter adapter) {
        this.adapter = java.util.Objects.requireNonNull(adapter);
    }

    /** Poll only while a request is marked playing. */
    public Result poll() {
        long generation = adapter.ownedGeneration();
        if (generation <= 0L) return Result.INTERRUPTED;
        NativeAudioPlayer player = NativeAudioPlayer.get();
        if (player.completedGeneration() == generation) return Result.FINISHED;
        if (player.currentGenerationId() != generation) return Result.INTERRUPTED;
        if (!player.isActive()) return Result.FAILED;
        return Result.WAITING;
    }
}
