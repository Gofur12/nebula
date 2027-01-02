package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.Page;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiMode;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;
import dev.nebula.client.ui.pages.PremiumLicensePage;
import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

/** Page bodies shared by both layouts. Each page draws inside the rectangle it is given. */
public final class Pages {
    private Pages() {}

    public static void render(Ui ui, UiState st, Page page, int x, int y, int w, int h) {
        if ((page == Page.PLAYER || page == Page.AUTOMATION)
                && !dev.nebula.client.runtime.PremiumLicense.isActive()) {
            ui.card(x + 4, y + 4, w - 12, 62, 9, true);
            ui.text(page.title + " — Premium", x + 12, y + 12, Ui.TEXT);
            ui.text("Premium license required", x + 12, y + 28, Ui.DIM);
            if (ui.button("premium:open:" + page.name(), x + 12, y + 43, w - 28, 17, "Open Premium", false))
                st.page = Page.PREMIUM_LICENSE;
            return;
        }
        switch (page) {
            case HOME -> home(ui, st, x, y, w, h);
            case VISUAL -> VisualPage.render(ui, st, x, y, w, h);
            case HUB -> HubPage.render(ui, st, x, y, w, h);
            case ANIMATION_3D -> Animation3DPage.render(ui, st, x, y, w, h);
            case SOUNDIFY -> SoundifyPage.render(ui, st, x, y, w, h);
            case MUSIC -> MusicPage.render(ui, st, x, y, w, h);
            case STREAM -> StreamPage.render(ui, st, x, y, w, h);
            case RENDERER, COMBAT, MOVEMENT, PLAYER, AUTOMATION, MACRO -> ModulePage.render(ui, st, page, x, y, w, h);
            case PERFORMANCE -> PerformancePage.render(ui, st, x, y, w, h);
            case COSMETIC -> CosmeticEditorPage.render(ui, st, x, y, w, h);
            case CYBERSPACE -> CyberspacePage.render(ui, st, x, y, w, h);
            case IRIS_SHADERS -> IrisShadersPage.render(ui, st, x, y, w, h);
            case CUSTOM_SKY -> ModulePage.render(ui, st, page, x, y, w, h);
            case NEBULA_SKY_3D -> NebulaSky3DPage.render(ui, st, x, y, w, h);
            case HUD_EDITOR -> CustomPages.hud(ui, st, x, y, w, h);
            case SETTINGS -> SettingsPage.render(ui, st, x, y, w, h);
            case CONFIG_MANAGER -> ConfigPage.render(ui, st, x, y, w, h);
            case KEYBIND -> keybind(ui, st, x, y, w, h);
            case PREMIUM_LICENSE -> PremiumLicensePage.render(ui, st, x, y, w, h);
            case ABOUT -> about(ui, st, x, y, w, h);
            case PVP -> { st.page = Page.MAIN_MENU; }
            case MAIN_MENU -> { /* handled by the layout (carousel / tile grid) */ }
        }
    }

    // ------------------------------------------------------------------ HOME

