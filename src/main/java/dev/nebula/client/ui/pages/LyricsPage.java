package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.NebulaClient;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.visual.lyrics.LyricsMusicHub;
import dev.nebula.client.visual.lyrics.AndroidYoutubePlayer;
import dev.nebula.client.visual.lyrics.SpotifyPlaybackBridge;
import dev.nebula.client.visual.lyrics.LyricsMobileBridge;
import dev.nebula.client.visual.lyrics.LyricsTrack;
import dev.nebula.client.visual.lyrics.LyricsLookupService;
import dev.nebula.client.visual.lyrics.LyricsLookupResult;
import dev.nebula.client.visual.lyrics.LyricsDocument;
import dev.nebula.client.visual.lyrics.LyricsFetchState;
import dev.nebula.client.visual.lyrics.LyricLine;
import dev.nebula.client.visual.lyrics.LyricWord;
import dev.nebula.client.visual.lyrics.ZymuPlaylistStore;

/**
 * LyricsZymu-style player hub ported into Nebula's existing page slot.
 * The five-panel navigation and source separation follow PlayerScreen:
 * Lyrics, Spotify, YouTube Music, phone music, and Queue.
 */
public final class LyricsPage {
    private static int panelTab;
    private static int lyricsSubTab;
    private static boolean localPlaylistView;
    private static int youtubeGenreIndex;
    private static int youtubePage;
    private static int playlistGenreFilterIndex;
    private static String youtubeDiscoveryQuery = "";
    private static int spotifyGenreIndex;
    private static int spotifyPage;
    private static int spotifyDevicePage;
    private static String spotifyDiscoveryQuery = "";
    private static final LyricsLookupService lyricsLookup = new LyricsLookupService();

    private static LyricsMobileBridge mobileBridge() {
        return NebulaClient.lyricsMobileBridge();
    }
    private static final String[] TABS = {"Lyrics", "Spotify", "YT Music", "Musik HP", "Queue"};
    private static final String[] TAB_IDS = {"lyrics", "spotify", "ytmusic", "phone", "queue"};

    private LyricsPage() {}

    public static void render(Ui ui, UiState state, int x, int y, int w, int h) {
        int left = x + 4;
        int width = Math.max(120, w - 8);
        int top = y + 4;
        ui.card(left, top, width, h - 8, 10, false);

        ui.text("PLAYER HUB", left + 14, top + 10, Ui.TEXT);
        ui.text("LyricsZymu layout · Nebula player", left + 14, top + 25, Ui.DIM);

        int tabsY = top + 43;
        int gap = 4;
        int tabW = Math.max(42, (width - 28 - gap * 4) / 5);
        for (int i = 0; i < TABS.length; i++) {
            int tx = left + 12 + i * (tabW + gap);
            if (ui.button("lyrics.tab." + TAB_IDS[i], tx, tabsY, tabW, 23, TABS[i], panelTab == i)) {
                panelTab = i;
            }
        }

        int contentY = tabsY + 34;
        int contentH = Math.max(48, top + h - 20 - contentY);
        switch (panelTab) {
            case 0 -> drawLyrics(ui, left + 12, contentY, width - 24, contentH);
            case 1 -> drawSpotify(ui, state, left + 12, contentY, width - 24, contentH);
            case 2 -> drawYoutube(ui, left + 12, contentY, width - 24, contentH);
            case 3 -> drawPhone(ui, left + 12, contentY, width - 24, contentH);
            case 4 -> drawQueue(ui, left + 12, contentY, width - 24, contentH);
            default -> panelTab = 0;
        }
    }

    private static void drawLyrics(Ui ui, int x, int y, int w, int h) {
        int subW = Math.max(40, (w - 16) / 5);
        if (ui.button("lyrics.sub.live", x + 2, y, subW, 21, "Lyrics", lyricsSubTab == 0)) lyricsSubTab = 0;
        if (ui.button("lyrics.sub.style", x + 6 + subW, y, subW, 21, "Style", lyricsSubTab == 1)) lyricsSubTab = 1;
        if (ui.button("lyrics.sub.display", x + 10 + subW * 2, y, subW, 21, "Display", lyricsSubTab == 2)) lyricsSubTab = 2;
        if (ui.button("lyrics.sub.hud", x + 14 + subW * 3, y, subW, 21, "HUD", lyricsSubTab == 3)) lyricsSubTab = 3;
        y += 28;
        h -= 28;
        if (lyricsSubTab == 1) {
            drawLyricsStyleSettings(ui, x, y, w, h);
            return;
        }
        if (lyricsSubTab == 2) {
            drawLyricsDisplaySettings(ui, x, y, w, h);
            return;
        }
        if (lyricsSubTab == 3) {
            drawLyricsExtraHudSettings(ui, x, y, w, h);
            return;
        }
        LyricsTrack track = currentTrack();
        if (track == null || track.isEmpty()) {
            lyricsLookup.clear();
            ui.card(x, y, w, Math.min(92, h), 8, true);
            ui.text("Belum ada lagu diputar", x + 12, y + 16, Ui.TEXT);
            ui.text("Putar lagu melalui Spotify, YouTube Music, atau tab Musik HP.", x + 12, y + 37, Ui.DIM);
            ui.text("Lirik akan dicari otomatis saat metadata lagu tersedia.", x + 12, y + 55, Ui.DIM);
            return;
        }

        lyricsLookup.request(track);
        LyricsLookupResult result = lyricsLookup.latest();
        LyricsDocument document = result.document();
        long position = track.positionNowMs();
        int headerH = Math.min(76, h);
        ui.card(x, y, w, headerH, 8, true);
        ui.text(ui.fit(track.title(), w - 24), x + 12, y + 12, Ui.TEXT);
        ui.text(ui.fit(track.artist() + " · " + track.source(), w - 24), x + 12, y + 30, Ui.DIM);
        String time = formatTime(position) + (track.durationMs() > 0 ? " / " + formatTime(track.durationMs()) : "");
        ui.text(ui.fit(time + " · " + result.state().name().replace('_', ' '), w - 24), x + 12, y + 49, Ui.DIM);

        int controlsY = y + headerH + 5;
        int bw = Math.min(82, Math.max(54, (w - 18) / 3));
        if (ui.button("lyrics.lookup.retry", x + 2, controlsY, bw, 21, "Refresh Lyrics", false)) {
            lyricsLookup.retry(track);
        }
        if (ui.button("lyrics.lookup.prev", x + 8 + bw, controlsY, bw, 21, "Prev", false)) controlCurrent("previous");
        if (ui.button("lyrics.lookup.next", x + 14 + bw * 2, controlsY, bw, 21, "Next", false)) controlCurrent("next");

        int listY = controlsY + 30;
        if (result.state() == LyricsFetchState.SEARCHING) {
            ui.text("Mencari lirik tersinkronisasi…", x + 4, listY + 8, Ui.DIM);
            return;
        }
        if (document.isEmpty()) {
            String message = result.state() == LyricsFetchState.ERROR
                    ? "Gagal mengambil lirik: " + result.message()
                    : "Lirik belum ditemukan untuk lagu ini.";
            ui.text(ui.fit(message, w - 8), x + 4, listY + 8, Ui.DIM);
            return;
        }

        ui.text(document.source() + (document.wordSynchronized() ? " · Word Sync" :
                document.synchronizedLyrics() ? " · Synced" : " · Plain Lyrics"), x + 4, listY, Ui.DIM);
        int lyricY = listY + 20;
        if (!document.synchronizedLyrics()) {
            for (int i = 0; i < Math.min(document.lines().size(), Math.max(1, (y + h - lyricY) / 19)); i++) {
                ui.text(ui.fit(document.lines().get(i).text(), w - 12), x + 6, lyricY + i * 19, Ui.TEXT);
            }
            return;
        }

        int active = document.activeIndex(position);
        LyricLine activeLine = document.activeLine(position);
        var window = document.window(position, 2, 4);
        int rowH = 22;
        for (int i = 0; i < window.size(); i++) {
            LyricLine line = window.get(i);
            boolean current = activeLine != null && line.timeMs() == activeLine.timeMs();
            int color = current ? Ui.TEXT : Ui.DIM;
            String prefix = current ? "› " : "  ";
            int lineX = x + 6;
            int lineY = lyricY + i * rowH;
            if (current && line.wordSynchronized()) {
                drawKaraokeLine(ui, line, position, lineX, lineY, w - 16);
            } else {
                ui.text(ui.fit(prefix + line.text(), w - 16), lineX, lineY, color);
            }
        }
        if (window.isEmpty() && active < 0) {
            ui.text("Lirik tersinkronisasi siap; menunggu baris pertama…", x + 6, lyricY, Ui.DIM);
        }
    }

