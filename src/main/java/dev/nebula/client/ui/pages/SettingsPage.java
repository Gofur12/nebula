package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.font.NebulaFont;
import dev.nebula.client.theme.Theme;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiMode;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;

import java.util.ArrayList;
import java.util.List;

/** Theme, font, liquid glass, scale, animation, keybind and reset: one page used by both layouts. */
public final class SettingsPage {
    private SettingsPage() {}

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:settings";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;
        NebulaConfig c = ui.cfg;

        cy = assistantSection(ui, st, px, cy, pw, c);
        cy += 8;
        cy = languageSection(ui, st, px, cy, pw, c);
        cy += 8;
        cy = themeSection(ui, st, px, cy, pw, c);
        cy += 8;
        cy = fontSection(ui, st, px, cy, pw, c);
        cy += 8;
        cy = glassSection(ui, px, cy, pw, c);
        cy += 8;
        cy = interfaceSection(ui, px, cy, pw, c);
        cy += 8;
        cy = inventorySkinSection(ui, px, cy, pw, c);
        cy += 8;
        cy = menusSection(ui, px, cy, pw, c);
        cy += 8;
        cy = ui.section("Keybind", px, cy, pw);
        cy = KeybindPanel.render(ui, st, px, cy, pw);
        cy += 8;
        cy = resetSection(ui, st, px, cy, pw, c);
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static String assistantResult = "";

    private static int assistantSection(Ui ui, UiState st, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Nebula Assistant", x, y, w);
        ui.text("Assistant commands", x + 4, cy + 3, Ui.TEXT);
        boolean enabled = ui.toggle("assistant:enabled", x + w - 30, cy, c.assistantEnabled);
        if (enabled != c.assistantEnabled) {
            c.assistantEnabled = enabled;
            NebulaConfig.save();
            assistantResult = "";
        }
        cy += 24;
        if (!c.assistantEnabled) return cy;
        cy = ui.paragraph("Nemotron cloud: enter your NVIDIA API key. Key is held in the current UI session; text chat only.", x + 2, cy, w - 4, Ui.DIM);
        StringBuilder nvidiaKey = ui.secretField("assistant:nvidiaKey", x, cy, w, 22, "NVIDIA API key");
        cy += 26;
        StringBuilder endpoint = ui.textField("assistant:endpoint", x, cy, w, 22, "http://127.0.0.1:11434/v1/chat/completions");
        cy += 26;
        StringBuilder model = ui.textField("assistant:model", x, cy, w, 22, "Model name");
        cy += 26;
        StringBuilder prompt = ui.textField("assistant:prompt", x, cy, w, 22, "Ask Nebula...");
        cy += 26;
        if (ui.button("assistant:ask", x, cy, Math.min(w, 96), 22, "Ask AI", true)) {
            dev.nebula.client.assistant.AssistantBrain.ask(endpoint.toString(), model.toString(), prompt.toString());
        }
        cy += 26;
        if (ui.button("assistant:askcloud", x, cy, Math.min(w, 130), 22, "Ask OpenAI", true)) {
            dev.nebula.client.assistant.AssistantBrain.askCloud(model.toString(), prompt.toString());
        }
        cy += 26;
        if (ui.button("assistant:asknvidia", x, cy, Math.min(w, 145), 22, "Ask Nemotron", true)) {
            dev.nebula.client.assistant.AssistantBrain.askNvidia(nvidiaKey.toString(), prompt.toString());
        }
        cy += 26;
        String answer = dev.nebula.client.assistant.AssistantBrain.reply();
        if (!answer.isEmpty()) cy = ui.paragraph(answer, x + 2, cy, w - 4, Ui.DIM);
        if (ui.button("assistant:clear", x, cy, Math.min(w, 110), 22, "Clear chat", false)) {
            dev.nebula.client.assistant.AssistantBrain.clear();
        }
        cy += 26;
        return cy;
    }

    // ------------------------------------------------------------------ language

    private static int languageSection(Ui ui, UiState st, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Language", x, y, w);
        cy = ui.paragraph("Choose the language used by the Nebula interface.", x + 2, cy, w - 4, Ui.DIM);
        dev.nebula.client.ui.LanguageManager.Language[] languages =
                dev.nebula.client.ui.LanguageManager.LANGUAGES;
        int gap = 4;
        int bw = (w - gap * (languages.length - 1)) / languages.length;
        for (int i = 0; i < languages.length; i++) {
            var language = languages[i];
            int bx = x + i * (bw + gap);
            boolean selected = language.id().equals(c.language);
            if (ui.button("set:language:" + language.id(), bx, cy, bw, 22, language.label(), selected)) {
                c.language = language.id();
                dev.nebula.client.config.NebulaConfig.save();
                st.toast("Language: " + language.label(), false);
            }
        }
        return cy + 30;
    }

