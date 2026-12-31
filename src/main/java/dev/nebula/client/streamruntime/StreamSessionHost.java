package dev.nebula.client.streamruntime;

import java.util.List;
import java.util.Objects;

/**
 * Staged client-thread lifecycle for the native stream pipeline.
 * A future integration owns one host and supplies the music adapters.
 * Do not run the legacy command consumer alongside this host.
 */
public final class StreamSessionHost<P, T> {
    private final StreamRuntime runtime;
    private final StreamRequestSession<T> requests;
    private final StreamBgmController<P> bgm;
    private final StreamPlatformLifecycle platforms;
    private boolean active;

    public StreamSessionHost(StreamRuntime runtime, StreamRequestSession<T> requests,
                             StreamBgmController<P> bgm) {
        this.runtime = Objects.requireNonNull(runtime);
        this.platforms = new StreamPlatformLifecycle(runtime);
        this.requests = Objects.requireNonNull(requests);
        this.bgm = Objects.requireNonNull(bgm);
    }

    /** Register transports before starting them; the host closes them before runtime shutdown. */
    public void registerTransport(StreamPlatformLifecycle.Transport transport) { platforms.register(transport); }
    public boolean startPlatform(StreamEventBus.Platform platform) {
        return active && platforms.start(platform);
    }
    public boolean stopPlatform(StreamEventBus.Platform platform) { return platforms.stop(platform); }
    public boolean isPlatformStarted(StreamEventBus.Platform platform) { return platforms.isStarted(platform); }

    /** Client thread only. Start before enabling transport adapters. */
    public void start() {
        if (active) return;
        runtime.start();
        active = true;
    }

    /** Start a fresh session and restore the persisted timer exactly once.
     * Client thread only; do not call on every tick. */
    public void start(StreamSettingsSnapshot settings) {
        if (active) return;
        start();
        if (settings != null) {
            runtime.applySettings(settings);
            runtime.timer().restore(settings.timerRemainingMs(), settings.timerRunning(),
                    System.currentTimeMillis());
        }
    }

    /** Resume a saved timer including its last donor; never counts offline time.
     * If no saved snapshot exists, use the persisted settings instead. */
    public void start(StreamSettingsSnapshot settings, StreamLiveTimer.Snapshot savedTimer) {
        if (active) return;
        start(settings);
        if (savedTimer != null) runtime.restoreTimer(savedTimer);
    }

    /** Client thread only. A missing snapshot pauses processing. */
    public void tick(StreamSettingsSnapshot settings, List<P> playlists, P selected) {
        if (!active || settings == null || !runtime.isRunning()) return;
        runtime.applySettings(settings);
        runtime.tick();
        requests.tick(settings);
        bgm.tick(settings, requests.busy(), playlists, selected);
    }

    /** Stop transport adapters before calling this on the client thread. */
    public void stop() {
        if (!active) return;
        active = false;
        try {
            platforms.close();
        } finally {
            try {
                requests.stop();
            } finally {
                try {
                    bgm.stop();
                } finally {
                    runtime.stop();
                }
            }
        }
    }

    /** Capture before stop(), which resets runtime state. */
    public StreamLiveTimer.Snapshot timerSnapshot() { return runtime.timer().snapshot(); }

    public boolean isActive() { return active && runtime.isRunning(); }
}
