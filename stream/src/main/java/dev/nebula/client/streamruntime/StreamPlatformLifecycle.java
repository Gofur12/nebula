package dev.nebula.client.streamruntime;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Native lifecycle boundary for platform transports. The caller owns configuration
 * and registers transports before starting a session. No legacy connector is required.
 * Transport implementations must make start/stop idempotent and stop their callbacks.
 */
public final class StreamPlatformLifecycle implements AutoCloseable {
    public interface Transport {
        StreamEventBus.Platform platform();
        void start();
        void stop();
        /** True once the transport has accepted start (including connecting). */
        boolean isRunning();
    }

    private final StreamRuntime runtime;
    private final Map<StreamEventBus.Platform, Transport> transports =
            new EnumMap<>(StreamEventBus.Platform.class);
    private final Map<StreamEventBus.Platform, Transport> started =
            new EnumMap<>(StreamEventBus.Platform.class);

    public StreamPlatformLifecycle(StreamRuntime runtime) {
        this.runtime = Objects.requireNonNull(runtime);
    }

    public synchronized void register(Transport transport) {
        Objects.requireNonNull(transport);
        var platform = Objects.requireNonNull(transport.platform());
        if (platform == StreamEventBus.Platform.SYSTEM) throw new IllegalArgumentException("system");
        if (started.containsKey(platform)) throw new IllegalStateException("platform running");
        transports.put(platform, transport);
    }

    /** Start only the requested platform; failed starts are not marked active. */
    public synchronized boolean start(StreamEventBus.Platform platform) {
        if (!runtime.isRunning()) return false;
        Transport previous = started.get(platform);
        if (previous != null && previous.isRunning()) return true;
        if (previous != null) {
            started.remove(platform);
            try { previous.stop(); } catch (RuntimeException ignored) {}
        }
        Transport transport = transports.get(platform);
        if (transport == null) return false;
        try {
            transport.start();
            if (!transport.isRunning()) {
                // A rejected start may still have allocated a socket or worker.
                try { transport.stop(); } catch (RuntimeException ignored) {}
                new StreamIngress(platform).status("Connection not started");
                return false;
            }
            started.put(platform, transport);
            return true;
        } catch (RuntimeException failure) {
            // A partially initialized transport must release its resources.
            try { transport.stop(); } catch (RuntimeException ignored) {}
            new StreamIngress(platform).status("Connection failed");
            return false;
        }
    }

    public synchronized boolean stop(StreamEventBus.Platform platform) {
        Transport transport = started.remove(platform);
        if (transport == null) return false;
        try {
            transport.stop();
        } finally {
            new StreamIngress(platform).status("Disconnected");
        }
        return true;
    }

    public synchronized boolean isStarted(StreamEventBus.Platform platform) {
        Transport transport = started.get(platform);
        return transport != null && transport.isRunning();
    }

    /** Stop all registered active transports before the runtime is stopped. */
    @Override public synchronized void close() {
        for (var platform : java.util.List.copyOf(started.keySet())) {
            try { stop(platform); } catch (RuntimeException ignored) {}
        }
    }
}
