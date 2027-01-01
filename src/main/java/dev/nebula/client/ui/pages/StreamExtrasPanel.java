package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.BridgeLauncher;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.render.ChatBubble3dManager;
import dev.nebulamusicmusic.render.ExtraHud;
import dev.nebulamusicmusic.streambridge.LiveTimerManager;
import dev.nebulamusicmusic.streambridge.StreamBridgeLicenseManager;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.StreamSoundLibrary;
import dev.nebulamusicmusic.streambridge.request.RequestAccessMode;
import net.minecraft.client.Minecraft;

/** Pengaturan Stream lanjutan, dibagi ke tab halaman Live Stream. */
final class StreamExtrasPanel {
    private StreamExtrasPanel() {}

    private static boolean dirty;
    private static boolean licenseChecked;

    /** Simpan setelah nilai baru benar-benar masuk ke config. */
    private static void flush() {
        if (dirty) ConfigManager.save();
        dirty = false;
    }

    static int sources(Ui ui, UiState st, int x, int y, int w) {
        NebulaConfig cfg = ConfigManager.get();
        if (!licenseChecked) {
            licenseChecked = true;
            StreamBridgeLicenseManager.recalculateActivation();
        }
        y = ui.section("Tempel dan salin", x, y, w);
        if (ui.button("x:pyt", x, y, w, 22, "Tempel link YouTube", false)) {
            paste(ui, st, "stream:connection:streamYoutubeTarget", v -> cfg.streamYoutubeTarget = v);
        }
        y += 26;
        if (ui.button("x:ptt", x, y, w, 22, "Tempel username TikTok", false)) {
            paste(ui, st, "stream:connection:streamTiktokUsername", v -> cfg.streamTiktokUsername = v);
        }
        y += 26;
        if (ui.button("x:psb", x, y, w, 22, "Tempel link SociaBuzz", false)) {
            paste(ui, st, "stream:source:sociabuzz:url", v -> cfg.sociaBuzzOverlayUrl = v);
        }
        y += 26;
        if (ui.button("x:copyhook", x, y, w, 22, "Salin URL webhook Saweria", false)) {
            Minecraft.getInstance().keyboardHandler.setClipboard("http://localhost:" + cfg.streamSaweriaPort + "/saweria");
            st.toast("URL disalin", false);
        }
        y += 28;
        y = ui.section("TikTok lanjutan", x, y, w);
        boolean local = check(ui, "Pakai Local Bridge", "x:ttlocal", x, y, w, cfg.streamTiktokLocalMode);
        if (local != cfg.streamTiktokLocalMode) {
            cfg.streamTiktokLocalMode = local;
            cfg.streamTiktokTarget = StreamBridgeManager.resolveTikTokTarget(cfg);
            ConfigManager.save();
        }
        y += 22;
        String url = input(ui, "x:tturl", "URL Local Bridge", cfg.streamTiktokLocalUrl, x, y, w);
        if (url != null) { cfg.streamTiktokLocalUrl = url; ConfigManager.save(); }
        y += 36;
        String sign = input(ui, "x:ttsign", "Custom sign server", cfg.streamTiktokSignKey, x, y, w);
        if (sign != null) { cfg.streamTiktokSignKey = sign; ConfigManager.save(); }
        y += 36;
        if (ui.button("x:ttconnect", x, y, w, 22, "Hubungkan TikTok sesuai mode", true)) {
            StreamBridgeManager manager = StreamBridgeManager.get();
            boolean ok = manager.connectTikTokByMode(cfg.streamTiktokLocalMode,
                    cfg.streamTiktokLocalMode ? cfg.streamTiktokLocalUrl : cfg.streamTiktokUsername);
            st.toast(ok ? "Menghubungkan TikTok" : manager.lastConnectionError(), !ok);
        }
        flush();
        return y + 28;
    }

