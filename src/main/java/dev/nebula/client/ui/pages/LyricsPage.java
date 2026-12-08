package dev.nebula.client.ui.pages;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.visual.lyrics.LyricLine;
import dev.nebula.client.visual.lyrics.LyricsDocument;
import dev.nebula.client.visual.lyrics.LyricsFetchState;
import dev.nebula.client.visual.lyrics.LyricsLookupResult;
import dev.nebula.client.visual.lyrics.LyricsTrack;
import dev.nebula.client.visual.lyrics.LyricsMusicHub;
import dev.nebula.client.visual.lyrics.AndroidYoutubePlayer;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;
import dev.nebula.client.ui.render.Draw;

import java.util.List;

/** Playback status and lyric viewer for the optional Android/Zalith media bridge. */
public final class LyricsPage {
    private static boolean showServices;
    private static boolean showAdvanced;

    private LyricsPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:lyrics";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4;
        int pw = w - 14;
        int cy = top + 2;

        // Keep Spotify's now-playing snapshot fresh while the Lyrics page is open.
        // The bridge throttles this to one request every two seconds.
        if (SpotifyPlaybackBridge.connected()) SpotifyPlaybackBridge.refreshPlaybackState();
        LyricsTrack track = currentLyricsTrack();
        LyricsLookupResult previousResult = NebulaClient.lyricsLookup().latest();
        if (track == null) {
            if (previousResult != null && !previousResult.trackKey().isEmpty()) NebulaClient.lyricsLookup().clear();
        } else {
            NebulaClient.lyricsLookup().request(track);
        }
        LyricsLookupResult result = NebulaClient.lyricsLookup().latest();

        ui.card(px, cy, pw, 80, 10, track != null);
        ui.text("NOW PLAYING", px + 9, cy + 8, Ui.DIM);
        if (track == null) {
            ui.text("No media session detected", px + 9, cy + 27, Ui.TEXT);
            ui.text("Start music on Android and enable its local bridge", px + 9, cy + 45,
                    Draw.argb(0xAAB6D8, 0.78f));
        } else {
            ui.text(ui.fit(track.title(), pw - 18), px + 9, cy + 25, Ui.TEXT);
            String artist = track.artist().isBlank() ? "Unknown artist" : track.artist();
            ui.text(ui.fit(artist + (track.album().isBlank() ? "" : " · " + track.album()),
                    pw - 18), px + 9, cy + 41, Ui.DIM);
            String status = track.playing() ? "Playing" : "Paused";
            String source = track.source().isBlank() ? "Android media" : track.source();
            String timing = formatTime(track.positionNowMs())
                    + (track.durationMs() > 0 ? " / " + formatTime(track.durationMs()) : "");
            ui.text(ui.fit(status + " · " + source + " · " + timing, pw - 18), px + 9, cy + 56,
                    track.playing() ? Ui.OK : Ui.DIM);
            int progressWidth = pw - 18;
            int filledWidth = track.durationMs() > 0
                    ? (int) (progressWidth * Math.min(1.0, (double) track.positionNowMs() / track.durationMs()) )
                    : 0;
            ui.card(px + 9, cy + 72, progressWidth, 3, 2, false);
            if (filledWidth > 0) ui.card(px + 9, cy + 72, filledWidth, 3, 2, true);
        }
        cy += 88;

