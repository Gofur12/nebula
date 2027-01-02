package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.gui.LiveRequestOverlay;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.streambridge.request.StreamHudFeedbackEvent;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import java.util.ArrayList;
import java.util.List;

/** Runs song requests on the client thread and serves the request panel. */
public final class StreamNativeRequests {
    private static StreamRequestSession<NativeAudioPlayer.NativeTrack> session;
    private static StreamSettingsSnapshot settings;
    private static int refreshIn;
    private static boolean wasBusy;
    private static final java.util.Set<String> announced = new java.util.HashSet<>();

    private StreamNativeRequests() {}

    /** Client tick, after StreamRuntime.tick(). */
    public static void tick() {
        StreamRuntime runtime = StreamRuntime.get();
        if (!runtime.isRunning()) {
            if (session != null) {
                session.stop();
                session = null;
                wasBusy = false;
            }
            return;
        }
        if (session == null) {
            session = new StreamRequestSession<>(runtime,
                    new StreamNativeAudioAdapter(() -> ""), StreamNativeRequests::donationIdr);
            refreshIn = 0;
        }
        if (refreshIn-- <= 0) {
            settings = StreamSettingsMigration.snapshot(ConfigManager.get());
            runtime.applySettings(settings);
            refreshIn = 20;
        }
        session.tick(settings);
        boolean busy = session.busy();
        if (wasBusy && !busy) StreamBridgeManager.get().requests().tryStartAutoBgmFallback();
        wasBusy = busy;
        for (var feedback : session.drainFeedback(4)) announce(feedback);
        announceQueued();
    }

    /** Shows the result on the HUD, as the request overlay expects. */
    private static void announce(StreamFeedbackQueue.Feedback feedback) {
        StreamHudFeedbackEvent.FeedbackKind kind =
                StreamHudFeedbackEvent.FeedbackKind.valueOf(feedback.kind().name());
        var event = new StreamHudFeedbackEvent(kind, platform(feedback.platform()), feedback.requester(),
                feedback.trackTitle(), feedback.message(), feedback.timestampMs());
        StreamBridgeManager.get().pipeline().submitFeedback(event);
        String detail = feedback.message().isBlank() || kind.name().contains("COOLDOWN")
                ? "" : " (" + feedback.message() + ")";
        TopBar.pushStreamNotice(label(feedback.kind()) + ": " + feedback.trackTitle()
                + " - " + feedback.requester() + detail, event.isRejected());
    }

    private static void announceQueued() {
        List<QueueEntry> waiting = session.queued();
        for (QueueEntry entry : waiting) {
            if (announced.add(entry.requestId())) LiveRequestOverlay.onRequestEnqueued(view(entry, null));
        }
        announced.retainAll(waiting.stream().map(QueueEntry::requestId).toList());
    }

    private static StreamPlatform platform(StreamEventBus.Platform value) {
        try {
            return StreamPlatform.valueOf(value.name());
        } catch (IllegalArgumentException unknown) {
            return StreamPlatform.YOUTUBE;
        }
    }

    // Views and actions for the request panel.

    public static List<QueuedSongRequest> queued() {
        return session == null ? new ArrayList<>() : views(session.queued());
    }

    public static List<QueuedSongRequest> pending() {
        return session == null ? new ArrayList<>() : views(session.pending());
    }

    public static List<QueuedSongRequest> history() {
        return session == null ? new ArrayList<>() : views(session.history());
    }

    public static QueuedSongRequest current() {
        if (session == null || session.playing() == null) return null;
        QueueEntry entry = session.playing().entry();
        return view(entry, NativeAudioPlayer.get().activeTrack());
    }

    public static boolean approve(String id) {
        QueueEntry entry = session == null ? null : find(session.pending(), id);
        return entry != null && session.approve(settings, entry.platform(), id);
    }

    public static boolean reject(String id, boolean blacklist) {
        QueueEntry entry = session == null ? null : find(session.pending(), id);
        if (entry == null || session.reject(entry.platform(), id) == null) return false;
        if (blacklist) {
            StreamBridgeManager.get().requestBlacklist().addKeyword(entry.query());
            refreshIn = 0;
        }
        return true;
    }

    public static boolean remove(String id) {
        QueueEntry entry = session == null ? null : find(session.queued(), id);
        return entry != null && session.remove(entry.platform(), id);
    }

    public static boolean moveToFront(String id) {
        QueueEntry entry = session == null ? null : find(session.queued(), id);
        return entry != null && session.moveToFront(entry.platform(), id);
    }

    public static boolean replay(String id) {
        return session != null && session.replay(id);
    }

    /** Skips the request, or whatever else is playing (for example auto BGM). */
    public static void skip() {
        if (session != null && session.skip()) return;
        NativeAudioPlayer player = NativeAudioPlayer.get();
        if (!player.isActive()) return;
        if (player.queue().size() > 1) player.next();
        else player.stop();
    }

    public static void resetCooldowns() {
        if (session != null) session.resetCooldowns();
    }

    public static void clearQueue() {
        if (session != null) session.clearQueue();
    }

    public static void clearHistory() {
        if (session != null) session.clearHistory();
    }

    private static QueueEntry find(List<QueueEntry> entries, String id) {
        for (QueueEntry entry : entries) {
            if (entry.requestId().equals(id)) return entry;
        }
        return null;
    }

    private static List<QueuedSongRequest> views(List<QueueEntry> entries) {
        var result = new ArrayList<QueuedSongRequest>(entries.size());
        for (QueueEntry entry : entries) result.add(view(entry, null));
        return result;
    }

    /** Waiting requests are not searched yet, so the query stands in for the title. */
    private static QueuedSongRequest view(QueueEntry entry, NativeAudioPlayer.NativeTrack track) {
        if (track == null) {
            track = new NativeAudioPlayer.NativeTrack(entry.requestId(), "YOUTUBE", entry.query(),
                    "", "", 0L, "", null, "", "", "", "", false, null);
        }
        dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind role;
        try {
            role = dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.valueOf(entry.role().name());
        } catch (IllegalArgumentException unknown) {
            role = dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.VIEWER;
        }
        return new QueuedSongRequest(entry.requestId(), entry.query(), track, entry.requesterUsername(),
                entry.requesterDisplayName(), platform(entry.platform()), role, entry.donationAmount(),
                entry.requestedAtMs(), entry.requesterAvatarUrl());
    }

    private static String label(StreamFeedbackQueue.Kind kind) {
        String name = kind.name();
        if (name.equals("NOW_PLAYING")) return "Memutar";
        if (name.equals("QUEUED")) return "Masuk antrean";
        if (name.equals("PENDING_APPROVAL")) return "Menunggu persetujuan";
        if (name.equals("NOT_FOUND")) return "Gagal";
        if (name.startsWith("REJECTED")) return "Ditolak";
        return "Request";
    }

    /** The pipeline adapter already converts amounts to whole rupiah. */
    private static long donationIdr(StreamEventBus.Event event) {
        try {
            return Math.max(0L, Long.parseLong(event.amount().trim()));
        } catch (NumberFormatException notADonation) {
            return 0L;
        }
    }
}
