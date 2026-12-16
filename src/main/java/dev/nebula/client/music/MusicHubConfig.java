package dev.nebula.client.music;

/** Music Hub preferences, stored independently from gameplay module settings. */
public final class MusicHubConfig {
    public boolean enabled = true;
    public boolean showLyrics = true;
    public boolean showNowPlaying = true;
    public boolean showCoverArt = true;
    public boolean showHud = false;
    public boolean hideWhenPaused = false;
    public boolean autoFetchLyrics = true;
    public int lyricOffsetMs = 0;
    public float hudScale = 1.0F;
    public float hudOpacity = 1.0F;
    public String preferredProvider = "";

    public void clamp() {
        lyricOffsetMs = Math.max(-5000, Math.min(5000, lyricOffsetMs));
        hudScale = Math.max(0.5F, Math.min(2.0F, hudScale));
        hudOpacity = Math.max(0.1F, Math.min(1.0F, hudOpacity));
        if (preferredProvider == null) preferredProvider = "";
    }
}