    private static void drawLyricsExtraHudSettings(Ui ui, int x, int y, int w, int h) {
        var cfg = ui.cfg;
        ui.text("EXTRA HUD · LIVE GAME STATUS", x + 3, y + 3, Ui.TEXT);
        ui.text("Controls save to Nebula config and render in-game.", x + 3, y + 17, Ui.DIM);
        int left = x + 4;
        int right = x + Math.max(132, w / 2);
        int row = y + 39;
        hudSetting(ui, "lyrics.hud.enabled", "Extra HUD", cfg.lyricsExtraHudEnabled, left, row, v -> cfg.lyricsExtraHudEnabled = v);
        hudSetting(ui, "lyrics.hud.coords", "Coordinates", cfg.lyricsExtraHudCoords, right, row, v -> cfg.lyricsExtraHudCoords = v);
        row += 27;
        hudSetting(ui, "lyrics.hud.item", "Held item", cfg.lyricsExtraHudHeldItem, left, row, v -> cfg.lyricsExtraHudHeldItem = v);
        hudSetting(ui, "lyrics.hud.status", "Player status", cfg.lyricsExtraHudPlayerStatus, right, row, v -> cfg.lyricsExtraHudPlayerStatus = v);
        row += 27;
        hudSetting(ui, "lyrics.hud.xp", "XP progress", cfg.lyricsExtraHudXp, left, row, v -> cfg.lyricsExtraHudXp = v);
        hudSetting(ui, "lyrics.hud.armor", "Armor", cfg.lyricsExtraHudArmor, right, row, v -> cfg.lyricsExtraHudArmor = v);
    }

    private static void hudSetting(Ui ui, String id, String label, boolean value, int x, int y,
                                   java.util.function.Consumer<Boolean> setter) {
        ui.text(label, x, y + 2, Ui.TEXT);
        boolean next = ui.toggle(id, x + 82, y + 2, value);
        if (next != value) {
            setter.accept(next);
            NebulaConfig.save();
        }
    }

    private static void drawLyricsStyleSettings(Ui ui, int x, int y, int w, int h) {
        var cfg = ui.cfg;
        ui.text("LYRICS STYLE", x + 3, y + 3, Ui.TEXT);
        String[] styles = {"FLOATING", "SKY", "WORLD_3D", "KINETIC", "COLLAGE_POP", "STICKER_PULSE", "SPARKLE_DRIFT"};
        int columns = w < 260 ? 2 : 3;
        int gap = 4;
        int bw = Math.max(64, (w - gap * (columns - 1) - 4) / columns);
        int rowY = y + 22;
        for (int i = 0; i < styles.length; i++) {
            int col = i % columns;
            int row = i / columns;
            String style = styles[i];
            if (ui.button("lyrics.style." + style, x + 2 + col * (bw + gap), rowY + row * 25,
                    bw, 21, style.replace('_', ' '), style.equalsIgnoreCase(cfg.lyricsStyle))) {
                cfg.lyricsStyle = style;
                NebulaConfig.save();
            }
        }
        int controlsY = rowY + ((styles.length + columns - 1) / columns) * 25 + 5;
        ui.text("Text scale  " + cfg.lyricsTextScale + "%", x + 3, controlsY, Ui.DIM);
        int scale = ui.slider("lyrics.style.scale", x + 112, controlsY + 2, Math.max(60, w - 120),
                cfg.lyricsTextScale, 60, 160);
        if (scale != cfg.lyricsTextScale) { cfg.lyricsTextScale = scale; NebulaConfig.save(); }
        controlsY += 25;
        ui.text("Accent color", x + 3, controlsY + 2, Ui.DIM);
        if (ui.button("lyrics.style.accent.prev", x + 112, controlsY - 2, 28, 20, "−", false)) {
            cfg.lyricsAccentColor = nextLyricsAccent(cfg.lyricsAccentColor, -1); NebulaConfig.save();
        }
        ui.card(x + 145, controlsY, 54, 16, 5, false);
        ui.g.fill(x + 148, controlsY + 3, x + 196, controlsY + 13, cfg.lyricsAccentColor);
        if (ui.button("lyrics.style.accent.next", x + 203, controlsY - 2, 28, 20, "+", false)) {
            cfg.lyricsAccentColor = nextLyricsAccent(cfg.lyricsAccentColor, 1); NebulaConfig.save();
        }
        controlsY += 27;
        ui.text("World distance  " + cfg.lyricsWorldDistance + " blocks", x + 3, controlsY, Ui.DIM);
        int distance = ui.slider("lyrics.style.distance", x + 145, controlsY + 2, Math.max(45, w - 153),
                cfg.lyricsWorldDistance, 2, 8);
        if (distance != cfg.lyricsWorldDistance) { cfg.lyricsWorldDistance = distance; NebulaConfig.save(); }
        controlsY += 25;
        if (ui.button("lyrics.style.orientation", x + 2, controlsY, Math.min(150, w - 4), 21,
                "Anchor: " + cfg.lyricsWorldOrientation, false)) {
            cfg.lyricsWorldOrientation = "PLAYER".equals(cfg.lyricsWorldOrientation) ? "CAMERA" : "PLAYER";
            NebulaConfig.save();
        }
        ui.text("Style options save automatically.", x + 3, controlsY + 27, Ui.DIM);
    }

    private static void drawLyricsDisplaySettings(Ui ui, int x, int y, int w, int h) {
        var cfg = ui.cfg;
        ui.text("DISPLAY & ANIMATION", x + 3, y + 3, Ui.TEXT);
        int left = x + 4;
        int right = x + Math.max(132, w / 2);
        int row = y + 25;
        int step = 25;
        lyricsToggle(ui, cfg, "lyrics.display.animation", "Style animation", cfg.lyricsStyleAnimation, left, row, step);
        lyricsToggle(ui, cfg, "lyrics.display.glow", "Glow", cfg.lyricsGlow, right, row, step);
        lyricsToggle(ui, cfg, "lyrics.display.beat", "Beat pulse", cfg.lyricsBeatPulse, left, row + step, step);
        lyricsToggle(ui, cfg, "lyrics.display.beatglow", "Beat glow", cfg.lyricsBeatGlow, right, row + step, step);
        lyricsToggle(ui, cfg, "lyrics.display.intro", "Song intro FX", cfg.lyricsSongIntroFx, left, row + step * 2, step);
        lyricsToggle(ui, cfg, "lyrics.display.cascade", "Cascade exit", cfg.lyricsCascadeExit, right, row + step * 2, step);
        lyricsToggle(ui, cfg, "lyrics.display.fox", "Fox wisps", cfg.lyricsFoxWisps, left, row + step * 3, step);
        lyricsToggle(ui, cfg, "lyrics.display.notes", "Music notes", cfg.lyricsMusicNotes, right, row + step * 3, step);
        lyricsToggle(ui, cfg, "lyrics.display.caps", "All caps", cfg.lyricsAllCaps, left, row + step * 4, step);
        int opacityY = row + step * 5 + 2;
        if (opacityY + 22 > y + h) opacityY = y + h - 22;
        ui.text("Opacity " + cfg.lyricsOpacity + "%", x + 3, opacityY, Ui.DIM);
        int opacity = ui.slider("lyrics.display.opacity", x + 94, opacityY + 2, Math.max(50, w - 102),
                cfg.lyricsOpacity, 20, 100);
        if (opacity != cfg.lyricsOpacity) { cfg.lyricsOpacity = opacity; NebulaConfig.save(); }
        int glowY = Math.min(y + h - 2, opacityY + 24);
        if (glowY < y + h - 2) {
            ui.text("Glow strength " + cfg.lyricsGlowStrength + "%", x + 3, glowY, Ui.DIM);
            int strength = ui.slider("lyrics.display.glowstrength", x + 125, glowY + 2,
                    Math.max(40, w - 133), cfg.lyricsGlowStrength, 20, 250);
            if (strength != cfg.lyricsGlowStrength) { cfg.lyricsGlowStrength = strength; NebulaConfig.save(); }
        }
    }

