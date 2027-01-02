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
 * overlays, alerts and timer receive them.
 */
public final class StreamPipelineFeed {
    private static long giftCoinsSeen;

    private StreamPipelineFeed() {}

    /** Client tick: copies viewer, like and coin numbers to what the screen reads. */
    public static void syncMetrics() {
        StreamMetrics from = StreamRuntime.get().metrics();
        var to = StreamBridgeManager.get().pipeline().metrics();
        // Totals only grow, so a smaller number means the platform was disconnected.
        if (from.tiktokLikeCount() < to.tiktokLikeCount()) to.resetPlatform(StreamPlatform.TIKTOK);
        to.setTikTokViewers(from.tiktokViewerCount());
        to.setTikTokTotalLikes(from.tiktokLikeCount());
        to.setYouTubeViewers(from.youtubeViewerCount());
        to.setYouTubeLikes(from.youtubeLikeCount());
        long coins = from.giftCoinsTotal();
        if (coins > giftCoinsSeen) to.addGiftCoins(coins - giftCoinsSeen);
        giftCoinsSeen = coins;
    }

    public static void accept(StreamEventBus.Event event) {
        ChatMessagePipeline pipeline = StreamBridgeManager.get().pipeline();
        StreamPlatform platform = platform(event.platform());
        switch (event.kind()) {
            case CHAT -> pipeline.submitChat(IncomingChatMessage.chat(event.id(), platform, event.user(),
                    event.displayName(), event.message(), role(event.role()), null, event.avatarUrl()));
            case FOLLOW -> pipeline.submitFollow(new StreamFollowEvent(event.id(), platform, event.user(),
                    event.displayName(), event.timestampMs(), event.avatarUrl()));
            case LIKE -> pipeline.submitFollow(StreamFollowEvent.like(event.id(), platform, event.user(),
                    event.displayName(), (int) number(event.amount()), event.timestampMs(), event.avatarUrl()));
            case DONATION -> {
                StreamAlertEvent alert = alert(event, platform);
                // The legacy connectors added rupiah donations to the on-screen total themselves.
                boolean rupiah = alert.currency.equalsIgnoreCase("IDR") || alert.currency.equalsIgnoreCase("RP");
                if (rupiah && alert.amountNumeric > 0) pipeline.metrics().addDonationIdr((long) alert.amountNumeric);
                pipeline.submitAlert(alert);
            }
            case STATUS -> {
                // The screen reads connector status directly.
            }
        }
    }

    /** Without extra detail, native donations are already whole rupiah. */
    private static StreamAlertEvent alert(StreamEventBus.Event event, StreamPlatform platform) {
        long idr = number(event.amount());
        var kind = switch (event.platform()) {
            case TIKTOK -> StreamAlertEvent.AlertKind.TIKTOK_GIFT;
            case YOUTUBE -> StreamAlertEvent.AlertKind.SUPERCHAT;
            case SOCIABUZZ -> StreamAlertEvent.AlertKind.SOCIABUZZ_DONATION;
            default -> StreamAlertEvent.AlertKind.SAWERIA_DONATION;
        };
        String shown = idr > 0 ? String.format(Locale.GERMANY, "Rp %,d", idr) : "";
        StreamEventBus.Detail detail = event.detail();
        if (detail == null) {
            return new StreamAlertEvent(event.id(), kind, platform, event.displayName(), shown, idr, "IDR",
                    "", 1, event.message(), event.timestampMs());
        }
        return new StreamAlertEvent(event.id(), kind, platform, event.displayName(), detail.amountText(),
                detail.amount(), detail.currency(), detail.item(), detail.count(), event.message(),
                event.timestampMs());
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