        if (ui.button("lyrics:services-toggle", px, cy, pw, 25,
                showServices ? "Music services · Hide" : "Music services · Spotify + YouTube Music", true)) {
            showServices = !showServices;
        }
        cy += 30;
        if (showServices) {
        ui.text("SPOTIFY · ACCOUNT PLAYBACK", px + 3, cy + 2, Ui.DIM);
        cy += 17;
        StringBuilder spotifyClientId = ui.textField("lyrics:spotify-client-id", px, cy, pw - 76, 25,
                "Spotify Developer Client ID");
        if (spotifyClientId.isEmpty() && !SpotifyPlaybackBridge.clientId().isBlank()) {
            spotifyClientId.append(SpotifyPlaybackBridge.clientId());
        }
        if (ui.button("lyrics:spotify-connect", px + pw - 70, cy, 70, 25,
                SpotifyPlaybackBridge.busy() ? "Wait…" : "Connect", !SpotifyPlaybackBridge.busy())) {
            SpotifyPlaybackBridge.setClientId(spotifyClientId.toString());
            SpotifyPlaybackBridge.login();
        }
        cy += 29;
        String spotifyStatus = SpotifyPlaybackBridge.status();
        if (!spotifyStatus.isBlank()) {
            ui.text(ui.fit(spotifyStatus, pw - 6), px + 3, cy + 1, Ui.DIM);
            cy += 17;
        }
        if (ui.button("lyrics:spotify-devices-refresh", px, cy, pw, 23,
                SpotifyPlaybackBridge.busy() ? "Loading devices…" : "Refresh Spotify devices",
                SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy())) {
            SpotifyPlaybackBridge.refreshDevices();
        }
        cy += 27;
        if (ui.button("lyrics:spotify-playback-refresh", px, cy, pw, 22,
                SpotifyPlaybackBridge.busy() ? "Syncing playback…" : "Refresh now playing",
                SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy())) {
            SpotifyPlaybackBridge.refreshPlaybackState();
        }
        cy += 26;
        // Prefer the provider that is actively playing. Keep a paused Spotify
        // track as the fallback when YouTube Music is not actively playing.
        if (SpotifyPlaybackBridge.hasCurrentTrack()
                && (SpotifyPlaybackBridge.currentPlaying() || !AndroidYoutubePlayer.playing())) {
            ui.card(px, cy, pw, 48, 8, SpotifyPlaybackBridge.currentPlaying());
            ui.text("SPOTIFY NOW PLAYING", px + 8, cy + 5, Ui.DIM);
            ui.text(ui.fit(SpotifyPlaybackBridge.currentTitle(), pw - 16), px + 8, cy + 18, Ui.TEXT);
            String spotifyArtist = SpotifyPlaybackBridge.currentArtist();
            ui.text(ui.fit((spotifyArtist.isBlank() ? "Unknown artist" : spotifyArtist)
                    + " · " + (SpotifyPlaybackBridge.currentPlaying() ? "Playing" : "Paused")
                    + " · " + formatTime(SpotifyPlaybackBridge.currentProgressMs())
                    + " / " + formatTime(SpotifyPlaybackBridge.currentDurationMs()), pw - 16),
                    px + 8, cy + 33, Ui.DIM);
            cy += 54;
        }
        List<SpotifyPlaybackBridge.SpotifyDevice> spotifyDevices = SpotifyPlaybackBridge.devices();
        for (int i = 0; i < Math.min(6, spotifyDevices.size()); i++) {
            SpotifyPlaybackBridge.SpotifyDevice device = spotifyDevices.get(i);
            String deviceName = device.name().isBlank() ? device.type() : device.name();
            String label = (device.active() || device.id().equals(SpotifyPlaybackBridge.selectedDeviceId()))
                    ? "Active · " + deviceName : deviceName;
            if (ui.button("lyrics:spotify-device:" + i, px, cy, pw, 22,
                    ui.fit(label + "  ›", pw - 8), !SpotifyPlaybackBridge.busy())) {
                SpotifyPlaybackBridge.selectDevice(device);
            }
            cy += 25;
        }
        if (!spotifyDevices.isEmpty()) cy += 2;

        int spotifyControlGap = 4;
        int spotifyControlWidth = (pw - spotifyControlGap * 3) / 4;
        boolean spotifyControlsEnabled = SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy();
        String[] spotifyActions = {"previous", "resume", "pause", "next"};
        String[] spotifyLabels = {"|◀", "▶", "Ⅱ", "▶|"};
        for (int i = 0; i < spotifyActions.length; i++) {
            final String action = spotifyActions[i];
            if (ui.button("lyrics:spotify-control:" + action,
                    px + i * (spotifyControlWidth + spotifyControlGap), cy,
                    spotifyControlWidth, 23, spotifyLabels[i], spotifyControlsEnabled)) {
                SpotifyPlaybackBridge.controlPlayback(action);
            }
        }
        cy += 27;

        StringBuilder spotifyQuery = ui.textField("lyrics:spotify-search", px, cy, pw - 76, 25,
                "Search Spotify tracks");
        if (ui.button("lyrics:spotify-search-go", px + pw - 70, cy, 70, 25,
                SpotifyPlaybackBridge.busy() ? "Wait…" : "Search", SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy())) {
            SpotifyPlaybackBridge.searchTracks(spotifyQuery.toString());
        }
        cy += 29;
        List<SpotifyPlaybackBridge.SpotifyTrack> spotifyResults = SpotifyPlaybackBridge.searchResults();
        for (int i = 0; i < Math.min(8, spotifyResults.size()); i++) {
            SpotifyPlaybackBridge.SpotifyTrack item = spotifyResults.get(i);
            ui.card(px, cy, pw, 39, 7, false);
            ui.text(ui.fit(item.title(), pw - 16), px + 8, cy + 5, Ui.TEXT);
            String details = item.artist() + " · " + item.durationLabel();
            ui.text(ui.fit(details, pw - 16), px + 8, cy + 21, Ui.DIM);
            if (ui.button("lyrics:spotify-play:" + i, px + pw - 43, cy + 8, 35, 23, "▶",
                    SpotifyPlaybackBridge.connected() && !SpotifyPlaybackBridge.busy())) {
                SpotifyPlaybackBridge.playTrack(item);
            }
            cy += 43;
        }
        if (!spotifyResults.isEmpty()) cy += 2;

        ui.text("MUSIC HUB · YOUTUBE MUSIC", px + 3, cy + 2, Ui.DIM);
        cy += 17;
        StringBuilder musicQuery = ui.textField("lyrics:music-search", px, cy, pw - 76, 25,
                "Search songs or artists");
        if (ui.button("lyrics:music-search-go", px + pw - 70, cy, 70, 25,
                LyricsMusicHub.searching() ? "Queue" : "Search", true)) {
            LyricsMusicHub.searchYoutube(musicQuery.toString());
        }
        cy += 29;
        String musicStatus = LyricsMusicHub.status();
        if (!musicStatus.isBlank()) {
            ui.text(ui.fit(musicStatus, pw - 6), px + 3, cy + 1, Ui.DIM);
            cy += 17;
        }
        String youtubePlaybackStatus = AndroidYoutubePlayer.status();
        if (!youtubePlaybackStatus.isBlank()) {
            String queueLabel = " · Queue " + AndroidYoutubePlayer.queueSize();
            ui.text(ui.fit(youtubePlaybackStatus + queueLabel, pw - 6), px + 3, cy + 1, Ui.DIM);
            cy += 17;
        }
        if (!AndroidYoutubePlayer.title().isBlank()) {
            ui.text(ui.fit(AndroidYoutubePlayer.title(), pw - 6), px + 3, cy + 1, Ui.TEXT);
            cy += 16;
            if (!AndroidYoutubePlayer.artist().isBlank()) {
                ui.text(ui.fit(AndroidYoutubePlayer.artist(), pw - 6), px + 3, cy + 1, Ui.DIM);
                cy += 16;
            }
            long youtubeDuration = AndroidYoutubePlayer.durationMs();
            if (youtubeDuration > 0L) {
                int maxSeconds = (int) Math.min(Integer.MAX_VALUE, youtubeDuration / 1000L);
                int currentSeconds = (int) Math.min(maxSeconds, AndroidYoutubePlayer.positionMs() / 1000L);
                int selectedSeconds = ui.slider("lyrics:youtube-seek", px, cy, pw,
                        currentSeconds, 0, Math.max(1, maxSeconds));
                if (selectedSeconds != currentSeconds) AndroidYoutubePlayer.seekTo(selectedSeconds * 1000L);
                cy += 24;
            }
        }
        if (AndroidYoutubePlayer.playing()) {
            int controlGap = 5;
            int controlWidth = (pw - controlGap) / 2;
            if (ui.button("lyrics:youtube-pause", px, cy, controlWidth, 23, "Pause YouTube", true)) {
                AndroidYoutubePlayer.pause();
            }
            if (ui.button("lyrics:youtube-stop", px + controlWidth + controlGap, cy, controlWidth, 23, "Stop", true)) {
                AndroidYoutubePlayer.stop();
            }
            cy += 27;
        } else if (youtubePlaybackStatus.startsWith("Paused")) {
            int controlGap = 5;
            int controlWidth = (pw - controlGap) / 2;
            if (ui.button("lyrics:youtube-resume", px, cy, controlWidth, 23, "Resume YouTube", true)) {
                AndroidYoutubePlayer.resume();
            }
            if (ui.button("lyrics:youtube-stop", px + controlWidth + controlGap, cy, controlWidth, 23, "Stop", true)) {
                AndroidYoutubePlayer.stop();
            }
            cy += 27;
        }
        int queuedCount = AndroidYoutubePlayer.queueSize();
        if (queuedCount > 0) {
            int queueGap = 5;
            int queueButtonWidth = (pw - queueGap) / 2;
            if (ui.button("lyrics:youtube-skip", px, cy, queueButtonWidth, 22, "Next queued", true)) {
                AndroidYoutubePlayer.skipCurrent();
            }
            if (ui.button("lyrics:youtube-clear-queue", px + queueButtonWidth + queueGap, cy,
                    queueButtonWidth, 22, "Clear queue", true)) {
                AndroidYoutubePlayer.clearQueue();
            }
            cy += 26;
        }
        int modeGap = 5;
        int modeButtonWidth = (pw - modeGap) / 2;
        String shuffleLabel = "Shuffle · " + (AndroidYoutubePlayer.shuffleEnabled() ? "On" : "Off");
        if (ui.button("lyrics:youtube-shuffle", px, cy, modeButtonWidth, 22, shuffleLabel, true)) {
            AndroidYoutubePlayer.toggleShuffle();
        }
        String youtubeRepeatLabel = switch (AndroidYoutubePlayer.repeatMode()) {
            case 1 -> "Repeat · One";
            case 2 -> "Repeat · All";
            default -> "Repeat · Off";
        };
        if (ui.button("lyrics:youtube-repeat", px + modeButtonWidth + modeGap, cy,
                modeButtonWidth, 22, youtubeRepeatLabel, true)) {
            AndroidYoutubePlayer.cycleRepeatMode();
        }
        cy += 26;
        List<LyricsMusicHub.CatalogTrack> musicResults = LyricsMusicHub.youtubeResults();
        int shownMusicResults = Math.min(8, musicResults.size());
        for (int i = 0; i < shownMusicResults; i++) {
            LyricsMusicHub.CatalogTrack item = musicResults.get(i);
            ui.card(px, cy, pw, 39, 7, false);
            ui.text(ui.fit(item.title(), pw - 58), px + 8, cy + 6, Ui.TEXT);
            String details = item.artist().isBlank() ? item.durationLabel()
                    : item.artist() + " · " + item.durationLabel();
            ui.text(ui.fit(details, pw - 58), px + 8, cy + 22, Ui.DIM);
            int playWidth = 37;
            int queueWidth = 32;
            if (ui.button("lyrics:youtube-play:" + i, px + pw - 77, cy + 8, playWidth, 23, "▶", true)) {
                AndroidYoutubePlayer.play(item);
            }
            if (ui.button("lyrics:youtube-queue:" + i, px + pw - 36, cy + 8, queueWidth, 23, "+", true)) {
                AndroidYoutubePlayer.enqueue(item);
            }
            cy += 43;
        }
        if (!musicResults.isEmpty()) cy += 3;

        if (track != null) {
            int buttonGap = 5;
            int buttonWidth = (pw - buttonGap * 2) / 3;
            if (ui.button("lyrics:previous", px, cy, buttonWidth, 24, "Previous", false)) {
                NebulaClient.lyricsMobileBridge().previous();
            }
            if (ui.button("lyrics:play-pause", px + buttonWidth + buttonGap, cy, buttonWidth, 24,
                    track.playing() ? "Pause" : "Play", true)) {
                NebulaClient.lyricsMobileBridge().playPause();
            }
            if (ui.button("lyrics:next", px + (buttonWidth + buttonGap) * 2, cy, buttonWidth, 24, "Next", false)) {
                NebulaClient.lyricsMobileBridge().next();
            }
            cy += 30;

            if (track.durationMs() > 0L) {
                int durationSeconds = (int) Math.min(Integer.MAX_VALUE, track.durationMs() / 1000L);
                int currentSeconds = (int) Math.min(durationSeconds, track.positionNowMs() / 1000L);
                int selectedSeconds = ui.slider("lyrics:seek", px, cy, pw, currentSeconds, 0, durationSeconds);
                if (selectedSeconds != currentSeconds) {
                    NebulaClient.lyricsMobileBridge().seek(selectedSeconds * 1000L);
                }
                cy += 25;
            }
            int repeatMode = NebulaClient.lyricsMobileBridge().repeatMode();
            String repeatLabel = switch (repeatMode) {
                case 1 -> "Repeat · All";
                case 2 -> "Repeat · One";
                default -> "Repeat · Off";
            };
            if (ui.button("lyrics:repeat", px, cy, pw, 22, repeatLabel + "  ↻", false)) {
                NebulaClient.lyricsMobileBridge().cycleRepeatMode();
            }
            cy += 28;
            int lyricOffset = NebulaConfig.get().lyricsSongOffsets == null ? 0
                    : NebulaConfig.get().lyricsSongOffsets.getOrDefault(track.identityKey(), 0);
            ui.text("Lyric timing · " + (lyricOffset > 0 ? "+" : "") + lyricOffset + " ms",
                    px + 3, cy + 2, Ui.DIM);
            cy += 15;
            int offsetButtonWidth = (pw - 5) / 2;
            if (ui.button("lyrics:offset-minus", px, cy, offsetButtonWidth, 22, "- 100 ms", false)) {
                setTrackOffset(track, lyricOffset - 100);
            }
            if (ui.button("lyrics:offset-plus", px + offsetButtonWidth + 5, cy, offsetButtonWidth, 22, "+ 100 ms", false)) {
                setTrackOffset(track, lyricOffset + 100);
            }
            cy += 28;
            if (result != null && result.document() != null && result.document().synchronizedLyrics()) {
                if (ui.button("lyrics:sync-current", px, cy, pw, 22, "Sync to nearest lyric line", false)) {
                    long rawPosition = track.positionNowMs();
                    long nearestTime = rawPosition;
                    long bestDistance = Long.MAX_VALUE;
                    for (LyricLine candidate : result.document().lines()) {
                        if (candidate.text().isBlank()) continue;
                        long distance = Math.abs(candidate.timeMs() - rawPosition);
                        if (distance < bestDistance) {
                            bestDistance = distance;
                            nearestTime = candidate.timeMs();
                        }
                    }
                    setTrackOffset(track, (int) Math.max(-15_000L, Math.min(15_000L, nearestTime - rawPosition)));
                }
                cy += 28;
            }
        }

        }

