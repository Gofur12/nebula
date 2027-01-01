package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

/**
 * Nebula-native Music workspace: big player, sliding tabs, cover gallery / list and a mini player on
 * narrow screens. Music Hub is compiled in its own intermediary-mapped Gradle module, so this page
 * talks to it through reflection only.
 */
public final class MusicPage {
    private static final String BASE = "dev.nebulamusicmusic.";
    private static final String HUB = BASE + "media.NativeMusicHub";
    private static final String PLAYER = BASE + "media.NativeAudioPlayer";
    private static final String PLAYLISTS = BASE + "media.PlaylistManager";
    private static final String MEDIA = BASE + "media.MediaManager";
    private static final String COVER = BASE + "gui.CoverArt";
    private static final String THUMBS = BASE + "gui.HubThumbCache";
    private static final String COLLECTION = "Koleksiku";

    private static final String[] TABS = {"Cari", "Playlist", "Musik HP", "Koleksi", "Antrean", "Lirik", "Setelan"};
    private static final int T_SEARCH = 0, T_PLAYLIST = 1, T_LOCAL = 2, T_LIBRARY = 3, T_QUEUE = 4, T_LYRICS = 5, T_SETTINGS = 6;
    /** NativeMusicHub.Channel ordinal for the three searchable tabs (YTMUSIC, PLAYLIST, LOCAL). */
    private static final int[] CHANNEL = {1, 0, 2};

    private static int tab = T_SEARCH;
    private static boolean lyricLatin = false, lyricTranslation = false;
    private static boolean gallery = true;
    private static String openCollection = "";
    /** Visible band of the scroll area, so off-screen covers are never requested. */
    private static int viewTop, viewBottom;

    private static final Map<String, Method> METHODS = new HashMap<>();
    private static final Map<String, Field> FIELDS = new HashMap<>();

    private MusicPage() {}

    public static void open(int target) {
        if (target >= 0 && target < TABS.length) {
            tab = target;
            openCollection = "";
        }
    }

    // ------------------------------------------------------------------ reflection

    private static Class<?> type(String name) throws ReflectiveOperationException {
        return Class.forName(name);
    }

    private static Object call(String owner, Object target, String name, Class<?>[] types, Object... args)
            throws ReflectiveOperationException {
        StringBuilder key = new StringBuilder(owner).append('#').append(name);
        for (Class<?> t : types) key.append(',').append(t.getName());
        Method method = METHODS.get(key.toString());
        if (method == null) {
            method = type(owner).getMethod(name, types);
            METHODS.put(key.toString(), method);
        }
        return method.invoke(target, args);
    }

    private static Object call(String owner, Object target, String name) throws ReflectiveOperationException {
        return call(owner, target, name, new Class<?>[0]);
    }

    private static Object field(Object target, String name) throws ReflectiveOperationException {
        String key = target.getClass().getName() + '#' + name;
        Field f = FIELDS.get(key);
        if (f == null) {
            f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            FIELDS.put(key, f);
        }
        return f.get(target);
    }

    private static String str(Object target, String name) throws ReflectiveOperationException {
        Object v = field(target, name);
        return v == null ? "" : v.toString();
    }

    private static Object channel(int forTab) throws ReflectiveOperationException {
        return type(HUB + "$Channel").getEnumConstants()[CHANNEL[forTab]];
    }

    private static List<?> list(Object value) {
        return value instanceof List<?> l ? l : List.of();
    }

