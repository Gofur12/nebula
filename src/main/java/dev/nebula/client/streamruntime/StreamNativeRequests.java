package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.render.TopBar;

/**
 * Experimental, opt-in switch that lets the native pipeline handle song requests.
 * Enabled by "streamNativeRuntime" in the config; off by default, so the legacy
 * request manager stays in charge. Connectors and the live timer remain legacy.
 */
public final class StreamNativeRequests {
    private static StreamRequestSession<NativeAudioPlayer.NativeTrack> session;
    private static StreamSettingsSnapshot settings;
    private static int refreshIn;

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
        for (var feedback : session.drainFeedback(4)) {
            boolean rejected = feedback.kind().name().startsWith("REJECTED")
                    || feedback.kind() == StreamFeedbackQueue.Kind.NOT_FOUND;
            String detail = feedback.message().isBlank() || feedback.kind().name().contains("COOLDOWN")
                    ? "" : " (" + feedback.message() + ")";
            TopBar.pushStreamNotice(label(feedback.kind()) + ": " + feedback.trackTitle()
                    + " - " + feedback.requester() + detail, rejected);
        }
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
