package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Nebula-native Stream overview and HUD controls backed by the existing stream runtime. */
public final class StreamPage {
    private static final String MANAGER = "dev.nebulamusicmusic.streambridge.StreamBridgeManager";
    private static final String CONFIG = "dev.nebulamusicmusic.config.ConfigManager";
    private StreamPage() {}
    private static int activeTab = 0;
    private static boolean connectionBuffersLoaded;
    private static String openPalette = "";
    private static final String[] TABS = {"Sources", "HUD", "Controls", "Overlay", "Filters", "Requests"};

    private static Object call(Class<?> owner, Object target, String name, Class<?>... args)
            throws ReflectiveOperationException {
        return owner.getMethod(name, args).invoke(target);
    }
    private static Object field(Object target, String name) throws ReflectiveOperationException {
        Field f = target.getClass().getField(name);
        return f.get(target);
    }
    private static String text(Object value) { return value == null ? "—" : String.valueOf(value); }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        studioBackdrop(ui, x, y, w, h);
        int nextTab = activeTab;
        String id = "scroll:nebula-stream:" + activeTab;
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = Math.max(80, w - 14), cy = top + 2;
        try {
            Class<?> managerType = Class.forName(MANAGER);
            Object manager = call(managerType, null, "get");
            Object youtube = call(managerType, manager, "youtube");
            Object tiktok = call(managerType, manager, "tiktok");
            Object saweria = call(managerType, manager, "saweria");
            Object socia = call(managerType, manager, "sociaBuzz");
            Object metrics = call(managerType, manager, "metrics");

            // Studio header: use the shared Nebula card renderer and theme.
            // Keep this presentation-only; the stream runtime remains unchanged.
            ui.card(px, cy, pw, 62, 12, true);
            if (ui.glass) {
                Draw.round(ui.g, px + 8, cy + 4, Math.max(1, pw - 16), 1, 1,
                        (ui.accent() & 0x00FFFFFF) | 0x28000000);
            }
            // Lightweight constellation accents, kept away from header text.
            if (pw >= 300) {
                int sx = px + pw - 32, sy = cy + 17;
                int tint = (ui.accent() & 0x00FFFFFF) | 0x50000000;
                Draw.round(ui.g, sx, sy, 3, 3, 1, tint);
                Draw.round(ui.g, sx + 10, sy + 8, 3, 3, 1, tint);
                Draw.round(ui.g, sx + 19, sy - 2, 2, 2, 1, tint);
            }
            // Accent rail follows the active theme and respects the global glass setting.
            Draw.roundGradient(ui.g, px + 8, cy + 3, Math.max(1, pw - 16), 2, 1,
                    ui.accent(), 0xFF000000 | ui.theme.accent2());
            // Decorative orbital points stay in the right-hand header gutter.
            if (pw >= 340) {
                int ax = px + pw - 74, ay = cy + 39;
                int tint = (ui.accent() & 0x00FFFFFF) | 0x35000000;
                Draw.round(ui.g, ax, ay, 2, 2, 1, tint);
                Draw.round(ui.g, ax + 13, ay - 5, 2, 2, 1, tint);
                Draw.round(ui.g, ax + 24, ay + 3, 3, 3, 1, tint);
                Draw.round(ui.g, ax + 38, ay - 3, 2, 2, 1, tint);
                Draw.round(ui.g, ax + 49, ay + 5, 2, 2, 1, tint);
            }
            // Reserve the decorative gutter only when it fits; truncate on narrow screens.
            int headerTextWidth = Math.max(1, pw - (pw >= 340 ? 82 : 24));
            ui.text(ui.fit("NEBULA STREAM BRIDGE", headerTextWidth), px + 12, cy + 8, Ui.TEXT);
            ui.text(ui.fit("Broadcast studio", headerTextWidth), px + 12, cy + 23, Ui.DIM);
            boolean studioConnected = Boolean.TRUE.equals(call(managerType, manager, "isAnyConnected"));
            boolean studioRunning = Boolean.TRUE.equals(call(managerType, manager, "isAnyRunning"));
            String studioStatus = studioConnected ? "Connected" : studioRunning ? "Connecting" : "Offline";
            // Connection indicator: pulse only while connecting, never when idle.
            int statusColor = studioConnected ? Ui.OK : studioRunning ? ui.accent() : Ui.DIM;
            float pulse = studioRunning && !studioConnected && Draw.quality >= 2
                    ? 0.65f + 0.35f * (float) Math.sin((System.currentTimeMillis() % 1600L) * Math.PI / 800.0)
                    : 1.0f;
            if (ui.glass && studioRunning && !studioConnected && Draw.quality > 0) {
                Draw.round(ui.g, px + 10, cy + 39, 9, 9, 4,
                        (statusColor & 0xFFFFFF) | (Math.round(45 * pulse) << 24));
            }
            Draw.round(ui.g, px + 12, cy + 41, 5, 5, 2, statusColor);
            ui.text(ui.fit(studioStatus, pw - 30), px + 22, cy + 40, statusColor);
            cy += 70;

            // A compact glass status strip separates the header from studio navigation.
            if (ui.glass && Draw.quality > 0) {
                int tint = (ui.accent() & 0xFFFFFF) | 0x30000000;
                Draw.roundGradient(ui.g, px + 6, cy - 5, Math.max(1, pw - 12), 1, 1,
                        tint, (ui.theme.accent2() & 0xFFFFFF) | 0x18000000);
            }

            // Native studio navigation with independent scroll positions.
            int tabGap = pw < 150 ? 2 : 4;
            int tabWidth = Math.max(1, (pw - (TABS.length - 1) * tabGap) / TABS.length);
            for (int i = 0; i < TABS.length; i++) {
                int tx = px + i * (tabWidth + tabGap);
                float hover = ui.anim("stream:tab:hover:" + i,
                        ui.hover(tx, cy, tabWidth, 22) ? 1f : 0f, 12f);
                if (hover > 0.01f) {
                    int glow = (ui.accent() & 0x00FFFFFF) | (Math.round(70 * hover) << 24);
                    Draw.round(ui.g, tx + 3, cy + 20, Math.max(1, tabWidth - 6), 2, 1, glow);
                }
                if (ui.button("stream:tab:" + i, tx, cy,
                        tabWidth, 22, TABS[i], activeTab == i)) nextTab = i;
            }
            cy += 28;
            Draw.roundGradient(ui.g, px, cy - 3, pw, 1, 1,
                    (ui.accent() & 0x00FFFFFF) | 0x60000000,
                    (0xFF000000 | ui.theme.accent2()) & 0x00FFFFFF | 0x30000000);
            // Tab selection rail stays inside the navigation bounds.
            if (Draw.quality > 0) {
                // Animate the selection rail without moving the clickable tab bounds.
                float rail = ui.anim("stream:tab:rail", activeTab, 14f);
                int selectedX = px + Math.round(rail * (tabWidth + tabGap));
                Draw.roundGradient(ui.g, selectedX + 3, cy - 5, Math.max(1, tabWidth - 6), 2, 1,
                        ui.accent(), 0xFF000000 | ui.theme.accent2());
            }
            // Content-entry accent: animate only the active panel's decoration.
            // Keep controls stationary so touch hitboxes never move during a tab switch.
            float panelEntry = 1f;
            for (int i = 0; i < TABS.length; i++) {
                float progress = ui.anim("stream:panel:entry:" + i, activeTab == i ? 1f : 0f, 12f);
                if (activeTab == i) panelEntry = progress;
            }
            if (Draw.quality > 0 && panelEntry > 0.01f) {
                int entryWidth = Math.max(1, Math.round((pw - 8) * panelEntry));
                Draw.roundGradient(ui.g, px + 4, cy, entryWidth, 2, 1,
                        ui.accent(), 0xFF000000 | ui.theme.accent2());
            }
            cy += 5;
            // Master switch: nothing is drawn in game while this is off.
            Class<?> masterType = Class.forName(CONFIG);
            cy = toggle(ui, masterType, call(masterType, null, "get"), px, cy, pw,
                    "Tampilkan Stream HUD di game", "streamBridgeEnabled");
            if (activeTab == 0) {
            // Connection controls live in the native Nebula workspace, not the legacy screen.
            Class<?> connectionConfig = Class.forName(CONFIG);
            Object connection = call(connectionConfig, null, "get");
            cy = ui.section("Live connections", px, cy, pw);
            cy = connectionEditor(ui, managerType, manager, connectionConfig, connection,
                    px, cy, pw, "YouTube Live", "streamYoutubeTarget", "connectYouTube", "disconnectYouTube");
            cy = connectionEditor(ui, managerType, manager, connectionConfig, connection,
                    px, cy, pw, "TikTok Live", "streamTiktokUsername", "connectTikTok", "disconnectTikTok");
            cy = nativeDonationSources(ui, managerType, manager, connectionConfig, connection, px, cy, pw);
            cy = ui.section("Connection status", px, cy, pw);
            if (pw >= 260) {
                int half = (pw - 5) / 2;
                statusCard(ui, px, cy, half, "YouTube Live", youtube);
                statusCard(ui, px + half + 5, cy, half, "TikTok Live", tiktok);
                cy += 34;
                statusCard(ui, px, cy, half, "Saweria", saweria);
                statusCard(ui, px + half + 5, cy, half, "SociaBuzz", socia);
                cy += 34;
            } else {
                cy = statusCard(ui, px, cy, pw, "YouTube Live", youtube);
                cy = statusCard(ui, px, cy, pw, "TikTok Live", tiktok);
                cy = statusCard(ui, px, cy, pw, "Saweria", saweria);
                cy = statusCard(ui, px, cy, pw, "SociaBuzz", socia);
            }
            boolean connected = Boolean.TRUE.equals(call(managerType, manager, "isAnyConnected"));
            boolean running = Boolean.TRUE.equals(call(managerType, manager, "isAnyRunning"));
            ui.card(px, cy, pw, 43, 10, connected);
            ui.text("Runtime", px + 8, cy + 7, Ui.TEXT);
            ui.text(ui.fit(connected ? "At least one integration connected" : running ? "Service starting / reconnecting" : "No active stream connection", pw - 16),
                    px + 8, cy + 23, connected ? Ui.TEXT : Ui.DIM);
            cy += 49;

            cy = ui.section("Live metrics", px, cy, pw);
            String[] labels = {"Viewers", "Likes", "Chat messages", "Donations"};
            String[] values = {
                    text(call(metrics.getClass(), metrics, "viewerText")),
                    text(call(metrics.getClass(), metrics, "likeText")),
                    text(call(metrics.getClass(), metrics, "chatMessagesTotal")),
                    text(call(metrics.getClass(), metrics, "donationIdrText"))
            };
            int gap = 5, columns = pw >= 340 ? 2 : 1;
            int cellW = (pw - (columns - 1) * gap) / columns;
            for (int i = 0; i < labels.length; i++) {
                int bx = px + (i % columns) * (cellW + gap);
                int by = cy + (i / columns) * 39;
                ui.card(bx, by, cellW, 34, 9, false);
                Draw.round(ui.g, bx + 4, by + 6, 2, 21, 1, (ui.accent() & 0x00FFFFFF) | 0x80000000);
                ui.text(ui.fit(labels[i], cellW - 16), bx + 9, by + 5, Ui.DIM);
                ui.text(ui.fit(values[i], cellW - 14), bx + 9, by + 18, Ui.TEXT);
            }
            cy += ((labels.length + columns - 1) / columns) * 39;

            }
            if (activeTab == 1) {
            if (ui.button("stream:hud:drag", px, cy, pw, 26, "Geser elemen di HUD Editor", true)) openHudEditor(st);
            cy += 32;
            cy = ui.section("Stream HUD", px, cy, pw);
            Class<?> configManager = Class.forName(CONFIG);
            Object config = call(configManager, null, "get");
            String[] hudLabels = {"Chat 3D (utama)", "Chat HUD", "Floating 3D chat", "Follower notifications",
                    "Like notifications", "Donation alert banner", "Timer HUD", "Device ticker"};
            String[] hudFields = {"enable3dChatBubbles", "streamChatHud", "streamFloatingChat3dEnabled", "streamFollowerToastEnabled",
                    "streamLikeNoticeEnabled", "streamAlertBanner", "streamTimerHudEnabled", "streamDeviceTickerEnabled"};
            if (pw >= 340) {
                int half = (pw - 5) / 2;
                for (int i = 0; i < hudLabels.length; i++) {
                    toggle(ui, configManager, config, px + (i % 2) * (half + 5),
                            cy + (i / 2) * 27, half, hudLabels[i], hudFields[i]);
                }
                cy += ((hudLabels.length + 1) / 2) * 27;
            } else {
                for (int i = 0; i < hudLabels.length; i++)
                    cy = toggle(ui, configManager, config, px, cy, pw, hudLabels[i], hudFields[i]);
            }

            cy = ui.section("HUD position", px, cy + 3, pw);
            String[] positionNames = {"Chat", "Alerts", "Requester", "Followers", "Queue", "Device", "Donation", "Timer"};
            String[] positionKeys = {"Chat", "Alert", "Requester", "Follower", "Queue", "Device", "Donation", "Timer"};
            for (int i = 0; i < positionKeys.length; i++) {
                cy = positionControl(ui, configManager, config, px, cy, pw, positionNames[i],
                        "stream" + positionKeys[i] + "X", "stream" + positionKeys[i] + "Y");
            }

            cy = ui.section("HUD size", px, cy + 3, pw);
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Chat 2D", "streamChatScale");
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Chat 3D", "streamFloatingChat3dScale");

            cy = ui.section("Notification & overlay size", px, cy + 3, pw);
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Follow / Like", "streamFollowerScale");
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Donation banner", "streamDonationScale");
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Donation timer", "streamTimerScale");
            cy = scaleControl(ui, configManager, config, px, cy, pw, "Device ticker", "streamDeviceScale");

            cy = ui.section("HUD details", px, cy + 3, pw);
            cy = toggle(ui, configManager, config, px, cy, pw, "Request queue HUD", "streamQueueHudEnabled");
            cy = toggle(ui, configManager, config, px, cy, pw, "Requester badge", "streamRequesterBadge");
            cy = toggle(ui, configManager, config, px, cy, pw, "Join notifications", "streamJoinNotify");
            cy = toggle(ui, configManager, config, px, cy, pw, "Donation goal", "streamDonationGoalEnabled");
            cy = toggle(ui, configManager, config, px, cy, pw, "Device FPS", "streamDeviceTickerShowFps");
            cy = intControl(ui, configManager, config, px, cy, pw, "Chat duration (s)", "streamChatDurationSec", 1, 60);
            cy = ui.section("HUD opacity", px, cy + 3, pw);
            cy = percentControl(ui, configManager, config, px, cy, pw, "HUD opacity", "streamHudOpacity");
            cy = ui.section("Live Chat - Appearance", px, cy + 3, pw);
            cy = enumControl(ui, configManager, config, px, cy, pw, "Chat style", "streamChatUiStyle");
            cy = enumControl(ui, configManager, config, px, cy, pw, "Chat direction", "streamChatDirection");
            cy = toggle(ui, configManager, config, px, cy, pw, "3D chat mode", "streamChat3dMode");
            cy = palette(ui, configManager, config, px, cy, pw, "Nama viewer", "streamChatNamePalette");
            cy = palette(ui, configManager, config, px, cy, pw, "Isi chat", "streamChatBodyPalette");

            }
            if (activeTab == 4) {
                cy = filterEditor(ui, manager, px, cy, pw, "Blocked words", "banwords", "getBanwords", "addBanword", "removeBanword");
                cy = filterEditor(ui, manager, px, cy, pw, "Blocked users", "blockedUsers", "getBlockedUsernames", "blockUsername", "unblockUsername");
                cy = filterEditor(ui, manager, px, cy, pw, "Request blacklist", "requestBlacklist", "getKeywords", "addKeyword", "removeKeyword");
            }
            if (activeTab == 3) {
                cy = ui.section("Custom overlay", px, cy, pw);
                if (ui.button("stream:overlay:open", px, cy, pw, 26, "Kelola overlay (gambar / video / chroma key)", true)) {
                    var overlays = dev.nebulamusicmusic.render.ExternalHudEditor.Holder.current;
                    if (overlays != null) overlays.openManager(net.minecraft.client.Minecraft.getInstance().screen);
                }
                cy += 32;
            }
            if (activeTab == 5) {
                cy = StreamRequestsPanel.render(ui, st, px, cy, pw);
            }
            if (activeTab == 2) {
            Class<?> cfgType = Class.forName(CONFIG);
            Object cfg = call(cfgType, null, "get");
            cy = ui.section("Music requests", px, cy + 3, pw);
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Enable requests", "streamRequestEnabled");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Require approval", "streamRequestRequireApproval");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Auto play", "streamRequestAutoPlay");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Donor priority", "streamRequestDonorPriority");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "BGM fallback", "streamRequestAutoBgmFallback");
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Queue limit", "streamRequestMaxQueue", 1, 100);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Requests per user", "streamRequestMaxPerUser", 1, 20);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Global cooldown (s)", "streamRequestGlobalCooldownSec", 0, 300);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "User cooldown (s)", "streamRequestUserCooldownSec", 0, 3600);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Max duration (s)", "streamRequestMaxDurationSec", 30, 3600);
            cy = ui.section("Donation timer", px, cy + 3, pw);
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Enable timer", "streamTimerEnabled");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Show timer HUD", "streamTimerHudEnabled");
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Auto multiple", "streamTimerAutoMultiple");
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Seconds per 1k", "streamTimerPer1kSec", 1, 3600);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Initial seconds", "streamTimerInitialSec", 0, 86400);
            cy = intControl(ui, cfgType, cfg, px, cy, pw, "Coin rate (IDR)", "streamTimerCoinRateIdr", 1, 100000);
            cy = ui.section("Donation goal", px, cy + 3, pw);
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Enable goal", "streamDonationGoalEnabled");
            cy = stringControl(ui, cfgType, cfg, px, cy, pw, "Goal title", "streamDonationGoalTitle");
            cy = goalControl(ui, cfgType, cfg, px, cy, pw);
            cy = ui.section("Notifications", px, cy + 3, pw);
            cy = toggle(ui, cfgType, cfg, px, cy, pw, "Notification sound", "streamNotifSoundEnabled");
            cy = percentControl(ui, cfgType, cfg, px, cy, pw, "Notification volume", "streamNotifSoundVolume");
            cy = ui.section("Stream controls", px, cy + 3, pw);
            if (ui.button("stream:testdonation", px, cy, pw, 24, "Tes donasi", false)) {
                call(managerType, manager, "triggerSociaBuzzTestDonation");
                st.toast("Donasi percobaan dikirim", false);
            }
            cy += 30;
            if (ui.button("stream:sync", px, cy, pw, 24, "Refresh configuration", false)) {
                call(managerType, manager, "syncFromConfig");
                st.toast("Stream configuration refreshed", false);
            }
            cy += 30;
            if (ui.button("stream:disconnect", px, cy, pw, 24,
                    st.armed("stream:disconnect") ? "Confirm disconnect" : "Disconnect all sources", false)) {
                if (st.confirm("stream:disconnect")) {
                    call(managerType, manager, "disconnectAll");
                    st.toast("Disconnect requested", false);
                } else st.toast("Click again to disconnect", false);
            }
            cy += 30;
            }
            if (activeTab == 0) cy = StreamExtrasPanel.sources(ui, st, px, cy, pw);
            if (activeTab == 1) cy = StreamExtrasPanel.hud(ui, st, px, cy, pw);
            if (activeTab == 2) cy = StreamExtrasPanel.controls(ui, st, px, cy, pw);
        } catch (ReflectiveOperationException | RuntimeException error) {
            ui.card(px, cy, pw, 48, 9, false);
            ui.text("Stream workspace could not be loaded.", px + 9, cy + 9, Ui.TEXT);
            // Do not expose reflected exception messages: they may contain connection details.
            ui.text(ui.fit("Error: " + error.getClass().getSimpleName() + " · Check stream settings", pw - 18), px + 9, cy + 25, Ui.DIM);
            cy += 54;
        }
        ui.endScroll(id, x, y, w, h, cy);
        // Switch after finishing the current scroll pass so each tab keeps its own offset.
        activeTab = nextTab;
    }

    private static void openHudEditor(UiState st) {
        try {
            Class<?> editor = Class.forName("dev.nebulamusicmusic.gui.StreamHudEditorScreen");
            var mc = net.minecraft.client.Minecraft.getInstance();
            mc.setScreen((net.minecraft.client.gui.screens.Screen) editor.getConstructors()[0].newInstance(mc.screen));
        } catch (ReflectiveOperationException error) {
            st.toast("HUD Editor tidak bisa dibuka", true);
        }
    }

    /** Cycle the configured enum without depending on the legacy screen. */
    private static int stringControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
            String label, String fieldName) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        String id = "stream:edit:" + fieldName;
        StringBuilder buffer = ui.textBuffer(id);
        if (buffer.length() == 0 && !id.equals(ui.focusText)) {
            Object current = f.get(config);
            if (current != null) buffer.append(current);
        }
        ui.card(x, y, w, 62, 9, false);
        ui.text(ui.fit(label, Math.max(1, w - 12)), x + 6, y + 5, Ui.TEXT);
        ui.textField(id, x + 6, y + 19, Math.max(1, w - 12), 20, label);
        if (ui.button(id + ":save", x + 6, y + 41, Math.max(1, w - 12), 17, "Save", true)) {
            String value = buffer.toString().trim();
            if (!value.isEmpty()) {
                f.set(config, value.substring(0, Math.min(120, value.length())));
                call(manager, null, "save");
            }
        }
        return y + 66;
    }

    private static int goalControl(Ui ui, Class<?> manager, Object config, int x, int y, int w)
            throws ReflectiveOperationException {
        Field f = config.getClass().getField("streamDonationGoalTargetIdr");
        long value = f.getLong(config);
        String id = "stream:goal:target";
        StringBuilder buffer = ui.textBuffer(id);
        if (buffer.length() == 0 && !id.equals(ui.focusText)) buffer.append(value);
        ui.card(x, y, w, 62, 9, false);
        ui.text("Goal target (IDR)", x + 6, y + 5, Ui.TEXT);
        ui.textField(id, x + 6, y + 19, Math.max(1, w - 12), 20, "Amount");
        if (ui.button(id + ":save", x + 6, y + 41, Math.max(1, w - 12), 17, "Save", true)) {
            try {
                long amount = Long.parseLong(buffer.toString().trim());
                if (amount > 0) {
                    f.setLong(config, amount);
                    call(manager, null, "save");
                }
            } catch (NumberFormatException ignored) { }
        }
        return y + 66;
    }

    private static int enumControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
            String label, String fieldName) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        Object value = f.get(config);
        Object[] choices = f.getType().getEnumConstants();
        if (choices == null || choices.length == 0) return y;
        // Gaya Neon / Terminal sudah dilepas dari pilihan.
        choices = java.util.Arrays.stream(choices)
                .filter(c -> !((Enum<?>) c).name().equals("NEON_TERMINAL")).toArray();
        int index = 0;
        for (int i = 0; i < choices.length; i++) if (choices[i] == value) index = i;
        String name = value instanceof Enum<?> e ? e.name().replace('_', ' ') : "Default";
        ui.card(x, y, w, 31, 8, false);
        ui.text(ui.fit(label + ": " + name, Math.max(1, w - 54)), x + 6, y + 10, Ui.TEXT);
        if (ui.button("stream:enum:" + fieldName, x + w - 45, y + 5, 41, 21, "Next", false)) {
            f.set(config, choices[(index + 1) % choices.length]);
            call(manager, null, "save");
        }
        return y + 35;
    }

    private static int percentControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
            String label, String fieldName) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        int value = Math.max(0, Math.min(100, Math.round(f.getFloat(config) * 100)));
        ui.card(x, y, w, 43, 9, false);
        ui.text(ui.fit(label + ": " + value + "%", Math.max(1, w - 12)), x + 6, y + 5, Ui.TEXT);
        int next = ui.slider("stream:percent:" + fieldName, x + 6, y + 22, Math.max(1, w - 12), value, 0, 100);
        if (next != value) {
            f.setFloat(config, next / 100f);
            call(manager, null, "save");
        }
        return y + 48;
    }

    private static int intControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
            String label, String fieldName, int min, int max) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        int value = Math.max(min, Math.min(max, f.getInt(config)));
        String id = "stream:number:" + fieldName;
        ui.card(x, y, w, 43, 9, false);
        ui.text(ui.fit(label + ": " + value, Math.max(1, w - 12)), x + 6, y + 5, Ui.TEXT);
        int next = ui.slider(id, x + 6, y + 22, Math.max(1, w - 12), value, min, max);
        if (next != value) {
            f.setInt(config, next);
            call(manager, null, "save");
        }
        return y + 48;
    }

    /** Normalized HUD anchors. -1 preserves the renderer's automatic placement. */
    private static int positionControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
            String label, String xField, String yField) throws ReflectiveOperationException {
        Field fx = config.getClass().getField(xField), fy = config.getClass().getField(yField);
        float vx = fx.getFloat(config), vy = fy.getFloat(config);
        String id = "stream:position:" + xField;
        ui.card(x, y, w, 77, 9, false);
        ui.text(ui.fit(label, Math.max(1, w - 52)), x + 7, y + 5, Ui.TEXT);
        if (ui.button(id + ":auto", x + w - 43, y + 3, 39, 18, "Auto", false)) {
            fx.setFloat(config, -1f);
            fy.setFloat(config, -1f);
            call(manager, null, "save");
            vx = vy = -1f;
        }
        int ix = vx < 0 || !Float.isFinite(vx) ? 0 : Math.round(Math.min(1f, vx) * 100);
        int iy = vy < 0 || !Float.isFinite(vy) ? 0 : Math.round(Math.min(1f, vy) * 100);
        ui.text("X " + (vx < 0 ? "Auto" : ix + "%"), x + 7, y + 25, Ui.DIM);
        int nx = ui.slider(id + ":x", x + 7, y + 35, Math.max(1, w - 14), ix, 0, 100);
        ui.text("Y " + (vy < 0 ? "Auto" : iy + "%"), x + 7, y + 48, Ui.DIM);
        int ny = ui.slider(id + ":y", x + 7, y + 58, Math.max(1, w - 14), iy, 0, 100);
        if (nx != ix || ny != iy) {
            if (nx != ix) fx.setFloat(config, nx / 100f);
            if (ny != iy) fy.setFloat(config, ny / 100f);
            call(manager, null, "save");
        }
        return y + 82;
    }

    private static int filterEditor(Ui ui, Object manager, int x, int y, int w,
            String label, String accessor, String getter, String add, String remove)
            throws ReflectiveOperationException {
        Object filter = call(manager.getClass(), manager, accessor);
        Class<?> type = filter.getClass();
        Object raw = call(type, filter, getter);
        java.util.List<?> entries = raw instanceof java.util.List<?> list ? list : java.util.List.of();
        y = ui.section(label, x, y, w);
        String id = "stream:filter:" + accessor;
        StringBuilder input = ui.textBuffer(id);
        ui.textField(id, x + 4, y, Math.max(1, w - 52), 22, "Add entry");
        if (ui.button(id + ":add", x + w - 44, y, 44, 22, "Add", true)) {
            String value = input.toString().trim();
            if (!value.isEmpty()) {
                type.getMethod(add, String.class).invoke(filter, value);
                input.setLength(0);
            }
        }
        y += 28;
        for (Object entry : entries) {
            String value = String.valueOf(entry);
            ui.card(x, y, w, 25, 8, false);
            ui.text(ui.fit(value, Math.max(1, w - 56)), x + 6, y + 8, Ui.TEXT);
            if (ui.button(id + ":remove:" + value, x + w - 44, y + 2, 42, 21, "Remove", false))
                type.getMethod(remove, String.class).invoke(filter, value);
            y += 28;
        }
        return y + 5;
    }

    /** Native source controls in the Nebula workspace. */
    private static int nativeDonationSources(Ui ui, Class<?> managerType, Object manager,
            Class<?> configType, Object config, int x, int y, int w) throws ReflectiveOperationException {
        y = ui.section("Donation sources", x, y, w);
        Field portField = config.getClass().getField("streamSaweriaPort");
        String portId = "stream:source:saweria:port";
        StringBuilder port = ui.textBuffer(portId);
        if (port.length() == 0 && !portId.equals(ui.focusText))
            port.append(portField.getInt(config));
        ui.card(x, y, w, 83, 10, false);
        ui.text("Saweria webhook", x + 8, y + 6, Ui.TEXT);
        ui.textField(portId, x + 7, y + 20, Math.max(1, w - 14), 20, "Port (1024-65535)");
        int half = Math.max(1, (w - 17) / 2);
        if (ui.button("stream:saweria:start", x + 7, y + 44, half, 22, "Start", true)) {
            try {
                int n = Integer.parseInt(port.toString().trim());
                if (n < 1024 || n > 65535) throw new NumberFormatException();
                portField.setInt(config, n);
                call(configType, null, "save");
                boolean ok = Boolean.TRUE.equals(managerType.getMethod("startSaweria", int.class).invoke(manager, n));
                ui.text(ok ? "Start requested" : "Start failed", x + 8, y + 69, Ui.DIM);
            } catch (NumberFormatException invalid) {
                ui.text("Invalid port", x + 8, y + 69, Ui.DIM);
            }
        }
        if (ui.button("stream:saweria:stop", x + 10 + half, y + 44, half, 22, "Stop", false))
            call(managerType, manager, "stopSaweria");
        y += 89;
        Field urlField = config.getClass().getField("sociaBuzzOverlayUrl");
        String id = "stream:source:sociabuzz:url";
        StringBuilder url = ui.textBuffer(id);
        if (url.length() == 0 && !id.equals(ui.focusText)) {
            Object value = urlField.get(config);
            if (value != null) url.append(value);
        }
        ui.card(x, y, w, 83, 10, false);
        ui.text("SociaBuzz", x + 8, y + 6, Ui.TEXT);
        ui.textField(id, x + 7, y + 20, Math.max(1, w - 14), 20, "Overlay URL");
        if (ui.button("stream:sociabuzz:connect", x + 7, y + 44, half, 22, "Connect", true)) {
            String target = url.toString().trim();
            if (!target.isEmpty()) {
                urlField.set(config, target);
                call(configType, null, "save");
                managerType.getMethod("connectSociaBuzz", String.class).invoke(manager, target);
            }
        }
        if (ui.button("stream:sociabuzz:disconnect", x + 10 + half, y + 44, half, 22, "Disconnect", false))
            call(managerType, manager, "disconnectSociaBuzz");
        return y + 89;
    }

    private static int connectionEditor(Ui ui, Class<?> managerType, Object manager,
            Class<?> configType, Object config, int x, int y, int w, String label,
            String fieldName, String connectMethod, String disconnectMethod) throws ReflectiveOperationException {
        Field field = config.getClass().getField(fieldName);
        String id = "stream:connection:" + fieldName;
        StringBuilder buffer = ui.textBuffer(id);
        if (buffer.length() == 0 && !id.equals(ui.focusText)) {
            Object value = field.get(config);
            if (value != null) buffer.append(value);
        }
        ui.card(x, y, w, 82, 10, false);
        ui.text(ui.fit(label, w - 16), x + 8, y + 6, Ui.TEXT);
        ui.textField(id, x + 7, y + 20, Math.max(1, w - 14), 20, label + " target");
        int half = Math.max(1, (w - 17) / 2);
        if (ui.button(id + ":connect", x + 7, y + 44, half, 22, "Connect", true)) {
            String target = buffer.toString().trim();
            if (!target.isEmpty()) {
                field.set(config, target);
                call(configType, null, "save");
                Object result = managerType.getMethod(connectMethod, String.class).invoke(manager, target);
                ui.text(Boolean.TRUE.equals(result) ? "Connect requested" : "Connection blocked", x + 8, y + 68, Ui.DIM);
            }
        }
        if (ui.button(id + ":disconnect", x + 10 + half, y + 44, half, 22, "Disconnect", false))
            managerType.getMethod(disconnectMethod).invoke(manager);
        return y + 87;
    }

    /** Subtle stationary starfield; bounded to the workspace, never intercepts input.
     * Low quality skips decoration, and light mode uses a softer ink tint.
     */
    private static void studioBackdrop(Ui ui, int x, int y, int w, int h) {
        if (w < 40 || h < 40 || Draw.quality <= 0) return;
        int tint = ui.accent();
        int alpha = Ui.LIGHT_MODE ? 0x12 : 0x20;
        int count = Draw.quality >= 2 ? 18 : 8;
        for (int i = 0; i < count; i++) {
            int sx = x + 4 + Math.floorMod(i * 73 + 19, w - 8);
            int sy = y + 4 + Math.floorMod(i * 47 + 11, h - 8);
            int size = i % 5 == 0 ? 2 : 1;
            // Slow twinkle only at high quality; geometry remains stationary.
            // Low quality keeps the original static backdrop.
            int starAlpha = alpha;
            if (Draw.quality >= 2 && i % 3 == 0) {
                double phase = (System.currentTimeMillis() % 12000L) * (Math.PI * 2.0 / 12000.0) + i;
                starAlpha = Math.max(4, Math.round(alpha * (0.72f + 0.28f * (float) Math.sin(phase))));
            }
            Draw.rect(ui.g, sx, sy, size, size, (tint & 0xFFFFFF) | (starAlpha << 24));
        }
        // Thin edge rails keep the content readable and leave the scroll area unobstructed.
        int rail = (tint & 0xFFFFFF) | ((alpha / 2) << 24);
        Draw.rect(ui.g, x + 1, y + 4, 1, h - 8, rail);
        Draw.rect(ui.g, x + w - 2, y + 4, 1, h - 8, rail);
    }

    /** Uses the same persisted scale range and increments as the advanced stream screen. */
    private static int scaleControl(Ui ui, Class<?> manager, Object config, int x, int y, int w,
                                    String label, String fieldName) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        float raw = f.getFloat(config);
        float value = Float.isFinite(raw) && raw > 0 ? Math.max(0.5F, Math.min(2.0F, raw)) : 1.0F;
        // On narrow mobile layouts, put the label above the controls instead of clipping it.
        boolean stacked = w < 155;
        int height = stacked ? 49 : 31;
        ui.card(x, y, w, height, 9, false);
        // Spatial glass: a restrained top reflection and a size indicator.
        if (ui.glass) {
            Draw.roundGradient(ui.g, x + 7, y + 2, Math.max(1, w - 14), 1, 1,
                    (ui.accent() & 0xFFFFFF) | 0x45000000,
                    (0xFF000000 | ui.theme.accent2()) & 0xFFFFFF | 0x18000000);
        }
        int trackW = Math.max(0, w - 12);
        int fillW = Math.round(trackW * (value - 0.5F) / 1.5F);
        Draw.rect(ui.g, x + 6, y + height - 3, trackW, 1, (ui.accent() & 0xFFFFFF) | 0x20000000);
        Draw.rect(ui.g, x + 6, y + height - 3, fillW, 1, (ui.accent() & 0xFFFFFF) | 0xA0000000);
        int buttonW = Math.max(12, Math.min(20, (w - 10) / 3));
        int bx = stacked ? x + Math.max(3, (w - 3 * buttonW - 4) / 2) : x + w - 3 * buttonW - 6;
        int buttonY = y + (stacked ? 23 : 5);
        ui.text(ui.fit(label + "  " + Math.round(value * 100) + "%", Math.max(1, stacked ? w - 10 : bx - x - 8)),
                x + 5, y + (stacked ? 6 : 9), Ui.TEXT);
        float next = value;
        if (ui.button("stream:scale:" + fieldName + ":minus", bx, buttonY, buttonW, 21, "-", false))
            next = Math.max(0.5F, Math.round((value - 0.05F) * 20.0F) / 20.0F);
        if (ui.button("stream:scale:" + fieldName + ":reset", bx + buttonW + 2, buttonY, buttonW, 21, "1x", false))
            next = 1.0F;
        if (ui.button("stream:scale:" + fieldName + ":plus", bx + 2 * (buttonW + 2), buttonY, buttonW, 21, "+", false))
            next = Math.min(2.0F, Math.round((value + 0.05F) * 20.0F) / 20.0F);
        // A continuous slider complements the precise +/- controls.
        // Keep the existing persisted range and 5% steps.
        int sliderValue = Math.round(value * 100);
        int changed = ui.slider("stream:scale:slider:" + fieldName, x + 5,
                y + height + 2, Math.max(1, w - 10), sliderValue, 50, 200);
        if (changed != sliderValue) next = Math.max(0.5F, Math.min(2.0F, Math.round(changed / 5.0F) * 0.05F));
        if (next != value) {
            f.setFloat(config, next);
            call(manager, null, "save");
        }
        return y + height + 22;
    }

    // Local preview colors; avoid a compile-time dependency on the optional stream UI helper.
    private static int paletteColor(int index, int fallback) {
        // Match the stream renderer's ChatColors palette exactly.
        int[] colors = {0, 0xFFFFFF, 0xFF5555, 0xFF9944, 0xFFDD55,
                0x55DD88, 0x55E5EF, 0x6699FF, 0xBB77FF, 0xFF77BB};
        return index <= 0 || index >= colors.length ? fallback : 0xFF000000 | colors[index];
    }

    private static int palette(Ui ui, Class<?> manager, Object config, int x, int y, int w,
                               String label, String fieldName) throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        int selected = f.getInt(config);
        String[] names = {"Default", "White", "Red", "Orange", "Yellow", "Green", "Cyan", "Blue", "Purple", "Pink"};
        ui.card(x, y, w, 34, 8, false);
        Draw.roundGradient(ui.g, x + 4, y + 2, Math.max(1, w - 8), 1, 1, ui.accent(), 0xFF000000 | ui.theme.accent2());
        ui.text(ui.fit(label, Math.max(1, w - 54)), x + 6, y + 4, Ui.TEXT);
        int preview = paletteColor(selected, ui.accent());
        Draw.round(ui.g, x + 6, y + 17, 10, 10, 2, preview);
        String selectedName = selected >= 0 && selected < names.length ? names[selected] : "Default";
        ui.text(ui.fit(selectedName, w >= 150 ? w - 52 : w - 26), x + 20, y + 18, Ui.DIM);
        if (w >= 150) {
            Draw.round(ui.g, x + w - 24, y + 12, 18, 13, 4, preview);
        }
        // Expand the palette inline so it stays inside the scroll clip on mobile.
        boolean expanded = fieldName.equals(openPalette);
        if (ui.button("stream:palette:expand:" + fieldName, x + Math.max(0, w - 46), y + 3,
                Math.min(42, w), 15, expanded ? "Close" : "Edit", false)) {
            openPalette = expanded ? "" : fieldName;
            expanded = !expanded;
        }
        y += 38;
        if (!expanded) return y;
        int columns = w >= 280 ? 5 : w >= 165 ? 3 : 2;
        int gap = 3, cell = Math.max(1, (w - (columns - 1) * gap) / columns);
        for (int i = 0; i < names.length; i++) {
            int bx = x + (i % columns) * (cell + gap), by = y + (i / columns) * 23;
            if (ui.button("stream:palette:" + fieldName + ":" + i, bx, by, cell, 20, names[i], selected == i)) {
                f.setInt(config, i);
                call(manager, null, "save");
                openPalette = "";
            }
            // Draw after the button so the color preview remains visible.
            int chip = paletteColor(i, ui.accent());
            Draw.round(ui.g, bx + 3, by + 18, Math.max(1, cell - 6), 1, 1, chip);
        }
        return y + ((names.length + columns - 1) / columns) * 23 + 3;
    }

    private static int statusCard(Ui ui, int x, int y, int w, String label, Object bridge)
            throws ReflectiveOperationException {
        Object status = call(bridge.getClass(), bridge, "status");
        Object message = call(bridge.getClass(), bridge, "statusMessage");
        boolean connected = "CONNECTED".equalsIgnoreCase(text(status));
        ui.card(x, y, w, 30, 9, connected);
        // Connection state is readable without relying on color alone.
        Draw.round(ui.g, x + 5, y + 6, 2, 17, 1, connected ? Ui.OK : Ui.dim(0.45f));
        if (ui.glass && Draw.quality > 0) {
            Draw.roundGradient(ui.g, x + 9, y + 2, Math.max(1, w - 18), 1, 1,
                    (ui.accent() & 0xFFFFFF) | 0x35000000,
                    (ui.theme.accent2() & 0xFFFFFF) | 0x10000000);
        }
        ui.text(ui.fit(label, w - 20), x + 10, y + 5, Ui.TEXT);
        String line = text(status) + (message == null || String.valueOf(message).isBlank() ? "" : " · " + message);
        ui.text(ui.fit(line, w - 20), x + 10, y + 18, connected ? Ui.OK : Ui.DIM);
        return y + 34;
    }

    private static int toggle(Ui ui, Class<?> manager, Object config, int x, int y, int w, String label, String fieldName)
            throws ReflectiveOperationException {
        Field f = config.getClass().getField(fieldName);
        boolean value = f.getBoolean(config);
        ui.card(x, y, w, 23, 9, value);
        if (ui.glass) {
            Draw.round(ui.g, x + 6, y + 2, Math.max(1, w - 12), 1, 1,
                    (ui.accent() & 0x00FFFFFF) | 0x28000000);
        }
        if (value) Draw.round(ui.g, x + 3, y + 5, 2, 13, 1, ui.accent());
        ui.text(ui.fit(label, w - 44), x + 8, y + 7, value ? Ui.TEXT : Ui.DIM);
        boolean next = ui.toggle("stream:toggle:" + fieldName, x + w - 29, y + 3, value);
        if (next != value) {
            f.setBoolean(config, next);
            call(manager, null, "save");
        }
        return y + 27;
    }
}