    private static void lyricsToggle(Ui ui, dev.nebula.client.config.NebulaConfig cfg, String id,
                                      String label, boolean value, int x, int y, int step) {
        ui.text(label, x, y + 2, Ui.TEXT);
        int toggleX = x + 82;
        boolean next = ui.toggle(id, toggleX, y + 2, value);
        if (next != value) {
            switch (id) {
                case "lyrics.display.animation" -> cfg.lyricsStyleAnimation = next;
                case "lyrics.display.glow" -> cfg.lyricsGlow = next;
                case "lyrics.display.beat" -> cfg.lyricsBeatPulse = next;
                case "lyrics.display.beatglow" -> cfg.lyricsBeatGlow = next;
                case "lyrics.display.intro" -> cfg.lyricsSongIntroFx = next;
                case "lyrics.display.cascade" -> cfg.lyricsCascadeExit = next;
                case "lyrics.display.fox" -> cfg.lyricsFoxWisps = next;
                case "lyrics.display.notes" -> cfg.lyricsMusicNotes = next;
                case "lyrics.display.caps" -> cfg.lyricsAllCaps = next;
            }
            NebulaConfig.save();
        }
    }

    private static int nextLyricsAccent(int current, int direction) {
        int[] colors = {0xFFB69CFF, 0xFFFF82C8, 0xFF7DEBFF, 0xFFFFD479, 0xFF9DFFB0, 0xFFFFFFFF};
        int index = 0;
        for (int i = 0; i < colors.length; i++) if (colors[i] == current) { index = i; break; }
        return colors[Math.floorMod(index + direction, colors.length)];
    }

    /** Draws timed word tokens individually so the active syllable/word can be highlighted. */
    private static void drawKaraokeLine(Ui ui, LyricLine line, long positionMs, int x, int y, int maxWidth) {
        int cursor = x;
        int activeWord = line.activeWordIndex(positionMs);
        int used = 0;
        for (int i = 0; i < line.words().size(); i++) {
            LyricWord word = line.words().get(i);
            String token = (i == 0 ? "› " : " ") + word.text();
            int tokenWidth = ui.tw(token);
            if (used + tokenWidth > maxWidth) {
                ui.text("…", cursor, y, Ui.DIM);
                break;
            }
            int color = i == activeWord ? 0xFFCF9BFF : (i < activeWord ? Ui.TEXT : Ui.DIM);
            ui.text(token, cursor, y, color);
            cursor += tokenWidth;
            used += tokenWidth;
        }
    }

    private enum PlaybackSource { SPOTIFY, YOUTUBE, PHONE, NONE }

    /** Resolve the actively playing provider first; paused/stale providers are fallback only. */
    private static PlaybackSource activePlaybackSource() {
        if (SpotifyPlaybackBridge.hasCurrentTrack() && SpotifyPlaybackBridge.currentPlaying()) {
            return PlaybackSource.SPOTIFY;
        }
        if (AndroidYoutubePlayer.available() && !AndroidYoutubePlayer.title().isBlank()
                && AndroidYoutubePlayer.playing()) {
            return PlaybackSource.YOUTUBE;
        }
        LyricsTrack phone = mobileBridge().latest();
        if (phone != null && !phone.isEmpty() && phone.playing()) return PlaybackSource.PHONE;
        if (SpotifyPlaybackBridge.hasCurrentTrack()) return PlaybackSource.SPOTIFY;
        if (AndroidYoutubePlayer.available() && !AndroidYoutubePlayer.title().isBlank()) return PlaybackSource.YOUTUBE;
        if (phone != null && !phone.isEmpty()) return PlaybackSource.PHONE;
        return PlaybackSource.NONE;
    }

    private static LyricsTrack currentTrack() {
        return switch (activePlaybackSource()) {
            case SPOTIFY -> new LyricsTrack(SpotifyPlaybackBridge.currentTitle(), SpotifyPlaybackBridge.currentArtist(),
                    "", "Spotify", SpotifyPlaybackBridge.currentDurationMs(),
                    SpotifyPlaybackBridge.currentProgressMs(), System.nanoTime(), SpotifyPlaybackBridge.currentPlaying());
            case YOUTUBE -> new LyricsTrack(AndroidYoutubePlayer.title(), AndroidYoutubePlayer.artist(), "",
                    "YouTube Music", AndroidYoutubePlayer.durationMs(), AndroidYoutubePlayer.positionMs(),
                    System.nanoTime(), AndroidYoutubePlayer.playing());
            case PHONE -> mobileBridge().latest();
            case NONE -> null;
        };
    }

    private static void controlCurrent(String action) {
        switch (activePlaybackSource()) {
            case SPOTIFY -> SpotifyPlaybackBridge.controlPlayback(action);
            case YOUTUBE -> {
                if ("next".equals(action)) AndroidYoutubePlayer.skipCurrent();
                else AndroidYoutubePlayer.seekTo(0L);
            }
            case PHONE -> {
                LyricsMobileBridge bridge = mobileBridge();
                if ("next".equals(action)) bridge.next(); else bridge.previous();
            }
            case NONE -> { }
        }
    }

    private static String formatTime(long millis) {
        long seconds = Math.max(0L, millis / 1000L);
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }

    private static void drawSpotify(Ui ui, UiState state, int x, int y, int w, int h) {
        ui.text("SPOTIFY", x + 2, y + 2, Ui.TEXT);
        int rowY = y + 20;
        if (!SpotifyPlaybackBridge.connected()) {
            ui.text("Hubungkan akun Spotify untuk mencari dan mengontrol playback.", x + 2, rowY, Ui.DIM);
            int connectW = Math.min(132, Math.max(76, (w - 12) / 2));
            int openW = Math.min(112, Math.max(68, w - connectW - 10));
            if (ui.button("lyrics.spotify.login", x + 2, rowY + 22, connectW, 24, "Connect Spotify", true)) {
                SpotifyPlaybackBridge.login();
            }
            if (ui.button("lyrics.spotify.open", x + 6 + connectW, rowY + 22, openW, 24, "Open Spotify", false)) {
                SpotifyPlaybackBridge.wakeSpotifyApp();
            }
            ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, rowY + 56, Ui.DIM);
            return;
        }
        StringBuilder query = ui.textField("lyrics.spotify.query", x + 2, rowY, Math.max(70, w - 88), 24, "Cari lagu / artis");
        if (ui.button("lyrics.spotify.search", x + w - 80, rowY, 78, 24, "Search", true)
                && !query.toString().isBlank()) {
            spotifyDiscoveryQuery = "";
            spotifyPage = 0;
            SpotifyPlaybackBridge.searchTracks(query.toString());
        }
        String[] genreLabels = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_SHORT_LABELS;
        int chipGap = 3;
        int chipW = Math.max(34, (w - 8 - chipGap * 3) / 4);
        int genreY = rowY + 29;
        for (int i = 0; i < genreLabels.length; i++) {
            int col = i % 4;
            int line = i / 4;
            int chipX = x + 2 + col * (chipW + chipGap);
            int chipY = genreY + line * 21;
            if (ui.button("lyrics.spotify.genre." + i, chipX, chipY, chipW, 19, genreLabels[i], spotifyGenreIndex == i)) {
                spotifyGenreIndex = i;
                String filter = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_CHIPS[i];
                String currentQuery = query.toString().trim();
                boolean isDiscovery = !spotifyDiscoveryQuery.isEmpty() && currentQuery.equalsIgnoreCase(spotifyDiscoveryQuery);
                if (i > 0 && (currentQuery.isEmpty() || isDiscovery)) {
                    spotifyDiscoveryQuery = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.discoveryQueryForGenre(filter);
                    SpotifyPlaybackBridge.searchTracks(spotifyDiscoveryQuery);
                } else if (i == 0 && isDiscovery) {
                    spotifyDiscoveryQuery = "";
                    SpotifyPlaybackBridge.searchTracks("");
                }
            }
        }
        SpotifyPlaybackBridge.refreshPlaybackState();
        int actionY = genreY + 44;
        int actionGap = 3;
        int actionW = Math.max(42, (w - 8 - actionGap * 3) / 4);
        if (ui.button("lyrics.spotify.liked", x + 2, actionY, actionW, 22, "Liked", false)) { spotifyPage = 0; SpotifyPlaybackBridge.loadSavedTracks(); }
        if (ui.button("lyrics.spotify.devices", x + 2 + actionW + actionGap, actionY, actionW, 22, "Devices", false)) { spotifyPage = 0; spotifyDevicePage = 0; SpotifyPlaybackBridge.refreshDevices(); }
        if (ui.button("lyrics.spotify.playlists", x + 2 + (actionW + actionGap) * 2, actionY, actionW, 22, "Playlists", false)) { spotifyPage = 0; SpotifyPlaybackBridge.loadPlaylists(); }
        if (ui.button("lyrics.spotify.recent", x + 2 + (actionW + actionGap) * 3, actionY, actionW, 22, "Recent", false)) { spotifyPage = 0; SpotifyPlaybackBridge.loadRecentlyPlayed(); }
        int deviceY = actionY + 27;
        var devices = SpotifyPlaybackBridge.devices();
        int deviceX = x + 2;
        if (ui.button("lyrics.spotify.disconnect", deviceX, deviceY, 72, 20, "Disconnect", false)) {
            SpotifyPlaybackBridge.disconnect();
            spotifyPage = 0;
            spotifyDevicePage = 0;
        }
        deviceX += 76;
        // Show every Spotify device through a compact pager instead of hiding
        // devices after the first three on multi-device Android setups.
        int devicePages = Math.max(1, (devices.size() + 1) / 2);
        spotifyDevicePage = Math.max(0, Math.min(spotifyDevicePage, devicePages - 1));
        int pagerW = 20;
        if (ui.button("lyrics.spotify.device.prev", deviceX, deviceY, pagerW, 20, "<", false)
                && spotifyDevicePage > 0) spotifyDevicePage--;
        deviceX += pagerW + 2;
        int chipAreaW = Math.max(52, w - (deviceX - x) - pagerW - 6);
        int visibleDevices = Math.min(2, Math.max(0, devices.size() - spotifyDevicePage * 2));
        int deviceChipW = visibleDevices == 0 ? 0 : Math.max(48, (chipAreaW - 4) / visibleDevices);
        for (int slot = 0; slot < visibleDevices; slot++) {
            int index = spotifyDevicePage * 2 + slot;
            var device = devices.get(index);
            if (ui.button("lyrics.spotify.device." + index, deviceX, deviceY, deviceChipW, 20,
                    ui.fit(device.name(), deviceChipW - 8),
                    device.id().equals(SpotifyPlaybackBridge.selectedDeviceId()))) {
                SpotifyPlaybackBridge.selectDevice(device);
            }
            deviceX += deviceChipW + 3;
        }
        if (ui.button("lyrics.spotify.device.next", x + w - 22, deviceY, pagerW, 20, ">", false)
                && spotifyDevicePage + 1 < devicePages) spotifyDevicePage++;
        if (devices.isEmpty()) {
            ui.text("Tidak ada perangkat · tekan Devices untuk refresh", x + 82, deviceY + 24, Ui.DIM);
        } else if (devicePages > 1) {
            ui.text((spotifyDevicePage + 1) + "/" + devicePages + " perangkat", x + 82, deviceY + 23, Ui.DIM);
        }
        int nowY = deviceY + 25;
        ui.card(x + 2, nowY, w - 4, 39, 6, false);
        String nowTitle = SpotifyPlaybackBridge.hasCurrentTrack()
                ? SpotifyPlaybackBridge.currentTitle() + " · " + SpotifyPlaybackBridge.currentArtist()
                : "Belum ada playback aktif";
        ui.text(ui.fit(nowTitle, Math.max(48, w - 126)), x + 9, nowY + 13, Ui.TEXT);
        int transportX = x + w - 116;
        if (ui.button("lyrics.spotify.previous", transportX, nowY + 8, 34, 22, "Prev", false)) SpotifyPlaybackBridge.controlPlayback("previous");
        if (ui.button("lyrics.spotify.toggle", transportX + 37, nowY + 8, 42, 22,
                SpotifyPlaybackBridge.currentPlaying() ? "Pause" : "Play", true)) {
            SpotifyPlaybackBridge.controlPlayback(SpotifyPlaybackBridge.currentPlaying() ? "pause" : "resume");
        }
        if (ui.button("lyrics.spotify.next", transportX + 82, nowY + 8, 30, 22, "Next", false)) SpotifyPlaybackBridge.controlPlayback("next");
        int modeY = nowY + 43;
        int modeW = Math.max(68, (w - 10) / 2);
        if (ui.button("lyrics.spotify.shuffle", x + 2, modeY, modeW, 19,
                SpotifyPlaybackBridge.shuffleEnabled() ? "Shuffle ON" : "Shuffle OFF", SpotifyPlaybackBridge.shuffleEnabled())) {
            SpotifyPlaybackBridge.controlPlayback(SpotifyPlaybackBridge.shuffleEnabled() ? "shuffle_off" : "shuffle_on");
        }
        String repeat = SpotifyPlaybackBridge.repeatMode();
        String nextRepeat = "off".equals(repeat) ? "context" : ("context".equals(repeat) ? "track" : "off");
        if (ui.button("lyrics.spotify.repeat", x + 6 + modeW, modeY, modeW, 19,
                "Repeat " + repeat.toUpperCase(java.util.Locale.ROOT), !"off".equals(repeat))) {
            SpotifyPlaybackBridge.controlPlayback("repeat_" + nextRepeat);
        }
        int volumeY = modeY + 23;
        int volume = SpotifyPlaybackBridge.volumePercent();
        int volumeButtonW = 36;
        if (ui.button("lyrics.spotify.volume.down", x + 2, volumeY, volumeButtonW, 19, "-10", false)) {
            SpotifyPlaybackBridge.setVolumePercent(Math.max(0, (volume < 0 ? 50 : volume) - 10));
        }
        ui.text("Volume " + (volume < 0 ? "--" : volume + "%"), x + 44, volumeY + 5, Ui.DIM);
        if (ui.button("lyrics.spotify.volume.up", x + 108, volumeY, volumeButtonW, 19, "+10", false)) {
            SpotifyPlaybackBridge.setVolumePercent(Math.min(100, (volume < 0 ? 50 : volume) + 10));
        }
        if (ui.button("lyrics.spotify.volume.mute", x + 151, volumeY, 48, 19,
                SpotifyPlaybackBridge.muted() ? "Unmute" : "Mute", SpotifyPlaybackBridge.muted())) {
            SpotifyPlaybackBridge.toggleMute();
        }
        var currentSpotifyTrack = SpotifyPlaybackBridge.currentTrack();
        ui.text(ui.fit(SpotifyPlaybackBridge.status(), currentSpotifyTrack == null ? w - 8 : w - 82), x + 2, volumeY + 22, Ui.DIM);
        if (currentSpotifyTrack != null && ui.button("lyrics.spotify.now.save", x + w - 74, volumeY + 19, 72, 20, "+ Save", false)) {
            ZymuPlaylistStore.get().addSpotifyToSelected(currentSpotifyTrack);
        }
        int listY = nowY + 126;
        if ("playlist".equals(SpotifyPlaybackBridge.collectionMode())) {
            if (ui.button("lyrics.spotify.playlist.back", x + 2, listY, Math.min(110, w - 4), 20, "← Playlists", false)) {
                spotifyPage = 0;
                SpotifyPlaybackBridge.loadPlaylists();
            }
            listY += 23;
        }
        int rowH = 31;
        boolean playlistView = "playlists".equals(SpotifyPlaybackBridge.collectionMode());
        boolean trackView = !playlistView && !"devices".equals(SpotifyPlaybackBridge.collectionMode());
        var results = SpotifyPlaybackBridge.searchResults();
        int resultCount;
        if (playlistView) resultCount = SpotifyPlaybackBridge.playlists().size();
        else {
            if ("library".equals(SpotifyPlaybackBridge.collectionMode())) results = SpotifyPlaybackBridge.libraryTracks();
            if ("playlist".equals(SpotifyPlaybackBridge.collectionMode())) results = SpotifyPlaybackBridge.playlistTracks();
            resultCount = results.size();
        }
        int pageSize = Math.max(1, Math.min(6, (y + h - listY - 19) / rowH));
        int pageCount = Math.max(1, (resultCount + pageSize - 1) / pageSize);
        spotifyPage = Math.max(0, Math.min(spotifyPage, pageCount - 1));
        int startIndex = spotifyPage * pageSize;
        int endIndex = Math.min(resultCount, startIndex + pageSize);
        if (playlistView) {
            var playlists = SpotifyPlaybackBridge.playlists();
            for (int i = startIndex; i < endIndex; i++) {
                var playlist = playlists.get(i);
                int ry = listY + (i - startIndex) * rowH;
                ui.card(x + 2, ry, w - 4, 27, 6, false);
                ui.text(ui.fit(playlist.name() + " · " + playlist.trackCount() + " lagu", w - 150), x + 9, ry + 8, Ui.TEXT);
                if (ui.button("lyrics.spotify.playlist.open." + i, x + w - 142, ry + 3, 64, 21, "Open", false)) { spotifyPage = 0; SpotifyPlaybackBridge.loadPlaylistTracks(playlist); }
                if (ui.button("lyrics.spotify.playlist.play." + i, x + w - 74, ry + 3, 66, 21, "Play", true)) SpotifyPlaybackBridge.playPlaylist(playlist);
            }
        } else if (trackView) {
            for (int i = startIndex; i < endIndex; i++) {
                var track = results.get(i);
                int ry = listY + (i - startIndex) * rowH;
                ui.card(x + 2, ry, w - 4, 27, 6, false);
                ui.text(ui.fit(track.title(), w - 158), x + 9, ry + 4, Ui.TEXT);
                ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 158), x + 9, ry + 16, Ui.DIM);
                if (ui.button("lyrics.spotify.track." + i, x + w - 150, ry + 3, 44, 21, "Play", true)) SpotifyPlaybackBridge.playTrack(track);
                if (ui.button("lyrics.spotify.queue." + i, x + w - 102, ry + 3, 44, 21, "+Q", false)) SpotifyPlaybackBridge.enqueueTrack(track);
                if (ui.button("lyrics.spotify.save." + i, x + w - 54, ry + 3, 46, 21, "+PL", false)) {
                    ZymuPlaylistStore.get().addSpotifyToSelected(track);
                }
            }
        }
        if (pageCount > 1 && (playlistView || trackView)) {
            int navY = y + h - 19;
            if (ui.button("lyrics.spotify.page.prev", x + 2, navY, 56, 18, "Prev", false) && spotifyPage > 0) spotifyPage--;
            ui.text("Page " + (spotifyPage + 1) + "/" + pageCount + " · " + resultCount, x + 64, navY + 5, Ui.DIM);
            if (ui.button("lyrics.spotify.page.next", x + w - 58, navY, 56, 18, "Next", false) && spotifyPage < pageCount - 1) spotifyPage++;
        }
    }

    private static void drawYoutube(Ui ui, int x, int y, int w, int h) {
        ui.text("YOUTUBE MUSIC", x + 2, y + 2, Ui.TEXT);
        int rowY = y + 20;
        StringBuilder query = ui.textField("lyrics.ytmusic.query", x + 2, rowY, Math.max(70, w - 88), 24, "Cari judul atau artis");
        if (ui.button("lyrics.ytmusic.search", x + w - 80, rowY, 78, 24, "Search", true)) {
            youtubeDiscoveryQuery = "";
            youtubePage = 0;
            LyricsMusicHub.searchYoutube(query.toString());
        }
        String[] genreLabels = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_SHORT_LABELS;
        int chipGap = 3;
        int chipW = Math.max(34, (w - 8 - chipGap * 3) / 4);
        int genreY = rowY + 30;
        for (int i = 0; i < genreLabels.length; i++) {
            int col = i % 4;
            int line = i / 4;
            int chipX = x + 2 + col * (chipW + chipGap);
            int chipY = genreY + line * 21;
            if (ui.button("lyrics.ytmusic.genre." + i, chipX, chipY, chipW, 19, genreLabels[i], youtubeGenreIndex == i)) {
                youtubeGenreIndex = i;
                String filter = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_CHIPS[i];
                String currentQuery = query.toString().trim();
                boolean wasDiscovery = !youtubeDiscoveryQuery.isEmpty() && currentQuery.equalsIgnoreCase(youtubeDiscoveryQuery);
                if (i == 0) {
                    youtubeDiscoveryQuery = "";
                    if (wasDiscovery) LyricsMusicHub.searchYoutube("");
                } else if (currentQuery.isEmpty() || wasDiscovery) {
                    youtubeDiscoveryQuery = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.discoveryQueryForGenre(filter);
                    youtubePage = 0;
                    LyricsMusicHub.searchYoutube(youtubeDiscoveryQuery);
                }
            }
        }
        ui.text(ui.fit(LyricsMusicHub.status(), w - 8), x + 2, genreY + 44, Ui.DIM);
        ZymuPlaylistStore playlists = ZymuPlaylistStore.get();
        ZymuPlaylistStore.Playlist selected = playlists.selectedPlaylist();
        int playlistY = genreY + 61;
        if (ui.button("lyrics.ytmusic.playlist.cycle", x + 2, playlistY, Math.min(154, w - 8), 21,
                selected == null ? "Playlist: none" : "Playlist: " + ui.fit(selected.name, 76), false)) {
            playlists.cycleSelected();
        }
        if (ui.button("lyrics.ytmusic.playlist.create", x + Math.max(160, w - 104), playlistY, 100, 21, "+ New Playlist", false)) {
            playlists.create("Playlist " + (playlists.playlistCount() + 1));
            localPlaylistView = true;
        }
        int listY = playlistY + 28;
        if (selected != null) {
            int genreW = Math.min(156, w - 8);
            if (ui.button("lyrics.ytmusic.playlist.genre", x + 2, listY, genreW, 20,
                    "Genre: " + dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.normalizeGenreOrDefault(selected.genre), false)) {
                String nextGenre = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.nextGenre(selected.genre);
                playlists.setPlaylistGenre(selected.id, nextGenre);
            }
            listY += 24;
            StringBuilder renameName = ui.textField("lyrics.ytmusic.playlist.rename.name",
                    x + 2, listY, Math.max(60, w - 72), 20, "Nama playlist baru");
            if (ui.button("lyrics.ytmusic.playlist.rename.apply", x + w - 64, listY, 62, 20, "Rename", true)) {
                if (playlists.rename(selected.id, renameName.toString())) renameName.setLength(0);
            }
            listY += 24;
        }
        int playbackY = listY;
        if (selected != null && (SpotifyPlaybackBridge.currentTrack() != null
                || AndroidYoutubePlayer.available() && (AndroidYoutubePlayer.currentTrack() != null
                || AndroidYoutubePlayer.currentLocalTrack() != null))) {
            if (ui.button("lyrics.ytmusic.playlist.save.now", x + 2, listY, Math.min(150, w - 4), 20,
                    "+ Save Now Playing", false)) playlists.addCurrentTrackToSelected();
            listY += 24;
            playbackY = listY;
        }
        if (AndroidYoutubePlayer.available() && !AndroidYoutubePlayer.title().isBlank()) {
            ui.card(x + 2, playbackY, w - 4, 36, 6, false);
            ui.text(ui.fit(AndroidYoutubePlayer.title() + " · " + AndroidYoutubePlayer.artist(),
                    Math.max(48, w - 126)), x + 9, playbackY + 13, Ui.TEXT);
            int transportX = x + w - 116;
            if (ui.button("lyrics.ytmusic.previous", transportX, playbackY + 7, 34, 22, "Prev", false)) AndroidYoutubePlayer.seekTo(0L);
            if (ui.button("lyrics.ytmusic.toggle", transportX + 37, playbackY + 7, 42, 22,
                    AndroidYoutubePlayer.playing() ? "Pause" : "Play", true)) {
                if (AndroidYoutubePlayer.playing()) AndroidYoutubePlayer.pause();
                else AndroidYoutubePlayer.resume();
            }
            if (ui.button("lyrics.ytmusic.next", transportX + 82, playbackY + 7, 30, 22, "Next", false)) AndroidYoutubePlayer.skipCurrent();
            listY += 40;
            int modeW = Math.min(94, Math.max(66, (w - 8) / 2));
            if (ui.button("lyrics.ytmusic.shuffle", x + 2, listY, modeW, 20,
                    AndroidYoutubePlayer.shuffleEnabled() ? "Shuffle ON" : "Shuffle", false)) AndroidYoutubePlayer.toggleShuffle();
            if (ui.button("lyrics.ytmusic.repeat", x + 6 + modeW, listY, modeW, 20,
                    "Repeat " + AndroidYoutubePlayer.repeatMode(), false)) AndroidYoutubePlayer.cycleRepeatMode();
            listY += 25;
        }
        if (selected != null) {
            int actionW = Math.max(64, (w - 10) / 3);
            if (ui.button("lyrics.ytmusic.playlist.tracks", x + 2, listY, actionW, 20,
                    localPlaylistView ? "Search" : "Tracks (" + selected.tracks.size() + ")", localPlaylistView)) {
                localPlaylistView = !localPlaylistView;
            }
            if (ui.button("lyrics.ytmusic.playlist.next", x + 6 + actionW, listY, actionW, 20, "Next List", false)) {
                playlists.cycleSelected();
            }
            if (ui.button("lyrics.ytmusic.playlist.delete", x + 10 + actionW * 2, listY, actionW, 20, "Delete", false)) {
                playlists.delete(selected.id);
                localPlaylistView = false;
            }
            listY += 25;
        }
        int rowH = 32;
        int visible = Math.max(0, (y + h - listY) / rowH);
        if (localPlaylistView && selected != null) {
            boolean spotifyOnly = !selected.tracks.isEmpty() && selected.tracks.stream()
                    .allMatch(track -> track != null && "spotify".equals(track.provider)
                            && track.spotifyUri != null && track.spotifyUri.matches("spotify:track:[A-Za-z0-9]{22}"));
            boolean youtubeOnly = !selected.tracks.isEmpty() && selected.tracks.stream()
                    .allMatch(track -> track != null && track.videoId != null
                            && track.videoId.matches("[A-Za-z0-9_-]{11}"));
            boolean localOnly = !selected.tracks.isEmpty() && selected.tracks.stream()
                    .allMatch(track -> track != null && "local".equals(track.provider)
                            && ((track.localPath != null && !track.localPath.isBlank())
                            || (track.streamUrl != null && !track.streamUrl.isBlank())));
            if (spotifyOnly || youtubeOnly || localOnly) {
                if (ui.button("lyrics.ytmusic.saved.playall", x + 2, listY, Math.min(112, w - 4), 20, "Play All", true)) {
                    if (spotifyOnly) {
                        java.util.ArrayList<SpotifyPlaybackBridge.SpotifyTrack> queue = new java.util.ArrayList<>();
                        for (var savedTrack : selected.tracks) queue.add(new SpotifyPlaybackBridge.SpotifyTrack(
                                savedTrack.spotifyUri, savedTrack.title, savedTrack.artist, 0L));
                        SpotifyPlaybackBridge.playTracks(queue);
                    } else if (youtubeOnly) {
                        var first = selected.tracks.get(0);
                        AndroidYoutubePlayer.play(new LyricsMusicHub.CatalogTrack(first.videoId, first.title, first.artist,
                                "", 0L, "", "https://www.youtube.com/watch?v=" + first.videoId, "YouTube Music"));
                        for (int queueIndex = 1; queueIndex < selected.tracks.size(); queueIndex++) {
                            var queued = selected.tracks.get(queueIndex);
                            AndroidYoutubePlayer.enqueue(new LyricsMusicHub.CatalogTrack(queued.videoId, queued.title, queued.artist,
                                    "", 0L, "", "https://www.youtube.com/watch?v=" + queued.videoId, "YouTube Music"));
                        }
                    } else {
                        java.util.ArrayList<AndroidYoutubePlayer.LocalTrack> localTracks = new java.util.ArrayList<>();
                        for (var savedTrack : selected.tracks) {
                            String source = savedTrack.localPath == null || savedTrack.localPath.isBlank()
                                    ? savedTrack.streamUrl : savedTrack.localPath;
                            localTracks.add(new AndroidYoutubePlayer.LocalTrack(source, savedTrack.title, savedTrack.artist));
                        }
                        AndroidYoutubePlayer.playLocalPlaylist(localTracks, 0);
                    }
                }
                listY += 24;
            } else if (!selected.tracks.isEmpty()) {
                ui.text("Playlist campuran: putar track satu per satu.", x + 2, listY + 4, Ui.DIM);
                listY += 20;
            }
            String[] filterLabels = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_SHORT_LABELS;
            int filterGap = 3;
            int filterW = Math.max(30, (w - 8 - filterGap * 3) / 4);
            int filterY = listY;
            for (int i = 0; i < filterLabels.length; i++) {
                int col = i % 4;
                int line = i / 4;
                if (ui.button("lyrics.ytmusic.saved.filter." + i,
                        x + 2 + col * (filterW + filterGap), filterY + line * 21,
                        filterW, 19, filterLabels[i], playlistGenreFilterIndex == i)) {
                    playlistGenreFilterIndex = i;
                }
            }
            listY += 44;
            String playlistNotice = playlists.statusNotice();
            if (!playlistNotice.isBlank()) {
                ui.text(ui.fit(playlistNotice, w - 8), x + 2, listY + 2, Ui.DIM);
                listY += 17;
            }
            java.util.ArrayList<Integer> visibleTrackIndices = new java.util.ArrayList<>();
            String activeFilter = dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_CHIPS[
                    Math.max(0, Math.min(playlistGenreFilterIndex,
                            dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.GENRE_FILTER_CHIPS.length - 1))];
            for (int i = 0; i < selected.tracks.size(); i++) {
                var saved = selected.tracks.get(i);
                if (dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.matchesGenreFilter(saved.genre, activeFilter)) {
                    visibleTrackIndices.add(i);
                }
            }
            int trackRowH = 43;
            int trackVisible = Math.max(0, (y + h - listY) / trackRowH);
            for (int row = 0; row < Math.min(visibleTrackIndices.size(), trackVisible); row++) {
                int trackIndex = visibleTrackIndices.get(row);
                var saved = selected.tracks.get(trackIndex);
                int ry = listY + row * trackRowH;
                ui.card(x + 2, ry, w - 4, 39, 6, false);
                ui.text(ui.fit(saved.title, w - 16), x + 9, ry + 5, Ui.TEXT);
                ui.text(ui.fit(saved.artist + " · " +
                        dev.nebula.client.visual.lyrics.LyricsZymuTitleCleaner.normalizeGenreOrDefault(saved.genre),
                        Math.max(40, w - 16)), x + 9, ry + 17, Ui.DIM);
                int controlsX = x + w - 181;
                if ("local".equals(saved.provider)
                        && ((saved.localPath != null && !saved.localPath.isBlank())
                        || (saved.streamUrl != null && !saved.streamUrl.isBlank()))) {
                    if (ui.button("lyrics.saved.local.play." + trackIndex, controlsX, ry + 23, 37, 15, "Play", true)) {
                        String source = saved.localPath == null || saved.localPath.isBlank()
                                ? saved.streamUrl : saved.localPath;
                        AndroidYoutubePlayer.playLocal(source, saved.title, saved.artist);
                    }
                    if (ui.button("lyrics.saved.local.queue." + trackIndex, controlsX + 40, ry + 23, 34, 15, "+Q", false)) {
                        String source = saved.localPath == null || saved.localPath.isBlank()
                                ? saved.streamUrl : saved.localPath;
                        AndroidYoutubePlayer.enqueueLocal(new AndroidYoutubePlayer.LocalTrack(source, saved.title, saved.artist));
                    }
                    ui.text("LOCAL", x + 9, ry + 29, Ui.DIM);
                } else if ("spotify".equals(saved.provider) && !saved.spotifyUri.isBlank()) {
                    if (ui.button("lyrics.saved.spotify.play." + trackIndex, controlsX, ry + 23, 37, 15, "Play", true)) {
                        SpotifyPlaybackBridge.playTrack(new SpotifyPlaybackBridge.SpotifyTrack(
                                saved.spotifyUri, saved.title, saved.artist, 0L));
                    }
                    if (ui.button("lyrics.saved.spotify.queue." + trackIndex, controlsX + 40, ry + 23, 34, 15, "+Q", false)) {
                        SpotifyPlaybackBridge.enqueueTrack(new SpotifyPlaybackBridge.SpotifyTrack(
                                saved.spotifyUri, saved.title, saved.artist, 0L));
                    }
                } else if (!saved.videoId.isBlank()) {
                    if (ui.button("lyrics.ytmusic.saved.play." + trackIndex, controlsX, ry + 23, 37, 15, "Play", true)) {
                        AndroidYoutubePlayer.play(new LyricsMusicHub.CatalogTrack(saved.videoId, saved.title, saved.artist,
                                "", 0L, "", "https://www.youtube.com/watch?v=" + saved.videoId, "YouTube Music"));
                    }
                    if (ui.button("lyrics.ytmusic.saved.queue." + trackIndex, controlsX + 40, ry + 23, 34, 15, "+Q", false)) {
                        AndroidYoutubePlayer.enqueue(new LyricsMusicHub.CatalogTrack(saved.videoId, saved.title, saved.artist,
                                "", 0L, "", "https://www.youtube.com/watch?v=" + saved.videoId, "YouTube Music"));
                    }
                }
                if (ui.button("lyrics.ytmusic.saved.genre." + trackIndex,
                        controlsX + 77, ry + 23, 52, 15, "Genre ↻", false)) {
                    playlists.cycleTrackGenre(selected.id, trackIndex);
                }
                if (ui.button("lyrics.ytmusic.saved.remove." + trackIndex,
                        controlsX + 132, ry + 23, 46, 15, "Remove", false)) {
                    playlists.remove(selected.id, trackIndex);
                    break;
                }
            }
            if (selected.tracks.isEmpty()) ui.text("Playlist ini masih kosong. Simpan lagu dengan +PL.", x + 2, listY + 5, Ui.DIM);
            else if (visibleTrackIndices.isEmpty()) ui.text("Tidak ada lagu untuk genre " + activeFilter + ".", x + 2, listY + 5, Ui.DIM);
            return;
        }
        var results = LyricsMusicHub.youtubeResults();
        int pageSize = Math.max(1, Math.min(6, (y + h - listY - 20) / rowH));
        int pageCount = Math.max(1, (results.size() + pageSize - 1) / pageSize);
        youtubePage = Math.max(0, Math.min(youtubePage, pageCount - 1));
        int startIndex = youtubePage * pageSize;
        int endIndex = Math.min(results.size(), startIndex + pageSize);
        for (int i = startIndex; i < endIndex; i++) {
            var track = results.get(i);
            int ry = listY + (i - startIndex) * rowH;
            ui.card(x + 2, ry, w - 4, 28, 6, false);
            ui.text(ui.fit(track.title(), w - 116), x + 9, ry + 4, Ui.TEXT);
            ui.text(ui.fit(track.artist() + " · " + track.durationLabel(), w - 116), x + 9, ry + 16, Ui.DIM);
            if (ui.button("lyrics.ytmusic.play." + i, x + w - 160, ry + 3, 48, 21, "Play", true)) AndroidYoutubePlayer.play(track);
            if (ui.button("lyrics.ytmusic.queue." + i, x + w - 108, ry + 3, 48, 21, "+Queue", false)) AndroidYoutubePlayer.enqueue(track);
            if (ui.button("lyrics.ytmusic.save." + i, x + w - 56, ry + 3, 48, 21, "+PL", false)) {
                playlists.addToSelected(track);
            }
        }
        if (pageCount > 1) {
            int navY = y + h - 19;
            if (ui.button("lyrics.ytmusic.page.prev", x + 2, navY, 56, 18, "Prev", false) && youtubePage > 0) youtubePage--;
            ui.text("Page " + (youtubePage + 1) + "/" + pageCount + " · " + results.size(), x + 64, navY + 5, Ui.DIM);
            String nextLabel = youtubePage < pageCount - 1 ? "Next" :
                    (LyricsMusicHub.loadingMore() ? "Loading" : (LyricsMusicHub.hasMore() ? "Load +" : "End"));
            if (ui.button("lyrics.ytmusic.page.next", x + w - 58, navY, 56, 18, nextLabel, false)) {
                if (youtubePage < pageCount - 1) youtubePage++;
                else if (LyricsMusicHub.hasMore() && !LyricsMusicHub.loadingMore()) LyricsMusicHub.loadMoreYoutube();
            }
        }
        if (results.isEmpty() && !LyricsMusicHub.searching()) {
            ui.text("Hasil pencarian akan muncul di sini.", x + 2, listY + 5, Ui.DIM);
        }
    }

    private static void drawPhone(Ui ui, int x, int y, int w, int h) {
        ui.text("MUSIK HP", x + 2, y + 2, Ui.TEXT);
        LyricsMobileBridge bridge = mobileBridge();
        LyricsTrack track = bridge.latest();
        ui.card(x + 2, y + 22, w - 4, 82, 8, false);
        ui.text("Android / aplikasi musik eksternal", x + 12, y + 33, Ui.TEXT);
        ui.text(ui.fit(track == null ? "Menunggu data pemutar HP…" : track.title(), w - 24), x + 12, y + 51, Ui.TEXT);
        ui.text(ui.fit(track == null ? "Bridge belum menerima lagu" : track.artist() + " · " + track.source(), w - 24), x + 12, y + 68, Ui.DIM);
        String albumLabel = track == null ? "Atur sumber di config/nebulaclient/mobile_bridge.json"
                : (track.album().isBlank() ? (track.playing() ? "Playing" : "Paused") : track.album());
        ui.text(ui.fit(albumLabel, w - 24), x + 12, y + 84, Ui.DIM);

        int by = y + 112;
        int bw = Math.max(54, (w - 14) / 3);
        if (ui.button("lyrics.phone.prev", x + 2, by, bw, 23, "Previous", false)) bridge.previous();
        if (ui.button("lyrics.phone.play", x + 6 + bw, by, bw, 23, "Play / Pause", true)) bridge.playPause();
        if (ui.button("lyrics.phone.next", x + 10 + bw * 2, by, bw, 23, "Next", false)) bridge.next();
        if (track != null) {
            String progress = formatTime(track.positionNowMs()) + (track.durationMs() > 0L ? " / " + formatTime(track.durationMs()) : "");
            ui.text(ui.fit(progress, w - 12), x + 4, by + 30, Ui.DIM);
            int seekW = Math.min(76, Math.max(54, (w - 12) / 2));
            if (ui.button("lyrics.phone.seek.back", x + 2, by + 45, seekW, 20, "−10s", false)) {
                bridge.seek(Math.max(0L, track.positionNowMs() - 10_000L));
            }
            if (ui.button("lyrics.phone.seek.forward", x + 8 + seekW, by + 45, seekW, 20, "+10s", false)) {
                bridge.seek(track.durationMs() > 0L ? Math.min(track.durationMs(), track.positionNowMs() + 10_000L)
                        : track.positionNowMs() + 10_000L);
            }
        }
        if (ui.button("lyrics.phone.repeat", x + 2, by + 69, Math.min(120, w - 4), 22, "Repeat " + bridge.repeatMode(), false)) {
            bridge.cycleRepeatMode();
        }
        if (ui.button("lyrics.phone.history.clear", x + Math.max(126, w - 104), by + 69,
                Math.min(102, Math.max(54, w - 130)), 22, "Clear History", false)) {
            bridge.clearHistory();
        }

        int historyY = by + 99;
        ui.text("RECENTLY PLAYED", x + 2, historyY, Ui.TEXT);
        var history = bridge.history();
        int rowH = 17;
        int visible = Math.max(0, (y + h - historyY - 18) / rowH);
        for (int i = 0; i < Math.min(history.size(), visible); i++) {
            var item = history.get(i);
            ui.text(ui.fit((i + 1) + ". " + item.title() + " · " + item.artist(), w - 12),
                    x + 4, historyY + 17 + i * rowH, Ui.DIM);
        }
    }

    private static void drawQueue(Ui ui, int x, int y, int w, int h) {
        ui.text("QUEUE", x + 2, y + 2, Ui.TEXT);
        int nativeY = y + 20;
        ui.text("YouTube · " + AndroidYoutubePlayer.queueSize() + " lagu", x + 2, nativeY, Ui.TEXT);
        if (ui.button("lyrics.queue.yt.shuffle", x + 2, nativeY + 17, 82, 21, AndroidYoutubePlayer.shuffleEnabled() ? "Shuffle ON" : "Shuffle", false)) AndroidYoutubePlayer.toggleShuffle();
        if (ui.button("lyrics.queue.yt.repeat", x + 88, nativeY + 17, 82, 21, "Repeat " + AndroidYoutubePlayer.repeatMode(), false)) AndroidYoutubePlayer.cycleRepeatMode();
        if (ui.button("lyrics.queue.yt.clear", x + 174, nativeY + 17, 58, 21, "Clear", false)) AndroidYoutubePlayer.clearQueue();
        if (ui.button("lyrics.queue.yt.stop", x + 236, nativeY + 17, 58, 21, "Stop", false)) AndroidYoutubePlayer.stopPlayback();
        var localQueuedTracks = AndroidYoutubePlayer.localQueueTracks();
        ui.text("AUDIO LOKAL · " + localQueuedTracks.size() + " lagu", x + 2, nativeY + 43, Ui.TEXT);
        if (ui.button("lyrics.queue.local.previous", x + 2, nativeY + 59, 48, 18, "Prev", false)) AndroidYoutubePlayer.previousLocal();
        if (ui.button("lyrics.queue.local.toggle", x + 53, nativeY + 59, 48, 18,
                AndroidYoutubePlayer.playing() ? "Pause" : "Play", true)) {
            if (AndroidYoutubePlayer.playing()) AndroidYoutubePlayer.pause();
            else AndroidYoutubePlayer.resume();
        }
        if (ui.button("lyrics.queue.local.next", x + 104, nativeY + 59, 42, 18, "Next", false)) AndroidYoutubePlayer.nextLocal();
        if (ui.button("lyrics.queue.local.stop", x + 149, nativeY + 59, 42, 18, "Stop", false)) AndroidYoutubePlayer.stopPlayback();
        if (ui.button("lyrics.queue.local.clear", x + 194, nativeY + 59, 48, 18, "Clear", false)) AndroidYoutubePlayer.clearLocalQueue();
        int localModeY = nativeY + 81;
        if (ui.button("lyrics.queue.local.shuffle", x + 2, localModeY, 76, 18,
                AndroidYoutubePlayer.shuffleEnabled() ? "Shuffle ON" : "Shuffle", false)) AndroidYoutubePlayer.toggleShuffle();
        if (ui.button("lyrics.queue.local.repeat", x + 82, localModeY, 76, 18,
                "Repeat " + AndroidYoutubePlayer.repeatMode(), false)) AndroidYoutubePlayer.cycleRepeatMode();
        int localRowY = localModeY + 21;
        int localRows = Math.min(2, localQueuedTracks.size());
        for (int i = 0; i < localRows; i++) {
            var queued = localQueuedTracks.get(i);
            int ry = localRowY + i * 22;
            ui.card(x + 2, ry, w - 4, 20, 5, false);
            boolean activeLocal = i == AndroidYoutubePlayer.localQueueIndex();
            ui.text(ui.fit((activeLocal ? "▶ " : "") + "L" + (i + 1) + ". " + queued.title() + " · " + queued.artist(), w - 108),
                    x + 8, ry + 6, activeLocal ? Ui.TEXT : Ui.DIM);
            if (ui.button("lyrics.queue.local.play." + i, x + w - 98, ry + 1, 44, 18, "Play", true)) AndroidYoutubePlayer.playLocalQueueIndex(i);
            if (ui.button("lyrics.queue.local.remove." + i, x + w - 50, ry + 1, 44, 18, "X", false)) AndroidYoutubePlayer.removeLocalQueueIndex(i);
        }
        var queuedTracks = AndroidYoutubePlayer.queueTracks();
        int queueRowY = localRowY + Math.max(1, localRows) * 22 + 5;
        int queueRows = Math.min(4, queuedTracks.size());
        for (int i = 0; i < queueRows; i++) {
            var queued = queuedTracks.get(i);
            int ry = queueRowY + i * 24;
            ui.card(x + 2, ry, w - 4, 21, 5, false);
            ui.text(ui.fit((i + 1) + ". " + queued.title() + " · " + queued.artist(), w - 112), x + 8, ry + 7, Ui.TEXT);
            if (ui.button("lyrics.queue.yt.play." + i, x + w - 104, ry + 2, 46, 18, "Play", true)) AndroidYoutubePlayer.playQueueIndex(i);
            if (ui.button("lyrics.queue.yt.remove." + i, x + w - 54, ry + 2, 46, 18, "X", false)) AndroidYoutubePlayer.removeQueueIndex(i);
        }
        if (queuedTracks.size() > queueRows) ui.text("+" + (queuedTracks.size() - queueRows) + " lagu lainnya", x + 4, queueRowY + queueRows * 24 + 2, Ui.DIM);
        int rowY = queueRowY + Math.max(1, queueRows) * 24 + 5;
        if (!SpotifyPlaybackBridge.connected()) {
            ui.text("Hubungkan Spotify untuk mengatur antrean.", x + 2, rowY, Ui.DIM);
            return;
        }
        if (ui.button("lyrics.queue.refresh", x + 2, rowY, 112, 22, "Load recent", true)) SpotifyPlaybackBridge.loadRecentlyPlayed();
        if (ui.button("lyrics.queue.saved", x + 120, rowY, 112, 22, "Liked Songs", false)) SpotifyPlaybackBridge.loadSavedTracks();
        ui.text("Gunakan +Queue pada lagu untuk memasukkannya ke antrean Spotify.", x + 2, rowY + 29, Ui.DIM);
        var tracks = SpotifyPlaybackBridge.libraryTracks();
        int listY = rowY + 48;
        int rowH = 31;
        int visible = Math.max(0, (y + h - listY) / rowH);
        for (int i = 0; i < Math.min(tracks.size(), visible); i++) {
            var track = tracks.get(i);
            int ry = listY + i * rowH;
            ui.card(x + 2, ry, w - 4, 27, 6, false);
            ui.text(ui.fit(track.title() + " · " + track.artist(), w - 72), x + 9, ry + 8, Ui.TEXT);
            if (ui.button("lyrics.queue.add." + i, x + w - 62, ry + 3, 54, 21, "+Queue", true)) SpotifyPlaybackBridge.enqueueTrack(track);
        }
        if (tracks.isEmpty()) ui.text(ui.fit(SpotifyPlaybackBridge.status(), w - 8), x + 2, listY + 5, Ui.DIM);

        ZymuPlaylistStore store = ZymuPlaylistStore.get();
        ZymuPlaylistStore.Playlist local = store.selectedPlaylist();
        int localY = y + h - 54;
        if (local != null) {
            ui.text(ui.fit("LOCAL PLAYLIST · " + local.name + " · " + local.tracks.size() + " lagu", w - 8),
                    x + 2, localY, Ui.TEXT);
            if (ui.button("lyrics.queue.local.cycle", x + 2, localY + 16, 96, 22, "Next Playlist", false)) {
                store.cycleSelected();
            }
            if (ui.button("lyrics.queue.local.delete", x + 104, localY + 16, 96, 22, "Delete List", false)) {
                store.delete(local.id);
            }
        } else {
            ui.text("Belum ada playlist lokal. Simpan lagu dengan +PL di tab YT Music.", x + 2, localY, Ui.DIM);
        }
    }
}
