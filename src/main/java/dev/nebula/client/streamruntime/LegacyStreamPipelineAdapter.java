package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.StreamAlertEvent;
import dev.nebulamusicmusic.streambridge.pipeline.StreamFollowEvent;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Transitional boundary from the legacy network connectors into Nebula's event runtime.
 * Platform connectors remain producers only; new consumers read StreamRuntime.
 */
public final class LegacyStreamPipelineAdapter implements AutoCloseable {
    private final ChatMessagePipeline source;
    private final AtomicBoolean closed = new AtomicBoolean();
    private final java.util.function.Consumer<IncomingChatMessage> chatListener = this::onChat;
    private final java.util.function.Consumer<StreamAlertEvent> alertListener = this::onAlert;
    private final java.util.function.Consumer<StreamFollowEvent> followListener = this::onFollow;

    public LegacyStreamPipelineAdapter(ChatMessagePipeline source) {
        this.source = Objects.requireNonNull(source, "source");
        source.addChatListener(chatListener);
        source.addAlertListener(alertListener);
        source.addFollowListener(followListener);
    }

    private void onChat(IncomingChatMessage chat) {
        if (closed.get() || chat == null
                || dev.nebulamusicmusic.streambridge.StreamBridgeManager.nativeConnectors()) return;
        StreamEventBus.Platform platform = platform(chat.platform == null ? "" : chat.platform.name());
        PlatformRoleKind role = role(chat.role == null ? "" : chat.role.name());
        long amount = 0L;
        if (chat.amountNumeric > 0.0) {
            amount = StreamRequestRules
                    .estimateDonationIdr(platform, chat.amountNumeric, chat.currency, coinRateIdr());
        }
        StreamRuntime.get().publish(new StreamEventBus.Event(
                platform, StreamEventBus.Kind.CHAT, chat.id, chat.username,
                chat.filteredMessage, amount > 0 ? Long.toString(amount) : "",
                chat.timestampMs, role, chat.displayName, chat.avatarUrl));
    }

    private void onAlert(StreamAlertEvent alert) {
        if (closed.get() || alert == null
                || dev.nebulamusicmusic.streambridge.StreamBridgeManager.nativeConnectors()) return;
        boolean membership = alert.kind == StreamAlertEvent.AlertKind.MEMBERSHIP;
        long amount = alert.amountNumeric > 0.0
                ? StreamRequestRules
                    .estimateDonationIdr(platform(alert.platform == null ? "" : alert.platform.name()), alert.amountNumeric, alert.currency, coinRateIdr())
                : 0L;
        StreamRuntime.get().publish(new StreamEventBus.Event(
                platform(alert.platform == null ? "" : alert.platform.name()),
                membership ? StreamEventBus.Kind.FOLLOW : StreamEventBus.Kind.DONATION,
                alert.id, alert.senderName, alert.message,
                amount > 0 ? Long.toString(amount) : "",
                alert.timestampMs, membership ? PlatformRoleKind.VIEWER : PlatformRoleKind.DONOR,
                alert.senderName, ""));
    }

    private void onFollow(StreamFollowEvent follow) {
        if (closed.get() || follow == null
                || dev.nebulamusicmusic.streambridge.StreamBridgeManager.nativeConnectors()) return;
        StreamRuntime.get().publish(new StreamEventBus.Event(
                platform(follow.platform == null ? "" : follow.platform.name()),
                follow.isLike() ? StreamEventBus.Kind.LIKE : StreamEventBus.Kind.FOLLOW,
                follow.id, follow.username, follow.isLike() ? Integer.toString(follow.count) : "",
                "", follow.timestampMs, PlatformRoleKind.VIEWER,
                follow.preferredName(), follow.avatarUrl));
    }

    /** Use the same configured coin rate as the existing request manager. */
    private static int coinRateIdr() {
        var config = dev.nebulamusicmusic.config.ConfigManager.get();
        return config == null ? 250 : Math.max(50, config.streamTimerCoinRateIdr);
    }

    private static StreamEventBus.Platform platform(String value) {
        try { return StreamEventBus.Platform.valueOf(value); }
        catch (IllegalArgumentException ignored) { return StreamEventBus.Platform.SYSTEM; }
    }

    private static PlatformRoleKind role(String value) {
        try { return PlatformRoleKind.valueOf(value); }
        catch (IllegalArgumentException ignored) { return PlatformRoleKind.VIEWER; }
    }

    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) return;
        source.removeChatListener(chatListener);
        source.removeAlertListener(alertListener);
        source.removeFollowListener(followListener);
    }
}
