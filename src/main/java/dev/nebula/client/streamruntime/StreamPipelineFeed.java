package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamFollowEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import java.util.Locale;

/**
 * Hands events from the native connectors to the legacy pipeline, so that the
 * existing overlays, alerts, timer and requests keep working. Does nothing
 * while the legacy connectors are in use.
 */
public final class StreamPipelineFeed {
    private StreamPipelineFeed() {}

    public static void accept(StreamEventBus.Event event) {
        if (!StreamBridgeManager.nativeConnectors()) return;
        ChatMessagePipeline pipeline = StreamBridgeManager.get().pipeline();
        StreamPlatform platform = platform(event.platform());
        switch (event.kind()) {
            case CHAT -> pipeline.submitChat(IncomingChatMessage.chat(event.id(), platform, event.user(),
                    event.displayName(), event.message(), role(event.role()), null, event.avatarUrl()));
            case FOLLOW -> pipeline.submitFollow(new StreamFollowEvent(event.id(), platform, event.user(),
                    event.displayName(), event.timestampMs(), event.avatarUrl()));
            case LIKE -> pipeline.submitFollow(StreamFollowEvent.like(event.id(), platform, event.user(),
                    event.displayName(), (int) number(event.amount()), event.timestampMs(), event.avatarUrl()));
            case DONATION -> pipeline.submitAlert(alert(event, platform));
            case STATUS -> {
                // The screen reads connector status directly.
            }
        }
    }

    /** Native donations are already whole rupiah. */
    private static StreamAlertEvent alert(StreamEventBus.Event event, StreamPlatform platform) {
        long idr = number(event.amount());
        var kind = switch (event.platform()) {
            case TIKTOK -> StreamAlertEvent.AlertKind.TIKTOK_GIFT;
            case YOUTUBE -> StreamAlertEvent.AlertKind.SUPERCHAT;
            case SOCIABUZZ -> StreamAlertEvent.AlertKind.SOCIABUZZ_DONATION;
            default -> StreamAlertEvent.AlertKind.SAWERIA_DONATION;
        };
        String shown = idr > 0 ? String.format(Locale.GERMANY, "Rp %,d", idr) : "";
        return new StreamAlertEvent(event.id(), kind, platform, event.displayName(), shown, idr, "IDR",
                "", 1, event.message(), event.timestampMs());
    }

    private static long number(String value) {
        try {
            return Math.max(0L, Long.parseLong(value.trim()));
        } catch (NumberFormatException none) {
            return 0L;
        }
    }

    private static StreamPlatform platform(StreamEventBus.Platform value) {
        try {
            return StreamPlatform.valueOf(value.name());
        } catch (IllegalArgumentException unknown) {
            return StreamPlatform.SYSTEM;
        }
    }

    private static dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind role(PlatformRoleKind value) {
        try {
            return dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.valueOf(value.name());
        } catch (IllegalArgumentException unknown) {
            return dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.VIEWER;
        }
    }
}
