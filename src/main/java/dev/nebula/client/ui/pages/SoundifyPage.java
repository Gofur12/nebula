package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebula.client.ui.Page;
import com.soundify.config.SoundifyUiSettings;
import com.soundify.sound.SoundifyPlayback;

/** Dedicated Soundify controls using the shared Nebula design system. */
public final class SoundifyPage {
    private SoundifyPage() {}

    private static boolean showSounds;
    private static java.util.List<String> soundIds;

    public static void render(Ui ui, UiState st, int x, int y, int w, int h) {
        String id = "scroll:soundify";
        int cy = ui.beginScroll(id, x, y, w, h) + 2;
        int px = x + 4, pw = Math.max(60, w - 14);
        ui.card(px, cy, pw, 48, 10, true);
        ui.text("SOUNDIFY", px + 10, cy + 8, Ui.TEXT);
        ui.text("Audio controls", px + 10, cy + 24, Ui.DIM);
        cy += 56;
        cy = ui.section("Soundify mode", px, cy, pw);
        boolean a = SoundifyUiSettings.enabled();
        ui.text("Soundify ON / Vanilla OFF", px + 4, cy + 2, Ui.TEXT);
        boolean b = ui.toggle("soundify:ui", px + pw - 30, cy, a);
        if (a != b) SoundifyUiSettings.setEnabled(b);
        cy += 26;
        a = SoundifyUiSettings.combatSelected();
        ui.text("Combat sounds", px + 4, cy + 2, Ui.TEXT);
        b = ui.toggle("soundify:combat", px + pw - 30, cy, a);
        if (a != b) SoundifyUiSettings.setCombatEnabled(b);
        cy += 26;
        a = SoundifyUiSettings.inventorySelected();
        ui.text("Inventory sounds", px + 4, cy + 2, Ui.TEXT);
        b = ui.toggle("soundify:inventory", px + pw - 30, cy, a);
        if (a != b) SoundifyUiSettings.setInventoryEnabled(b);
        cy += 30;
        if (!SoundifyUiSettings.premiumControls()) {
            cy = ui.paragraph("Advanced volume and pitch sliders require Nebula Premium.", px + 4, cy, pw - 8, Ui.DIM);
            ui.endScroll(id, x, y, w, h, cy);
            return;
        }
        cy = ui.section("Volume", px, cy, pw);
        String[] keys = {"masterVolume", "uiVolume", "combatVolume", "movementVolume", "inventoryVolume"};
        String[] labels = {"Master", "UI", "Combat", "Movement", "Inventory"};
        for (int i = 0; i < keys.length; i++) {
            int v = SoundifyUiSettings.level(keys[i]);
            ui.text(labels[i] + "  " + v + "%", px + 4, cy + 2, Ui.TEXT);
            int next = ui.slider("soundify:" + keys[i], px + 4, cy + 18, pw - 8, v, 0, 100);
            if (next != v) SoundifyUiSettings.setLevel(keys[i], next);
            cy += 42;
        }
        cy = ui.section("Pitch", px, cy, pw);
        int pitch = SoundifyUiSettings.pitchPercent();
        ui.text("Pitch  " + pitch + "%", px + 4, cy + 2, Ui.TEXT);
        int next = ui.slider("soundify:pitch", px + 4, cy + 18, pw - 8, pitch, 50, 150);
        if (next != pitch) SoundifyUiSettings.setPitchPercent(next);
        cy += 46;
        if (ui.button("soundify:test", px, cy, pw, 22, "Test combat sound", true))
            SoundifyPlayback.combat("sword_swing", 1.0F, 1.0F);
        cy += 28;
        cy = ui.section("Footsteps", px, cy, pw);
        int stepVolume = SoundifyUiSettings.soundVolume("run");
        ui.text("Footstep volume  " + stepVolume + "%", px + 4, cy + 2, Ui.TEXT);
        int sv = ui.slider("soundify:footstepVolume", px + 4, cy + 18, pw - 8, stepVolume, 0, 100);
        if (sv != stepVolume) SoundifyUiSettings.setSoundVolume("run", sv);
        cy += 42;
        int stepPitch = SoundifyUiSettings.soundPitch("run");
        ui.text("Footstep pitch  " + stepPitch + "%", px + 4, cy + 2, Ui.TEXT);
        int sp = ui.slider("soundify:footstepPitch", px + 4, cy + 18, pw - 8, stepPitch, 50, 150);
        if (sp != stepPitch) SoundifyUiSettings.setSoundPitch("run", sp);
        cy += 46;
        if (ui.button("soundify:footstepTest", px, cy, pw, 22, "Test footsteps", true))
            SoundifyPlayback.movement("run", 1.0F, 0.65F);
        cy += 28;
        cy = ui.section("Individual sound settings", px, cy, pw);
        if (com.soundify.sound.catalog.SoundifyEvents.catalog() != null) {
            if (ui.button("soundify:list", px, cy, pw, 22, showSounds ? "Hide sound list" : "Show sound list", false))
                showSounds = !showSounds;
            cy += 28;
            if (soundIds == null)
                soundIds = new java.util.ArrayList<>(new java.util.TreeSet<>(com.soundify.sound.catalog.SoundifyEvents.events().keySet()));
            for (String sound : showSounds ? soundIds : java.util.List.<String>of()) {
                // Baris di luar layar tidak digambar (20 + 42 + 44 piksel per suara).
                if (cy + 106 < y || cy > y + h) {
                    cy += 106;
                    continue;
                }
                ui.text(sound, px + 4, cy + 2, Ui.TEXT);
                cy += 20;
                int volume = SoundifyUiSettings.soundVolume(sound);
                ui.text("Volume  " + volume + "%", px + 4, cy + 2, Ui.DIM);
                int v = ui.slider("soundify:volume:" + sound, px + 4, cy + 18, pw - 8, volume, 0, 100);
                if (v != volume) SoundifyUiSettings.setSoundVolume(sound, v);
                cy += 42;
                int pitchValue = SoundifyUiSettings.soundPitch(sound);
                ui.text("Pitch  " + pitchValue + "%", px + 4, cy + 2, Ui.DIM);
                int p = ui.slider("soundify:pitch:" + sound, px + 4, cy + 18, pw - 8, pitchValue, 50, 150);
                if (p != pitchValue) SoundifyUiSettings.setSoundPitch(sound, p);
                cy += 44;
            }
        }
        if (ui.button("soundify:back", px, cy, pw, 22, "Back to Nebula Hub", false)) st.page = Page.HUB;
        cy += 28;
        ui.endScroll(id, x, y, w, h, cy);
    }
}
