package dev.nebula.client.streamruntime;

/** Platform-facing ingress. Network callbacks publish immutable events; the runtime
 * consumes them on the client tick. Amounts passed to donation are normalized IDR. */
public final class StreamIngress {
    private final StreamEventBus.Platform platform;
    private final StreamRuntime runtime;

    public StreamIngress(StreamEventBus.Platform platform) {
        this(platform, StreamRuntime.get());
    }

    StreamIngress(StreamEventBus.Platform platform, StreamRuntime runtime) {
        this.platform = java.util.Objects.requireNonNull(platform);
        this.runtime = java.util.Objects.requireNonNull(runtime);
    }

    public void chat(String id, String username, String displayName, String message,
                     PlatformRoleKind role, String avatarUrl, long timestampMs) {
        runtime.publish(new StreamEventBus.Event(platform, StreamEventBus.Kind.CHAT,
                id, username, message, "", timestampMs, role, displayName, avatarUrl));
    }

    public void follow(String id, String username, String displayName, long timestampMs) {
        runtime.publish(new StreamEventBus.Event(platform, StreamEventBus.Kind.FOLLOW,
                id, username, "", "", timestampMs, PlatformRoleKind.VIEWER, displayName, ""));
    }

    public void donation(String id, String username, String displayName, String message,
                         long amountIdr, long timestampMs) {
        if (amountIdr <= 0) return;
        runtime.publish(new StreamEventBus.Event(platform, StreamEventBus.Kind.DONATION,
                id, username, message, Long.toString(amountIdr), timestampMs,
                PlatformRoleKind.DONOR, displayName, ""));
    }

    /** A like notification carries the platform-reported count, not a viewer total. */
    public void like(String id, String username, String displayName, int count,
                     String avatarUrl, long timestampMs) {
        if (count <= 0) return;
        runtime.publish(new StreamEventBus.Event(platform, StreamEventBus.Kind.LIKE,
                id, username, Integer.toString(count), "", timestampMs,
                PlatformRoleKind.VIEWER, displayName, avatarUrl));
    }

    public void status(String message) {
        runtime.publish(new StreamEventBus.Event(platform, StreamEventBus.Kind.STATUS,
                "", "", message, "", System.currentTimeMillis()));
    }

    public StreamEventBus.Platform platform() { return platform; }
}