    // ------------------------------------------------------------------ theme

    private static int themeSection(Ui ui, UiState st, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Appearance", x, y, w);
        int modeW = (w - 6) / 2;
        boolean light = ThemeManager.LIGHT_ID.equals(c.theme);
        if (ui.button("appearance:dark", x, cy, modeW, 22, "Dark", !light)) {
            c.theme = ThemeManager.DARK_ID;
            ThemeManager.discardDraft();
            NebulaConfig.save();
        }
        if (ui.button("appearance:light", x + modeW + 6, cy, modeW, 22, "Light", light)) {
            c.theme = ThemeManager.LIGHT_ID;
            ThemeManager.discardDraft();
            NebulaConfig.save();
        }
        cy += 28;
        ui.text("Spatial GUI", x + 4, cy + 2, Ui.TEXT);
        boolean spatial = ui.toggle("set:spatial", x + w - 30, cy, c.spatialGui);
        if (spatial != c.spatialGui) {
            c.spatialGui = spatial;
            NebulaConfig.save();
        }
        cy += 20;
        if (c.spatialGui) {
            cy = sliderRow(ui, "set:spatialscale", "Spatial Size (v8)", x, cy, w, c.spatialScale, 50, 150, "%",
                    v -> c.spatialScale = v);
        }
        int themeHeader = ui.section("Color Theme", x, cy, w);
        List<Theme> all = new ArrayList<>(ThemeManager.BUILT_IN);
        all.add(ThemeManager.custom());
        cy = themeHeader;
        List<Theme> selectable = new ArrayList<>(all);
        selectable.removeIf(t -> ThemeManager.LIGHT_ID.equals(t.id()));
        all = selectable;
        int cw = (w - 6) / 2;
        for (int i = 0; i < all.size(); i++) {
            Theme t = all.get(i);
            int cx = x + (i % 2) * (cw + 6);
            int ry = cy + (i / 2) * 34;
            boolean sel = t.id().equals(c.theme);
            int e = ui.squish("th:" + t.id());
            ui.card(cx - e, ry - e, cw + 2 * e, 28 + 2 * e, 8, sel);
            if (ui.cfg.liquidGlass) {
                Draw.glassRound(ui.g, cx + 6, ry + 6, 16, 16, ui.shapeRadius(8), Draw.argb(t.accent(), 0.88f));
                Draw.glassOutline(ui.g, cx + 6, ry + 6, 16, 16, ui.shapeRadius(8), Draw.argb(0xFFFFFF, 0.42f));
            } else {
                Draw.roundGradient(ui.g, cx + 6, ry + 6, 16, 16, ui.shapeRadius(8), 0xFF000000 | t.accent(), 0xFF000000 | t.accent2());
            }
            ui.text(ui.fit(t.name(), cw - 34), cx + 28, ry + 10, Ui.TEXT);
            if (ui.tap("th:" + t.id(), cx, ry, cw, 28)) {
                c.theme = t.id();
                if (!ThemeManager.CUSTOM_ID.equals(t.id())) ThemeManager.discardDraft();
            }
        }
        cy += ((all.size() + 1) / 2) * 34 + 4;

        ui.text("Glow", x + 4, cy + 2, Ui.TEXT);
        c.glowEnabled = ui.toggle("set:glowEnabled", x + w - 30, cy, c.glowEnabled);
        cy += 20;

        if (ThemeManager.CUSTOM_ID.equals(c.theme)) {
            cy = customEditor(ui, st, x, cy, w);
        }
        return cy;
    }

    private static int customEditor(Ui ui, UiState st, int x, int y, int w) {
        int cy = y;
        String[] names = {"Background", "Accent", "Gradient"};
        int bw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) {
            int bx = x + i * (bw + 4);
            boolean sel = st.colorSlot == i;
            int e = ui.squish("slot:" + i);
            ui.card(bx - e, cy - e, bw + 2 * e, 20 + 2 * e, 8, sel);
            Draw.round(ui.g, bx + 5, cy + 6, 8, 8, 4, 0xFF000000 | ThemeManager.draftColor(i));
            ui.text(ui.fit(names[i], bw - 20), bx + 16, cy + 6, sel ? Ui.TEXT : Ui.DIM);
            if (ui.tap("slot:" + i, bx, cy, bw, 20)) st.colorSlot = i;
        }
        cy += 28;

