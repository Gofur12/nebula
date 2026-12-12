package dev.nebula.client.music;

import java.util.Objects;

/**
 * Client lifecycle owner for an optional, host-provided music runtime.
 *
 * <p>The bootstrap does not invent provider configuration or construct Android
 * objects. A provider installs its fully composed backend through
 * {@link #installBackend(MusicSubsystem.Backend)}. Registration is accepted
 * before startup or later during the client lifetime; late registration is
 * initialized immediately. Shutdown is terminal and idempotent.</p>
 */
public final class MusicRuntimeBootstrap {
    private MusicSubsystem subsystem;
    private boolean startupRequested;
    private boolean stopped;

    /**
     * Installs the single provider backend. Returns false if a backend is
     * already installed or the client lifecycle has stopped.
     */
    public synchronized boolean installBackend(MusicSubsystem.Backend backend) {
        Objects.requireNonNull(backend, "backend");
        if (stopped || subsystem != null) {
            return false;
        }
        subsystem = new MusicSubsystem(backend);
        if (startupRequested) {
            subsystem.initialize();
        }
        return true;
    }

    /**
     * Marks client startup and initializes an installed provider. Returns
     * false when no provider has registered yet; a later installation will
     * initialize automatically.
     */
    public synchronized boolean initialize() {
        if (stopped) {
            throw new IllegalStateException("Music runtime bootstrap is stopped");
        }
        startupRequested = true;
        if (subsystem == null) {
            return false;
        }
        subsystem.initialize();
        return true;
    }

    /** Releases the installed backend once. */
    public synchronized void shutdown() {
        if (stopped) {
            return;
        }
        if (subsystem != null) {
            subsystem.shutdown();
        }
        stopped = true;
    }

    public synchronized boolean isConfigured() {
        return subsystem != null;
    }

    public synchronized boolean isActive() {
        return subsystem != null && subsystem.isInitialized();
    }

    public synchronized boolean isStopped() {
        return stopped;
    }
}