    static int hud(Ui ui, UiState st, int x, int y, int w) {
        NebulaConfig cfg = ConfigManager.get();
        y = ui.section("Balon chat 3D", x, y, w);
        cfg.chatBubble3dScale = percent(ui, "Ukuran", "x:bscale", x, y, w, cfg.chatBubble3dScale, 50, 200);
        y += 20;
        cfg.chatBubble3dDurationMs = number(ui, "Durasi (detik)", "x:bdur", x, y, w, cfg.chatBubble3dDurationMs / 1000, 2, 30) * 1000;
        y += 20;
        cfg.chatBubble3dMaxVisible = number(ui, "Maks balon", "x:bmax", x, y, w, cfg.chatBubble3dMaxVisible, 1, 16);
        y += 20;
        cfg.chatBubble3dMaxPinned = number(ui, "Maks disematkan", "x:bpin", x, y, w, cfg.chatBubble3dMaxPinned, 0, 8);
        y += 20;
        cfg.chatBubble3dInteractEnabled = check(ui, "Bisa diinteraksi", "x:bint", x, y, w, cfg.chatBubble3dInteractEnabled);
        y += 24;
        if (ui.button("x:btheme", x, y, w, 22, "Tema balon: " + cfg.bubbleTheme().fallbackLabel, false)) {
            cfg.chatBubbleTheme = cfg.bubbleTheme().next();
            ConfigManager.save();
        }
        y += 26;
        if (ui.button("x:bpop", x, y, w, 22, "Animasi muncul: " + cfg.bubblePopAnim().localizedLabel(), false)) {
            cfg.chatBubble3dPopAnim = cfg.bubblePopAnim().next();
            ConfigManager.save();
        }
        y += 26;
        if (ui.button("x:avatar", x, y, w, 22, "Bentuk avatar: " + cfg.avatarShape().name(), false)) {
            cfg.chatAvatarShape = cfg.avatarShape().next();
            ConfigManager.save();
        }
        y += 28;

        String zone = ChatBubble3dManager.normalizeSpawnZone(cfg.chatBubble3dSpawnZones);
        if (ui.button("x:zone", x, y, w, 22, "Zona muncul: " + ChatBubble3dManager.spawnZoneLabel(zone), false)) {
            cfg.chatBubble3dSpawnZones = ChatBubble3dManager.nextSpawnZone(cfg.chatBubble3dSpawnZones);
            ConfigManager.save();
        }
        y += 28;

        y = ui.section("Tampilan lain", x, y, w);
        if (ui.button("x:resetpos", x, y, w, 22,
                st.armed("x:resetpos") ? "Ketuk lagi untuk reset" : "Reset semua posisi HUD", false)) {
            if (st.confirm("x:resetpos")) {
                resetPositions(cfg);
                st.toast("Posisi HUD direset", false);
            }
        }
        y += 26;
        if (ui.button("x:frame", x, y, w, 22, "Bingkai UI: " + cfg.streamFrame().name(), false)) {
            cfg.streamUiFrame = cfg.streamFrame().next();
            ConfigManager.save();
        }
        y += 26;
        cfg.streamAlertScale = percent(ui, "Ukuran alert", "x:salert", x, y, w, cfg.streamAlertScale, 50, 200);
        y += 20;
        cfg.streamQueueScale = percent(ui, "Ukuran antrean", "x:squeue", x, y, w, cfg.streamQueueScale, 50, 200);
        y += 20;
        cfg.streamRequesterScale = percent(ui, "Ukuran requester", "x:sreq", x, y, w, cfg.streamRequesterScale, 50, 200);
        y += 20;
        cfg.streamQuickToggleButton = check(ui, "Tombol chat cepat", "x:quick", x, y, w, cfg.streamQuickToggleButton);
        y += 20;
        cfg.showTopBar = check(ui, "Top bar", "x:topbar", x, y, w, cfg.showTopBar);
        cfg.showTopbarIsland = cfg.showTopBar;
        y += 24;
        String brand = input(ui, "x:brand", "Nama HP di ticker", cfg.streamDeviceBrandOverride, x, y, w);
        if (brand != null) { cfg.streamDeviceBrandOverride = brand; ConfigManager.save(); }
        y += 36;
        String soc = input(ui, "x:soc", "Nama chipset di ticker", cfg.streamDeviceSocOverride, x, y, w);
        if (soc != null) { cfg.streamDeviceSocOverride = soc; ConfigManager.save(); }
        y += 36;
        if (ui.button("x:sim", x, y, w, 22, "Simulasi chat dan request", true)) {
            StreamBridgeManager.get().triggerOfflineSimulation();
            st.toast("Simulasi dimulai", false);
        }
        flush();
        return y + 28;
    }

