package dev.nebula.client.ui.pages;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.config.ProfileManager;
import dev.nebula.client.font.FontManager;
import dev.nebula.client.theme.ThemeManager;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.render.Draw;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/** Saved client profiles, including module state, HUD settings, theme and interface preferences. */
public final class ConfigPage {
    private static final SimpleDateFormat DATE = new SimpleDateFormat("MMM d, yyyy HH:mm");
    private static List<ProfileManager.Profile> cache;
    private static long cacheAt;

    private ConfigPage() {}

    private static List<ProfileManager.Profile> profiles(boolean force) {
        long now = System.currentTimeMillis();
        if (force || cache == null || now - cacheAt > 1500) {
            cache = ProfileManager.list();
            cacheAt = now;
        }
        return cache;
    }

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:config";
        int top = ui.beginScroll(id, x, y, w, h);
        int px = x + 4, pw = w - 14;
        int cy = top + 2;

        cy = ui.section("Profile name / export name", px, cy, pw);
        StringBuilder name = ui.textField("cfg:name", px, cy, pw, 22, "Type a profile name...");
        cy += 28;
        int gap = 4, bw = (pw - gap * 2) / 3;
        if (ui.button("cfg:save", px, cy, bw, 21, "Save Config", true)) {
            String err = ProfileManager.save(name.toString());
            showResult(st, err, "Saved", ProfileManager.sanitizeName(name.toString()));
            profiles(true);
        }
        if (ui.button("cfg:import", px + bw + gap, cy, bw, 21, "Import", false)) {
            String err = ProfileManager.importProfile(name.toString());
            showResult(st, err, "Imported", ProfileManager.sanitizeName(name.toString()));
            profiles(true);
        }
        boolean resetArmed = st.armed("cfg:reset-current");
        if (ui.button("cfg:reset-current", px + (bw + gap) * 2, cy, bw, 21,
                resetArmed ? "Confirm Reset" : "Reset Current", resetArmed)) {
            if (st.confirm("cfg:reset-current")) {
                NebulaConfig.get().resetSettings();
                ThemeManager.discardDraft();
                FontManager.clearCaches();
                NebulaConfig.save();
                st.toast("Current settings restored to defaults", false);
            }
        }
        cy += 26;
        cy = ui.paragraph("Import reads config/nebulaclient/exports/<name>.json. Export a profile below, or place a compatible JSON export in that folder.",
                px + 2, cy, pw - 4, Draw.argb(Ui.DIM & 0xFFFFFF, 0.70f));
        cy += 5;

        List<ProfileManager.Profile> list = profiles(false);
        cy = ui.section("Saved profiles (" + list.size() + ")", px, cy, pw);
        if (list.isEmpty()) {
            cy = ui.paragraph("No profiles yet. Type a name above and press Save Config.", px, cy, pw, Ui.DIM);
        }
        for (ProfileManager.Profile profile : list) {
            final String profileName = profile.name();
            ui.card(px, cy, pw, 80, 10, false);
            ui.text(ui.fit(profileName, pw - 20), px + 10, cy + 7, Ui.TEXT);
            ui.text(DATE.format(new Date(profile.modified())), px + 10, cy + 19, Ui.DIM);

            int rowY = cy + 34;
            int actionGap = 4;
            int actionW = (pw - 20 - actionGap * 2) / 3;
            int bx = px + 10;
            if (ui.button("cfg:load:" + profileName, bx, rowY, actionW, 18, "Load", true)) {
                String err = ProfileManager.load(profileName);
                if (err == null) {
                    ThemeManager.discardDraft();
                    FontManager.clearCaches();
                    st.toast("Loaded " + profileName, false);
                } else st.toast(err, true);
            }
            if (ui.button("cfg:duplicate:" + profileName, bx + actionW + actionGap, rowY,
                    actionW, 18, "Duplicate", false)) {
                String err = ProfileManager.duplicate(profileName, name.toString());
                showResult(st, err, "Duplicated", ProfileManager.sanitizeName(name.toString()));
                profiles(true);
            }
            if (ui.button("cfg:export:" + profileName, bx + (actionW + actionGap) * 2, rowY,
                    actionW, 18, "Export", false)) {
                String err = ProfileManager.exportProfile(profileName);
                showResult(st, err, "Exported", profileName + " → exports/");
            }

            int secondY = rowY + 21;
            int half = (pw - 24) / 2;
            if (ui.button("cfg:rename:" + profileName, bx, secondY, half, 18, "Rename", false)) {
                String err = ProfileManager.rename(profileName, name.toString());
                showResult(st, err, "Renamed", ProfileManager.sanitizeName(name.toString()));
                if (err == null) name.setLength(0);
                profiles(true);
            }
            String delId = "cfg:delete:" + profileName;
            boolean armed = st.armed(delId);
            if (ui.button(delId, bx + half + 4, secondY, half, 18,
                    armed ? "Confirm Delete" : "Delete", armed)) {
                if (st.confirm(delId)) {
                    String err = ProfileManager.delete(profileName);
                    showResult(st, err, "Deleted", profileName);
                    profiles(true);
                }
            }
            cy += 87;
        }
        cy += 4;
        cy = ui.paragraph("Profiles include theme, font, glass, animation, module flags, favorites, HUD, performance preferences and keybind settings.",
                px, cy, pw, Draw.argb(Ui.DIM & 0xFFFFFF, 0.65f));
        ui.endScroll(id, x, y, w, h, cy);
    }

    private static void showResult(UiState st, String error, String verb, String target) {
        if (error == null) st.toast(verb + " \"" + target + "\"", false);
        else st.toast(error, true);
    }
}