    private static void home(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:home";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig c = ui.cfg;
        Runtime rt = Runtime.getRuntime();
        long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
        int fps = net.minecraft.client.Minecraft.getInstance().getFps();
        int active = ModulePage.enabledCount(c);

        ui.card(px, cy, pw, 64, 10, true);
        ui.text("NEBULA CLIENT", px + 10, cy + 8, Ui.TEXT);
        ui.text("Modern Fabric client experience", px + 10, cy + 23, Ui.DIM);
        ui.text("v" + version() + "  ·  " + minecraftVersion(), px + 10, cy + 40, Ui.DIM);
        ui.chip(c.performancePreset, px + pw - ui.tw(c.performancePreset) - 24, cy + 8, true);
        cy += 72;

        cy = ui.section("Live status", px, cy, pw);
        int gap = 6, cardW = (pw - gap) / 2;
        metricCard(ui, px, cy, cardW, 40, "Current FPS", fps + "");
        metricCard(ui, px + cardW + gap, cy, cardW, 40, "Enabled Module Flags", active + "");
        cy += 46;
        metricCard(ui, px, cy, cardW, 40, "RAM Usage", usedMb + " MB");
        int ping = dev.nebula.client.runtime.NebulaFeatureRuntime.ping(net.minecraft.client.Minecraft.getInstance());
        metricCard(ui, px + cardW + gap, cy, cardW, 40, "Current Ping", ping < 0 ? "—" : ping + " ms");
        cy += 46;
        metricCard(ui, px, cy, cardW, 40, "Client Status",
                net.minecraft.client.Minecraft.getInstance().player == null ? "Offline" : "In World");
        metricCard(ui, px + cardW + gap, cy, cardW, 40, "Performance Status",
                fps >= c.targetUiFps ? "On target" : "Below target");
        cy += 48;

        cy = ui.section("Quick settings", px, cy, pw);
        cy = quickToggle(ui, px, cy, pw, "Liquid Glass", "home:glass", c.liquidGlass, v -> c.liquidGlass = v);
        cy = quickToggle(ui, px, cy, pw, "Liquid Glass Backdrop", "home:backdrop", c.liquidBackdrop, v -> c.liquidBackdrop = v);
        cy = quickToggle(ui, px, cy, pw, "Glossy Sheen", "home:gloss", c.glossyEnabled, v -> c.glossyEnabled = v);
        cy = quickToggle(ui, px, cy, pw, "Animations", "home:anim", c.animations, v -> c.animations = v);
        cy = quickToggle(ui, px, cy, pw, "Adaptive UI", "home:adaptive", c.adaptiveUi, v -> c.adaptiveUi = v);
        cy = quickToggle(ui, px, cy, pw, "Anime Sky", "home:animesky", c.animeSkyEnabled, v -> {
            c.animeSkyEnabled = v;
            net.minecraft.client.Minecraft.getInstance().reloadResourcePacks();
        });

        cy = ui.section("Quick Module Toggles", px, cy + 4, pw);
        List<String> favoriteIds = new ArrayList<>(c.favoriteModules);
        if (favoriteIds.isEmpty()) {
            cy = ui.paragraph("Star modules in Renderer, Movement, Player or Performance to pin them here.",
                    px + 2, cy, pw - 4, Ui.DIM);
        } else {
            favoriteIds.sort(String::compareToIgnoreCase);
            for (int i = 0; i < Math.min(4, favoriteIds.size()); i++) {
                String moduleId = favoriteIds.get(i);
                boolean enabled = c.moduleStates.getOrDefault(moduleId, false);
                ui.card(px, cy, pw, 24, 7, enabled);
                String label = moduleId.replace('_', ' ');
                ui.text(ui.fit(label, pw - 48), px + 8, cy + 7, enabled ? Ui.TEXT : Ui.DIM);
                boolean next = ui.toggle("home:module:" + moduleId, px + pw - 29, cy + 5, enabled);
                if (next != enabled) {
                    c.moduleStates.put(moduleId, next);
                    ModulePage.touchRecent(c, moduleId);
                    if (c.moduleNotifications) st.toast(label + (next ? " enabled" : " disabled"), false);
                    if (c.autoSave) NebulaConfig.save();
                }
                cy += 28;
            }
        }

        cy = ui.section("Current setup", px, cy + 4, pw);
        cy = infoRow(ui, px, cy, pw, "Theme", ThemeManager.current().name());
        cy = infoRow(ui, px, cy, pw, "Font", FontManager.current().display);
        cy = infoRow(ui, px, cy, pw, "UI target", c.targetUiFps + " FPS");
        cy = infoRow(ui, px, cy, pw, "Render distance", net.minecraft.client.Minecraft.getInstance().options.renderDistance().get() + " chunks");
        cy = infoRow(ui, px, cy, pw, "Open / close key", NebulaKeybinds.displayName());
        cy += 5;
        cy += 28;
        if (ui.button("home:hub", px, cy, pw, 22, "Open Nebula Hub", true)) st.page = Page.HUB;
        cy += 28;
        if (ui.button("home:performance", px, cy, pw, 22, "Open Performance Center", false)) st.page = Page.PERFORMANCE;
        cy += 28;
        if (ui.button("home:settings", px, cy, pw, 22, "Open Settings", false)) st.page = Page.SETTINGS;
        cy += 28;
        ui.text("Online status is local client state; not a server connection check.", px + 2, cy, Ui.dim(0.64f));
        cy += ui.th() + 4;
        ui.endScroll(id, x, y, w, h, cy);
    }