    static int controls(Ui ui, UiState st, int x, int y, int w) {
        NebulaConfig cfg = ConfigManager.get();
        int half = Math.max(1, (w - 5) / 2);

        y = ui.section("Aturan request", x, y, w);
        if (ui.button("x:wake", x, y, w, 22,
                BridgeLauncher.isBridgeActive() ? "Bridge request siap" : "Bangunkan bridge request", false)) {
            BridgeLauncher.wakeBridgeSilently();
        }
        y += 26;
        RequestAccessMode access = cfg.streamRequestAccess == null ? RequestAccessMode.ALL : cfg.streamRequestAccess;
        if (ui.button("x:access", x, y, w, 22, "Akses: " + access.label, false)) {
            cfg.streamRequestAccess = access.next();
            ConfigManager.save();
        }
        y += 26;
        String min = input(ui, "x:mindon", "Minimal donasi (Rp)", String.valueOf(cfg.streamRequestMinDonationIdr), x, y, w);
        if (min != null) {
            try {
                cfg.streamRequestMinDonationIdr = Math.max(0L, Long.parseLong(min));
                ConfigManager.save();
            } catch (NumberFormatException invalid) {
                st.toast("Isi angka saja", true);
            }
        }
        y += 36;
        cfg.streamRequestDonorMaxDurationSec = number(ui, "Durasi donatur (dtk)", "x:donor", x, y, w, cfg.streamRequestDonorMaxDurationSec, 0, 3600);
        y += 20;
        cfg.streamRequestVoteSkipThreshold = number(ui, "Batas vote skip", "x:vote", x, y, w, cfg.streamRequestVoteSkipThreshold, 1, 20);
        y += 20;
        cfg.streamFilterBlockWholeMessage = check(ui, "Blokir seluruh pesan banword", "x:block", x, y, w, cfg.streamFilterBlockWholeMessage);
        y += 24;
        if (ui.button("x:bgm", x, y, w, 22, "BGM: " + playlistName(cfg.streamRequestBgmPlaylistId), false)) {
            cfg.streamRequestBgmPlaylistId = nextPlaylist(cfg.streamRequestBgmPlaylistId);
            ConfigManager.save();
        }
        y += 26;
        if (ui.button("x:cooldown", x, y, half, 22, "Reset cooldown", false)) {
            StreamBridgeManager.get().requests().resetCooldowns();
        }
        if (ui.button("x:skipban", x + half + 5, y, half, 22, "Skip + blacklist", false)) {
            StreamBridgeManager.get().requests().skipAndBlacklistCurrentRequest();
        }
        y += 26;
        if (ui.button("x:all", x, y, w, 22, "Terima semua request", false)) {
            StreamBridgeManager.get().requests().approveAllPending();
        }
        y += 28;

        LiveTimerManager timer = LiveTimerManager.get();
        long seconds = Math.max(0, timer.remainingMs() / 1000);
        y = ui.section("Timer live " + String.format(java.util.Locale.ROOT, "%d:%02d:%02d",
                seconds / 3600, seconds / 60 % 60, seconds % 60), x, y, w);
        NebulaConfig timerCfg = ConfigManager.get();
        if (ui.button("x:thud", x, y, w, 22, timerCfg.streamTimerHudEnabled ? "Timer HUD: Nyala" : "Timer HUD: Mati",
                timerCfg.streamTimerHudEnabled)) {
            timerCfg.streamTimerHudEnabled = !timerCfg.streamTimerHudEnabled;
            ConfigManager.save();
        }
        y += 26;
        if (ui.button("x:trun", x, y, half, 22, timer.isRunning() ? "Jeda" : "Mulai", true)) timer.toggleRunning();
        if (ui.button("x:treset", x + half + 5, y, half, 22, "Reset", false)) timer.reset();
        y += 26;
        if (ui.button("x:tminus", x, y, half, 22, "-1 menit", false)) timer.addManualMinutes(-1);
        if (ui.button("x:tplus", x + half + 5, y, half, 22, "+1 menit", false)) timer.addManualMinutes(1);
        y += 26;
        var tiers = timer.tiersSnapshot();
        for (int i = 0; i < tiers.size(); i++) {
            var tier = tiers.get(i);
            ui.text("Rp" + tier.amountIdr + " = +" + tier.addSeconds + " dtk", x + 4, y + 2, Ui.TEXT);
            y += 14;
            int third = Math.max(1, (w - 8) / 3);
            if (ui.button("x:tierm" + i, x, y, third, 18, "-10 dtk", false)) timer.adjustTierSeconds(i, -10);
            if (ui.button("x:tierp" + i, x + third + 4, y, third, 18, "+10 dtk", false)) timer.adjustTierSeconds(i, 10);
            if (ui.button("x:tierd" + i, x + 2 * (third + 4), y, third, 18, "Hapus", false)) timer.removeTier(i);
            y += 22;
        }
        String tier = input(ui, "x:tier", "Tier baru: rupiah=detik", "", x, y, w);
        if (tier != null) {
            try {
                String[] parts = tier.split("=", 2);
                timer.addOrUpdateTier(Long.parseLong(parts[0].trim()), Integer.parseInt(parts[1].trim()));
                ui.textBuffer("x:tier").setLength(0);
            } catch (RuntimeException invalid) {
                st.toast("Format: 10000=60", true);
            }
        }
        y += 36;

        y = ui.section("Suara alert", x, y, w);
        if (ui.button("x:sound", x, y, w, 22, "Suara: " + StreamSoundLibrary.displayLabel(cfg.streamCustomNotifSound), false)) {
            cfg.streamCustomNotifSound = StreamSoundLibrary.cycleNextSound(cfg.streamCustomNotifSound);
            ConfigManager.save();
        }
        y += 26;
        if (ui.button("x:preview", x, y, w, 22, "Tes suara", true)) StreamSoundLibrary.playPreview(cfg.streamCustomNotifSound);
        flush();
        return y + 28;
    }

