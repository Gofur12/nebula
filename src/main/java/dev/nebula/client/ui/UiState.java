package dev.nebula.client.ui;

import dev.nebula.client.font.NebulaFont;

/** Mutable UI state shared by both layouts (so switching layouts never loses context). */
public final class UiState {
    public UiMode mode = UiMode.IN_GAME;
    public Page page = Page.MAIN_MENU;
    public int musicHubTab = 0;
    public java.util.List<dev.nebula.client.music.spotify.SpotifyApiClient.Device> spotifyDevices = java.util.List.of();
    public String spotifySelectedDeviceId = "";
    public boolean spotifyDevicesLoading = false;
    public java.util.List<dev.nebula.client.music.spotify.SpotifyApiClient.Playlist> spotifyPlaylists = java.util.List.of();
    public boolean spotifyPlaylistsLoading = false;
    public String spotifyPlaylistsError = "";
    public boolean spotifyShowPlaylists = false;
    public String spotifySelectedPlaylistId = "";
    public java.util.List<dev.nebula.client.music.spotify.SpotifyApiClient.Track> spotifyPlaylistTracks = java.util.List.of();
    public boolean spotifyPlaylistTracksLoading = false;
    public String spotifyPlaylistTracksError = "";
    public String spotifyPlaylistNext = "";

    // launcher carousel (portrait main menu)
    public int carouselIndex = 0;
    public float carouselPos = 0f;
    public float tabOffset = 0f;

    // settings
    public NebulaFont.Category fontCategory = NebulaFont.Category.MODERN;
    public int colorSlot = 0;
    public String moduleFilter = "All";

    // keybind
    public boolean listeningKey = false;
    public int pendingConflictKey = -1;
    public String keyMessage = "";
    public boolean keyMessageError = false;

    // two-step confirmation for destructive buttons
    public String confirmId = null;
    public long confirmUntil = 0;

    // toast
    public String toast = "";
    public boolean toastError = false;
    public long toastUntil = 0;

    public void toast(String msg, boolean error) {
        toast = msg;
        toastError = error;
        toastUntil = System.currentTimeMillis() + 3200;
    }

    /** First click arms, second click within 3 s confirms. */
    public boolean confirm(String id) {
        long now = System.currentTimeMillis();
        if (id.equals(confirmId) && now < confirmUntil) {
            confirmId = null;
            return true;
        }
        confirmId = id;
        confirmUntil = now + 3000;
        return false;
    }

    public boolean armed(String id) {
        return id.equals(confirmId) && System.currentTimeMillis() < confirmUntil;
    }
}
