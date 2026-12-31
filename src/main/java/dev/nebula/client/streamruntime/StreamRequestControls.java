package dev.nebula.client.streamruntime;

import java.util.Objects;

/** Staged control-command routing. Caller performs actual audio skips on the client thread. */
public final class StreamRequestControls {
    public enum Action { NONE, CANCELLED, SKIP, VOTE_RECORDED, DENIED }
    public record Result(Action action, QueueEntry entry) {}

    private final StreamRequestCoordinator requests;
    private final StreamPlaybackCoordinator playback;

    public StreamRequestControls(StreamRequestCoordinator requests, StreamPlaybackCoordinator playback) {
        this.requests = Objects.requireNonNull(requests);
        this.playback = Objects.requireNonNull(playback);
    }

    /** A skip result is a request to the audio adapter, not confirmation of a skip. */
    public synchronized Result handle(StreamRuntime.CommandEvent input, StreamSettingsSnapshot settings) {
        if (input == null || input.event() == null || input.command() == null || settings == null)
            return new Result(Action.NONE, null);
        var event = input.event();
        if (event.kind() != StreamEventBus.Kind.CHAT || event.user().isBlank())
            return new Result(Action.DENIED, null);
        var command = input.command();
        if (command.type == StreamRequestParser.CommandType.CANCEL_OWN) {
            QueueEntry removed = requests.cancelOwn(event.platform(), event.user());
            return new Result(removed == null ? Action.NONE : Action.CANCELLED, removed);
        }
        if (command.type == StreamRequestParser.CommandType.HOST_SKIP) {
            if (event.role() != PlatformRoleKind.HOST && event.role() != PlatformRoleKind.MOD)
                return new Result(Action.DENIED, null);
            var playing = playback.playing();
            return new Result(playing == null ? Action.NONE : Action.SKIP,
                    playing == null ? null : playing.entry());
        }
        if (command.type == StreamRequestParser.CommandType.VOTE_SKIP) {
            var playing = playback.playing();
            if (playing == null || settings.voteSkipThreshold() < 2)
                return new Result(Action.NONE, null);
            boolean reached = playback.voteSkip(event.platform(), event.user(), settings.voteSkipThreshold());
            return new Result(reached ? Action.SKIP : Action.VOTE_RECORDED, playing.entry());
        }
        return new Result(Action.NONE, null);
    }
}
