package dev.nebula.client.music;

/** Thread-safe snapshot holder shared by the hub UI and HUD renderers. */
public final class MusicPlaybackState {
    private volatile MusicTrack current = new MusicTrack("", "", "", "", 0L, 0L, false);
    private volatile String providerId = "";
    private volatile String status = "Waiting for a music provider";
    private volatile long revision;

    public MusicTrack current() { return current; }
    public String providerId() { return providerId; }
    public String status() { return status; }
    public long revision() { return revision; }
    public boolean hasTrack() { return !current.isEmpty(); }

    public synchronized void publish(String provider, MusicTrack track, String message) {
        providerId = provider == null ? "" : provider;
        current = track == null ? new MusicTrack("", "", "", "", 0L, 0L, false) : track;
        status = message == null ? "" : message;
        revision++;
    }

    public synchronized void setStatus(String message) {
        status = message == null ? "" : message;
        revision++;
    }
}
