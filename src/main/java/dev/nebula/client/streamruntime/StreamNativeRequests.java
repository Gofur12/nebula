package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * Experimental, opt-in switch that lets the native pipeline handle song requests.
 * Enabled by "streamNativeRuntime" in the config; off by default, so the legacy
 * request manager stays in charge. Connectors and the live timer remain legacy.
 */
public final class StreamNativeRequests {
    private static StreamRequestSession<NativeAudioPlayer.NativeTrack> session;
    private static StreamSettingsSnapshot settings;
    private static int refreshIn;
    private static boolean wasBusy;

    private StreamNativeRequests() {}

    public static boolean enabled() {
        NebulaConfig config = ConfigManager.get();
        return config != null && config.streamNativeRuntime;
    }

    /** Client tick, after StreamRuntime.tick(). */
    public static void tick() {
        StreamRuntime runtime = StreamRuntime.get();
        if (!enabled() || !runtime.isRunning()) {
            if (session != null) {
                session.stop();
                session = null;
                wasBusy = false;
            }
            return;
        }
        if (session == null) {
            // Commands collected while the legacy manager was in charge are stale.
            runtime.drainCommandEvents();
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
        for (var feedback : session.drainFeedback(4)) {
            boolean rejected = feedback.kind().name().startsWith("REJECTED")
                    || feedback.kind() == StreamFeedbackQueue.Kind.NOT_FOUND;
            String detail = feedback.message().isBlank() || feedback.kind().name().contains("COOLDOWN")
                    ? "" : " (" + feedback.message() + ")";
            TopBar.pushStreamNotice(label(feedback.kind()) + ": " + feedback.trackTitle()
                    + " - " + feedback.requester() + detail, rejected);
        }
    }

    // Views and actions for the existing request panel, used only while enabled().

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
        StreamPlatform platform;
        try {
            platform = StreamPlatform.valueOf(entry.platform().name());
        } catch (IllegalArgumentException unknown) {
            platform = StreamPlatform.YOUTUBE;
        }
        dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind role;
        try {
            role = dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.valueOf(entry.role().name());
        } catch (IllegalArgumentException unknown) {
            role = dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind.VIEWER;
        }
        return new QueuedSongRequest(entry.requestId(), entry.query(), track, entry.requesterUsername(),
                entry.requesterDisplayName(), platform, role, entry.donationAmount(),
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