    private interface BoolSink { void accept(boolean value); }

    private static int quickToggle(Ui ui, int x, int y, int w, String label, String id, boolean value, BoolSink sink) {
        ui.card(x, y, w, 23, 7, false);
        ui.text(label, x + 8, y + 7, Ui.TEXT);
        boolean next = ui.toggle(id, x + w - 29, y + 5, value);
        if (next != value) {
            sink.accept(next);
            if (ui.cfg.autoSave) NebulaConfig.save();
        }
        return y + 27;
    }

    private static int infoRow(Ui ui, int x, int y, int w, String label, String value) {
        ui.card(x, y, w, 22, 6, false);
        ui.text(label, x + 8, y + 7, Ui.DIM);
        ui.textRight(ui.fit(value, Math.max(40, w / 2)), x + w - 8, y + 7, Ui.TEXT);
        return y + 25;
    }

    private static void metricCard(Ui ui, int x, int y, int w, int h, String label, String value) {
        ui.card(x, y, w, h, 8, false);
        ui.text(label, x + 7, y + 6, Ui.DIM);
        ui.text(ui.fit(value, w - 14), x + 7, y + 21, Ui.TEXT);
    }

    // ------------------------------------------------------------------ KEYBIND

    private static void keybind(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:keybind";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        cy = KeybindPanel.render(ui, st, px, cy, pw);
        cy += 6;
        cy = ui.paragraph("Click the key button, then press any key. Escape cancels. "
                + "The key is saved in Minecraft's controls and in the Nebula config.", px, cy, pw, Ui.DIM);
        ui.endScroll(id, x, y, w, h, cy);
    }

    // ------------------------------------------------------------------ ABOUT

    private static void about(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:about";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        ui.card(px, cy, pw, 44, 10, true);
        ui.text("Nebula Client", px + 10, cy + 9, Ui.TEXT);
        ui.text("Version " + version(), px + 10, cy + 24, Ui.DIM);
        cy += 52;
        cy = ui.section("Credits", px, cy, pw);
        cy = ui.paragraph("Nebula Client · Fabric 1.21.11.", px + 2, cy, pw - 4, Ui.TEXT);
        cy += 5;
        cy = ui.paragraph("Sky rendering: Skyboxify by lowercasebtw, FlashyReese, AMereBagatelle. Config library: YetAnotherConfigLib by isXander.", px + 2, cy, pw - 4, Ui.TEXT);
        cy += 5;
        cy = ui.section("Environment", px, cy, pw);
        cy = infoRow(ui, px, cy, pw, "Minecraft", minecraftVersion());
        cy = infoRow(ui, px, cy, pw, "Mod Menu", FabricLoader.getInstance().isModLoaded("modmenu") ? "detected" : "not installed");
        cy = infoRow(ui, px, cy, pw, "Layout", st.mode == UiMode.IN_GAME ? "Adaptive portrait / landscape (draggable)" : "Landscape (fixed)");
        cy += 6;
        cy = ui.section("Notes", px, cy, pw);
        cy = ui.paragraph("Both layouts share one design system and one config file. "
                + "Fonts are SIL OFL 1.1; see the licenses bundled in the mod jar.", px, cy, pw, Ui.DIM);
        cy = ui.paragraph("Live features include the custom crosshair, fullbright lightmap, target/block outlines, custom nametag distance, item glint control, tinted sky/fog, live player HUD, CPS telemetry, performance options, toggle sprint, single-player triple jump/run boost/flight and a per-world starter chest. Server-authoritative changes are restricted to an integrated single-player world.", px, cy + 2, pw, Ui.DIM);
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static String minecraftVersion() {
        return FabricLoader.getInstance().getModContainer("minecraft")
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("1.21.11");
    }

    public static String version() {
        return FabricLoader.getInstance().getModContainer("nebulaclient")
                .map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("dev");
    }
}