    // ------------------------------------------------------------------ page

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        try {
            Object player = call(PLAYER, null, "get");
            call(THUMBS, null, "beginFrame");
            boolean wide = w >= 360 && h >= 190;
            if (wide) {
                int left = Math.max(128, Math.min(170, w * 3 / 10));
                bigPlayer(ui, st, player, x + 2, y + 2, left, h - 4);
                browser(ui, st, player, x + left + 8, y + 2, w - left - 10, h - 4);
            } else {
                int dock = 46;
                browser(ui, st, player, x + 2, y + 2, w - 4, h - dock - 8);
                miniPlayer(ui, st, player, x + 2, y + h - dock - 2, w - 4, dock);
            }
        } catch (ReflectiveOperationException | RuntimeException error) {
            ui.card(x + 4, y + 4, w - 8, 46, 9, false);
            ui.text("Music Hub tidak bisa dimuat.", x + 13, y + 13, Ui.TEXT);
            Throwable cause = error.getCause() == null ? error : error.getCause();
            ui.text(ui.fit(cause.getClass().getSimpleName() + ": " + cause.getMessage(), w - 26), x + 13, y + 29, Ui.DIM);
        }
    }

    // ------------------------------------------------------------------ player

    private static void bigPlayer(Ui ui, UiState st, Object player, int x, int y, int w, int h)
            throws ReflectiveOperationException {
        ui.card(x, y, w, h, 14, true);
        // Keep the player surface tied to the active Nebula theme and glass setting.
        if (ui.cfg.liquidGlass) {
            Draw.glassOutline(ui.g, x + 2, y + 2, w - 4, h - 4, ui.shapeRadius(12),
                    Draw.argb(ui.theme.accent2(), 0.32f));
        }
        Object track = call(PLAYER, player, "activeTrack");
        int cover = Math.max(32, Math.min(w - 20, h - 118));
        int cy = y + 8;
        cover(ui, player, track, x + (w - cover) / 2, cy, cover);
        cy += cover + 6;
        ui.textCentered(ui.fit(track == null ? "Belum ada lagu" : str(track, "title"), w - 14), x + w / 2, cy, Ui.TEXT);
        cy += 11;
        ui.textCentered(ui.fit(track == null ? "Pilih lagu di kanan" : str(track, "artist"), w - 14), x + w / 2, cy, Ui.DIM);
        cy += 14;
        seek(ui, player, "music:seek", x + 10, cy, w - 20);
        cy += 18;
        transport(ui, player, x + w / 2, cy, true);
        cy += 26;

        boolean shuffle = Boolean.TRUE.equals(call(PLAYER, player, "shuffle"));
        int repeat = (Integer) call(PLAYER, player, "repeatMode");
        int half = (w - 22) / 2;
        if (ui.button("music:shuffle", x + 8, cy, half, 14, "Acak", shuffle)) call(PLAYER, player, "toggleShuffle");
        if (ui.button("music:repeat", x + 14 + half, cy, half, 14, repeat == 0 ? "Ulang" : "Ulang •", repeat != 0))
            call(PLAYER, player, "cycleRepeatMode");
        cy += 18;
        if (cy + 14 <= y + h) volume(ui, player, x + 10, cy, w - 20);
    }

    private static void miniPlayer(Ui ui, UiState st, Object player, int x, int y, int w, int h)
            throws ReflectiveOperationException {
        ui.card(x, y, w, h, 20, true);
        if (ui.cfg.liquidGlass) {
            Draw.glassOutline(ui.g, x + 2, y + 2, w - 4, h - 4, ui.shapeRadius(16),
                    Draw.argb(ui.theme.accent2(), 0.32f));
        }
        Object track = call(PLAYER, player, "activeTrack");
        int cover = h - 16;
        cover(ui, player, track, x + 8, y + 4, cover);
        int textW = w - cover - 100;
        if (textW > 24) {
            ui.text(ui.fit(track == null ? "Belum ada lagu" : str(track, "title"), textW), x + cover + 14, y + 7, Ui.TEXT);
            ui.text(ui.fit(track == null ? "Pilih lagu" : str(track, "artist"), textW), x + cover + 14, y + 19, Ui.DIM);
        }
        transport(ui, player, x + w - 44, y + 7, false);
        seek(ui, player, "music:miniseek", x + 12, y + h - 13, w - 24);
    }

    private static void cover(Ui ui, Object player, Object track, int x, int y, int size)
            throws ReflectiveOperationException {
        ui.card(x - 2, y - 2, size + 4, size + 4, 7, false);
        if (track != null && Boolean.TRUE.equals(call(COVER, null, "ready"))) {
            Identifier id = (Identifier) call(COVER, null, "id");
            ui.g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0f, 0f, size, size, size, size);
        } else if (track == null || !thumb(ui, str(track, "coverUrl"), x, y, size)) {
            note(ui, x + size / 2, y + size / 2, Math.max(5, size / 6));
        }
    }

    private static boolean thumb(Ui ui, String url, int x, int y, int size) throws ReflectiveOperationException {
        if (url.isBlank()) return false;
        return Boolean.TRUE.equals(call(THUMBS, null, "drawOrRequest",
                new Class<?>[]{GuiGraphics.class, String.class, float.class, float.class, float.class, float.class},
                ui.g, url, (float) x, (float) y, (float) size, Math.max(0f, Math.min(1f, Draw.alpha))));
    }

    private static void note(Ui ui, int cx, int cy, int s) {
        ui.icon(dev.nebula.client.ui.render.Icons.MUSIC, cx, cy, s, ui.accentA(0.85f));
    }

    private static void seek(Ui ui, Object player, String id, int x, int y, int w)
            throws ReflectiveOperationException {
        long total = (Long) call(PLAYER, player, "estimatedTotalMs");
        long pos = (Long) call(PLAYER, player, "currentPositionMs");
        float t = total <= 0 ? 0f : Math.max(0f, Math.min(1f, pos / (float) total));
        // Seeking restarts the audio pipeline, so it happens on a tap only, never while dragging.
        if (total > 0 && ui.click(x - 2, y - 4, w + 4, 11)) {
            float to = Math.max(0f, Math.min(1f, (float) ((ui.clickX() - x) / w)));
            call(PLAYER, player, "seek", new Class<?>[]{long.class}, (long) (total * to));
            t = to;
        }
        Draw.round(ui.g, x, y, w, 3, 1, Draw.argb(0xFFFFFF, 0.16f));
        int fill = Math.round(w * t);
        if (fill > 0) Draw.round(ui.g, x, y, Math.max(2, fill), 3, 1, ui.accent());
        Draw.circle(ui.g, x + fill, y + 1, 3, 0xFFFFFFFF);
        if (id.equals("music:seek")) {
            ui.text(time(pos), x, y + 6, Ui.DIM);
            ui.textRight(time(total), x + w, y + 6, Ui.DIM);
        }
    }

    private static String time(long ms) {
        long s = Math.max(0, ms / 1000);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    /** Previous / play-pause / next with vector icons, centred on cx. */
    private static void transport(Ui ui, Object player, int cx, int y, boolean big)
            throws ReflectiveOperationException {
        boolean playing = Boolean.TRUE.equals(call(PLAYER, player, "isPlaying"));
        int side = big ? 22 : 20;
        int main = big ? 28 : 24;
        int gap = big ? 8 : 4;
        int mid = y + side / 2;
        int px = cx - main / 2 - gap - side;
        if (ui.button("music:prev:" + big, px, y, side, side, "", false)) call(PLAYER, player, "previous");
        skip(ui, px + side / 2, mid, false);
        if (ui.button("music:pp:" + big, cx - main / 2, mid - main / 2, main, main, "", true))
            call(PLAYER, player, "playPause");
        if (playing) {
            Draw.rect(ui.g, cx - 4, mid - 5, 3, 10, 0xFFFFFFFF);
            Draw.rect(ui.g, cx + 1, mid - 5, 3, 10, 0xFFFFFFFF);
        } else {
            triangle(ui, cx - 3, mid, 5, false, 0xFFFFFFFF);
        }
        int nx = cx + main / 2 + gap;
        if (ui.button("music:next:" + big, nx, y, side, side, "", false)) call(PLAYER, player, "next");
        skip(ui, nx + side / 2, mid, true);
    }

    private static void triangle(Ui ui, int x, int mid, int s, boolean left, int color) {
        for (int i = 0; i <= s; i++) {
            int half = left ? i : s - i;
            Draw.rect(ui.g, x + i, mid - half, 1, half * 2 + 1, Draw.col(color));
        }
    }

    private static void skip(Ui ui, int cx, int mid, boolean forward) {
        triangle(ui, forward ? cx - 4 : cx - 1, mid, 4, !forward, Ui.TEXT);
        Draw.rect(ui.g, forward ? cx + 2 : cx - 4, mid - 4, 2, 9, Draw.col(Ui.TEXT));
    }

    private static void volume(Ui ui, Object player, int x, int y, int w) throws ReflectiveOperationException {
        int volume = Math.round(((Number) call(PLAYER, player, "volume")).floatValue() * 100f);
        ui.text("Vol", x, y + 4, Ui.DIM);
        int next = ui.slider("music:volume", x + 22, y, w - 26, volume, 0, 100);
        if (next != volume) call(PLAYER, player, "setVolume", new Class<?>[]{float.class}, next / 100f);
    }

    // ------------------------------------------------------------------ browser

    private static void browser(Ui ui, UiState st, Object player, int x, int y, int w, int h)
            throws ReflectiveOperationException {
        int top = tabs(ui, x, y, w);
        if (tab <= T_LOCAL) top = searchRow(ui, st, x, top, w);
        int bodyH = y + h - top;
        if (bodyH < 20) return;
        float in = ui.spring("music:tabin", 1f, 220f, 18f, 1f);
        int slide = Math.round((1f - in) * 18f);
        viewTop = top;
        viewBottom = top + bodyH;
        String id = "scroll:nebula-music:" + tab;
        int cy = ui.beginScroll(id, x, top, w, bodyH) + slide;
        int end = switch (tab) {
            case T_LIBRARY -> library(ui, st, x, cy, w);
            case T_QUEUE -> queue(ui, st, player, x, cy, w);
            case T_LYRICS -> lyrics(ui, x, cy, w, bodyH);
            case T_SETTINGS -> MusicSettings.render(ui, st, x, cy, w, viewTop, viewBottom);
            default -> results(ui, st, player, x, cy, w);
        };
        ui.endScroll(id, x, top, w, bodyH, end - slide);
    }

    private static boolean hidden(int y, int h) {
        return y + h < viewTop || y > viewBottom;
    }

    /** Small glyph button; Ui.button hides labels on anything this narrow. */
    private static boolean mini(Ui ui, String id, int x, int y, int w, int h, String glyph) {
        boolean hit = ui.button(id, x, y, w, h, "", false);
        ui.textCentered(glyph, x + w / 2, y + (h - ui.th()) / 2, Ui.TEXT);
        return hit;
    }

    /** Pill tabs with a sliding highlight; two rows when the screen is narrow. */
    private static int tabs(Ui ui, int x, int y, int w) throws ReflectiveOperationException {
        int perRow = w >= 340 ? TABS.length : 4;
        int tw = (w - (perRow - 1) * 3) / perRow;
        int th = 17;
        float sx = ui.spring("music:pillx", x + (tab % perRow) * (tw + 3), 260f, 22f);
        float sy = ui.spring("music:pilly", y + (tab / perRow) * (th + 3), 260f, 22f);
        for (int i = 0; i < TABS.length; i++) {
            ui.card(x + (i % perRow) * (tw + 3), y + (i / perRow) * (th + 3), tw, th, 8, false);
        }
        ui.card(Math.round(sx), Math.round(sy), tw, th, 8, true);
        for (int i = 0; i < TABS.length; i++) {
            int bx = x + (i % perRow) * (tw + 3);
            int by = y + (i / perRow) * (th + 3);
            ui.textCentered(ui.fit(TABS[i], tw - 4), bx + tw / 2, by + 5, i == tab ? Ui.TEXT : Ui.DIM);
            if (ui.click(bx, by, tw, th) && i != tab) {
                tab = i;
                openCollection = "";
                ui.springSet("music:tabin", 0f);
            }
        }
        return y + ((TABS.length + perRow - 1) / perRow) * (th + 3) + 1;
    }

    private static int searchRow(Ui ui, UiState st, int x, int y, int w) throws ReflectiveOperationException {
        Object channel = channel(tab);
        Class<?> channelType = type(HUB + "$Channel");
        call(HUB, null, "ensureInitial", new Class<?>[]{channelType, Runnable.class}, channel, null);
        int fieldW = w - 108;
        StringBuilder query = ui.textField("music:search", x, y, fieldW, 18,
                tab == T_PLAYLIST ? "Nama atau link playlist" : "Cari judul atau artis");
        if (ui.button("music:search:go", x + fieldW + 3, y, 44, 18, "Cari", true)) {
            st.musicSearch = query.toString().trim();
            call(HUB, null, "search", new Class<?>[]{channelType, String.class, Runnable.class},
                    channel, st.musicSearch, null);
        }
        if (ui.button("music:gallery", x + fieldW + 50, y, 58, 18, gallery ? "Daftar" : "Galeri", false))
            gallery = !gallery;
        return y + 21;
    }

    private static int results(Ui ui, UiState st, Object player, int x, int y, int w)
            throws ReflectiveOperationException {
        Object channel = channel(tab);
        Class<?> channelType = type(HUB + "$Channel");
        boolean loading = Boolean.TRUE.equals(call(HUB, null, "loading"));
        String status = String.valueOf(call(HUB, null, "status"));
        List<?> tracks = list(call(HUB, null, "tracks", new Class<?>[]{channelType}, channel));

        ui.text(ui.fit(loading ? "Memuat..." : status, w - 62), x + 2, y + 3, Ui.DIM);
        String query = String.valueOf(call(HUB, null, "lastQuery", new Class<?>[]{channelType}, channel));
        if (tab == T_PLAYLIST && query.startsWith("https://music.youtube.com/playlist")
                && ui.button("music:saveplaylist", x + w - 56, y, 54, 14, "Simpan", true)) {
            call(HUB, null, "saveOpenPlaylist");
            st.toast("Menyimpan playlist...", false);
        }
        int cy = y + 17;
        if (tracks.isEmpty()) return empty(ui, x, cy, w, loading ? "Mencari lagu..." : "Belum ada lagu. Coba cari dulu.");

        int cols = gallery ? Math.max(2, w / 78) : 1;
        int cardW = (w - (cols - 1) * 4) / cols;
        int rowH = gallery ? cardW + 40 : 30;
        for (int i = 0; i < tracks.size(); i++) {
            int bx = x + (i % cols) * (cardW + 4);
            int by = cy + (i / cols) * rowH;
            if (hidden(by, rowH)) continue;
            Object track = tracks.get(i);
            Object active = call(PLAYER, player, "activeTrack");
            boolean current = active != null && str(active, "id").equals(str(track, "id"));
            boolean isList = str(track, "externalUrl").startsWith("https://music.youtube.com/playlist")
                    && str(track, "ytVideoId").isEmpty();
            String key = "music:t:" + tab + ":" + i;
            int action = gallery
                    ? galleryCard(ui, key, track, bx, by, cardW, rowH - 4, current, isList)
                    : row(ui, key, track, bx, by, cardW, rowH - 3, current, isList ? null : "+", isList ? null : "♥");
            if (action == 1) {
                call(HUB, null, "play", new Class<?>[]{type(PLAYER + "$NativeTrack"), channelType}, track, channel);
            } else if (action == 2) {
                call(PLAYER, player, "enqueue", new Class<?>[]{type(PLAYER + "$NativeTrack")}, track);
                st.toast("Masuk antrean", false);
            } else if (action == 3) {
                save(st, track);
            }
        }
        cy += ((tracks.size() + cols - 1) / cols) * rowH;

        if (Boolean.TRUE.equals(call(HUB, null, "hasMore", new Class<?>[]{channelType}, channel))) {
            boolean more = Boolean.TRUE.equals(call(HUB, null, "loadingMore", new Class<?>[]{channelType}, channel));
            if (ui.button("music:more", x, cy, w, 18, more ? "Memuat..." : "Muat lagi", false))
                call(HUB, null, "loadMore", new Class<?>[]{channelType, Runnable.class}, channel, null);
            cy += 22;
        }
        return cy;
    }

    /** Cover card. Only the small buttons react, so a swipe anywhere else scrolls. 1=play 2=queue 3=save. */
    private static int galleryCard(Ui ui, String key, Object track, int x, int y, int w, int h,
            boolean current, boolean isList) throws ReflectiveOperationException {
        ui.card(x, y, w, h, 9, current);
        int art = w - 8;
        if (!thumb(ui, str(track, "coverUrl"), x + 4, y + 4, art)) {
            Draw.round(ui.g, x + 4, y + 4, art, art, 6, ui.accentA(0.18f));
            note(ui, x + w / 2, y + 4 + art / 2, Math.max(5, art / 6));
        }
        int action = 0;
        int play = 18;
        int px = x + w - play - 6;
        int py = y + art - play + 2;
        if (ui.button(key + ":p", px, py, play, play, "", true)) action = 1;
        triangle(ui, px + 7, py + play / 2, 5, false, 0xFFFFFFFF);
        ui.text(ui.fit(str(track, "title"), w - 8), x + 4, y + art + 7, Ui.TEXT);
        if (isList) {
            ui.text(ui.fit(str(track, "artist"), w - 8), x + 4, y + art + 19, Ui.DIM);
        } else {
            ui.text(ui.fit(str(track, "artist"), w - 34), x + 4, y + art + 21, Ui.DIM);
            if (mini(ui, key + ":q", x + w - 30, y + art + 18, 13, 14, "+")) action = 2;
            if (mini(ui, key + ":s", x + w - 16, y + art + 18, 13, 14, "♥")) action = 3;
        }
        return action;
    }

    /** List row with a tappable thumbnail and up to two small actions. 1=play 2=first 3=second. */
    private static int row(Ui ui, String key, Object track, int x, int y, int w, int h, boolean current,
            String first, String second) throws ReflectiveOperationException {
        ui.card(x, y, w, h, 7, current);
        int art = h - 6;
        int action = 0;
        if (ui.button(key + ":p", x + 3, y + 3, art, art, "", false)) action = 1;
        if (!thumb(ui, str(track, "coverUrl"), x + 3, y + 3, art))
            triangle(ui, x + 3 + art / 2 - 2, y + h / 2, 4, false, Ui.TEXT);
        int actions = (first == null ? 0 : 22) + (second == null ? 0 : 22);
        ui.text(ui.fit(str(track, "title"), w - art - actions - 16), x + art + 9, y + 4, Ui.TEXT);
        ui.text(ui.fit(str(track, "artist"), w - art - actions - 16), x + art + 9, y + h - 12, Ui.DIM);
        int bx = x + w - 3;
        if (second != null) {
            bx -= 20;
            if (mini(ui, key + ":b", bx, y + 4, 20, h - 8, second)) action = 3;
            bx -= 2;
        }
        if (first != null) {
            bx -= 20;
            if (mini(ui, key + ":a", bx, y + 4, 20, h - 8, first)) action = 2;
        }
        return action;
    }

    private static int empty(Ui ui, int x, int y, int w, String message) {
        ui.card(x, y, w, 30, 9, false);
        ui.textCentered(ui.fit(message, w - 12), x + w / 2, y + 11, Ui.DIM);
        return y + 34;
    }

    // ------------------------------------------------------------------ collection and queue

    private static List<?> playlists() throws ReflectiveOperationException {
        return list(call(PLAYLISTS, call(PLAYLISTS, null, "get"), "playlists"));
    }

    private static void save(UiState st, Object track) throws ReflectiveOperationException {
        Object manager = call(PLAYLISTS, null, "get");
        Object target = null;
        for (Object p : playlists()) {
            if (COLLECTION.equals(str(p, "name"))) target = p;
        }
        if (target == null) {
            target = call(PLAYLISTS, manager, "createPlaylist", new Class<?>[]{String.class}, COLLECTION);
        }
        boolean added = Boolean.TRUE.equals(call(PLAYLISTS, manager, "addTrack",
                new Class<?>[]{String.class, type(PLAYER + "$NativeTrack")}, str(target, "id"), track));
        st.toast(added ? "Disimpan ke Koleksiku" : "Sudah ada di Koleksiku", false);
    }

    private static int library(Ui ui, UiState st, int x, int y, int w) throws ReflectiveOperationException {
        Object manager = call(PLAYLISTS, null, "get");
        Object open = null;
        for (Object p : playlists()) {
            if (str(p, "id").equals(openCollection)) open = p;
        }
        int cy = y;
        if (open == null) {
            List<?> all = playlists();
            if (all.isEmpty()) return empty(ui, x, cy, w, "Tekan ♥ di lagu untuk menyimpannya di sini.");
            for (int i = 0; i < all.size(); i++) {
                Object p = all.get(i);
                if (ui.button("music:lib:" + i, x, cy, w, 24,
                        str(p, "name") + "  ·  " + list(field(p, "tracks")).size() + " lagu", false))
                    openCollection = str(p, "id");
                cy += 28;
            }
            return cy;
        }
        if (ui.button("music:lib:back", x, cy, 60, 16, "Kembali", false)) openCollection = "";
        ui.text(ui.fit(str(open, "name"), w - 68), x + 66, cy + 4, Ui.TEXT);
        cy += 20;
        List<?> tracks = list(field(open, "tracks"));
        if (tracks.isEmpty()) return empty(ui, x, cy, w, "Playlist ini masih kosong.");
        int remove = -1;
        for (int i = 0; i < tracks.size(); i++, cy += 30) {
            if (hidden(cy, 30)) continue;
            int action = row(ui, "music:libt:" + i, tracks.get(i), x, cy, w, 27, false, "✕", null);
            if (action == 1) {
                call(PLAYLISTS, manager, "playPlaylist", new Class<?>[]{String.class, int.class}, openCollection, i);
            } else if (action == 2) {
                remove = i;
            }
        }
        if (remove >= 0) {
            call(PLAYLISTS, manager, "removeTrack", new Class<?>[]{String.class, int.class}, openCollection, remove);
        }
        return cy;
    }

    private static int queue(Ui ui, UiState st, Object player, int x, int y, int w)
            throws ReflectiveOperationException {
        List<?> queue = List.copyOf(list(call(PLAYER, player, "queue")));
        if (queue.isEmpty()) return empty(ui, x, y, w, "Antrean kosong. Tekan + di lagu.");
        int current = (Integer) call(PLAYER, player, "queueIndex");
        int cy = y;
        int remove = -1;
        for (int i = 0; i < queue.size(); i++, cy += 30) {
            if (hidden(cy, 30)) continue;
            int action = row(ui, "music:q:" + i, queue.get(i), x, cy, w, 27, i == current, "✕", null);
            if (action == 1) {
                call(PLAYER, player, "playQueueIndex", new Class<?>[]{int.class}, i);
            } else if (action == 2) {
                remove = i;
            }
        }
        if (remove >= 0) call(PLAYER, player, "removeQueueIndex", new Class<?>[]{int.class}, remove);
        return cy;
    }

    private static int lyricHueRgb(int hue) {
        float h = Math.floorMod(hue, 360) / 60.0f;
        int sector = (int) h;
        float f = h - sector, p = 0.45f, q = 1.0f - 0.55f * f, t = 0.45f + 0.55f * f;
        float r, g, b;
        switch (sector) {
            case 0 -> { r = 1; g = t; b = p; }
            case 1 -> { r = q; g = 1; b = p; }
            case 2 -> { r = p; g = 1; b = t; }
            case 3 -> { r = p; g = q; b = 1; }
            case 4 -> { r = t; g = p; b = 1; }
            default -> { r = 1; g = p; b = q; }
        }
        return ((int)(r * 255) << 16) | ((int)(g * 255) << 8) | (int)(b * 255);
    }

    // ------------------------------------------------------------------ lyrics

    /** Karaoke view: the sung line stays in the middle and lines glide between positions. */
    private static int lyrics(Ui ui, int x, int y, int w, int h) throws ReflectiveOperationException {
        Object media = call(MEDIA, null, "get");
        Object lyrics = call(MEDIA, media, "lyrics");
        List<?> lines = lyrics == null ? List.of() : list(field(lyrics, "lines"));
        int half = Math.max(30, (w - 12) / 2);
        if (ui.button("music:lyric:latin", x + 4, y + 2, half, 16, "Latin", lyricLatin)) lyricLatin = !lyricLatin;
        if (ui.button("music:lyric:translation", x + 8 + half, y + 2, half, 16, "Terjemahan", lyricTranslation)) lyricTranslation = !lyricTranslation;
        dev.nebula.client.config.NebulaConfig cfg = dev.nebula.client.config.NebulaConfig.get();
        if (ui.button("music:lyric:color", x + 4, y + 21, 58, 16, "Warna", cfg.musicLyricCustomColor)) {
            cfg.musicLyricCustomColor = !cfg.musicLyricCustomColor;
            dev.nebula.client.config.NebulaConfig.save();
        }
        int hue = Math.max(0, Math.min(359, cfg.musicLyricHue));
        int nextHue = ui.slider("music:lyric:hue", x + 68, y + 23, Math.max(12, w - 76), hue, 0, 359);
        if (nextHue != hue) {
            cfg.musicLyricHue = nextHue;
            cfg.musicLyricCustomColor = true;
            dev.nebula.client.config.NebulaConfig.save();
        }
        int lyricColor = cfg.musicLyricCustomColor
                ? (0xFF000000 | lyricHueRgb(cfg.musicLyricHue)) : Ui.TEXT;
        if (lines.isEmpty()) return empty(ui, x, y + h / 2 - 16, w, "Lirik belum tersedia");
        long position = (Long) call(MEDIA, media, "positionRaw");
        int index = (Integer) call(lyrics.getClass().getName(), lyrics, "indexOfLastStartedBefore",
                new Class<?>[]{long.class}, position);
        float at = ui.spring("music:lyricpos", Math.max(0, index), 120f, 20f);
        int mid = y + 40 + (h - 40) / 2 - 4;
        int spacing = 22 + (lyricLatin ? 11 : 0) + (lyricTranslation ? 11 : 0);
        for (int i = 0; i < lines.size(); i++) {
            int ly = mid + Math.round((i - at) * (float) spacing);
            if (ly < y + 40 || ly + spacing > y + h) continue;
            String line = ui.fit(str(lines.get(i), "text"), w - 16);
            if (i == index) {
                ui.card(x + 2, ly - 6, w - 4, spacing - 2, 9, true);
                ui.textCentered(line, x + w / 2, ly, lyricColor);
            } else {
                ui.textCentered(line, x + w / 2, ly, Ui.dim(Math.abs(i - index) == 1 ? 0.85f : 0.45f));
            }
            int offset = 10;
            long start = ((Number) field(lines.get(i), "start")).longValue();
            if (lyricLatin) {
                String latin = (String) call(lyrics.getClass().getName(), lyrics, "annotation",
                        new Class<?>[]{long.class, boolean.class}, start, true);
                if (!latin.isBlank()) ui.textCentered(ui.fit(latin, w - 16), x + w / 2, ly + offset, Ui.DIM);
                offset += 11;
            }
            if (lyricTranslation) {
                String translated = (String) call(lyrics.getClass().getName(), lyrics, "annotation",
                        new Class<?>[]{long.class, boolean.class}, start, false);
                if (!translated.isBlank()) ui.textCentered(ui.fit(translated, w - 16), x + w / 2, ly + offset, Ui.DIM);
            }
        }
        return y + h - 6;
    }
}
