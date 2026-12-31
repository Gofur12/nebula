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
    private boolean active;

    public StreamSessionHost(StreamRuntime runtime, StreamRequestSession<T> requests,
                             StreamBgmController<P> bgm) {
        this.runtime = Objects.requireNonNull(runtime);
        this.requests = Objects.requireNonNull(requests);
        this.bgm = Objects.requireNonNull(bgm);
    }

    /** Client thread only. Start before enabling transport adapters. */
    public void start() {
        if (active) return;
        runtime.start();
        active = true;
    }

    /** Start a fresh session and restore the persisted timer exactly once.\n     * Client thread only; do not call on every tick. */\n    public void start(StreamSettingsSnapshot settings) {\n        if (active) return;\n        start();\n        if (settings != null) {\n            runtime.timer().restore(settings.timerRemainingMs(), settings.timerRunning(),\n                    System.currentTimeMillis());\n        }\n    }\n\n    /** Client thread only. A missing snapshot pauses processing. */
    public void tick(StreamSettingsSnapshot settings, List<P> playlists, P selected) {
        if (!active || settings == null || !runtime.isRunning()) return;
        runtime.setChatRules(settings.chatRules());
        runtime.setTimerPolicy(settings.timerPolicy());
        runtime.tick();
        requests.tick(settings);
        bgm.tick(settings, requests.busy(), playlists, selected);
    }

    /** Stop transport adapters before calling this on the client thread. */
    public void stop() {
        if (!active) return;
        active = false;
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

    public boolean isActive() { return active && runtime.isRunning(); }
}
