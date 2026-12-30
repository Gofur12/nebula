package dev.nebula.client.streamruntime;

/** Pure playback decisions; the caller owns player state and dispatch locking. */
public final class StreamPlaybackPolicy {
    private StreamPlaybackPolicy() {}

    public static boolean finished(boolean active, boolean playing, boolean buffering,
                                   boolean resolvingAudio, String status) {
        return active && !playing && !buffering && !resolvingAudio
                && status != null && status.startsWith("Selesai:");
    }

    public static boolean canDispatch(boolean dispatchInFlight, boolean resolvingPlayback,
                                      boolean active, boolean finished, boolean autoBgm) {
        return !dispatchInFlight && !resolvingPlayback && (!active || finished || autoBgm);
    }
}
