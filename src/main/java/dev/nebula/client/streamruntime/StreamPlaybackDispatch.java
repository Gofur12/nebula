package dev.nebula.client.streamruntime;

import java.util.Objects;
import java.util.function.Consumer;

/** Executes an already reserved request; the caller owns reservation and locking. */
public final class StreamPlaybackDispatch {
    private StreamPlaybackDispatch() {}

    public static <T> void execute(T request, Consumer<T> recordHistory,
                                   Consumer<T> play, Runnable release) {
        Objects.requireNonNull(release, "release");
        try {
            Objects.requireNonNull(request, "request");
            recordHistory.accept(request);
            play.accept(request);
        } finally {
            release.run();
        }
    }
}