        int rgb = ThemeManager.draftColor(st.colorSlot);
        int[] ch = {(rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255};
        String[] cn = {"R", "G", "B"};
        boolean changed = false;
        for (int i = 0; i < 3; i++) {
            ui.text(cn[i], x + 4, cy + 2, Ui.DIM);
            int v = ui.slider("set:rgb" + i, x + 18, cy, w - 58, ch[i], 0, 255);
            ui.textRight(String.valueOf(v), x + w - 4, cy + 2, Ui.TEXT);
            if (v != ch[i]) {
                ch[i] = v;
                changed = true;
            }
            cy += 18;
        }
        if (changed) ThemeManager.setDraftColor(st.colorSlot, (ch[0] << 16) | (ch[1] << 8) | ch[2]);
        ui.text(String.format("#%06X", ThemeManager.draftColor(st.colorSlot)), x + 4, cy + 2, Ui.DIM);
        cy += 16;

        // live preview of the draft
        Theme t = ThemeManager.custom();
        if (ui.cfg.liquidGlass) {
            Draw.glassRound(ui.g, x, cy, w, 40, ui.shapeRadius(10), Draw.argb(t.bgTop(), 0.90f));
            Draw.glassOutline(ui.g, x, cy, w, 40, ui.shapeRadius(10), Draw.argb(0xFFFFFF, 0.32f));
            Draw.glassRound(ui.g, x + 8, cy + 11, 70, 18, ui.shapeRadius(9), Draw.argb(t.accent(), 0.90f));
            Draw.glassOutline(ui.g, x + 8, cy + 11, 70, 18, ui.shapeRadius(9), Draw.argb(0xFFFFFF, 0.36f));
        } else {
            Draw.roundGradient(ui.g, x, cy, w, 40, ui.shapeRadius(10), 0xFF000000 | t.bgTop(), 0xFF000000 | t.bgBottom());
            Draw.roundGradient(ui.g, x + 8, cy + 11, 70, 18, ui.shapeRadius(9), 0xFF000000 | t.accent(), 0xFF000000 | t.accent2());
        }
        ui.textCentered("Preview", x + 43, cy + 16, 0xFFFFFFFF);
        ui.text("Live", x + w - 8 - ui.tw("Live"), cy + 16, Ui.DIM);
        Draw.outline(ui.g, x, cy, w, 40, ui.shapeRadius(10), Draw.argb(t.accent(), 0.6f));
        cy += 48;

        int half = (w - 6) / 2;
        boolean dirty = ThemeManager.hasDraft();
        if (ui.button("set:saveTheme", x, cy, half, 20, dirty ? "Save Theme" : "Saved", dirty)) {
            ThemeManager.commitDraft();
            st.toast("Custom theme saved", false);
        }
        if (ui.button("set:revertTheme", x + half + 6, cy, half, 20, "Revert", false)) {
            ThemeManager.discardDraft();
        }
        return cy + 26;
    }

    // ------------------------------------------------------------------ font

    private static int fontSection(Ui ui, UiState st, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Font", x, y, w);
        NebulaFont.Category[] categories = NebulaFont.Category.values();
        int gap = 4;
        int bw = (w - gap * (categories.length - 1)) / categories.length;
        for (int i = 0; i < categories.length; i++) {
            NebulaFont.Category category = categories[i];
            int bx = x + i * (bw + gap);
            boolean selected = st.fontCategory == category;
            int e = ui.squish("cat:" + category.name().toLowerCase());
            ui.card(bx - e, cy - e, bw + 2 * e, 22 + 2 * e, 8, selected);
            ui.textCentered(category.label, bx + bw / 2, cy + 7, selected ? Ui.TEXT : Ui.DIM);
            if (ui.tap("cat:" + category.name().toLowerCase(), bx, cy, bw, 22)) {
                st.fontCategory = category;
            }
        }
        cy += 29;

        List<NebulaFont> available = NebulaFont.in(st.fontCategory).stream()
                .filter(FontManager::isBundled).toList();
        if (available.isEmpty()) {
            cy = ui.paragraph("Fonts in this category are being prepared for the next bundled build.", x + 2, cy, w - 4, Ui.DIM);
        } else {
            for (NebulaFont f : available) {
                boolean sel = f.id.equals(c.font);
                int fe = ui.squish("font:" + f.id);
                ui.card(x - fe, cy - fe, w + 2 * fe, 21 + 2 * fe, 7, sel);
                ui.textFont(f.display, f, x + 8, cy + 6, Ui.TEXT);
                if (sel) ui.textRight("active", x + w - 8, cy + 6, Ui.TEXT);
                if (ui.tap("font:" + f.id, x, cy, w, 21)) {
                    c.font = f.id;
                    FontManager.clearCaches();
                }
                cy += 24;
            }
        }
        cy += 3;
        ui.card(x, cy, w, 42, 8, false);
        ui.paragraph("The quick brown fox jumps over the lazy dog 0123456789", x + 8, cy + 7, w - 16, Ui.TEXT);
        cy += 48;
        ui.text("Bundled TTF fonts · Unicode fallback enabled.", x + 2, cy, Ui.dim(0.6f));
        return cy + ui.th() + 2;
    }

