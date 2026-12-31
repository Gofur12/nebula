package dev.nebula.client.streamruntime;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Staged BGM fallback. Called on the client thread only after request playback
 * has been serviced. The backend owns playlist playback and must report whether
 * its BGM is still active. This controller never stops unrelated music.
 */
public final class StreamBgmController<P> {
    public interface Backend<P> {
        boolean isBgmPlaying();
        boolean start(P playlist);
        void stopBgm();
    }

    private final Backend<P> backend;
    private final Function<P, String> id;
    private final Predicate<P> playable;
    private boolean owned;

    public StreamBgmController(Backend<P> backend, Function<P, String> id, Predicate<P> playable) {
        this.backend = Objects.requireNonNull(backend);
        this.id = Objects.requireNonNull(id);
        this.playable = Objects.requireNonNull(playable);
    }

    /** busy includes queued, resolving and playing requests. */
    public void tick(StreamSettingsSnapshot settings, boolean busy, List<P> playlists, P selected) {
        if (settings == null || !settings.autoBgmFallback() || busy) {
            stop();
            return;
        }
        if (owned && backend.isBgmPlaying()) return;
        owned = false;
        P playlist = StreamBgmPolicy.select(playlists, settings.bgmPlaylistId(), selected, id, playable);
        if (playlist != null) owned = backend.start(playlist);
    }

    /** Only stop BGM started by this controller. */
    public void stop() {
        if (!owned) return;
        owned = false;
        backend.stopBgm();
    }

    public boolean ownsBgm() { return owned; }
}