    private static void paste(Ui ui, UiState st, String bufferId, java.util.function.Consumer<String> target) {
        String value = Minecraft.getInstance().keyboardHandler.getClipboard();
        value = value == null ? "" : value.trim().replaceAll("[\\r\\n]+", "");
        if (value.isEmpty()) {
            st.toast("Clipboard kosong", true);
            return;
        }
        target.accept(value);
        ConfigManager.save();
        ui.textBuffer(bufferId).setLength(0);
        st.toast("Ditempel", false);
    }

    private static void resetPositions(NebulaConfig cfg) {
        ExtraHud.resetPositions();
        cfg.streamChatX = cfg.streamChatY = cfg.streamAlertX = cfg.streamAlertY = -1f;
        cfg.streamRequesterX = cfg.streamRequesterY = cfg.streamFollowerX = cfg.streamFollowerY = -1f;
        cfg.streamQueueX = cfg.streamQueueY = cfg.streamDeviceX = cfg.streamDeviceY = -1f;
        cfg.streamDonationX = cfg.streamDonationY = cfg.streamTimerX = cfg.streamTimerY = -1f;
        ConfigManager.save();
    }

    private static boolean check(Ui ui, String label, String id, int x, int y, int w, boolean value) {
        ui.text(ui.fit(label, w - 40), x + 4, y + 4, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 32, y, value);
        if (next != value) dirty = true;
        return next;
    }

    private static int number(Ui ui, String label, String id, int x, int y, int w, int value, int min, int max) {
        ui.text(label + ": " + value, x + 4, y + 4, Ui.TEXT);
        int shown = Math.max(min, Math.min(max, value));
        int next = ui.slider(id, x + w / 2, y, w / 2 - 6, shown, min, max);
        if (next == shown) return value;
        dirty = true;
        return next;
    }

    private static float percent(Ui ui, String label, String id, int x, int y, int w, float value, int min, int max) {
        int current = Math.round(value * 100);
        int next = number(ui, label + " %", id, x, y, w, current, min, max);
        return next == current ? value : next / 100f;
    }

    /** Kolom teks dengan tombol simpan. @return nilai baru saat disimpan, selain itu null. */
    private static String input(Ui ui, String id, String hint, String current, int x, int y, int w) {
        StringBuilder buffer = ui.textBuffer(id);
        if (buffer.length() == 0 && !id.equals(ui.focusText) && current != null) buffer.append(current);
        ui.text(hint, x + 4, y, Ui.DIM);
        ui.textField(id, x, y + 11, Math.max(1, w - 52), 20, hint);
        return ui.button(id + ":save", x + w - 48, y + 11, 48, 20, "Simpan", false) ? buffer.toString().trim() : null;
    }

    private static String playlistName(String id) {
        if (id != null) {
            for (PlaylistManager.Playlist playlist : PlaylistManager.get().playlists()) {
                if (id.equals(playlist.id)) return playlist.name;
            }
        }
        return "Auto";
    }

    /** Auto, lalu tiap playlist, lalu kembali ke Auto. */
    private static String nextPlaylist(String id) {
        var all = PlaylistManager.get().playlists();
        int index = -1;
        for (int i = 0; i < all.size(); i++) if (all.get(i).id.equals(id)) index = i;
        return index + 1 < all.size() ? all.get(index + 1).id : "";
    }
}