    // ------------------------------------------------------------------ glass

    private static int glassSection(Ui ui, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Liquid Glass", x, y, w);
        ui.text("Liquid Glass", x + 4, cy + 2, Ui.TEXT);
        c.liquidGlass = ui.toggle("set:glass", x + w - 30, cy, c.liquidGlass);
        cy += 20;
        cy = ui.paragraph("One shared glass profile for Nebula menus and the in-game Dynamic Music Island.", x + 2, cy, w - 4, Ui.DIM);
        cy = sliderRow(ui, "set:blur", "Frost Strength", x, cy, w, c.blur, 0, 100, "%", v -> c.blur = v);
        cy = sliderRow(ui, "set:transp", "Transparency", x, cy, w, c.transparency, 0, 100, "%", v -> c.transparency = v);
        cy = sliderRow(ui, "set:gstr", "Glass Strength", x, cy, w, c.glassStrength, 0, 100, "%", v -> c.glassStrength = v);
        cy = sliderRow(ui, "set:chromatic", "Chromatic Aberration", x, cy, w, c.glassChromatic, 0, 100, "%", v -> c.glassChromatic = v);
        cy = sliderRow(ui, "set:distortion", "Edge Distortion", x, cy, w, c.glassDistortion, 0, 100, "%", v -> c.glassDistortion = v);
        cy = sliderRow(ui, "set:roundness", "UI Roundness", x, cy, w, c.uiRoundness, 0, 100, "%", v -> c.uiRoundness = v);
        cy = sliderRow(ui, "set:squareness", "UI Squareness", x, cy, w, 100 - c.uiRoundness, 0, 100, "%", v -> c.uiRoundness = 100 - v);
        ui.text("Rounded Slider Track", x + 4, cy + 2, Ui.TEXT);
        c.roundedSliders = ui.toggle("set:roundedsliders", x + w - 30, cy, c.roundedSliders);
        cy += 20;
        cy = sliderRow(ui, "set:glow", "Glow Intensity", x, cy, w, c.glow, 0, 100, "%", v -> c.glow = v);
        ui.text("Glossy highlight", x + 4, cy + 2, Ui.TEXT);
        c.glossyEnabled = ui.toggle("set:glossy", x + w - 30, cy, c.glossyEnabled);
        cy += 20;
        ui.text("Shared settings · no separate HUD glass profile", x + 2, cy, Ui.dim(0.6f));
        return cy + ui.th() + 2;
    }

    // ------------------------------------------------------------------ interface

