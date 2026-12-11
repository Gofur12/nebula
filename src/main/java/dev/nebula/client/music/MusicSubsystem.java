package dev.nebula.client.music;

import java.util.Objects;

/**
 * Nebula-owned lifecycle boundary for the integrated music subsystem.
 *
 * <p>This class deliberately performs no Fabric registrations by itself.
 * The eventual music backend is supplied by Nebula and must keep registration
 * ownership inside its initialize/shutdown implementation.</p>
 */
public final class MusicSubsystem implements AutoCloseable {
    private final Backend backend;
    private State state = State.NEW;

    public MusicSubsystem(Backend backend) {
        this.backend = Objects.requireNonNull(backend, "backend");
    }

    /**
     * Initializes the backend at most once. A failed initialization attempts
     * cleanup before allowing a later retry.
     */
    public synchronized void initialize() {
        if (state == State.ACTIVE) {
            return;
        }
        if (state == State.CLOSED) {
            throw new IllegalStateException("Music subsystem is already closed");
        }

        try {
            backend.initialize();
            state = State.ACTIVE;
        } catch (RuntimeException | Error failure) {
            try {
                backend.shutdown();
            } catch (RuntimeException | Error cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    /**
     * Shuts down an active backend once. Calling this before initialization or
     * more than once is safe.
     */
    public synchronized void shutdown() {
        if (state == State.CLOSED) {
            return;
        }
        if (state == State.ACTIVE) {
            backend.shutdown();
        }
        state = State.CLOSED;
    }

    @Override
    public void close() {
        shutdown();
    }

    public synchronized boolean isInitialized() {
        return state == State.ACTIVE;
    }

    public interface Backend {
        void initialize();

        void shutdown();
    }

    private enum State {
        NEW,
        ACTIVE,
        CLOSED
    }
}
