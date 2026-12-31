package dev.nebula.client.streamruntime;

import java.util.Objects;

/**
 * Staged command dispatcher for the native request pipeline. The caller owns
 * settings, donation normalization and audio actions. Not connected to live UI.
 */
public final class StreamCommandRouter {
    public record Result(StreamFeedbackQueue.Kind admission, StreamRequestControls.Result control) {}
    private final StreamRequestCoordinator requests;
    private final StreamRequestControls controls;
    private long sequence;

    public StreamCommandRouter(StreamRequestCoordinator requests, StreamRequestControls controls) {
        this.requests = Objects.requireNonNull(requests);
        this.controls = Objects.requireNonNull(controls);
    }

    /** Process one event on the client thread. A SKIP result must be handled by the audio adapter. */
    public synchronized Result route(StreamRuntime.CommandEvent input, StreamSettingsSnapshot settings,
                                     long donationIdr, long nowMs) {
        if (input == null || input.event() == null || input.command() == null || settings == null)
            return new Result(null, new StreamRequestControls.Result(StreamRequestControls.Action.NONE, null));
        var event = input.event();
        var command = input.command();
        if (command.type != StreamRequestParser.CommandType.REQUEST)
            return new Result(null, controls.handle(input, settings));
        String id = event.id().isBlank() ? "native-" + nowMs + "-" + (++sequence) : event.id();
        var entry = new QueueEntry(id, command.query, event.user(), event.displayName(),
                event.platform(), event.role(), Math.max(0L, donationIdr), nowMs, event.avatarUrl());
        return new Result(requests.submit(settings, event, entry, donationIdr, nowMs), null);
    }

    /** Caller must verify moderator authorization before approval or rejection. */
    public boolean approve(StreamSettingsSnapshot settings, StreamEventBus.Platform platform, String id, long nowMs) {
        return requests.approve(settings, platform, id, nowMs);
    }

    public QueueEntry reject(StreamEventBus.Platform platform, String id) {
        return requests.reject(platform, id);
    }

    public void reset() { requests.clear(); }
}