    private static int interfaceSection(Ui ui, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Interface", x, y, w);
        cy = sliderRow(ui, "set:scale", "UI Scale", x, cy, w, c.uiScale, 60, 140, "%", v -> c.uiScale = v);
        ui.text("Animations", x + 4, cy + 2, Ui.TEXT);
        c.animations = ui.toggle("set:anim", x + w - 30, cy, c.animations);
        cy += 20;
        cy = sliderRow(ui, "set:animspeed", "Animation Speed", x, cy, w, c.animSpeed, 50, 200, "%", v -> c.animSpeed = v);
        ui.text("Adaptive UI Effects", x + 4, cy + 2, Ui.TEXT);
        c.adaptiveUi = ui.toggle("set:adaptive", x + w - 30, cy, c.adaptiveUi);
        cy += 20;
        cy = sliderRow(ui, "set:targetfps", "Animation FPS Target", x, cy, w, c.targetUiFps, 30, 144, " FPS", v -> c.targetUiFps = v);
        ui.text("Effects Quality", x + 4, cy, Ui.TEXT);
        cy += 14;
        String[] qn = {"Low", "Medium", "High"};
        int qw = (w - 8) / 3;
        for (int i = 0; i < 3; i++) {
            int bx = x + i * (qw + 4);
            int e = ui.squish("q:" + i);
            ui.card(bx - e, cy - e, qw + 2 * e, 20 + 2 * e, 8, c.quality == i);
            ui.textCentered(qn[i], bx + qw / 2, cy + 6, c.quality == i ? Ui.TEXT : Ui.DIM);
            if (ui.tap("q:" + i, bx, cy, qw, 20)) c.quality = i;
        }
        cy += 24;
        cy = ui.paragraph("Low = best FPS: no glow, stars or soft light. Use it on slow phones.", x + 2, cy, w - 4, Ui.dim(0.6f));
        cy += 6;
        ui.text("Sound", x + 4, cy + 2, Ui.TEXT);
        c.sound = ui.toggle("set:sound", x + w - 30, cy, c.sound);
        cy += 20;
        cy = sliderRow(ui, "set:volume", "Sound Volume", x, cy, w, c.soundVolume, 0, 100, "%", v -> c.soundVolume = v);
        ui.text("Module Sounds", x + 4, cy + 2, Ui.TEXT);
        c.moduleSounds = ui.toggle("set:modulesounds", x + w - 30, cy, c.moduleSounds);
        cy += 20;
        ui.text("Module Notifications", x + 4, cy + 2, Ui.TEXT);
        c.moduleNotifications = ui.toggle("set:notifications", x + w - 30, cy, c.moduleNotifications);
        cy += 20;
        ui.text("Auto Save Settings", x + 4, cy + 2, Ui.TEXT);
        c.autoSave = ui.toggle("set:autosave", x + w - 30, cy, c.autoSave);
        cy += 20;
        ui.text("Enable HUD", x + 4, cy + 2, Ui.TEXT);
        c.hudEnabled = ui.toggle("set:hud", x + w - 30, cy, c.hudEnabled);
        cy += 20;
        ui.text("Sounds follow the selected theme.", x + 2, cy, Ui.dim(0.6f));
        cy += ui.th() + 2;
        return cy;
    }

    private static int inventorySkinSection(Ui ui, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Inventory Skin", x, y, w);
        ui.text("Enable Complete GUI Skin", x + 4, cy + 2, Ui.TEXT);
        boolean enabled = ui.toggle("set:completeGuiSkin", x + w - 30, cy, c.menuSkin && c.inventorySkinEnabled);
        if (enabled != (c.menuSkin && c.inventorySkinEnabled)) {
            c.menuSkin = enabled;
            c.inventorySkinEnabled = enabled;
            NebulaConfig.save();
        }
        cy += 24;
        cy = ui.paragraph("Your resource pack supplies the inventory and container artwork. This switch only enables or disables the Complete GUI Skin.",
                x + 2, cy, w - 4, Ui.dim(0.6f));
        return cy;
    }
    private static int menusSection(Ui ui, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Minecraft Menus", x, y, w);
        ui.text("Nebula Title Screen", x + 4, cy + 2, Ui.TEXT);
        c.nebulaTitle = ui.toggle("set:title", x + w - 30, cy, c.nebulaTitle);
        cy += 20;
        cy = ui.paragraph("The Complete GUI Skin switch above controls the shared menu and screen styling. The Nebula title screen remains independently configurable. Title screen changes apply next time it opens.", x + 2, cy, w - 4,
                Ui.dim(0.6f));
        return cy;
    }

    private interface IntSetter {
        void set(int v);
    }

    private static int sliderRow(Ui ui, String id, String label, int x, int y, int w, int value, int min, int max,
                                 String suffix, IntSetter setter) {
        ui.text(label, x + 4, y, Ui.TEXT);
        ui.textRight(value + suffix, x + w - 4, y, Ui.DIM);
        int v = ui.slider(id, x + 4, y + 12, w - 8, value, min, max);
        if (v != value) setter.set(v);
        return y + 30;
    }

    // ------------------------------------------------------------------ reset

    private static int resetSection(Ui ui, UiState st, int x, int y, int w, NebulaConfig c) {
        int cy = ui.section("Reset", x, y, w);
        boolean armed = st.armed("reset:settings");
        if (ui.button("set:reset", x, cy, w, 22, armed ? "Click again to confirm" : "Reset Settings", armed)) {
            if (st.confirm("reset:settings")) {
                c.resetSettings();
                ThemeManager.discardDraft();
                FontManager.clearCaches();
                NebulaConfig.save();
                st.toast("Settings reset", false);
            }
        }
        cy += 28;
        if (st.mode == UiMode.IN_GAME) {
            if (ui.button("set:resetpos", x, cy, w, 22, "Reset Panel Position", false)) {
                c.resetPanelPosition();
                NebulaConfig.save();
                st.toast("Panel position reset", false);
            }
            cy += 28;
        }
        return cy;
    }
}