        if (ui.button("lyrics:advanced-toggle", px, cy, pw, 25,
                showAdvanced ? "Lyrics appearance · Hide settings" : "Lyrics appearance · Customize", true)) {
            showAdvanced = !showAdvanced;
        }
        cy += 30;
        if (showAdvanced) {
        boolean lyricsHud = NebulaConfig.get().moduleStates.getOrDefault("lyrics_hud", true);
        ui.card(px, cy, pw, 25, 7, lyricsHud);
        ui.text("In-game Lyrics HUD", px + 8, cy + 8, Ui.TEXT);
        boolean nextLyricsHud = ui.toggle("lyrics:hud", px + pw - 29, cy + 5, lyricsHud);
        if (nextLyricsHud != lyricsHud) {
            NebulaConfig.get().moduleStates.put("lyrics_hud", nextLyricsHud);
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        String[] styles = {"SKY", "FLOATING", "SCREEN", "WALL", "WORLD_3D",
                "KINETIC", "COLLAGE_POP", "STICKER_PULSE", "SPARKLE_DRIFT"};
        String activeStyle = NebulaConfig.get().lyricsStyle == null ? "SKY"
                : NebulaConfig.get().lyricsStyle.toUpperCase(java.util.Locale.ROOT);
        if (ui.button("lyrics:style", px, cy, pw, 25, "Visual style · " + activeStyle + "  ›", false)) {
            int index = 0;
            for (int i = 0; i < styles.length; i++) if (styles[i].equals(activeStyle)) index = i;
            NebulaConfig.get().lyricsStyle = styles[(index + 1) % styles.length];
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        int textScale = Math.max(60, Math.min(160, NebulaConfig.get().lyricsTextScale));
        ui.text("Text size · " + textScale + "%", px + 3, cy + 2, Ui.DIM);
        cy += 15;
        int selectedScale = ui.slider("lyrics:text-scale", px, cy, pw, textScale, 60, 160);
        if (selectedScale != textScale) {
            NebulaConfig.get().lyricsTextScale = selectedScale;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 24;

        int worldDistance = Math.max(2, Math.min(8, NebulaConfig.get().lyricsWorldDistance));
        ui.text("World lyric distance · " + worldDistance + " blocks", px + 3, cy + 2, Ui.DIM);
        cy += 15;
        int selectedWorldDistance = ui.slider("lyrics:world-distance", px, cy, pw, worldDistance, 2, 8);
        if (selectedWorldDistance != worldDistance) {
            NebulaConfig.get().lyricsWorldDistance = selectedWorldDistance;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 24;
        int opacity = NebulaConfig.get().lyricsOpacity;
        ui.text("Lyrics opacity · " + opacity + "%", px + 3, cy + 2, Ui.DIM);
        cy += 15;
        int selectedOpacity = ui.slider("lyrics:opacity", px, cy, pw, opacity, 20, 100);
        if (selectedOpacity != opacity) {
            NebulaConfig.get().lyricsOpacity = selectedOpacity;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 24;

        boolean lyricsGlow = NebulaConfig.get().lyricsGlow;
        ui.card(px, cy, pw, 25, 7, lyricsGlow);
        ui.text("Lyrics glow", px + 8, cy + 8, Ui.TEXT);
        boolean nextLyricsGlow = ui.toggle("lyrics:glow", px + pw - 29, cy + 5, lyricsGlow);
        if (nextLyricsGlow != lyricsGlow) {
            NebulaConfig.get().lyricsGlow = nextLyricsGlow;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        if (lyricsGlow) {
            int glowStrength = NebulaConfig.get().lyricsGlowStrength;
            ui.text("Glow strength · " + glowStrength + "%", px + 3, cy + 2, Ui.DIM);
            cy += 15;
            int selectedGlowStrength = ui.slider("lyrics:glow-strength", px, cy, pw, glowStrength, 20, 250);
            if (selectedGlowStrength != glowStrength) {
                NebulaConfig.get().lyricsGlowStrength = selectedGlowStrength;
                if (NebulaConfig.get().autoSave) NebulaConfig.save();
            }
            cy += 24;
        }

        boolean beatPulse = NebulaConfig.get().lyricsBeatPulse;
        ui.card(px, cy, pw, 25, 7, beatPulse);
        ui.text("Beat-synced animation", px + 8, cy + 8, Ui.TEXT);
        boolean nextBeatPulse = ui.toggle("lyrics:beat-pulse", px + pw - 29, cy + 5, beatPulse);
        if (nextBeatPulse != beatPulse) {
            NebulaConfig.get().lyricsBeatPulse = nextBeatPulse;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        boolean beatGlow = NebulaConfig.get().lyricsBeatGlow;
        ui.card(px, cy, pw, 25, 7, beatGlow);
        ui.text("Beat-reactive glow color", px + 8, cy + 8, Ui.TEXT);
        boolean nextBeatGlow = ui.toggle("lyrics:beat-glow", px + pw - 29, cy + 5, beatGlow);
        if (nextBeatGlow != beatGlow) {
            NebulaConfig.get().lyricsBeatGlow = nextBeatGlow;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        boolean songIntroFx = NebulaConfig.get().lyricsSongIntroFx;
        ui.card(px, cy, pw, 25, 7, songIntroFx);
        ui.text("Song intro fade", px + 8, cy + 8, Ui.TEXT);
        boolean nextSongIntroFx = ui.toggle("lyrics:song-intro", px + pw - 29, cy + 5, songIntroFx);
        if (nextSongIntroFx != songIntroFx) {
            NebulaConfig.get().lyricsSongIntroFx = nextSongIntroFx;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        boolean musicNotes = NebulaConfig.get().lyricsMusicNotes;
        ui.card(px, cy, pw, 25, 7, musicNotes);
        ui.text("Music notes when lyrics unavailable", px + 8, cy + 8, Ui.TEXT);
        boolean nextMusicNotes = ui.toggle("lyrics:music-notes", px + pw - 29, cy + 5, musicNotes);
        if (nextMusicNotes != musicNotes) {
            NebulaConfig.get().lyricsMusicNotes = nextMusicNotes;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        boolean foxWisps = NebulaConfig.get().lyricsFoxWisps;
        ui.card(px, cy, pw, 25, 7, foxWisps);
        ui.text("Orbiting fox wisps", px + 8, cy + 8, Ui.TEXT);
        boolean nextFoxWisps = ui.toggle("lyrics:fox-wisps", px + pw - 29, cy + 5, foxWisps);
        if (nextFoxWisps != foxWisps) {
            NebulaConfig.get().lyricsFoxWisps = nextFoxWisps;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        boolean cascadeExit = NebulaConfig.get().lyricsCascadeExit;
        ui.card(px, cy, pw, 25, 7, cascadeExit);
        ui.text("Cascade lyric exit", px + 8, cy + 8, Ui.TEXT);
        boolean nextCascadeExit = ui.toggle("lyrics:cascade-exit", px + pw - 29, cy + 5, cascadeExit);
        if (nextCascadeExit != cascadeExit) {
            NebulaConfig.get().lyricsCascadeExit = nextCascadeExit;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;
        int accent = NebulaConfig.get().lyricsAccentColor;
        int hue = rgbToHue(accent);
        ui.text("Accent hue · " + hue + "°", px + 3, cy + 2, Ui.DIM);
        cy += 15;
        int selectedHue = ui.slider("lyrics:accent-hue", px, cy, pw, hue, 0, 360);
        if (selectedHue != hue) {
            NebulaConfig.get().lyricsAccentColor = hsvToRgb(selectedHue, 0.42f, 1.0f);
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 24;

        dev.nebula.client.font.NebulaFont[] lyricFonts = dev.nebula.client.font.NebulaFont.values();
        String selectedLyricsFont = NebulaConfig.get().lyricsFontId == null ? "poppins"
                : NebulaConfig.get().lyricsFontId;
        dev.nebula.client.font.NebulaFont currentLyricsFont =
                dev.nebula.client.font.NebulaFont.byId(selectedLyricsFont);
        if (ui.button("lyrics:font", px, cy, pw, 25,
                "Lyrics font · " + currentLyricsFont.display + "  ›", false)) {
            int fontIndex = 0;
            for (int i = 0; i < lyricFonts.length; i++) {
                if (lyricFonts[i] == currentLyricsFont) fontIndex = i;
            }
            NebulaConfig.get().lyricsFontId = lyricFonts[(fontIndex + 1) % lyricFonts.length].id;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        boolean allCaps = NebulaConfig.get().lyricsAllCaps;
        ui.card(px, cy, pw, 25, 7, allCaps);
        ui.text("Lyrics in ALL CAPS", px + 8, cy + 8, Ui.TEXT);
        boolean nextAllCaps = ui.toggle("lyrics:all-caps", px + pw - 29, cy + 5, allCaps);
        if (nextAllCaps != allCaps) {
            NebulaConfig.get().lyricsAllCaps = nextAllCaps;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        boolean animations = NebulaConfig.get().lyricsStyleAnimation;
        ui.card(px, cy, pw, 25, 7, animations);
        ui.text("Style animations", px + 8, cy + 8, Ui.TEXT);
        boolean nextAnimations = ui.toggle("lyrics:style-animations", px + pw - 29, cy + 5, animations);
        if (nextAnimations != animations) {
            NebulaConfig.get().lyricsStyleAnimation = nextAnimations;
            if (NebulaConfig.get().autoSave) NebulaConfig.save();
        }
        cy += 31;

        }

        cy = ui.section("Lyrics", px, cy, pw);
        if (track == null) {
            cy = ui.paragraph("Lyrics will appear here when a supported Android media session is detected.",
                    px + 2, cy, pw - 4, Ui.DIM);
        } else if (result == null || result.trackKey().isEmpty() || !result.trackKey().equals(track.identityKey())) {
            cy = statusCard(ui, px, cy, pw, "Waiting for track lookup", "The current media track is being matched.");
        } else if (result.state() == LyricsFetchState.SEARCHING) {
            cy = statusCard(ui, px, cy, pw, "Searching lyric providers", "Checking LRCLIB, NetEase rich-sync, then Musixmatch.");
        } else if (result.state() == LyricsFetchState.NOT_FOUND) {
            cy = statusCard(ui, px, cy, pw, "Lyrics not found", result.message());
            if (ui.button("lyrics:retry-lookup", px, cy, pw, 22, "Retry lyric search", true)) {
                NebulaClient.lyricsLookup().retry(track);
            }
            cy += 26;
        } else if (result.state() == LyricsFetchState.ERROR) {
            cy = statusCard(ui, px, cy, pw, "Lookup unavailable", result.message());
            if (ui.button("lyrics:retry-lookup", px, cy, pw, 22, "Retry lyric search", true)) {
                NebulaClient.lyricsLookup().retry(track);
            }
            cy += 26;
        } else {
            LyricsDocument document = result.document();
            if (document.isEmpty()) {
                cy = statusCard(ui, px, cy, pw, "No lyric lines", "The provider returned an empty document.");
                if (ui.button("lyrics:retry-lookup", px, cy, pw, 22, "Retry lyric search", true)) {
                    NebulaClient.lyricsLookup().retry(track);
                }
                cy += 26;
            } else {
                if (document.wordSynchronized()) {
                    ui.chip("Word-synced · " + document.source(), px + 2, cy, true);
                    cy += 23;
                } else if (document.synchronizedLyrics()) {
                    ui.chip("Line-synced · " + document.source(), px + 2, cy, false);
                    cy += 23;
                }
                if (document.synchronizedLyrics()) {
                    int offset = NebulaConfig.get().lyricsSongOffsets == null ? 0
                            : NebulaConfig.get().lyricsSongOffsets.getOrDefault(track.identityKey(), 0);
                    long position = Math.max(0L, track.positionNowMs() + offset);
                    int active = document.activeIndex(position);
                    List<LyricLine> lines = document.window(position, 3, 5);
                    for (LyricLine line : lines) {
                        boolean selected = active >= 0 && line == document.activeLine(position);
                        ui.card(px, cy, pw, selected ? 30 : 25, 7, selected);
                        ui.text(ui.fit(dev.nebula.client.visual.lyrics.LyricsText.display(line.text()), pw - 16), px + 8, cy + (selected ? 9 : 7),
                                selected ? Ui.TEXT : Ui.DIM);
                        cy += selected ? 34 : 28;
                    }
                } else {
                    ui.chip("Plain lyrics · not time-synced", px + 2, cy, false);
                    cy += 23;
                    for (LyricLine line : document.lines()) {
                        cy = ui.paragraph(line.text(), px + 4, cy, pw - 8, Ui.TEXT);
                        cy += 2;
                    }
                }
                cy += 4;
                ui.text("Source: " + document.source(), px + 3, cy, Ui.DIM);
                cy += 18;
            }
        }

        cy = ui.section("Bridge status", px, cy + 4, pw);
        ui.card(px, cy, pw, 43, 8, track != null);
        ui.text("Local endpoint", px + 8, cy + 6, Ui.DIM);
        ui.text("127.0.0.1:8765 (commands + track receiver)", px + 8, cy + 21, Ui.TEXT);
        cy += 50;
        cy = ui.paragraph("The media bridge is optional. Lyrics lookup checks the local cache first, then LRCLIB, NetEase YRC/LRC, and Musixmatch rich-sync/subtitles. If no compatible bridge is running in Zalith, the page stays idle.",
                px + 2, cy, pw - 4, Ui.DIM);
        cy += 5;

        List<dev.nebula.client.visual.lyrics.LyricsMobileBridge.TrackHistory> history =
                NebulaClient.lyricsMobileBridge().history();
        cy = ui.section("Recently played", px, cy + 3, pw);
        if (history.isEmpty()) {
            cy = ui.paragraph("Tracks will appear here as your Android media session changes.",
                    px + 2, cy, pw - 4, Ui.DIM);
        } else {
            int shown = Math.min(5, history.size());
            for (int i = 0; i < shown; i++) {
                var item = history.get(i);
                ui.card(px, cy, pw, 30, 7, false);
                ui.text(ui.fit(item.title(), pw - 16), px + 8, cy + 5, Ui.TEXT);
                String subtitle = item.artist().isBlank() ? item.source() : item.artist();
                ui.text(ui.fit(subtitle, pw - 16), px + 8, cy + 18, Ui.DIM);
                cy += 34;
            }
        }

        ui.endScroll(id, x, y, w, h, cy);
    }

    /**
     * Uses the in-client players as the primary lyric clock, then falls back to
     * the Android media-session bridge. This keeps Spotify and YouTube playback
     * on the same lookup/highlight path as external Android media.
     */
    private static LyricsTrack currentLyricsTrack() {
        if (SpotifyPlaybackBridge.hasCurrentTrack()) {
            return new LyricsTrack(SpotifyPlaybackBridge.currentTitle(),
                    SpotifyPlaybackBridge.currentArtist(), "", "Spotify",
                    SpotifyPlaybackBridge.currentDurationMs(),
                    SpotifyPlaybackBridge.currentProgressMs(), System.nanoTime(),
                    SpotifyPlaybackBridge.currentPlaying());
        }
        String youtubeTitle = AndroidYoutubePlayer.title();
        if (!youtubeTitle.isBlank()) {
            return new LyricsTrack(youtubeTitle, AndroidYoutubePlayer.artist(), "",
                    "YouTube Music", AndroidYoutubePlayer.durationMs(),
                    AndroidYoutubePlayer.positionMs(), System.nanoTime(),
                    AndroidYoutubePlayer.playing());
        }
        return NebulaClient.lyricsMobileBridge().latest();
    }

    private static int rgbToHue(int rgb) {
        float r = ((rgb >> 16) & 255) / 255.0f;
        float g = ((rgb >> 8) & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float delta = max - min;
        if (delta == 0.0f) return 0;
        float hue;
        if (max == r) hue = ((g - b) / delta) % 6.0f;
        else if (max == g) hue = (b - r) / delta + 2.0f;
        else hue = (r - g) / delta + 4.0f;
        return Math.round((hue * 60.0f + 360.0f) % 360.0f);
    }

    private static int hsvToRgb(int hue, float saturation, float value) {
        float h = (hue % 360) / 60.0f;
        float c = value * saturation;
        float x = c * (1.0f - Math.abs(h % 2.0f - 1.0f));
        float m = value - c;
        float r, g, b;
        if (h < 1.0f) { r = c; g = x; b = 0.0f; }
        else if (h < 2.0f) { r = x; g = c; b = 0.0f; }
        else if (h < 3.0f) { r = 0.0f; g = c; b = x; }
        else if (h < 4.0f) { r = 0.0f; g = x; b = c; }
        else if (h < 5.0f) { r = x; g = 0.0f; b = c; }
        else { r = c; g = 0.0f; b = x; }
        return (Math.round((r + m) * 255.0f) << 16)
                | (Math.round((g + m) * 255.0f) << 8)
                | Math.round((b + m) * 255.0f);
    }

    private static void setTrackOffset(LyricsTrack track, int offset) {
        NebulaConfig config = NebulaConfig.get();
        if (config.lyricsSongOffsets == null) config.lyricsSongOffsets = new java.util.LinkedHashMap<>();
        int bounded = Math.max(-15_000, Math.min(15_000, offset));
        if (bounded == 0) config.lyricsSongOffsets.remove(track.identityKey());
        else config.lyricsSongOffsets.put(track.identityKey(), bounded);
        if (config.autoSave) NebulaConfig.save();
    }

    private static String formatTime(long millis) {
        long seconds = Math.max(0L, millis) / 1000L;
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }

    private static int statusCard(Ui ui, int x, int y, int w, String title, String detail) {
        ui.card(x, y, w, 43, 8, false);
        ui.text(ui.fit(title, w - 16), x + 8, y + 6, Ui.TEXT);
        ui.text(ui.fit(detail == null || detail.isBlank() ? " " : detail, w - 16),
                x + 8, y + 22, Ui.DIM);
        return y + 51;
    }
}
